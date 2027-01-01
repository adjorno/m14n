// Asks the owner of our YouTube channel once for the permission to read its numbers.
// Usage: node scripts/connect-youtube.mjs <file of the OAuth client from the Google Cloud console>
// Writes the settings for the backend next to that file. Both files are secret: never commit them.
import { createHash, randomBytes } from "node:crypto";
import { readFileSync, writeFileSync } from "node:fs";
import { createServer } from "node:http";
import { dirname, join } from "node:path";

const file = process.argv[2];
if (!file) throw new Error("Name the file of the OAuth client.");
const client = JSON.parse(readFileSync(file, "utf8")).installed;
if (!client) throw new Error('The OAuth client has to be of the type "Desktop app".');

const scopes = ["youtube.readonly", "yt-analytics.readonly"].map((name) => `https://www.googleapis.com/auth/${name}`);
const verifier = randomBytes(48).toString("base64url");
const state = randomBytes(16).toString("base64url");

const server = createServer().listen(0, "127.0.0.1");
await new Promise((resolve) => server.once("listening", resolve));
const redirect = `http://127.0.0.1:${server.address().port}`;

const query = new URLSearchParams({
  client_id: client.client_id,
  redirect_uri: redirect,
  response_type: "code",
  scope: scopes.join(" "),
  code_challenge: createHash("sha256").update(verifier).digest("base64url"),
  code_challenge_method: "S256",
  state,
  access_type: "offline",
  prompt: "consent",
});
console.log(`Open this address in a browser on this computer:\n\nhttps://accounts.google.com/o/oauth2/v2/auth?${query}\n`);

const code = await new Promise((resolve, reject) => {
  server.on("request", (request, response) => {
    const answer = new URL(request.url, redirect).searchParams;
    if (answer.get("state") !== state) return response.writeHead(404).end();
    response.end("Done. You can close this window.");
    answer.has("code") ? resolve(answer.get("code")) : reject(new Error(`Google answered: ${answer.get("error")}`));
  });
});
server.close();

const read = async (url, options) => {
  const response = await fetch(url, options);
  if (!response.ok) throw new Error(`${new URL(url).host} answered ${response.status}: ${await response.text()}`);
  return response.json();
};

const token = await read("https://oauth2.googleapis.com/token", {
  method: "POST",
  body: new URLSearchParams({
    client_id: client.client_id,
    client_secret: client.client_secret,
    code,
    code_verifier: verifier,
    grant_type: "authorization_code",
    redirect_uri: redirect,
  }),
});

const settings = {
  YOUTUBE_CLIENT_ID: client.client_id,
  YOUTUBE_CLIENT_SECRET: client.client_secret,
  YOUTUBE_REFRESH_TOKEN: token.refresh_token,
};
writeFileSync(join(dirname(file), "youtube-settings.json"), JSON.stringify(settings), { mode: 0o600 });

const headers = { Authorization: `Bearer ${token.access_token}` };
const channels = await read("https://www.googleapis.com/youtube/v3/channels?part=snippet,statistics&mine=true", { headers });
console.log(`Connected to the channel: ${channels.items?.[0]?.snippet.title ?? "none"}`);

const day = (daysAgo) => new Date(Date.now() - daysAgo * 86_400_000).toISOString().slice(0, 10);
const report = new URLSearchParams({
  ids: "channel==MINE",
  startDate: day(32),
  endDate: day(4),
  dimensions: "video,creatorContentType",
  metrics: "views,likes,comments,shares,subscribersGained,estimatedMinutesWatched",
  sort: "-views",
  maxResults: "50",
});
const numbers = await read(`https://youtubeanalytics.googleapis.com/v2/reports?${report}`, { headers });
console.log(`Videos with numbers in the last month: ${numbers.rows?.length ?? 0}`);

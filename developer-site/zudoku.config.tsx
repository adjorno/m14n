import type { ZudokuConfig } from "zudoku";
import { LandingPage } from "zudoku/components";
import { AccessTokenPage } from "./src/AccessTokenPage";
import { requestIdentityPlugins } from "./src/requestIdentity";
import { syntaxHighlighting, theme } from "./src/theme";

const exampleRequest = `curl "https://api.m14n.com/v1/search?query=Queen" \\
  -H "Authorization: Bearer $ACCESS_TOKEN"`;

const community = "https://discord.gg/VXXsFqQPmK";

const description =
  "Get the best songs of any genre and period, see what is rising right now, and find out which artists worked together.";

const start = (
  <LandingPage
    variant="split"
    eyebrow="M14N API"
    title="Music data, already analyzed"
    description={description}
    actions={[
      { label: "Get an access token", href: "/access-token" },
      { label: "See the API", href: "/api", variant: "outline" },
    ]}
    aside={
      <pre className="whitespace-pre-wrap break-all rounded-xl border bg-card p-4 font-mono text-sm">{exampleRequest}</pre>
    }
  />
);

const config: ZudokuConfig = {
  site: {
    title: "M14N for developers",
    logo: { src: { light: "/logo/long-light.svg", dark: "/logo/long-dark.svg" }, alt: "M14N for developers", width: 104 },
    footer: {
      columns: [
        {
          title: "M14N",
          links: [
            { label: "Terms and conditions", href: "/terms" },
            { label: "Privacy notice", href: "/privacy" },
            { label: "Community on Discord", href: community },
            { label: "Contact", href: "mailto:contact@m14n.com" },
          ],
        },
      ],
    },
  },
  metadata: {
    title: "%s | M14N for developers",
    defaultTitle: "M14N for developers",
    description: `Music data, already analyzed. ${description}`,
    favicon: "/logo/logo-small.svg",
  },
  theme,
  syntaxHighlighting,
  navigation: [
    { type: "custom-page", path: "/", label: "Start", element: start },
    { type: "link", to: "/api", label: "API" },
    { type: "custom-page", path: "/access-token", label: "Access token", element: <AccessTokenPage /> },
    { type: "link", to: community, label: "Community" },
  ],
  docs: { files: "/pages/**/*.md", publishMarkdown: false },
  apis: { type: "file", input: "./openapi.json", path: "/api" },
  authentication: {
    type: "firebase",
    // Not a secret: every Firebase web app contains it.
    apiKey: process.env.ZUDOKU_PUBLIC_FIREBASE_API_KEY ?? "missing",
    authDomain: "m14n-41a5a.firebaseapp.com",
    projectId: "m14n-41a5a",
    appId: "developer-site",
    providers: ["google", "github"],
    disableSignUp: true,
  },
  plugins: requestIdentityPlugins,
};

export default config;

// Shows what happened on M14N: users, developers, access tokens and requests to the backend.
// Only reads, and shows only totals.
//
//   node scripts/numbers.mjs          the last 24 hours
//   node scripts/numbers.mjs 7d       any number of hours or days, such as 12h or 30d
//   node scripts/numbers.mjs --json   the same as JSON
//
// Needs Node.js, psql and the Railway command line tool, signed in and with an SSH key registered at Railway.
// Our own accounts are counted separately if their emails are in the file .m14n/own-accounts.txt
// in the home folder, one per line. Never add them to this repository.
import { spawn } from "node:child_process";
import { readFileSync } from "node:fs";
import { homedir } from "node:os";
import { join } from "node:path";

const BACKEND = "m14n";
const DATABASE = "Postgres";
const ENVIRONMENT = "production";
const REQUEST_LOG_HOURS = 7 * 24;
const TIME_LIMIT_MS = 60_000;

const options = process.argv.slice(2);
const period = options.find((option) => !option.startsWith("--")) ?? "24h";
const [, amount, unit] = period.match(/^([1-9]\d{0,3})([hd])$/) ?? [];
if (!amount || options.some((option) => option.startsWith("--") && option !== "--json")) {
    console.error("Usage: node scripts/numbers.mjs [24h|7d|30d] [--json]");
    process.exit(2);
}
const hours = Number(amount) * (unit === "d" ? 24 : 1);

function railway(args, { input = "", env = {} } = {}) {
    return new Promise((resolve, reject) => {
        const child = spawn("railway", args, { env: { ...process.env, ...env }, timeout: TIME_LIMIT_MS });
        let output = "";
        child.stdout.on("data", (data) => (output += data));
        // The error text of Railway can contain the address of the database, so it is not shown.
        child.stderr.resume();
        child.stdin.on("error", () => {});
        child.on("error", () => reject(new Error("the Railway command line tool was not found")));
        child.on("close", (code) =>
            code === 0 ? resolve(output) : reject(new Error(`"railway ${args[0]}" failed`)),
        );
        child.stdin.end(input);
    });
}

async function findProject() {
    const projects = JSON.parse(await railway(["list", "--json"]));
    const project = projects.find(({ services }) => services.edges.some(({ node }) => node.name === BACKEND));
    if (!project) throw new Error(`no Railway project with the service ${BACKEND}`);
    return ["-p", project.id, "-e", ENVIRONMENT];
}

function readOwnEmails() {
    try {
        return readFileSync(join(homedir(), ".m14n", "own-accounts.txt"), "utf8")
            .split(/\r?\n/)
            .map((line) => line.trim().toLowerCase())
            .filter((line) => /^[\w.+-]+@[\w.-]+$/.test(line));
    } catch {
        return [];
    }
}

async function readDatabase(project, ownEmails) {
    const settings = [
        "\\set QUIET on",
        "\\set ON_ERROR_STOP on",
        "\\pset format unaligned",
        "\\pset tuples_only on",
        `\\set period '${hours} hours'`,
        `\\set own_emails '${ownEmails.join(",")}'`,
    ];
    const query = readFileSync(new URL("numbers.sql", import.meta.url), "utf8");
    const output = await railway(["connect", DATABASE, "--ssh", ...project], {
        input: `${settings.join("\n")}\n${query}`,
        env: { PGOPTIONS: "-c default_transaction_read_only=on -c statement_timeout=20000" },
    });
    const result = output.split("\n").find((line) => line.startsWith("{"));
    if (!result) throw new Error("the database gave no answer");
    return JSON.parse(result);
}

async function countRequests(project, filter, since, until) {
    const query = `http{service=${BACKEND} ${filter}} rollup count by http_status`;
    const range = ["--since", since.toISOString(), "--until", until.toISOString(), "--step", "0", "--json"];
    const { series } = JSON.parse(await railway(["o11y", "query", ...project, query, ...range]));
    return series.series.map(({ labels, values }) => ({ status: Number(labels.http_status), count: values[0] ?? 0 }));
}

async function readRequests(project, since, until) {
    const [all, telegram] = await Promise.all([
        countRequests(project, "method!=OPTIONS", since, until),
        countRequests(project, 'path="/telegram/webhook"', since, until),
    ]);
    const sum = (entries, from, to) =>
        entries.filter(({ status }) => status >= from && status <= to).reduce((total, { count }) => total + count, 0);
    return {
        answered: sum(all, 200, 399),
        refused: sum(all, 401, 403),
        failed: sum(all, 500, 599),
        telegram: sum(telegram, 200, 299),
    };
}

const now = new Date();
const start = new Date(now - hours * 3_600_000);
const startBefore = new Date(now - 2 * hours * 3_600_000);
const ownEmails = readOwnEmails();

let project;
try {
    project = await findProject();
} catch (error) {
    console.error(`Cannot read the numbers: ${error.message}. Is this computer signed in? Try: railway login`);
    process.exit(1);
}

const problems = [];
const orNothing = (name, promise) =>
    promise.catch((error) => {
        problems.push(`${name}: ${error.message}`);
        return {};
    });
const [people, requests, requestsBefore] = await Promise.all([
    orNothing("Database", readDatabase(project, ownEmails)),
    hours <= REQUEST_LOG_HOURS ? orNothing("Requests", readRequests(project, start, now)) : {},
    2 * hours <= REQUEST_LOG_HOURS ? orNothing("Requests before", readRequests(project, startBefore, start)) : {},
]);

const rows = [
    ["New app users, signed in", people.newSignedIn, people.newSignedInBefore, people.allSignedIn],
    ["New app users, not signed in", people.newAnonymous, people.newAnonymousBefore, people.allAnonymous],
    ["Active app users, signed in", people.activeSignedIn],
    ["Active app users, not signed in", people.activeAnonymous],
    ["New developers", people.newDevelopers, people.newDevelopersBefore, people.allDevelopers],
    ["New API access tokens", people.newTokens, people.newTokensBefore, people.allTokens],
    ["Backend requests, answered", requests.answered, requestsBefore.answered],
    ["Backend requests, refused", requests.refused, requestsBefore.refused],
    ["Backend requests, server errors", requests.failed, requestsBefore.failed],
    ["Messages to the Telegram bot", requests.telegram, requestsBefore.telegram],
].map(([name, value = null, before = null, total = null]) => ({ name, value, before, total }));

const notes = [
    ownEmails.length > 0
        ? `Our own accounts are not counted above: ${people.ownAccounts ?? "?"} app users, ${people.ownDevelopers ?? "?"} developers, ${people.ownTokens ?? "?"} access tokens.`
        : "Our own accounts are included, because .m14n/own-accounts.txt in the home folder is missing or empty.",
    "Users who are not signed in can include our own tests, and one person can count several times.",
    "n/a: not available. Requests are kept for 7 days, and only the last login of a user is stored.",
];

if (options.includes("--json")) {
    console.log(JSON.stringify({ from: start, to: now, rows, notes, problems }, null, 2));
} else {
    const show = (value) => String(value ?? "n/a").padStart(10);
    console.log(`M14N, ${start.toLocaleString("en-GB")} to ${now.toLocaleString("en-GB")}\n`);
    console.log(`${"".padEnd(34)}${`Last ${period}`.padStart(10)}${"Before".padStart(10)}${"In total".padStart(10)}`);
    for (const { name, value, before, total } of rows) {
        console.log(`${name.padEnd(34)}${show(value)}${show(before)}${total === null ? "" : show(total)}`);
    }
    console.log(`\n${notes.join("\n")}`);
    for (const problem of problems) console.log(`Not available: ${problem}`);
}
process.exitCode = problems.length > 0 ? 1 : 0;

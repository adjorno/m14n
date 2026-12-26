import type { ZudokuConfig } from "zudoku";
import { LandingPage } from "zudoku/components";
import { AccessTokenPage } from "./src/AccessTokenPage";
import { requestIdentityPlugins } from "./src/requestIdentity";

const exampleRequest = `curl "https://api.m14n.com/v1/search?query=Queen" \\
  -H "Authorization: Bearer $ACCESS_TOKEN"`;

const start = (
  <LandingPage
    variant="split"
    eyebrow="M14N API"
    title="Chart history since 1958, and how the artists are connected"
    description="Search 117,000 songs and 40,000 artists, follow a song through the charts, and find the best songs of any period."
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
    footer: {
      columns: [
        {
          title: "M14N",
          links: [
            { label: "Terms and conditions", href: "/terms" },
            { label: "Privacy notice", href: "/privacy" },
            { label: "Contact", href: "mailto:adjorno@gmail.com" },
          ],
        },
      ],
    },
  },
  metadata: { title: "%s | M14N for developers", defaultTitle: "M14N for developers" },
  theme: {
    light: { primary: "#7C4DFF", primaryForeground: "#FFFFFF", ring: "#7C4DFF" },
    dark: {
      background: "#140F23",
      foreground: "#ECE6F0",
      card: "#1C1730",
      popover: "#1C1730",
      muted: "#2C2040",
      mutedForeground: "#CAC4D0",
      accent: "#2C2040",
      border: "#2C2040",
      input: "#2C2040",
      primary: "#B388FF",
      primaryForeground: "#270057",
      ring: "#B388FF",
    },
  },
  navigation: [
    { type: "custom-page", path: "/", label: "Start", element: start },
    { type: "link", to: "/api", label: "API" },
    { type: "custom-page", path: "/access-token", label: "Access token", element: <AccessTokenPage /> },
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

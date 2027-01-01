# Website

The start page for `m14n.com`, made with [Astro](https://astro.build). It becomes plain HTML, so that search engines and AI assistants can read it.

Colors, corners and the logo come from [`design/`](../design/README.md). Do not copy them into this folder.

```shell
npm ci
npm run dev
```

`src/usage.ts` counts opened pages, chosen genres and years, played songs and clicked links in PostHog, without cookies. It only runs when `PUBLIC_POSTHOG_PROJECT_TOKEN` is set during the build, which the deployment does. Why we count what: [`docs/OBSERVABILITY.md`](../docs/OBSERVABILITY.md).

`npm run build` writes the finished page into `dist/`. A merge that touches this folder or `design/` publishes it to Cloudflare Pages, project `m14n-website`.

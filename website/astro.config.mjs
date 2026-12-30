import sitemap from "@astrojs/sitemap";
import { defineConfig } from "astro/config";

export default defineConfig({
  site: "https://m14n.com",
  integrations: [sitemap()],
  // The logo and the colors come from the design folder next to this one.
  vite: { server: { fs: { allow: [".."] } } },
});

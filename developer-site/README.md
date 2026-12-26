# Developer site

The website for developers who use the M14N API, built with [Zudoku](https://zudoku.dev/). The API pages are generated from the description of the live backend.

```bash
npm ci
npm run api   # downloads the API description
npm run dev
```

A merge into `main` that changes this folder publishes the site to the Cloudflare Pages project `m14n-developers-test`. It is also published every night, because the API description can change without a change in this folder.

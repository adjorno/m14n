# Developer site

The website for developers who use the M14N API, built with [Zudoku](https://zudoku.dev/). The API pages are generated from the description of the live backend.

```bash
npm ci
npm run api   # downloads the API description
npm run dev
```

The sign-in needs the public Firebase web key in the environment variable `ZUDOKU_PUBLIC_FIREBASE_API_KEY`. GitHub Actions takes it from the secret `FB_WEB_API_KEY`.

Colors, corners and logos come from the folder `design/`.

A merge into `main` that changes this folder or `design/` publishes the site to the Cloudflare Pages project `m14n-developers-test`. It is also published every night, because the API description can change without a change in this folder.

`patches/` holds small fixes for Zudoku that every build applies with [patch-package](https://github.com/ds300/patch-package). After an update of Zudoku, check whether they are still needed.

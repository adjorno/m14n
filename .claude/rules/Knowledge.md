# Project Knowledge

Facts that are not obvious from the code. How to maintain this file: see `Collaboration.md`.

## Environments
- `test.m14n.com` is the only web environment (Cloudflare Pages project `m14n-test`). Production has never been launched, so `m14n.com` not resolving is expected. (Confirmed by the maintainer, 2026-12-25)
- The test site uses the backend at `api.m14n.com`, hosted on Railway.
- Pushes to `main` that touch the web app deploy it to test through `deploy-web-test.yml`. It can also be run manually.
- Test a database backup with `powershell -ExecutionPolicy Bypass -File scripts\test-backup-restore.ps1`. It restores the newest file from `Backups/m14n` in the home folder into a temporary Docker database and compares the row counts. Backups contain personal data: never upload them.
- Database scripts in `backend/src/main/resources/db/migration` are applied by hand with `psql`. There is no Flyway.

## Secrets
- GitHub Actions secrets can be replaced but not read back.
- `APPLE_MUSIC_TOKEN` is built into the web app. A new token needs the GitHub secret updated and then a new web deployment.
- `generate_apple_jwt.rb` creates that token from an Apple `.p8` key. Tokens last 180 days.

## Machines
- **macOS** is required for iOS and for the macOS desktop package.
- **Windows** can be used for the other targets, but not for iOS or the macOS package.
- Local builds read settings such as `FIREBASE_API_KEY` and `FIREBASE_APP_ID` from environment variables or Gradle properties. The full list is in the root `build.gradle.kts`.
- Before starting work, compare local `main` with GitHub. A clone on another machine may be behind.

## Known Issues
- **Album covers missing on the test site** (seen 2026-12-25): the Apple Music API returns 401. An expired token is suspected, not confirmed.
- **Backend startup risk**: `application-production.properties` has no default for `PLAY_INTEGRITY_ALLOWED_PACKAGES`, so the backend fails to start if it is unset. The fix is proposed in PR #170. Check the variable before redeploying.

## Open Questions for the Maintainer
- Does Railway deploy automatically from `main`?
- Is `api.m14n.com` the only backend, and will production get its own backend and database?
- Is `PLAY_INTEGRITY_ALLOWED_PACKAGES` set in Railway?
- Where does the `m14ndata` source data live, and is it still updated?
- What does `plan_type` in user profiles stand for?
- What has to be finished before the production launch?

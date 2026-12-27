# Project Knowledge

Facts that are not obvious from the code. How to maintain this file: see `Collaboration.md`.

**C** means confirmed: checked in the running system or decided by the maintainer. **U** means unconfirmed. Without another date, an entry was checked on 2026-12-27.

## What Is Live

| Part | Address | How it is deployed | |
|---|---|---|---|
| Backend and API | `api.m14n.com` | Railway, automatically after every merge into `main` | C |
| Database | PostgreSQL on Railway, no public address | Scripts are run by hand, see below | C |
| Web app (test) | `test.m14n.com`, Cloudflare Pages project `m14n-test` | `deploy-web-test.yml`: a merge that touches the web app, or by hand | C |
| Developer site | `dev.m14n.com`, Cloudflare Pages project `m14n-developers-test` | `deploy-developer-site-test.yml`: a merge that touches `developer-site/`, every night, or by hand | C |
| Telegram bot | [@M14N_Bot](https://t.me/M14N_Bot) | Part of the backend | C |
| Telegram channels | [@m14n_music](https://t.me/m14n_music) (English), [@m14n_music_ru](https://t.me/m14n_music_ru) (Russian) | Part of the backend | C |
| Request numbers | Grafana Cloud, dashboard `m14n-api` | Edited in Grafana, not in the repository yet (#281) | C |

- There is no production environment. `m14n.com` does not resolve, although `README.md` and `Project.md` list it. `api.m14n.com` is the only backend. (C)
- No mobile or desktop app has been published. (C)
- The developer site reads the live API description when it is built. The nightly deployment picks up API changes. (C)

### API and access tokens (C)
- One API under `/v1/` for the app, the bot and developers. The description is at `api.m14n.com/v3/api-docs`.
- Developers sign in with Google or GitHub (Firebase project `m14n-41a5a`), accept the terms and create one access token. It is valid for 7 days and has scopes. Only a hash is stored.
- Clients name themselves in the header `X-M14N-Client`. The allowed names are in `application.properties`; others are counted as `unknown`.
- There is no limit on the number of requests yet (#264).

### Telegram (C)
- The bot answers a date with the top 3 songs of that week, in English or Russian, only in private chats. It stores nothing and reads the data from the `/v1/` API.
- The channels get the song of the day at 9:00 UTC and a post when a new Hot 100 arrives. The first automatic post was on 2026-12-27.

### New charts (C)
- The backend looks for new charts every 3 hours and writes them directly into the live database. They do not reach the JSON files automatically (#178).

## Live Database

State: 40,324 artists, 117,264 songs, 32,979 charts up to 2026-12-26, 1,824,325 positions and 28,925 rows with artist links. (C)

There is no Flyway. All scripts are run by hand with `psql`, only with the approval of the maintainer.

**Changes to the structure**, in `backend/src/main/resources/db/migration`

| Script | Run on the live database |
|---|---|
| `V1__create_users_schema.sql` | Yes, before 2026-12-25 (C), exact date unknown |
| `V2__add_email_display_name.sql` | Yes, before 2026-12-25 (C), exact date unknown |
| `V3__global_rank_from_chart_track.sql` | 2026-12-25 (C) |
| `V4__create_access_tokens.sql` | 2026-12-26 (C) |
| `V5__create_developers.sql` | 2026-12-26 (C) |

**Changes to the data**, in `scripts`

| Script | Run on the live database |
|---|---|
| `add-artists.sql` | 2026-12-25, twice: 1,645 and 4 artists (C) |
| `apply-artist-links.sql` | 2026-12-25, twice. The database has the state of `artist-links/decisions.tsv` of that day (C) |
| `import-charts.sql` | 2026-12-25: 89 missing charts added, 5 corrected (C) |
| `merge-duplicate-songs.sql` | 2026-12-25, twice: 1,202 duplicates in total (C) |
| `merge-duplicate-artists.sql` | 2026-12-25: 339 duplicates (C) |
| `fix-last-week-positions.sql` | 2026-12-26: 28,223 values (C) |

No script in the repository is waiting to be run. What still has to be done:
- The trends of the corrected weeks were not generated again, and the JSON files still contain the wrong values (#304). (C)
- The columns `first_chart_date`, `total_weeks_on_chart` and `peak_global_rank` of the songs are empty (#274). (C)
- `chart_track_position` is an incomplete copy of `chart_track`, because new charts are not added to it. Use `chart_track`. (C)

### Backups
- A scheduled task on the Windows PC makes a backup every Sunday at 13:30, into `Backups/m14n` in the home folder. The first automatic run is on 2026-12-27. (C)
- All backups are on that one PC. The maintainer postponed a second copy. (C, 2026-12-25)
- Test a backup with `powershell -ExecutionPolicy Bypass -File scripts\test-backup-restore.ps1`. It restores the newest file into a temporary Docker database and compares the row counts.
- Backups contain personal data: never upload them.
- The backup from before the correction of 2026-12-26 is the last one. The old values of that correction are saved next to it. (C)

## Settings
Only names, never values.

**Railway, variables of the backend service (C)**
- Database: `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`
- Firebase: `FIREBASE_PROJECT_ID`, `FIREBASE_SERVICE_ACCOUNT_JSON`, `FB_WEB_API_KEY`
- Grafana: `OTLP_METRICS_ENABLED`, `OTLP_METRICS_URL`, `OTLP_METRICS_AUTHORIZATION`
- Telegram: `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHANNEL`, `TELEGRAM_CHANNEL_RU`
- Others: `SPRING_PROFILES_ACTIVE`, `PLAY_INTEGRITY_ALLOWED_PACKAGES`, `RAILPACK_JDK_VERSION`, `RAILPACK_GRADLE_VERSION`
- Optional and not set: `ACCESS_TOKEN_LIFETIME` (7 days without it)

**GitHub, Actions secrets (C).** They can be replaced but not read back.
- `CLOUDFLARE_API_TOKEN`, `CLOUDFLARE_ACCOUNT_ID`, `FB_WEB_API_KEY`, `APPLE_CLIENT_ID`, `APPLE_MUSIC_TOKEN`
- `GOOGLE_WEB_CLIENT_ID` is missing (#131).

**Firebase console (C):** the sign-in providers, the client secret of the GitHub sign-in, and the authorized domains, including `dev.m14n.com`.

**Each development machine (C):** environment variables or Gradle properties, such as `FIREBASE_API_KEY`, `FIREBASE_APP_ID`, `GOOGLE_WEB_CLIENT_ID` and `APPLE_MUSIC_TOKEN`. The full list is in the root `build.gradle.kts`. Android signing: see `keystore.properties.example`.

**Apple Music token (C)**
- `APPLE_MUSIC_TOKEN` is built into the web app. A new one needs the GitHub secret updated and then a new web deployment.
- The current one expires on **2027-06-23**. `generate_apple_jwt.rb` creates a new one from the Apple `.p8` key, which only the maintainer has.

## Decisions

| Decision | Why | Date |
|---|---|---|
| One `/v1/` API for the app, the bots and developers | One thing to build, test and count | 2026-12-26 |
| Breaking changes without old versions | There are no users yet | 2026-12-26 |
| One access token for one week in the trial phase | A simple start. The data model allows several | 2026-12-26 |
| Two versions of a model: database and `libraries/m14n-api` | No more copied models | 2026-12-26 |
| Telegram first for music fans, then X, then perhaps WhatsApp | Telegram is free. X reaches Western Europe and North America | 2026-12-26 |
| Bot and channels in English and Russian | A large part of the Telegram audience does not speak English | 2026-12-26 |
| The bot runs inside the backend | The cheapest way that goes live fastest | 2026-12-26 |
| Public texts never name the source of the chart data. "Hot 100" is fine | The source may change | 2026-12-26 |
| Regular jobs run on GitHub Actions, the backup on the Windows PC | The logs there are public, and backups contain personal data | 2026-12-25 |
| Artists with the same name share one entry | Accepted for now (#256) | 2026-12-25 |
| Every issue has a topic label, such as `telegram` or `website` | One topic per working session | 2026-12-27 |
| Chart videos are drawn from data with Remotion, not generated by AI | Free and exact (#224) | 2026-12-27 |

**Rejected ideas (C)**
- **Counting the kind of question in the bot (PR #311, closed).** The request itself already says what someone wants, and Grafana counts it per channel. The bot uses the public API instead (PR #312), which needed no extra code.
- **An API gateway such as Zuplo or Unkey.** The backend creates the access tokens itself, and the site is made with the open-source tool Zudoku.
- **Discord as the place for a bot for music fans.** It is planned only for the developer community (#179).
- **Building the web app or starting the backend in CI.** Unit tests are enough there. Risky changes are tested by hand before the pull request.
- **Long-lived access tokens on the developer site.** The site is for trying the API out. How long-term use works is open.

## iOS and the Updates of December 2026
Updated: Kotlin 2.5.0, Compose Multiplatform 1.12.2, Compose adaptive 1.3.0, Gradle 9.5.1, Android Gradle plugin 9.3.3.

- The iOS app builds with Xcode 27.3. It was started on a simulator with iOS 27.3: Home, Best, History, Search and copying a song work. Signing in was not tested. (C)
- The checks of a pull request do not build the iOS app. `ios-weekly.yml` does it on `main` every Monday, or by hand. (C)
- The plan for TestFlight is in #342. App icon, privacy manifest, the setup at Apple and the secrets are still missing. (C)
- Kotlin now needs iOS 15 or later. The app already needs 16. (C)
- Compose no longer supports simulators on Intel Macs. The project has no target for them. (C)
- The CocoaPods plugin of Kotlin is deprecated but still works. The project uses it. Firebase and Google Sign-In get no new versions there, so it will be replaced (#341). (C)
- The Android app was built, but not tested on a device. Signing in was tested only on the web, up to the Google and Apple windows. (C)

## Machines
- **macOS** is required for iOS and for the macOS desktop package.
- **Windows** can be used for the other targets.
- Only the Windows PC has the backups and the tools that are signed in to Railway, Cloudflare and Grafana. (C)
- Before starting work, compare local `main` with GitHub. A clone on another machine may be behind.
- Two sessions never work on the same topic at the same time.

## GitHub
- `main` is protected: `build-and-test` and `pr-size` have to pass, and the branch has to be up to date. The maintainer merges. (C)
- CI does not build the developer site. Build it locally before a pull request. (C)

## Known Problems
- The API answers with errors for a few seconds during every deployment (#270). Not important before there are users. (C)
- After a deployment, browsers can show the old web app for a while (#252). Not important before there are users. (C)
- On iOS, History crashes if the app has a local database from before #285, because `journal_id` was removed without a migration. (C)
- Grafana has no alert yet. Nobody is told when the backend fails or charts stop arriving (#202, #268). (C)
- The song "Levitating" is shown with the artists of a remix (#337). (C)
- The API cannot answer who the biggest artists of a period were (#332). (C)

## Unfinished Work and Next Step
1. **Telegram**, all issues with the label `telegram`. Start with #310, #328, #323 and #324.
2. **What the MVP has to reach:** #335.
3. **Developer site:** show what people can build (#330).
4. **Waiting for the maintainer:** create the Discord server (#179) and the X account (#321), test whether a YouTube link plays inside Telegram (#325).
5. **Chart videos** (#224): two samples exist. The template is not in a repository yet.

Before the public launch: answer the question about data rights (#180) and have the terms checked.

## Open Questions for the Maintainer
- Will production get its own backend and database?
- What does `plan_type` in user profiles stand for? In the code it is always `free`.
- Is the `m14ndata` folder in `README.md` the old name of `adjorno/billibdata`? (U: probably yes)
- What has to be finished before the production launch? #335 answers this for the MVP.

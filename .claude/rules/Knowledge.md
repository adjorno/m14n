# Project Knowledge

Facts that are not obvious from the code. How to maintain this file: see `Collaboration.md`.

**C** means confirmed: checked in the running system or decided by the maintainer. **U** means unconfirmed. Without another date, an entry was checked on 2026-12-27.

## What Is Live

| Part | Address | How it is deployed | |
|---|---|---|---|
| Backend and API | `api.m14n.com` | Railway, automatically after every merge into `main`. The start command is in the settings of the service `m14n` at Railway, the build command is chosen by Railway | C |
| Functions for AI assistants (MCP) | `api.m14n.com/mcp`, no login | Part of the backend. `MCP_ENABLED` in Railway switches it on and off | C |
| Database | PostgreSQL on Railway, no public address | Scripts are run by hand, see below | C |
| Web app (test) | `test.m14n.com`, Cloudflare Pages project `m14n-test` | `deploy-web-test.yml`: a merge that touches the web app, or by hand | C |
| Developer site | `dev.m14n.com`, Cloudflare Pages project `m14n-developers-test` | `deploy-developer-site-test.yml`: a merge that touches `developer-site/`, every night, or by hand | C |
| Telegram bot | [@M14N_Bot](https://t.me/M14N_Bot) | Part of the backend | C |
| Discord server | [M14N](https://discord.gg/VXXsFqQPmK), for engineers who love music. The link never expires | By hand (2026-12-30) | C |
| Telegram channels | [@m14n_music](https://t.me/m14n_music) (English), [@m14n_music_ua](https://t.me/m14n_music_ua) (Ukrainian), [@m14n_music_ru](https://t.me/m14n_music_ru) (Russian) | Part of the backend. Ukrainian: #489 | C |
| Accounts for videos and posts | `m14n_music` on Instagram, YouTube and X. TikTok exists too, its exact name was not checked. | By hand | C |
| Request numbers | Grafana Cloud, dashboard `m14n-api` | Edited in Grafana, not in the repository yet (#281) | C |

- There is no production environment. `m14n.com` does not resolve, although `Project.md` lists it. `api.m14n.com` is the only backend. (C)
- No mobile or desktop app has been published. (C)
- The developer site reads the live API description when it is built. The nightly deployment picks up API changes. (C)

### Our numbers (C, 2026-12-30)
- `node scripts/numbers.mjs` shows users, developers, access tokens, backend requests and messages to the bot of the last 24 hours. `7d` or `30d` changes the period, `--json` the format. The plan for more numbers and a page in the browser is in #429.
- It needs Node.js, `psql` and the Railway command line tool, signed in and with an SSH key registered at Railway. It was tested on the Mac, not yet on the Windows PC.
- Our own accounts are counted separately. Their emails are in `.m14n/own-accounts.txt` in the home folder of each machine, never in this repository.
- The session in the database is read-only, but the login has full rights. A login that can only read does not exist yet. Creating it restarts the database once.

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
- It only looks for charts that are in `metadata_billboard.json` of the backend and in the table `chart`. There are 27. Dance Airplay, Global 200 and Mainstream Rock were added on 2026-12-28.
- A song or artist that comes back under another name is added to the entry that is kept. The other names are in the tables `duplicate_track` and `duplicate_artist`, which the merge scripts fill. If both names are on the same chart in the same week, they stay separate.
- The import adds a new duet without relations. Claude looks for such duets by hand once a week. This is not automated on purpose.
- A new chart needs a `weight` in `data/metadata_billboard.json` in `adjorno/billibdata`. Without it, the import from the JSON files stops.

## Live Database

There is no Flyway. All scripts are run by hand with `psql`, only with the approval of the maintainer.

All migrations up to `V13` were run on the live database. Update this line only when a new migration was run.

The scripts in `scripts/` can be run again at any time. Without `-v apply=yes`, they show what is still missing.

- A song has exactly one performer. A duet is its own artist with its own songs.
- A relation in `artist_relation` is only between two artists, the duet and one of its artists. It never contains a song.
- Artists without a song are fine. The rankings only use chart positions.
- A song of several artists counts for each of them in the artist ranking. The points are split by the number of linked artists, at least by 2. The joint name keeps its full points.

No script in the repository is waiting to be run. What still has to be done:
- The trends of the corrected weeks were not generated again, and the JSON files still contain the wrong values (#304). (C)
- The columns `first_chart_date`, `total_weeks_on_chart` and `peak_global_rank` of the songs are empty (#274). (C)

### Tables

**Charts**

| Table | Why it exists |
|---|---|
| `chart` | A chart such as the Hot 100, with its number of places and its weight in the overall rankings |
| `week` | A date that all charts of that week share, so that they can be compared |
| `chart_list` | One chart in one week |
| `chart_track` | A song's place on a `chart_list`. **All rankings and scores are calculated from this table** |
| `journal` | The publisher of a chart, in case a second one is added |

**Songs and artists**

| Table | Why it exists |
|---|---|
| `artist` | A performer: a person, a band or a duet |
| `track` | A song with its one performer. The same title by another performer is another song |
| `artist_relation` | Connects a duet with its artists. Without it, nobody could tell that "Drake & Future" has something to do with Drake. Each pair is stored once, without songs |
| `duplicate_track`, `duplicate_artist` | Other spellings of a song or artist, so that new charts do not create a duplicate again |

**People behind the artists**

| Table | Why it exists |
|---|---|
| `person` | A real person with first and last name and gender, as a source gives them. Without a real name, only the name they are known by |
| `artist_person` | Connects a person with their artists, for example with a band and a solo career |
| `artist_voice` | Whether the voice is female, male, both, or depends on the song (`varies`). No row means unknown. A duet has the voices of its artists |

- Voice and gender are separate: a male DJ often has women singing on his songs.
- Only the voice is public. Real names and gender stay out of the API and of public repositories.
- The files for the import are private, next to the backups on the Windows PC. (C, 2026-12-31)

**Calculated, can be created again**

| Table | Why it exists |
|---|---|
| `global_rank_track`, `global_rank_artist` | The overall rankings, calculated in advance because it is slow. Refreshed after new charts |
| `trend_track`, `trend_type` | The lists of a week, such as Gainers and Debuts |

**Others**

| Table | Why it exists |
|---|---|
| `day_track` | The song of the day for each date |
| `users.profiles`, `users.developers`, `users.access_tokens` | Accounts, accepted terms and access tokens. Kept apart from the music data, because they are personal data |

### Adding a chart (C)
1. Check the files in `adjorno/billibdata`: missing weeks, number of places, broken names, positions of the last week.
2. On a restored copy, add the chart to the table `chart` with its weight, and run the scripts in the order of `Data.md`. If a merge stops, songs are missing in `duplicates/songs.tsv`.
3. After the approval, make a backup, do the same on the live database and compare it with the copy.
4. Add the chart to `metadata_billboard.json` of the backend, so that new weeks are imported.

### Rebuilding the database from the JSON files (C, 2026-12-28)
- The steps are in `backend/README.md`. The import of all 27 charts takes about 6 minutes and was tested on the Windows PC, including a request to the backend.
- The result is not the same as the live database: the duplicates and artist links are missing until the scripts from `Data.md` are run.

### Backups
- A scheduled task on the Windows PC makes a backup every Sunday at 13:30, into `Backups/m14n` in the home folder. The first automatic run on 2026-12-27 failed, and the cause is unknown. Backups by hand work. Check the run of 2027-01-03. (C)
- A second copy of some backups is kept outside that PC. It is made by hand, and only after asking the maintainer. (C, 2026-12-28)
- Test a backup with `powershell -ExecutionPolicy Bypass -File scripts\test-backup-restore.ps1`. It restores the newest file into a temporary Docker database and compares the row counts.
- Backups contain personal data: never upload them.
- The old values of the correction of 2026-12-26 are saved next to the backups. (C)

## Settings
Only names, never values.

**Railway, variables of the backend service (C)**
- Database: `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`
- Firebase: `FIREBASE_PROJECT_ID`, `FIREBASE_SERVICE_ACCOUNT_JSON`, `FB_WEB_API_KEY`
- Grafana: `OTLP_METRICS_ENABLED`, `OTLP_METRICS_URL`, `OTLP_METRICS_AUTHORIZATION`
- Telegram: `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHANNEL`, `TELEGRAM_CHANNEL_RU`, `TELEGRAM_CHANNEL_UA`
- MCP: `MCP_ENABLED`, and optional and not set `MCP_REQUESTS_PER_MINUTE` (600 without it)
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
| Telegram channels in English, Ukrainian and Russian. The bot speaks English, with minimal support for Russian, and does not learn Ukrainian | A large part of the Telegram audience does not speak English | 2027-01-01 |
| The Russian-language Telegram channel stands on its own. Texts for music fans in English do not mention it, and it does not link to the English channel | It is only there for the Russian-speaking people on Telegram. English readers have no use for it | 2026-12-30 |
| The bot runs inside the backend | The cheapest way that goes live fastest | 2026-12-26 |
| Public texts never name the source of the chart data. "Hot 100" is fine | The source may change | 2026-12-26 |
| Regular jobs run on GitHub Actions, the backup on the Windows PC | The logs there are public, and backups contain personal data | 2026-12-25 |
| Artists with the same name share one entry | Accepted for now (#256) | 2026-12-25 |
| Every issue has a topic label, such as `telegram` or `website` | One topic per working session | 2026-12-27 |
| Chart videos are drawn from data with Remotion, not generated by AI | Free and exact (#224) | 2026-12-27 |
| Every chart has a weight in the overall rankings: 1 for the Global 200, 2 for all others | A number 1 of the Global 200 earns as many points as one of the Hot 100, although the chart is twice as long. Other weights: #174 | 2026-12-28 |
| The live product never reads `adjorno/billibdata` | The files are for rebuilding the database. The database has to know everything itself, such as other names | 2026-12-28 |
| `design/` is the single source of truth for logo, colors, fonts and texts | A change there changes no product by itself | 2026-12-28 |
| Articles and videos can show years. The Telegram bot opens a scene and never mentions age | An article needs the facts, a personal message must not say "you are old now" | 2026-12-28 |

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
- The Kotlin checks are skipped if only documentation, `scripts/`, `products/`, `developer-site/`, `website/` or `design/` changed. (C, 2027-01-01)

## Known Problems
- The API answers with errors for a few seconds during every deployment (#270). Not important before there are users. (C)
- After a deployment, browsers can show the old web app for a while (#252). Not important before there are users. (C)
- On iOS, History crashes if the app has a local database from before #285, because `journal_id` was removed without a migration. (C)
- Grafana has no alert yet. Nobody is told when the backend fails or charts stop arriving (#202, #268). (C)
- The song "Levitating" is shown with the artists of a remix (#337). (C)
- The API cannot answer who the biggest artists of a period were (#332). (C)

## Unfinished Work and Next Step
1. **Telegram**, all issues with the label `telegram`. The posts of the channels have a new look (PR #353). Next: #323, #324 and the rest of #328.
2. **What the MVP has to reach:** #335.
3. **Developer site:** show what people can build (#330).
4. **Waiting for the maintainer:** finish the profiles of the channels (#360), get the developer access of X (#321), upload the pictures of the Telegram bot and channels (#310), test whether a YouTube link plays inside Telegram (#325).
5. **Chart videos** (#224): the template is in `products/social-videos/rankings`.
6. **Website and articles** on `m14n.com` (#359, #388, #383). The plan is in `content/plan.md`.
7. **New design** (`design/`): use it on the developer site (#362) and in the app (#363, #364).

Before the public launch: answer the question about data rights (#180) and have the terms checked. Our own videos do not wait for this, because they show our own analysis (decided on 2026-12-28).

## Open Questions for the Maintainer
- Will production get its own backend and database?
- What does `plan_type` in user profiles stand for? In the code it is always `free`.
- What has to be finished before the production launch? #335 answers this for the MVP.

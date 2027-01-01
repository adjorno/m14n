# M14N

**Good music your feed forgot.** Find hidden gems of any genre and any year in a few clicks.

M14N is an API for developers, an app, a Telegram bot, and videos made from the data: 27 weekly charts with 122,000 songs and 42,000 artists. It knows the history of every song and which artists worked together.

| | Where | Status |
|---|---|---|
| **API** | `api.m14n.com`, described on [dev.m14n.com](https://dev.m14n.com) | Open for trying out |
| **Web app** | [test.m14n.com](https://test.m14n.com) | Test version |
| **Telegram bot** | [@M14N_Bot](https://t.me/M14N_Bot) | Send a date and get the top 3 songs of that week |
| **Telegram channels** | [English](https://t.me/m14n_music), [Ukrainian](https://t.me/m14n_music_ua), [Russian](https://t.me/m14n_music_ru) | A song every day |
| **Community** | [Discord](https://discord.gg/VXXsFqQPmK) | For engineers who love music: questions, ideas and feedback |
| **Android and iOS** | | Not published yet |

## Use the API

Sign in on [dev.m14n.com](https://dev.m14n.com) with Google or GitHub and create an access token. It is free and valid for 7 days.

```bash
curl -H "Authorization: Bearer YOUR_ACCESS_TOKEN" "https://api.m14n.com/v1/charts/1?date=1985-07-13"
```

This returns the Hot 100 of that week. All other requests are described on [dev.m14n.com](https://dev.m14n.com).

## Architecture

```mermaid
graph TD
    App["App for web, Android, iOS and desktop\nCompose Multiplatform"]
    Dev["Developer site\nZudoku"]
    Telegram["Telegram\nbot and channels"]
    Auth["Firebase\nsign-in"]
    Apple["Apple Music\ncovers"]

    subgraph railway["Railway"]
        API["Backend\nSpring Boot"]
        DB[("PostgreSQL")]
        API --> DB
    end

    App & Dev --> API
    App & Dev --> Auth
    API -.->|checks the sign-in| Auth
    App --> Apple
    API <--> Telegram
```

| Folder | Content |
|---|---|
| `backend` | API, import of new charts and Telegram bot |
| `frontend` | The app |
| `developer-site` | [dev.m14n.com](https://dev.m14n.com) |
| `libraries` | Models shared by the backend and the app, and the import of chart files |
| `products/social-videos` | Animated rankings for YouTube, TikTok and Instagram |
| `design` | Logo, colors, fonts and texts |
| `scripts` | Changes to the data, and `numbers.mjs` with our own numbers |

A merge into `main` deploys the backend to Railway, and the web app and the developer site to Cloudflare Pages.

To run the backend on your own computer, see [`backend/README.md`](backend/README.md).

## License

MIT License — See LICENSE file for details.

## Contributing

**Pull requests are not accepted** due to the growth of agentic AIs.

For bugs, feature requests, or questions open an issue or contact via personal message.
All contributions will be reviewed and implemented by the maintainer.

# Goals

Confirmed by the maintainer on 2026-12-25, updated on 2026-12-27.

## Foundation Before Features
- M14N is a developer-first project. Reliability, safety, automation, backups, code quality and dependency updates come before new features.
- Do not suggest or start new features before the foundation is solid.

## Purpose
- Grow a developer community around the backend API. Income is not a goal.
- Choose free or the cheapest solutions until there is an audience.

## What the Product Is For
Confirmed by the maintainer on 2026-12-28. This is the base for features, landing pages and marketing. Do not look for another target group or promise without asking.

**Who:** music fans with a job, a family and little time, above all millennials, who grew up with the music of the late 1990s and 2000s.

**What they need**
1. **New music in minutes:** they have no time to explore, but want to know what is new in the genres they like.
2. **The music of a time in their life:** for example "Which rock songs were popular when I was at university?"

**How we say it**
- **Hidden gems, openly:** the headline. Knowing a song that others don't makes people feel special.
- **Nostalgia, only implied:** never use the word in public texts. Articles and videos can show years. The Telegram bot opens a scene instead and never mentions age (#323).
- **For busy people:** any list in a few clicks, prompts or requests.
- **No algorithm guesses what you like:** you choose the genre and the time, everyone sees the same list, and nobody can pay us for a better place. Do not call the data "objective" or free of algorithms, because charts count streams too. Headline: "Hidden gems your feed won't show you."

**Developers** can build exactly this with the API: genre, period and song history have to be easy to combine.

## Two Audiences Until There Is Data
- Decided on 2026-12-27: M14N serves developers and music fans at the same time, as an experiment.
- **Developers** get the API, the developer site and a community.
- **Music fans** get a bot, daily posts and videos in channels such as Telegram, X, YouTube, TikTok and Instagram. These also show developers what they can build.
- First comes an MVP, then numbers, then the decision which audience matters more. What the MVP has to reach: #335.
- Think of the product first, then of the tools it needs.
- The plan for our channels and content: `content/plan.md`. What we measure and all ideas: `docs/STRATEGY.md`. Read both before working on the website, articles, videos or channels.

## Order of Work
State on 2026-12-27: the data is cleaned up and the API is live for a trial. The current work is the MVP above.

1. **Reliable data:** JSON files, database, backups, and automatic checks that charts, artist links and trends are correct.
2. **API for developers:** a simple website with access tokens.
3. **The app for everyone.**

## App Platforms
- Web first, Android and iOS second. The desktop version only has to keep building.
- Open: whether the mobile apps stay on Kotlin Multiplatform or become native. Do not invest heavily in either direction before the maintainer decides.

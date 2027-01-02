# Observability

What we want to know about M14N, and why. Started on 2026-12-30. **C** means decided by the maintainer, **P** means proposed and not decided yet.

This is a start. We answer a few questions well and add more step by step. (C)

## Why We Measure
We try many things at the same time and will have to focus on what works. We spend time and money on features, content and campaigns, so we need to see whether it was worth it. (C)

- **Top down:** first the question, then the number that answers it, then the place where it is stored. We do not collect a number that answers no question. (C)
- **Before a feature or a campaign starts,** we know how we will recognize that it was good. (C)
- **Every channel is measured,** because we do not know where people will come from, and they can move from one channel to another. (C)

## Words We Use

| Word | Meaning | |
|---|---|---|
| **Reached** | Someone saw or opened something: a video, an article, the app | C |
| **Real use** | Someone did something with our music content, wherever it is, also on Instagram, YouTube or TikTok | C |
| **Registered** | Someone who signed in, in the app or on the developer site | C |
| **Anonymous** | Everyone else. They can have a random ID that recognizes the same browser or phone, but says nothing about the person | C |
| **New or returning** | Whether the same ID was there before, from a login or a random one. We never look at who it is | C |

## The Three Questions of Every Day

### 1. Is everything okay? (C)

| | Question | Good answer |
|---|---|---|
| a | Do the website, the API, the bot and the functions for AI assistants answer right now? | Yes, all four |
| b | How many requests of real users failed because of us yesterday? | 0 |
| c | Was the song of the day posted in all Telegram channels? | Yes |
| d | Did all charts of this week arrive? | Yes, or which ones are missing |
| e | Is the data right? | Yes, or what is wrong |

Unit tests check the code. **The data check (e) is something else:** it checks the live database, which changes even when the code does not. It only reads. It consists of several checks, but the daily answer shows one line. The first ones: (P)

1. Every new chart has as many songs as usual, and no place is missing or used twice.
2. The position of last week fits the chart of the week before.
3. The weekly lists and the rankings were calculated again after the last new charts.
4. No song or artist has an empty or broken name.
5. No possible duplicate, or duet without links, waits for a decision.

### 2. What did real people do yesterday? (C)
Each channel is shown separately and never as one sum, because a like is easier than a question. What we count first: (P)

| Channel | Real use | New and returning people |
|---|---|---|
| App | A song or list opened | Yes, by login or by the random ID of the app |
| Developers | Real API requests | Yes, by login |
| Blog | Clicks on a song or on one of our channels | Only within the same day |
| Telegram bot | Questions | No |
| Telegram channels | Reactions, forwards, new followers | No |
| AI assistants | Functions used | No |
| Instagram, YouTube, TikTok | Likes, comments, saves, shares, new followers | No |

### 3. Was yesterday unusual? (P)
- Which number was higher or lower than on every one of the last 7 days, by at least 10?
- Did we do something that explains it, such as a new article, video or feature?

## How We Answer the Questions

| Question | Where the answer comes from | |
|---|---|---|
| 1. Is everything okay? | A daily message in a private Discord channel, and a check from outside every hour (#462). Not urgent | C |
| 2. What did real people do? | **PostHog, the one place for product usage.** All channels send their events there | C |
| 3. Was yesterday unusual? | PostHog, because it has the days before | P |

Grafana stays the place for technical questions, such as errors and speed. (C)

### Product usage in PostHog
Every channel sends the same kind of event when someone really uses something: what happened, on which channel, where the person came from, and whether it was one of us. (C) How each channel does it: (P)

| Channel | Event | Sent by |
|---|---|---|
| Blog and start page | Page opened, song played, link clicked (#425), genre and year chosen (#513) | The website |
| App | Song or list opened | The backend |
| Developers | How many used the API, how many requests they made, and whether from our developer site or their own program, as totals of each day | The backend |
| App and developers | How many IDs are new and how many returned, as a total of each day | The backend |
| Telegram bot | Question | The backend, without any information about the person |
| Telegram channels | Followers of each channel, once a day | The backend |
| AI assistants | Function used | The backend, without any information about the person |
| YouTube | Subscribers, and for each video the views, engaged views (people who kept watching, this is real use), average part watched, minutes watched, likes, comments, shares and new subscribers of a day, four days later. The views of the whole channel also by source and by country. We may keep them as long as the owner of the channel allows it. If the permission ends, we delete them | The backend |
| Instagram, TikTok | Totals of each week | By hand at first |

- **Why PostHog:** it compares all channels in one place, can leave out our own tests, keeps events for one year and is free up to 1 million events a month (checked in its documentation on 2026-12-30). Our own table would need charts and comparisons that we would have to build.
- **No cookie on `m14n.com` at the start.** (C) PostHog could keep a random ID in the browser and recognize it for months. That would need a cookie banner, and everyone who declines would be missing from all numbers. Without it, the same browser is recognized only within one day. We can add it when there are enough readers.
- **Everything in PostHog is anonymous.** (C) For the app and for developers, we compare the IDs in our own database, where they already are, and PostHog only gets the totals of new and returning people. (P)
- **We can leave:** the code that sends events knows PostHog in only one place, so that another tool can replace it.
- **Start:** 2027-01-01, when the maintainer can create the new project.

## Only Real People
We want to know how people use M14N, also when they use it through an AI assistant. (C) The result is never exact, but good enough to compare channels and weeks.

| Who | How we leave them out (P) |
|---|---|
| Scanners and crawlers | They mostly open pages or are refused. We count real use, not every request |
| AI assistants that only connect | We count used functions, not connections |
| Our own accounts | They are listed in the Railway variable `INTERNAL_USERS`. Their questions to the Telegram bot are marked as `internal`, and the daily totals leave them out. This does not work for the app without signing in |
| Our own browsers | Open `m14n.com/?internal` once on each device. Its visits are then marked as `internal`, until someone opens `m14n.com/?internal=no`. The browsers inside Telegram or Instagram need it separately |
| Our own AI assistants and tests | They use the address `/mcp?internal` and are marked as `internal` |

## Privacy
- We never connect usage data with a single person. (C)
- We do not count texts, search words or dates that someone sends us.
- We do not recognize people where our [privacy notice](../developer-site/pages/privacy.md) says that we do not. If we want to change that, the notice changes first.

## Later
- Questions of every week, such as which channel brings the most for an hour or a euro.
- What a feature or a campaign costs, and what it brings.

The discussion and the open decisions are in #335.

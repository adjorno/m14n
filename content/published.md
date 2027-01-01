# Published

Everything we published, with its numbers. This is where we see what works, so every new piece gets a line on the day it goes online.

- **Numbers:** read them after 7 days and again after 30 days, and write the date next to them. (P) "Not read" means that nobody has looked yet, not that the number is zero.
- **What we learned** goes into the last column, and into [`insights.md`](insights.md) if it helps other pieces too.
- The song of the day in the Telegram channels is posted automatically and is not listed here.

## Articles
Readers are not counted for each article yet (#425).

| Date | Article | Genre and decade | Angle | Readers | What we learned |
|---|---|---|---|---|---|
| 2026-12-30 | [Hidden rock gems of the 2000s that the big chart never saw](https://m14n.com/blog/hidden-rock-gems-of-the-2000s/) | Rock, 2000s | Hidden gems with a personal story | Not counted | |
| 2026-12-31 | [Hidden dance gems of the 2000s: ten songs the Hot 100 missed](https://m14n.com/blog/hidden-dance-gems-of-the-2000s/) | Dance, 2000s | Hidden gems | Not counted | |
| 2026-12-31 | [Rock hits of the 1990s: ten songs the Hot 100 missed](https://m14n.com/blog/rock-hits-of-the-1990s/) | Rock, 1990s | Known hits, and a surprising rule of the chart | Not counted | |

## Videos
| Date | Channel | Video | Length | First line of the text | Hashtags | Numbers | What we learned |
|---|---|---|---|---|---|---|---|
| 2026-12-31 | Instagram | [Greatest artists of every era](https://www.instagram.com/m14n_music/reel/DhoQO9wO2fs/) | 2:22, 17 parts | "Whitney Houston never leads this ranking. Fair?" | #musichistory #musiccharts #80smusic #90smusic | Not read | Instagram kept the music although it is longer than 60 seconds |
| 2027-01-01 | Instagram | [Rock songs that conquered the 2000s](https://www.instagram.com/m14n_music/reel/DhpuzZzugg7/) | 1:15, 11 songs | "Nickelback on top, and Linkin Park never gets to number 1. Fair?" | #2000srock #rockmusic #musiccharts | Not read | The maintainer calls it our best video so far: the length, the songs and a provocative text fit |

Followers on Instagram: 1 on 2027-01-01, right after the start.

## What We Measure
What we want to know every day, and what our words mean, is in [`OBSERVABILITY.md`](../docs/OBSERVABILITY.md).

Before a step starts, we write down **the number, where it comes from, and what we compare it with**. If something cannot be measured yet, making it visible is part of the step. All limits are open, see #335.

| Step | Number | Where it comes from | Compared with |
|---|---|---|---|
| Page and articles | Visits, where people come from, clicks to the channels | Cloudflare Web Analytics for the visits, planned for the developer site in #297. PostHog for the readers and clicks (#425) | The week before, other articles |
| Videos | Watched to the end, shared, saved, new followers | The statistics of each app, written down by hand at first | The middle value of our last 10 videos |
| Telegram | Questions to the bot, subscribers, reactions | Grafana and Telegram | The week before |
| API | New access tokens, developers with real requests | Database and Grafana | The week before |

- Where possible, a link in a profile or post says where it was placed, so that visits can be compared by channel.
- A result is written into the tables above: date, number, what we compared it with, and what we learned. If a step has an issue and is not published content, write it there.
- Small numbers are a hint, not proof. We say so.

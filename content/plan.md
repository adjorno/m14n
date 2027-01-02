# Plan

How we reach people with articles, videos and posts. For whom we build is in [`Goals.md`](../.claude/rules/Goals.md). How we work is in [`Collaboration.md`](../.claude/rules/Collaboration.md).

This file changes only when our vision or our way of working changes. What we do next is in the GitHub issues. **C** is decided by the maintainer, **P** is a proposal.

## Channels: Where
The places where people can find us. The list can grow. (C)

| Channel | What to know about it |
|---|---|
| Blog on `m14n.com` | |
| Instagram | Portrait videos of up to 3 minutes |
| YouTube Shorts | Portrait videos under 60 seconds, because of the music |
| YouTube | Landscape videos. First test 3 to 5 minutes, then 10 to 12 (P) |
| Telegram | The bot can answer, the channels can only post. One channel each in English, Ukrainian and Russian |
| X | |
| TikTok | Portrait videos. Under 60 seconds is safer, because of the music |
| Threads | |
| Discord | For developers |
| Our app | |
| API for developers | Others can build their own channel with it |

## Content: What
What we can show people. The list can grow too. What people need is in [`insights.md`](insights.md), and ideas are in GitHub issues that start with "Idea".

- Hidden gems: good songs that many people missed
- Rankings over time: who was on top, and when
- The music of a time in your life
- The song of the day
- What is new in the charts
- Questions and quizzes

**Content and channels are not tied to each other.** (C) The same content can appear in the app, an article, a video and Telegram, or in only one of them. Where something appears today is a start, not a decision. We try combinations and let the numbers show which ones work.

## First Guesses
- One topic a week, shown in several channels. (P)
- How often: 2 videos a week on Instagram, 3 Shorts a week and a long video every two weeks on YouTube, one post a day on X. (P)
- When: Tuesday, Thursday or Sunday at 20:00 in Central Europe. (P)
- Answer comments, above all those that disagree.
- **Paid promotion** only for what already worked without money, see #387.

## How We Pick a Topic
A topic is good if it gets at least 3 times yes:

1. **Surprise:** is there one number that people do not expect?
2. **Known and unknown:** does it have songs that many know and some that few remember?
3. **Discussion:** will people disagree or add their own song?
4. **Ready:** do we have the data, or can we get it in a day?
5. **Now:** does it fit a trend, a date or a new chart of this week? See #385.

As soon as we have numbers, they decide: more of the topics that did better than usual, and one new experiment a week.

## What We Believe and How We Check It
These are hypotheses, until the numbers support them or speak against them.

| Hypothesis | What would support it | What would speak against it |
|---|---|---|
| People with little time like forgotten songs of the 2000s | Videos and articles about them do better than other topics | The biggest artists do clearly better |
| A few known songs make people curious about the unknown ones | People watch to the end, save, or open the list | They leave at the first unknown song |
| One story on several channels works better than separate topics | Visits to the page come from more than one channel | The channels need very different topics |
| The same work interests developers | Some of them ask for an access token | Views, but no tokens |

When we look at the numbers is in #335. Proposals for the decision (P):

| | Continue | Stop or change |
|---|---|---|
| Videos | At least one gets 10 times our usual views | All stay the same after 10 posts |
| Website | People come from at least two channels | Almost nobody clicks |
| Developers | 5 people make real requests | Nobody gets past the access token |

Followers alone say little. Search results take months, so do not judge them after a few weeks.

## What We Measure
Before we start something, we write down **the number, where it comes from, and what we compare it with**. If we cannot see it yet, making it visible is part of the work.

| What | Number | Compared with |
|---|---|---|
| Articles | Opened, read to the end, songs played, where people come from | The week before, other articles |
| Videos | Watched to the end, shared, saved, new followers | The middle value of our last 10 videos |
| Telegram | Questions to the bot, followers, reactions | The week before |
| API | New access tokens, developers with real requests | The week before |

- Results are written into the GitHub issue: date, number, comparison, and what we learned.
- Small numbers are a hint, not proof. We say so.
- What our words mean and which tool counts what is in [`OBSERVABILITY.md`](../docs/OBSERVABILITY.md).

## Our Limits
- Free solutions first. Money is fine if the result justifies it.
- A blocked or muted post is acceptable, a blocked account is not.
- **Music on YouTube:** our videos contain the real songs (C). Shorts stay under 60 seconds, because a longer one is blocked worldwide as soon as a music owner claims a song. We upload privately first and look at the result of the copyright check.

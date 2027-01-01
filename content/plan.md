# Plan

How we reach people, and what we do next. Who the product is for and what it promises is in [`Goals.md`](../.claude/rules/Goals.md).

## Where We Stand
We published the first articles and videos at the end of December 2026 and have almost no numbers yet. So this document is a set of **hypotheses**, not knowledge. We pick one, stick to it long enough to see data, and then continue or adapt.

| Hypothesis | What would support it | What would speak against it |
|---|---|---|
| People with little time like forgotten songs of the 2000s | Videos and article do better than our second topic | The biggest artists do clearly better |
| A few known songs make people curious about the unknown ones | People watch to the end, save, or open the list | They leave at the first unknown song |
| One story on several channels works better than separate topics | Visits to the page come from more than one channel | The channels need very different topics |
| The same work interests developers | Some of them ask for an access token | Views, but no tokens |

We look at the numbers after about 6 weeks (#335), or earlier if something is clearly not working.

## How We Plan
Decided by the maintainer on 2026-12-28.

- **The next steps are clear, the long-term direction is rough.** The way there is open and can change from day to day.
- As long as there are next steps, we do not plan further ahead.
- **We finish the current focus first.** A new idea is written down as a GitHub issue and does not interrupt it. No idea is closed too early.
- **Data guides us.** A step should have a number that we can compare, see below. Until there is data, we follow the hypothesis.
- We learn as we go, and adapt our plans and our way of working.
- We try many small things. Each one should bring something to music fans and show developers what the API can do.
- Free solutions first. Money is fine if the result justifies it.
- A blocked or muted post is acceptable, a blocked account is not.

## Next Actions
State: 2027-01-01. Several actions can run at the same time. When one is done, remove it and add the next one, based on the results. Done so far: the start page on `m14n.com`, a blog with three articles, and two Reels on Instagram, see [`published.md`](published.md). **C** was decided by the maintainer, **P** is a proposal.

| | Action | What we know | To decide | Issue |
|---|---|---|---|---|
| 1 | **Count what readers do** | Without it, we cannot see which articles and videos bring people to the website. We chose PostHog (C) | When an engineer starts | #425 |
| 2 | **YouTube, short** | 3 videos a week, portrait, 50 to 58 seconds, one part of the topic. First one: rock songs of the 2000s, which has to get shorter than 60 seconds (P) | Which music | #224 |
| 3 | **YouTube, long** | 1 video every two weeks, landscape. The first one 3 to 5 minutes, the second one 10 to 12. First one: the greatest artists of every era in landscape (P) | Which music | #224 |
| 4 | **Instagram** | 2 videos a week, portrait, music added in Instagram's program Edits | Which video is next, see [`ideas.md`](ideas.md) | #224 |
| 5 | **Blog** | Three articles are live. Next could be rap of the early 1990s, or the biggest artists since 1958 (P) | The topic | #383 |
| 6 | **Telegram: hidden gems** | One gem a week in the channels, chosen by a person from a list made with our data | The rule for a gem | #327 for the bot |
| 7 | **X: one post every day** | The weekly plan below. Nothing is published yet, drafts for the first article exist | Whether we write by hand at first | #321 |
| 8 | **Small campaign** | After about 4 weeks: pay for the topic that worked best without money. First candidate: the Reel about rock songs of the 2000s (C, 2027-01-01) | Budget | #387 |
| | **In the meantime:** improve our own app | Small steps next to the actions above | What first | #363, #364 |

**Open action points: look at these in detail, one at a time, when their action starts**
- [ ] Each article topic: count it in several ways, find the provocative point, and go through it with the maintainer
- [ ] The rule for a hidden gem on Telegram
- [ ] A simple video form for forgotten songs. The template of today only draws bars
- [ ] The daily posts on X
- [ ] The length of the videos
- [ ] The music of the YouTube videos
- [ ] The budget and the topic of the first campaign

**What has to wait for what:** the campaign needs numbers from the weeks before. The other actions can probably start independently.

## How We Pick a Topic
One topic a week for all channels. A topic is good if it gets at least 3 times yes:

1. **Surprise:** is there one number that people do not expect?
2. **Known and unknown:** does it have songs that many know and some that few remember?
3. **Discussion:** will people disagree or add their own song?
4. **Ready:** do we have the data, or can we get it in a day?
5. **Now:** does it fit a trend, a date or a new chart of this week? See #385.

From the second month on, the numbers decide: more of the topics that did better than usual, and one new experiment a week.

**The first topic was chosen as "Songs from the 2000s you forgot you loved"** (#388), because it delivers what we promise. A ranking of the most famous names would be the wrong first impression. The biggest artists (#383) come second, and the 90s could be third. (C for the first two)

**One story for the start:** the headline of the page, the first video and the first Telegram gem all come from this topic and use songs from the same list. (C) It went differently: the blog started with this topic, but the first video is a ranking, because a video form for forgotten songs does not exist yet. So the hypothesis is not tested on Instagram so far.

**We look at a topic closely and from several perspectives.** (C) We count the same question in different ways before we write. If the answers disagree, that can be the story. In a first count for "Who is the biggest artist?" seven ways of counting gave five different winners (#383). The article shows them, takes a clear position in the title, and ends with a question to the reader.

## One Topic, All Channels
One topic a week. (P)

| Channel | What | Length |
|---|---|---|
| `m14n.com` | The article | |
| YouTube | Landscape video | 3 to 5 minutes, then test 10 to 12 |
| YouTube Shorts | One part of it | Under 60 seconds, see the rules in [`insights.md`](insights.md) |
| Instagram | Portrait video | Up to 3 minutes, longer ones are not recommended to new people |
| Telegram | One surprising fact and the link, in English and Russian | |
| X | One post every day, see below. Free accounts can post videos of up to 140 seconds | |
| TikTok | Later. The account exists | |

- First guess for the time: Tuesday, Thursday or Sunday at 20:00 in Central Europe, which is early afternoon in New York. Studies disagree, so our own numbers decide.
- Answer comments, above all those that disagree.
- For developers, add how it was made, first on X and later on Discord (#179). Discord is open since 2026-12-30.

## What We Post on X
A first plan: each day has its own kind of post, so that we do not start with an empty page. An agent prepares all 7 for the week, and the maintainer approves them once.

| Day | Post |
|---|---|
| Monday | The surprising number of the topic of the week |
| Tuesday | Question: which was the bigger hit, A or B? |
| Wednesday | A hidden gem, and why it is one |
| Thursday | The answer to Tuesday, and two songs with almost the same way through the charts |
| Friday | What is new in the charts this week |
| Saturday | Short video of the week |
| Sunday | This week 20 or 25 years ago, with the question which song people remember |

- The link belongs in the profile. If the backend posts, a post with a link costs $0.20 instead of $0.015 (#321).
- #321 plans the song of the day as an automatic post. Compare it with this plan before building it.

## The Basics
These come first, because we want the channels to lead to the website. State: 2027-01-01.

| | Task | State | Issue |
|---|---|---|---|
| 1 | `m14n.com`: a fast page in plain HTML with the headline and links to all channels. The web app moves to `app.m14n.com` when it is ready for users | The page is live, the app has not moved | #359 |
| 2 | Articles under `m14n.com/blog`, not under a separate address | Done | #388 |
| 3 | Profiles: the same name, picture and text everywhere, with a link to `m14n.com` | In work, by the maintainer | #360 |
| 4 | Search: sitemap, a title and a description for every page, Google Search Console | The sitemap, titles and descriptions exist. The Search Console is open | None yet |
| 5 | Decide whether AI crawlers may read our pages. On 2026-12-28, Cloudflare blocked several of them, for example GPTBot and ClaudeBot | `robots.txt` allows all. Whether Cloudflare still blocks some was not checked | None yet |
| 6 | Agree on what we measure | Open, by the maintainer | #335 |

**Why plain HTML:** the web app draws everything with code and has almost no readable text. Google can run code, but [the large AI crawlers do not](https://vercel.com/blog/the-rise-of-the-ai-crawler).

## When to Continue or Stop
Proposals for #335, about 6 weeks after the start. (P)

| | Continue | Stop or change |
|---|---|---|
| Videos | At least one gets 10 times our usual views | All stay the same after 10 posts |
| Website | People come from at least two channels | Almost nobody clicks |
| Developers | 5 people make real requests | Nobody gets past the access token |

Followers alone say little. Search results take months, so do not judge them after 6 weeks.

## Long-Term Direction
An audience that enjoys music history, and a community of developers who build with our API. We do not know yet which products lead there. The API, the data and the links between artists can be used in many ways, not only for videos.

## Open Questions
- Which years and genres come first? Proposal: 1995 to 2010, rock, alternative and dance.
- How much time does the maintainer have each week? One topic a week is a guess.
- Which music may the YouTube videos contain?

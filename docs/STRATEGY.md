# Strategy

How we reach people. Who the product is for and what it promises is in [`Goals.md`](../.claude/rules/Goals.md). State: 2026-12-28.

## How We Plan
Decided by the maintainer on 2026-12-28.

- **The next steps are clear, the long-term direction is rough.** Everything in between is open and can change every day.
- As long as there are next steps, we do not plan further ahead.
- **We finish the current focus first.** A new idea is written down as a GitHub issue and does not interrupt it. No idea is closed too early.
- **Data decides.** Every step has a number that we can compare, see below.
- We learn from every step and change our plans and our way of working.
- We try many small things. Each one should bring something to music fans and show developers what the API can do.
- Free solutions first. Money is fine if the result justifies it.
- A blocked or muted post is acceptable, a blocked account is not.

## Next Actions
The scope for the start, from the maintainer on 2026-12-28. (C) The suggestions are proposals. (P) Several actions can run at the same time. When one is done, remove it and add the next one, based on the results.

| | Action | Suggestion to start with | To decide | Issue |
|---|---|---|---|---|
| 1 | **Landing page** on `m14n.com` that counts its visits from the first day | One page with the headline, one video and all links | Text and look | #359 |
| 2 | **Blog with three basic articles** | 1. "Songs from the 2000s you forgot you loved" (C), 2. the biggest artists since 1958, 3. the 90s in a nutshell | The third topic | #388, #383 |
| 3 | **Instagram** | 2 videos a week, portrait, about 2 minutes, music added in Instagram's program Edits | First video | #224 |
| 4 | **YouTube, short** | 3 videos a week, portrait, 50 to 58 seconds, one part of the topic | First video | #224 |
| 5 | **YouTube, long** | 1 video every two weeks, landscape. The first one 3 to 5 minutes, the second one 10 to 12 | Which music | #224 |
| 6 | **Telegram: hidden gems** | One gem a week in the channels, chosen by a person from a list made with our data | The rule for a gem | #327 for the bot |
| 7 | **X: one post every day** | The weekly plan below | Whether we write by hand at first | #321 |
| 8 | **Small campaign** | After about 4 weeks: pay for the topic that worked best without money | Budget | #387 |
| | **In the meantime:** improve our own app | Small steps next to the actions above | What first | #363, #364 |

**Open action points: look at these in detail, one at a time, when their action starts**
- [ ] Each article topic: count it in several ways, find the provocative point, and go through it with the maintainer
- [ ] The rule for a forgotten song and for a hidden gem, in the first article and on Telegram
- [ ] A simple video form for forgotten songs. The template of today only draws bars
- [ ] The daily posts on X
- [ ] The length of the videos
- [ ] The music of the long YouTube videos
- [ ] The budget and the topic of the first campaign

**What has to wait for what:** the videos show `m14n.com`, so the page comes before the first video. The campaign needs numbers from the weeks before. Everything else can start independently.

### How We Pick a Topic
One topic a week for all channels. A topic is good if it gets at least 3 times yes:

1. **Surprise:** is there one number that people do not expect?
2. **Known and unknown:** does it have songs everybody knows and some that few remember?
3. **Discussion:** will people disagree or add their own song?
4. **Ready:** do we have the data, or can we get it in a day?
5. **Now:** does it fit a trend, a date or a new chart of this week? See #385.

From the second month on, the numbers decide: more of the topics that did better than usual, and one new experiment a week.

**The first topic is "Songs from the 2000s you forgot you loved"** (#388), because it delivers what we promise. A ranking of the most famous names would be the wrong first impression. The biggest artists (#383) come second, and the 90s could be third. (C for the first two)

The videos of the decades (`noughties.json`, `nineties.json`) slowly forget old songs, so the songs from the end of the decade win. An article about a decade needs its own count.

**We look at every topic closely and from several perspectives.** (C) We count the same question in different ways before we write. If the answers disagree, that is the story: for "Who is the biggest artist?" seven ways of counting give five different winners (#383). The article shows all of them, takes a clear position in the title, and ends with a question to the reader.

### What We Post on X
Every day has its own kind of post, so nobody has to start with an empty page. An agent prepares all 7 for the week, and the maintainer approves them once.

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

### How We Find the Right Length
Nobody knows the right length for our videos, so we measure it. We publish the same topic in two lengths and compare how much of it people watch and how many follow.

| | First | Then |
|---|---|---|
| Instagram | About 2 minutes | Under 60 seconds |
| YouTube, short | 50 to 58 seconds | 25 to 35 seconds |
| YouTube, long | 3 to 5 minutes | 10 to 12 minutes, because similar successful videos are that long |

After 5 videos of each length we keep the better one.

**Suggestions for the page, not decided yet:** plain HTML, because search engines and AI assistants can hardly read the web app. Articles under `m14n.com/rankings`, the web app later under `app.m14n.com`. Cloudflare blocks some AI crawlers on our sites today, so the maintainer has to decide whether they may read the articles.

## What We Measure
Before a step starts, we write down **the number, where it comes from, and what we compare it with**. If nothing can be measured yet, making it visible is part of the step. All limits are open, see #335.

| Step | Number | Where it comes from | Compared with |
|---|---|---|---|
| Page and articles | Visits, where people come from, clicks to the channels | Cloudflare Web Analytics, planned for the developer site in #297. Clicks need an own solution | The week before, other articles |
| Videos | Watched to the end, shared, saved, new followers | The statistics of each app, written down by hand at first | The middle value of our last 10 videos |
| Telegram | Questions to the bot, subscribers, reactions | Grafana and Telegram | The week before |
| API | New access tokens, developers with real requests | Database and Grafana | The week before |

- Every link in a profile or post says where it was placed, so that visits can be compared by channel.
- A result is written into the issue of the step: date, number, what we compared it with, and what we learned.
- Small numbers are a hint, not proof. We say so.

## Long-Term Direction
An audience that enjoys music history, and a community of developers who build with our API. We do not know yet which products lead there. The API, the data and the links between artists can be used in many ways, not only for videos.

---

# Details and Ideas

Everything below is material for the steps above, not a plan with dates. **C** means decided by the maintainer. **P** means proposed and not decided yet.

## What People Need
The person is a millennial with a job, a family and little time. Music was always part of life, but there is no time left to look for it. (C)

| | Case | Starts from | We give | Can the data do it? |
|---|---|---|---|---|
| **A** | Old, but new to me | Songs I love | Songs of the same time and style that I missed | Yes |
| **B** | Up to date | A genre and 5 minutes | What is new right now | Yes |
| **C** | Fits the moment | A situation or a mood | Songs that match it | Partly. The data does not know moods, so a person chooses |
| **D** | Pass the time | Nothing | Something to watch and to argue about | Yes |
| **E** | Understand | A question | An answer from the charts since 1958 | Yes |

D and E bring people in, A to C are the reason to come back. (P)

**Two ideas behind it**
- **A few songs you know, a few you don't.** Someone who likes 3 of 5 songs trusts the list and looks for the other 2. The known songs are the proof, the unknown ones are the gift. (C)
- **Situations, not favorites.** People remember where they were and who was there. The song brings it back, and it can be rock, dance or lounge. The feeling is only implied. (C)

**A hidden gem** is a song that people kept listening to although it never got to the top, often in the chart of a single genre. It may be famous today. The best example is MGMT – Kids: place 9 in the alternative chart, but 39 weeks. (C) A first formula is in #381.

## What Makes Us Different
We do not compete with Spotify or YouTube Music. They have the music, we have the reason to listen, and we link to them. (C)

| They | We |
|---|---|
| Start from what you clicked | Start from what you lived |
| Play more of the same | Show what you missed next to what you loved |
| Do not explain why a song is there | Explain it, for example "39 weeks in the charts, never at the top" |
| Make a list for you alone | Make the same list for everyone, so that you can send it to the people who were there |

This comparison comes from general knowledge. Check what they offer today before using it in public. (P)

## What Already Worked for Others
Checked on 2026-12-28. We see only what succeeded, not the many that failed with the same idea, so these are hints and not proof.

| Kind | Example | Result |
|---|---|---|
| Songs of a time | "100 songs that 2000s kids grew up with", 14 minutes, YouTube | 56.8 million views |
| Forgotten songs | "forgotten hit songs // 2000-2015", 11 minutes, YouTube | 7.2 million views |
| Quiz | "Guess The Song: 00s!", 15 minutes, YouTube | 3.7 million views |
| Quiz, new | "Guess the 100 songs everyone knows", 19 minutes, YouTube | 3.0 million views in 10 months |
| Ranking with bars, the early one | "Best-Selling Music Artists 1969 - 2019", YouTube | 19.6 million views |
| Ranking with bars, recent ones | Three similar videos of 2026, YouTube | 66 to about 6,400 views |
| Article | [When Do We Stop Finding New Music?](https://www.statsignificant.com/p/when-do-we-stop-finding-new-music) | First in the list of top articles. The newsletter has over 26,000 subscribers |
| Article | [How Many Artists Did The Beatles Kill?](https://www.cantgetmuchhigher.com/p/how-many-artists-did-the-beatles) | 213 points and 216 comments on Hacker News |
| Article | [I Analyzed Chord Progressions in 680k Songs](https://www.cantgetmuchhigher.com/p/i-analyzed-chord-progressions-in) | 308 points and 147 comments on Hacker News |
| Website to play with | [Radiooooo](https://radiooooo.com): choose a country and a decade | 371 points on Hacker News |
| Website to play with | [Every Noise at Once](https://everynoise.com): a map of all genres | 344 points on Hacker News |

**What we learn from it (P)**
1. **Known and forgotten songs work, and so do quizzes.** Both let people test themselves: "Do I know this one?" This supports the idea of a few known and a few unknown songs.
2. **A ranking with bars alone is not enough anymore.** Many channels make the same one from sales numbers. Ours needs its own question, for example dance hits or hip-hop, or a surprising result.
3. **On YouTube the successful ones are long,** 10 to 20 minutes, with about 8 seconds for each song. Our 2 to 5 minutes may be too short there.
4. **The best titles are a question or a claim** about something people have feelings for: getting older, The Beatles, forgotten stars. None is called "analysis of chart data".
5. **The most popular article is about our audience:** people who stop finding new music when they get older.
6. **Developers share things to play with and honest data work.** Hacker News is a good place for the website with an example, not for a video.
7. **Instagram may suit our age group better than TikTok.** One creator for millennials [reported this](https://www.aol.com/99-posts-might-instantly-transport-040027399.html), with 473,000 followers there and 140,000 on TikTok.

## The Basics
These come first, because every channel leads to the website.

| | Task | Who | Issue |
|---|---|---|---|
| 1 | `m14n.com`: a fast page in plain HTML with the headline, one video and links to all channels. The web app moves to `app.m14n.com` when it is ready for users | Agent | #359 |
| 2 | Articles under `m14n.com/rankings`, not under a separate address | Agent | #388, #383 |
| 3 | Profiles: the same name, picture and text everywhere, with a link to `m14n.com` | Maintainer | #360 |
| 4 | Search: sitemap, a title and a description for every page, Google Search Console | Both | None yet |
| 5 | Decide whether AI crawlers may read our pages. Cloudflare blocks several of them today, for example GPTBot and ClaudeBot | Maintainer | None yet |
| 6 | Agree on what we measure | Maintainer | #335 |

**Why plain HTML:** the web app draws everything with code and has almost no readable text. Google can run code, but [the large AI crawlers do not](https://vercel.com/blog/the-rise-of-the-ai-crawler).

## Articles That Start a Discussion
Each article answers one question with a short answer, a table, the rule behind it and a video. It is a little provocative: the numbers are real, the rule is open, and people will disagree. (C)

| | Article | Why people will argue | Numbers |
|---|---|---|---|
| 1 | Songs from the 2000s you forgot you loved | Everybody has a song that is missing | Need a rule, see #388 |
| 2 | The biggest artists since 1958 | Drake leads with 404 weeks in the top 10 of the Hot 100, The Beatles are only number 12 with 213 | Ready, `rankings/src/data/artists.json` |
| 3 | Was music really better in 2000? | Everybody has an opinion | Missing |
| 4 | Why we stop finding new music, and 5 songs you missed because of it | It is about the reader. An article like this was the most popular one of another newsletter | Missing |
| 5 | The 90s in a nutshell, and the 2000s in a nutshell | Everybody misses a song | Need their own count, see above |
| 6 | The hits that stayed the longest | "Lose Control" leads with 112 weeks in the Hot 100, and only one song of the first 10 is from before 2000 | Ready, `rankings/src/data/songs.json` |

- Explain what makes a ranking unfair. In the article about the biggest artists, streaming changed the charts, and guest appearances count like own songs.
- The videos "Greatest number 1s" and "Dance hits of all time" slowly forget old songs. Their last picture is not an all-time ranking and must not be used as one.
- A few good pages are better than hundreds of generated ones.

## One Topic, All Channels
One topic a week. (P)

| Channel | What | Length |
|---|---|---|
| `m14n.com` | The article | |
| YouTube | Landscape video | 3 to 5 minutes, then test 10 to 12 |
| YouTube Shorts | One part of it | Under 60 seconds |
| Instagram | Portrait video | Up to 3 minutes, longer ones are not recommended to new people |
| Telegram | One surprising fact and the link, in English and Russian | |
| X | One post every day, see above. Free accounts can post videos of up to 140 seconds | |
| TikTok | Later. The account exists | |

- First guess for the time: Tuesday, Thursday or Sunday at 20:00 in Central Europe, which is early afternoon in New York. Studies disagree, so our own numbers decide.
- Answer comments, above all those that disagree.
- For developers, add how it was made, first on X and later on Discord (#179). Open Discord when two or three examples can be tried out.

## Compare Ideas
Issue: #387

Change **one thing at a time** and decide before the start what counts as better.

| Test | Version 1 | Version 2 | What decides |
|---|---|---|---|
| Promise | "Hidden gems your feed won't show you." | "The Beatles are only number 12." | Clicks to the website |
| Kind of video | Ranking | A few known and a few unknown songs | Watched to the end, saved |
| Kind of video | A few known and a few unknown songs | The same songs as a quiz: "How many do you know?" | Watched to the end, comments |
| Length | Under 60 seconds | About 2 minutes | Watched to the end, new followers |
| Audience | Music fans | Developers: "Made with our API in two days" | Clicks, access tokens |

- **Without money** the numbers are small at first. Compare several posts of each kind, and treat the result as a hint, not as proof.
- **With money** an ad shows both versions to similar people at the same time, which is a fairer test. Start with about 50 euros for one test, after the website is online and one topic worked without ads. (P)
- Ads need music that is cleared for advertising. Instagram does not promote [Reels with licensed songs or over 90 seconds](https://www.facebook.com/help/instagram/570215404599013).

## When to Continue or Stop
Proposals for #335, about 6 weeks after the start. (P)

| | Continue | Stop or change |
|---|---|---|
| Videos | At least one gets 10 times our usual views | All stay the same after 10 posts |
| Website | People come from at least two channels | Almost nobody clicks |
| Developers | 5 people make real requests | Nobody gets past the access token |

Followers alone say little. Search results take months, so do not judge them after 6 weeks.

## List of Ideas
Anyone can pick one. Create an issue first, if there is none.

- A web page where you tap the songs you know and get the ones you missed (A)
- The Telegram bot: a song you have probably forgotten (A, #327)
- New songs of one genre, once a week (B)
- Scenes from everyday life with forgotten songs. Not now (C, #381)
- Quizzes made from our data, see below (D)
- A card game or a postcard with 5 songs and a QR code (D)
- How this was made, for developers (E, #330)

### Quizzes Made From Our Data
Issue: #384

The maintainer wants quizzes and a playful side, similar to Kahoot. (C, 2026-12-28) How we do it is still a proposal. (P)

**The core is one generator:** it makes questions with the right answer and a surprising fact, and every channel uses the same questions.

| Kind of question | Example |
|---|---|
| Which was bigger? | Who had more weeks in the top 10 of the Hot 100, Madonna or The Beatles? Madonna, 225 to 213 |
| Which stayed longer? | "Radioactive" or "Blinding Lights"? "Blinding Lights", 90 weeks to 87 |
| Which came first? | Put three songs in the right order |
| Do you know it? | 10 songs of one time and genre. The ones you missed become your list (A) |

| Where | Why | Effort |
|---|---|---|
| Telegram channels | Telegram has a quiz with a right answer and an explanation built in | Small |
| Kahoot | For a party or a team. It [imports questions from a spreadsheet](https://support.kahoot.com/hc/articles/115002812547). Player limits of the free plan and public sharing were not checked | Small |
| Video | "How many do you know?" See the tests above | Medium |
| `m14n.com` | A short quiz every day, with a result to send to friends. Needs no account | Medium |

- **What makes it a game:** a score, a daily series, and a challenge for the people who were there.
- **Start without sound.** Questions about numbers and years need no music license.
- **For developers:** the generator is an example of what the API can do.
- **Others:** Heardle, a daily game about guessing songs, was bought by Spotify in 2022 and [closed in 2023](https://en.wikipedia.org/wiki/Heardle).

### Trends We Could Reflect
Issues: #385, #386

The maintainer wants to look at trends of any kind and ask what our data can add. (C, 2026-12-28) All ideas here are proposals and none is chosen. (P) Trends were checked on 2026-12-28 and get old quickly.

| Trend | What our data can add | Tried on our data? |
|---|---|---|
| **Old hits as viral sounds.** This week people use ["I'm With You", "Mambo No. 5" and "Kung Fu Fighting"](https://newengen.com/insights/tiktok-trends/) | "Your feed is singing a song from 2002": the first life of a viral song, posted while it is viral | Yes. "I'm With You" was number 4 in February 2003 and stayed 27 weeks |
| **Audio Twin** in [Spotify Wrapped 2026](https://www.nbcnews.com/pop-culture/music/spotify-wrapped-2026-new-features-top-artists-rcna612100): a stranger with your taste | **Chart twins:** two songs that moved through the charts in almost the same way | Yes. "In The End" by Linkin Park and "You're Beautiful" by James Blunt |
| **Photos of two people over the years,** with the year on each photo | The song of each of these years, for couples, friends or a team | Possible with the API |
| **AI assistants with apps.** [Spotify can be used inside Claude](https://claude.com/marketplace/connectors/spotify) | A connector for our API: "Rock songs from 2003 that I have probably forgotten". Ours picks the songs, the one of Spotify makes the playlist | Not tried |
| **Doubts about AI music.** In one study [88% preferred the idea of music made by people](https://fortune.com/2026/12/24/tidal-ai-music-ban-study-listeners-human-made-songs/) | Lists from the decades before AI music existed | Possible with the API |
| **Offline and physical things.** CD sales in the USA [rose by 16%](https://cordcuttersnews.com/cd-sales-jump-16-and-outpace-vinyl-growth/) in the first half of 2026 | A printed "mix CD": a cover, 12 songs of one summer and a QR code | Not tried |
| **Music at the table.** The maker of Hitster reports [more than 10 million games sold](https://globaltoynews.com/2026/09/16/64814/) | A printable game in which people guess the place or the number of weeks, not the year | Not tried |
| **Daily games in the browser,** for example with [rare answers](https://manilatimes.net/2026/12/28/tmt-newswire/plentisoft/one-in-a-krillion-introduces-a-fresh-take-on-online-trivia-with-rare-answer-challenges/2498159) | "Name a top 10 hit of 2004 that nobody else names." The rarest answer wins, so knowing a hidden gem pays off | Possible with the API |

**How to use it:** look at the trends once a week and ask three questions. Do we have data about it? Can we add something nobody else shows? Can it be ready in a day or two, before the trend is over?

## Open Questions
- Which years and genres come first? Proposal: 1995 to 2010, rock, alternative and dance.
- How much time does the maintainer have each week? One topic a week is a guess.
- `Goals.md` says to show years and ages, #323 says never to mention them. Which is right for articles, videos and the bot?
- Which music may the YouTube videos contain?

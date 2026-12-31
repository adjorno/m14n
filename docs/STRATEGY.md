# Strategy

How we reach people. Who the product is for and what it promises is in [`Goals.md`](../.claude/rules/Goals.md). State: 2026-12-28.

## Where We Stand
We are not live and have no numbers of our own. So this document is a set of **hypotheses**, not knowledge. We pick one, stick to it long enough to see data, and then continue or adapt.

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
The scope for the start, from the maintainer on 2026-12-28. (C) The suggestions are proposals. (P) Several actions can run at the same time. When one is done, remove it and add the next one, based on the results.

| | Action | Suggestion to start with | To decide | Issue |
|---|---|---|---|---|
| 1 | **Landing page** on `m14n.com` that counts its visits from the first day | The headline "Hidden gems your feed won't show you.", the first article, one video and all links | Text and look | #359 |
| 2 | **Blog with three basic articles** | 1. "Songs from the 2000s you forgot you loved" (C), 2. the biggest artists since 1958, 3. the 90s in a nutshell | The third topic | #388, #383 |
| 3 | **Instagram** | 2 videos a week, portrait, about 2 minutes, music added in Instagram's program Edits | Which songs of the first topic | #224 |
| 4 | **YouTube, short** | 3 videos a week, portrait, 50 to 58 seconds, one part of the topic | Which songs of the first topic | #224 |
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

**What has to wait for what:** the videos show `m14n.com`, so the page comes before the first video. The campaign needs numbers from the weeks before. The other actions can probably start independently.

### How We Pick a Topic
One topic a week for all channels. A topic is good if it gets at least 3 times yes:

1. **Surprise:** is there one number that people do not expect?
2. **Known and unknown:** does it have songs that many know and some that few remember?
3. **Discussion:** will people disagree or add their own song?
4. **Ready:** do we have the data, or can we get it in a day?
5. **Now:** does it fit a trend, a date or a new chart of this week? See #385.

From the second month on, the numbers decide: more of the topics that did better than usual, and one new experiment a week.

**The first topic is "Songs from the 2000s you forgot you loved"** (#388), because it delivers what we promise. A ranking of the most famous names would be the wrong first impression. The biggest artists (#383) come second, and the 90s could be third. (C for the first two)

**One story for the start:** the headline of the page, the first video and the first Telegram gem all come from this topic and use songs from the same list. (C)

The videos of the decades (`noughties.json`, `nineties.json`) slowly forget old songs, so the songs from the end of the decade win. An article about a decade needs its own count.

**We look at a topic closely and from several perspectives.** (C) We count the same question in different ways before we write. If the answers disagree, that can be the story. In a first count for "Who is the biggest artist?" seven ways of counting gave five different winners (#383). The article shows them, takes a clear position in the title, and ends with a question to the reader.

### What We Post on X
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

### How We Find the Right Length
We do not know the right length for our videos yet, so we measure it. We publish the same topic in two lengths and compare how much of it people watch and how many follow.

| | First | Then |
|---|---|---|
| Instagram | About 2 minutes | Under 60 seconds |
| YouTube, short | 50 to 58 seconds | 25 to 35 seconds |
| YouTube, long | 3 to 5 minutes | 10 to 12 minutes, because similar successful videos are that long |

After 5 videos of each length we keep the better one.

**Suggestions for the page, not decided yet:** plain HTML, because search engines and AI assistants can hardly read the web app. Articles under `m14n.com/blog`, the web app later under `app.m14n.com`. Cloudflare blocks some AI crawlers on our sites today, so the maintainer has to decide whether they may read the articles.

## What We Measure
What we want to know every day, and what our words mean, is in [`OBSERVABILITY.md`](OBSERVABILITY.md).

Before a step starts, we write down **the number, where it comes from, and what we compare it with**. If something cannot be measured yet, making it visible is part of the step. All limits are open, see #335.

| Step | Number | Where it comes from | Compared with |
|---|---|---|---|
| Page and articles | Visits, where people come from, clicks to the channels | Cloudflare Web Analytics, planned for the developer site in #297. Clicks need an own solution | The week before, other articles |
| Videos | Watched to the end, shared, saved, new followers | The statistics of each app, written down by hand at first | The middle value of our last 10 videos |
| Telegram | Questions to the bot, subscribers, reactions | Grafana and Telegram | The week before |
| API | New access tokens, developers with real requests | Database and Grafana | The week before |

- Where possible, a link in a profile or post says where it was placed, so that visits can be compared by channel.
- A result is written into the issue of the step: date, number, what we compared it with, and what we learned.
- Small numbers are a hint, not proof. We say so.

## Long-Term Direction
An audience that enjoys music history, and a community of developers who build with our API. We do not know yet which products lead there. The API, the data and the links between artists can be used in many ways, not only for videos.

---

# Details and Ideas

This is material for the steps above, not a plan with dates. **C** means the maintainer chose it for the start, and data can change it. **P** means proposed and not chosen yet.

## What People Need
We assume a millennial with a job, a family and little time. Music was a big part of life, and there is little time left to look for it. (C)

| | Case | Starts from | We give | Can the data do it? |
|---|---|---|---|---|
| **A** | Old, but new to me | Songs I love | Songs of the same time and style that I missed | Yes |
| **B** | Up to date | A genre and 5 minutes | What is new right now | Yes |
| **C** | Fits the moment | A situation or a mood | Songs that match it | Partly. The data does not know moods, so a person chooses |
| **D** | Pass the time | Nothing | Something to watch and to argue about | Yes |
| **E** | Understand | A question | An answer from the charts since 1958 | Yes |

D and E bring people in, A to C are the reason to come back. (P)

**Two ideas behind it**
- **A few songs you know, a few you don't.** Someone who likes 3 of 5 songs may trust the list and look for the other 2. The known songs are the proof, the unknown ones are the gift. (C)
- **Situations, not favorites.** People remember where they were and who was there. The song brings it back, and it can be rock, dance or lounge. The feeling is only implied. (C)

**A hidden gem** is a song that people kept listening to although it never got to the top, often in the chart of a single genre. It may be famous today. A good example is MGMT – Kids: place 9 in the alternative chart, but 39 weeks. (C) A first formula is in #381.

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
1. **Known and forgotten songs seem to work, and so do quizzes.** Both let people test themselves: "Do I know this one?" This supports the idea of a few known and a few unknown songs.
2. **A ranking with bars alone is probably not enough anymore.** Many channels make the same one from sales numbers. Ours needs its own question, for example dance hits or hip-hop, or a surprising result.
3. **On YouTube the successful ones are long,** 10 to 20 minutes, with about 8 seconds for each song. Our 2 to 5 minutes may be too short there.
4. **The titles that worked are often a question or a claim** about something people have feelings for: getting older, The Beatles, forgotten stars. None is called "analysis of chart data".
5. **The most popular article is about our audience:** people who stop finding new music when they get older.
6. **Developers share things to play with and honest data work.** Hacker News is a good place for the website with an example, not for a video.
7. **Instagram may suit our age group better than TikTok.** One creator for millennials [reported this](https://www.aol.com/99-posts-might-instantly-transport-040027399.html), with 473,000 followers there and 140,000 on TikTok.

### Who Else Writes About This
Checked on 2026-12-29. We read these articles to see where we can be different. The sample is small, and we do not know how often people search for these topics.

| Who | Article | Where we can be different |
|---|---|---|
| Can't Get Much Higher | [Which hit songs are being forgotten?](https://www.cantgetmuchhigher.com/p/each-decades-most-forgotten-song) | Only songs from the top 5 of the Hot 100, and most of the article has to be paid for |
| The Pudding | [Which hits of the 90s do younger people still know?](https://pudding.cool/2020/07/song-decay/) | A quiz with about 3 million answers, hard to beat. Only the Hot 100 |
| Stat Significant | [Which music stands the test of time?](https://www.statsignificant.com/p/which-music-stands-the-test-of-time) | A strong analysis, but no list of songs to listen to |
| Mush from the Wimp | [The most and least streamed number 1 hits](https://mushfromthewimp.substack.com/p/the-most-and-least-streamed-1-hits) | Only number 1 hits of the Hot 100 |
| Yardbarker | [20 songs from the 2000s you forgot you loved](https://www.yardbarker.com/entertainment/articles/songs_from_the_2000s_you_forgot_you_loved/s1__43079289) | Almost the title of our first article. A writer chose the songs, without a rule |
| American Songwriter | [10 often forgotten rock songs of the 2000s](https://americansongwriter.com/10-of-the-best-and-often-forgotten-rock-songs-from-the-2000s) | The right genre, but no data |

**Their data and what they found**

| Who | Date | Data and method | Result |
|---|---|---|---|
| Can't Get Much Higher | 2026-01-29 | Top 5 hits from 1960 to 2010 and their popularity on Spotify today. The lowest value is "most forgotten" | "Loop De Loop" by Johnny Thunder is the most forgotten hit of the 1960s. We could not read the later decades |
| The Pudding | July 2020 | About 3 million quiz answers, sorted by year of birth | Fewer people know a song with every younger generation. Most millennials know "No Diggity", but only about half of Gen Z |
| Stat Significant | 2024-05-08 | Streams on Spotify compared with what is usual for the age of a song | Listening falls quickly for about ten years, then slowly. Rock and rap last longest, country is lowest |
| Mush from the Wimp | 2024-12-25 | Streams on Spotify of all 1,176 number 1 hits | 26 of the 50 least streamed are from the 1960s, 12 from the 1970s |
| Yardbarker | Updated December 2026 | None, a writer chose 20 songs | For example "Gotta Tell You", "Butterfly", "Complicated", "American Boy" |
| American Songwriter | 2024-07-28 | None, a writer chose 10 songs | For example "Kryptonite", "Blurry", "Bodies", "The Red" |

- **How popular they are:** the pages show only a few numbers, without saying what they count: 84 and 21 at Stat Significant, 29 and 15 at Can't Get Much Higher. They are probably likes and comments. (U) Better numbers for other articles and videos are in the first table of this section.
- **What they use and we do not have:** streams of today and quiz answers. Our data says how big a song was, not whether people still know it. "Forgotten" is therefore a claim that we have to explain.
- **Interest in the 2000s is growing:** music of the 90s grew by 8% in streams and music of the 2000s by 7% within one year, according to [a study by Luminate](https://www.hollywoodreporter.com/music/music-industry-news/old-music-coming-back-luminate-study-1236612110/). Seen only in a search summary, so read it before quoting. (U)
- **A similar tool:** [Music Atlas](https://globalrph.com/blogCalcs/music-atlas/) lists 150 songs for every year since 1960, also by genre, chosen by editors. Seen only in a search summary. (U)

**Hypothesis: our gap is songs that were big in one genre and never became mainstream hits.** (P) The articles above use the Hot 100, or a writer picks songs without a rule. We have the charts of single genres and can give a reason for each song.

**Where we probably should not compete:** records such as "most number ones". Wikipedia and Guinness World Records already cover them.

**A new website will probably need months to be found on Google.** Until then, readers are more likely to come from our channels, Reddit or Hacker News.

## The Basics
These come first, because we want the channels to lead to the website.

| | Task | Who | Issue |
|---|---|---|---|
| 1 | `m14n.com`: a fast page in plain HTML with the headline, one video and links to all channels. The web app moves to `app.m14n.com` when it is ready for users | Agent | #359 |
| 2 | Articles under `m14n.com/blog`, not under a separate address | Agent | #388, #383 |
| 3 | Profiles: the same name, picture and text everywhere, with a link to `m14n.com` | Maintainer | #360 |
| 4 | Search: sitemap, a title and a description for every page, Google Search Console | Both | None yet |
| 5 | Decide whether AI crawlers may read our pages. Cloudflare blocks several of them today, for example GPTBot and ClaudeBot | Maintainer | None yet |
| 6 | Agree on what we measure | Maintainer | #335 |

**Why plain HTML:** the web app draws everything with code and has almost no readable text. Google can run code, but [the large AI crawlers do not](https://vercel.com/blog/the-rise-of-the-ai-crawler).

## Articles That Start a Discussion
Each article answers one question with a short answer, a table, the rule behind it and a video. It is a little provocative: the numbers are real, the rule is open, and people will disagree. (C)

| | Article | Why people will argue | Numbers |
|---|---|---|---|
| 1 | Songs from the 2000s you forgot you loved | Many will miss a song | Need a rule, see #388 |
| 2 | The biggest artists since 1958 | Drake leads, and The Beatles are only number 12 | Have to be counted again before publishing, see #383 |
| 3 | Was music really better in 2000? | Many have an opinion | Missing |
| 4 | Why we stop finding new music, and 5 songs you missed because of it | It is about the reader. An article like this was the most popular one of another newsletter | Missing |
| 5 | The 90s in a nutshell, and the 2000s in a nutshell | Many will miss a song | Need their own count, see above |
| 6 | The hits that stayed the longest | "Lose Control" leads with 112 weeks in the Hot 100, and only one song of the first 10 is from before 2000 | Ready, `rankings/src/data/songs.json` |

### How We Choose the Songs
**Compare several rules and several data sets before we choose a list.** (C, 2026-12-30) The first rule that comes to mind is only one way to look at the data.

1. **Try different limits.** Example "forgotten": never in the Hot 100, never in its top 40, never in its top 20, never in its top 10. Someone who only knew the top of the chart may have missed all of these songs.
2. **Try different data,** for example another genre chart, two charts together, or other years.
3. **Compare the lists:** how many songs, which ones are new, and does the list surprise a person who reads it?
4. **The maintainer chooses** the rule and the songs.
5. **The article names the rule we used** and claims only what it proves. A song that never reached the top 10 may still have been in the Hot 100.

Do not change a rule until a certain song appears. Write down all rules that were tried, so that nobody has to try them again.

**Rules we compared for the dance songs of the 2000s** (C, 2026-12-31). Club and dance radio chart together, for each year the song with the most weeks in one of them, one song per artist:

| Limit | Songs left of 2,864 | Difference |
|---|---|---|
| Never in the Hot 100 | 2,348 | The list of the article |
| Never in its top 40 | 2,507 | Three other songs: "Sandstorm" (2000), "Rapture" (2001), "How Did You Know?" (2004) |
| Never in its top 20 | 2,576 | The same songs as with the top 40 |
| Never in its top 10 | 2,653 | The same songs as with the top 40 |

The maintainer chose the first one. The remix of "I Remember" from 2023 does not count for 2009.

**Different angles are worth a test.** (C, 2026-12-30) The data and the claim can be provocative, while the text stays calm. We do not know yet which angle brings readers:

| Angle | Example |
|---|---|
| Provocative | "Ten rock songs of the 2000s that never entered the Hot 100" |
| Useful | "One rock song for each year you were at university" |
| A surprising change | "When did hip-hop overtake rock in the Hot 100?" |

We note the angle of each article before it is published, and compare how many people open it, read to the end and play a song. With few readers, a difference is only a hint, because the topic matters too.

### How We Write
**Data with a personal voice.** (C, 2026-12-29) We write for people. What helps readers, such as a clear answer and a table, probably helps AI assistants too.

An article usually has these parts. Their order is not a rule, each article can have its own:

1. **The answer first:** one surprising fact in one or two sentences.
2. **Two or three personal sentences:** where the maintainer heard a song, or why a result was a surprise. They are true and come from the maintainer. An agent corrects the grammar and never invents them.
3. **The data:** songs, years and weeks in a table, with one reason for each song.
4. **How we counted,** and what could be unfair about it.
5. **A question to the reader.**

**Example, the order of the first article (#388):** one song as the hook, the claim, the personal story, one sentence on how the songs were chosen, the songs, how we counted in detail, what is unfair about it, and the question. To test: whether the details of the counting belong after the songs or before them.

- **Song names:** the artist comes first, "Darude – Sandstorm", as in our Telegram posts. Inside a sentence, "Sandstorm" by Darude is fine too. If several artists share a song, a sentence names only the first one: "Let Me Think About It" by Ida Corr. The table and the play button keep the full name. (C, 2026-12-31)
- No full name, family or private stories, unless the maintainer decides otherwise. The years may show which generation the author belongs to, but the text does not state an age.
- No introduction of the author at the beginning, a reader comes for the topic. Where we introduce the person instead: #440.
- Check every text for signs of AI writing before it is published, see `.claude/rules/Social.md`.
- **Test:** use this style for the first three articles, and compare how many people read to the end or click a song. We cannot measure either yet, so making it visible is part of the first article.

**What the reader can do in an article** (C, 2026-12-30)
- **Listen while reading:** one play button per song, and one small player that stays visible. It is the player of YouTube, because it plays whole songs without an account. We prefer the version with the album cover, because moving pictures distract from the text. Nothing is loaded from YouTube before the first click.
- **Open a song elsewhere:** icons for YouTube Music, Spotify and Apple Music. A person or an agent checks each link, because the first search result can be a cover or another band.
- **Keep the songs:** a playlist, see #441.
- **Answer:** one button below the question, for now to our post on X. We ask the same question on Threads and compare the replies after about five articles.
- **Computer first, phone too:** we expect people to read on a computer, but the page has to work well on a phone.
- The maintainer reads each article on a local page, on a computer and a phone, before it is published.

**Why we think so,** checked on 2026-12-29:
- **Reading blogs:** we found no reliable number for 2026. The popular "83% of people read blogs" is [mostly copied between websites](https://deepsmith.ai/blog/do-people-still-read-blogs).
- **Google sends fewer readers:** in an [experiment with 1,065 people](https://ppc.land/researchers-find-google-ai-overviews-cut-publisher-clicks-39-8/), clicks to websites fell by about 40% when Google showed an AI answer. An article that only gives a number is easy to replace.
- **What AI assistants quote:** in a [study of 193,507 answers](https://tjrobertson.com/ai-citation-study/) by a marketing agency, quoted pages more often had a direct answer at the top, a table, first-hand experience and recent information. Well-known websites were quoted more, and pages that name an author less. This is not proof of cause and effect.
- **Texts that sound like AI:** 78% of 668 people, mainly developers, [said they would leave](https://writethatblog.substack.com/p/dev-reaction-to-ai-blog-posts). They chose to take part, so this is a hint.
- **Both styles worked for others:** [one popular article](https://www.statsignificant.com/p/when-do-we-stop-finding-new-music) starts with a personal story, [another one](https://www.cantgetmuchhigher.com/p/how-many-artists-did-the-beatles) with music history.

### More Ideas for Articles
**Ideas from 2026-12-29, not decided yet (P)**

- **"The 2000s rock songs that never made the Hot 100"**, as a sharper version of article 1. It is still about forgotten songs, but harder to copy than one more list. To decide: this title, or the one we have.
- **The same for dance.** For example "Let Me Think About It" by Ida Corr and Fedde Le Grand: 52 weeks in the dance airplay chart.

What a first count showed (U):

| Chart | Songs that entered 2000–2009 | Not found in the Hot 100 | Of these, 20 weeks or longer |
|---|---|---|---|
| Alternative | 1,304 | 902 | 191 |
| Mainstream rock | 1,264 | 987 | 278 |
| Dance airplay, from 2003 | 718 | 432 | 88 |
| Dance clubs | 2,574 | 2,138 | 19 |

- Examples from the alternative chart: "Savior" by Rise Against (65 weeks), "Feel Good Drag" by Anberlin (52), "Sometime Around Midnight" by The Airborne Toxic Event (44).
- At least 15 of the 20 "forgotten" songs of Yardbarker were in the Hot 100, and 8 of them in its top 10.
- **How it was counted:** all weeks of a song in the JSON files. A song counts as found in the Hot 100 if the title and the first artist are the same there in any year. Some songs are in two genre charts, so do not add the rows.
- [ ] Count again with the database before publishing. Songs were matched by name, so a different spelling can make a song look as if it was never in the Hot 100.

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
- For developers, add how it was made, first on X and later on Discord (#179). Discord is open since 2026-12-30.

## When to Continue or Stop
Proposals for #335, about 6 weeks after the start. (P)

| | Continue | Stop or change |
|---|---|---|
| Videos | At least one gets 10 times our usual views | All stay the same after 10 posts |
| Website | People come from at least two channels | Almost nobody clicks |
| Developers | 5 people make real requests | Nobody gets past the access token |

Followers alone say little. Search results take months, so do not judge them after 6 weeks.

## List of Ideas
Anyone can pick one. Create an issue first, if there is none. **The details are only in the issues,** so that there is one place to change them.

- A web page where you tap the songs you know and get the ones you missed (A)
- The Telegram bot: a song you have probably forgotten (A, #327)
- New songs of one genre, once a week (B)
- Scenes from everyday life with forgotten songs. Not now (C, #381)
- Quizzes made from our data, also as a card game or a postcard (D, #384)
- Reflect current trends with our data (#385)
- Let AI assistants use our API (#386)
- Compare ideas and audiences with small tests (#387)
- How this was made, for developers (E, #330)

## Open Questions
- Which years and genres come first? Proposal: 1995 to 2010, rock, alternative and dance.
- How much time does the maintainer have each week? One topic a week is a guess.
- Which music may the YouTube videos contain?

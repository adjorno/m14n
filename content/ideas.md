# Ideas

Anyone can pick one. Create an issue first, if there is none. **The details are only in the issues,** so that there is one place to change them. Ideas without an issue have their notes here.

## All Channels
- A web page where you tap the songs you know and get the ones you missed (A)
- The Telegram bot: a song you have probably forgotten (A, #327)
- New songs of one genre, once a week (B)
- Scenes from everyday life with forgotten songs. Not now (C, #381)
- Quizzes made from our data, also as a card game or a postcard (D, #384)
- Reflect current trends with our data (#385)
- Let AI assistants use our API (#386)
- Compare ideas and audiences with small tests (#387)
- How this was made, for developers (E, #330)

## Videos
| Idea | What we know |
|---|---|
| Rock songs that conquered the world, 1981 until now | With the rock rule in [`videos.md`](videos.md) and 2% fading: 20 leaders, about 2:10, from Eric Clapton to Kate Bush. Interesting, but long. Two songs are missing: "Stressed Out" and "Running Up That Hill" |
| The same for other decades | Rock of the 80s, 90s and 2010s. Not calculated yet |
| Alternative, hip-hop or dance conquers pop | Rules in `data/rankings.mjs` of the videos. Check first which songs do not fit the genre, as with rock |
| Greatest hits of one genre: alternative, hip-hop, electronic, rock, dance | Rules in `data/rankings.mjs` |
| Greatest hits of the 80s, 90s and 2000s | Rules in `data/rankings.mjs` |
| Biggest artists, greatest number 1 hits | Rules in `data/build.mjs` |
| Dance hits of all time, 1976 until now | It fits our dance article: "Let Me Think About It" is number 1 for a while. 2:36, 25 songs |
| Hard rock alone | Needs its own genre first, see #479 |
| A few known and a few forgotten songs | Needs a new video form, see #381 |

## Articles
| | Article | Why people will argue | Numbers |
|---|---|---|---|
| 1 | Songs from the 2000s you forgot you loved | Many will miss a song | Published as hidden gems, for rock and for dance |
| 2 | The biggest artists since 1958 | Drake leads, and The Beatles are only number 12 | Have to be counted again before publishing, see #383 |
| 3 | Was music really better in 2000? | Many have an opinion | Missing |
| 4 | Why we stop finding new music, and 5 songs you missed because of it | It is about the reader. An article like this was the most popular one of another newsletter | Missing |
| 5 | The 90s in a nutshell, and the 2000s in a nutshell | Many will miss a song | Need their own count, see "What Makes a Ranking Unfair" in [`articles.md`](articles.md) |
| 6 | The hits that stayed the longest | "Lose Control" leads with 112 weeks in the Hot 100, and only one song of the first 10 is from before 2000 | Ready, `rankings/src/data/songs.json` |

**Rap of the early 1990s (P, first count on 2026-12-31).** Number 1 in rap, but never in the Hot 100: 51 of 175 number 1s from 1989 to 1999, most of them from 1990 to 1993. For example songs by Cypress Hill, A Tribe Called Quest, Gang Starr and Public Enemy. Compare several limits before choosing the list.

**Ideas from 2026-12-29.** The first two are published, see [`published.md`](published.md). The count below is kept for the next genres.

- **"The 2000s rock songs that never made the Hot 100"**, as a sharper version of article 1. It is still about forgotten songs, but harder to copy than one more list.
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

# Articles

How we make an article for `m14n.com/blog`. Each article answers one question with a short answer, a table, the rule behind it and a video. It is a little provocative: the numbers are real, the rule is open, and people will disagree. (C)

## Step by Step
The first article took the longest. Since then, a new one needs only its own texts and songs, and the blog lists it by itself.

1. **Topic:** the maintainer and Content Creator choose it, see "How We Pick a Topic" in [`plan.md`](plan.md).
2. **Compare several lists,** see below. The maintainer chooses the rule and the songs.
3. **Count the chosen songs again, strictly.** Check songs that came back later, separate versions of a song, two songs on one record, and ties. A first count for the 1990s had mixed the studio version and a live version of a song.
4. **Write** the text as described in [`writing.md`](writing.md). The maintainer adds the personal sentences, now or later.
5. **Links:** find the song on YouTube, YouTube Music, Spotify and Apple Music, and check each link.
6. **Check for signs of AI writing** with a separate agent, before the pull request.
7. **Read it:** the maintainer reads the article on a local page, on a computer and a phone.
8. **Publish:** one file in `website/src/pages/blog`, as a pull request. It is live 1 to 2 minutes after the merge.
9. **Write it down** in [`published.md`](published.md), with its angle.

## How We Choose the Songs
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

## Which Angle We Take
**Different angles are worth a test.** (C, 2026-12-30) The data and the claim can be provocative, while the text stays calm. We do not know yet which angle brings readers:

| Angle | Example |
|---|---|
| Provocative | "Ten rock songs of the 2000s that never entered the Hot 100" |
| Useful | "One rock song for each year you were at university" |
| A surprising change | "When did hip-hop overtake rock in the Hot 100?" |

We note the angle of each article before it is published, and compare how many people open it, read to the end and play a song. With few readers, a difference is only a hint, because the topic matters too.

## What Makes a Ranking Unfair
The videos of the decades (`noughties.json`, `nineties.json`) slowly forget old songs, so the songs from the end of the decade win. An article about a decade needs its own count.

- Explain what makes a ranking unfair. In the article about the biggest artists, streaming changed the charts, and guest appearances count like own songs.
- The videos "Greatest number 1s" and "Dance hits of all time" slowly forget old songs. Their last picture is not an all-time ranking and must not be used as one.
- A few good pages are better than hundreds of generated ones.

## What the Reader Can Do
Decided by the maintainer on 2026-12-30. (C)
- **Listen while reading:** one play button per song, and one small player that stays visible. It is the player of YouTube, because it plays whole songs without an account. We prefer the version with the album cover, because moving pictures distract from the text. Nothing is loaded from YouTube before the first click.
- **Open a song elsewhere:** icons for YouTube Music, Spotify and Apple Music. A person or an agent checks each link, because the first search result can be a cover or another band.
- **Keep the songs:** a playlist, see #441.
- **Answer:** one button below the question, for now to our post on X. We ask the same question on Threads and compare the replies after about five articles.
- **Computer first, phone too:** we expect people to read on a computer, but the page has to work well on a phone.
- The maintainer reads each article on a local page, on a computer and a phone, before it is published.

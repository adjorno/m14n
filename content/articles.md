# Articles

How we make an article for the blog on `m14n.com`. An article answers one question. It is a little provocative: the numbers are real, the rule is open, and people will disagree. (C)

**C** is decided by the maintainer, **P** is a proposal. How we choose a topic is in [`plan.md`](plan.md), how the text sounds is in [`writing.md`](writing.md), and when we trust a number is in [`Data_Analysis.md`](../.claude/rules/Data_Analysis.md).

## Step by Step
1. **Topic:** the maintainer and Content Creator choose it. It gets a GitHub issue, and everything we find out is written there.
2. **Songs or numbers:** compare several lists, see below. The maintainer chooses.
3. **Count the chosen ones again, strictly.** Look for songs that came back later, other versions, two songs on one record, names spelled differently, and ties.
4. **Text:** write and check it as described in `writing.md`. The maintainer adds the personal sentences, if there are any.
5. **Links:** open each link to YouTube, YouTube Music, Spotify and Apple Music. The first search result can be a cover or another band.
6. **Read it:** the maintainer reads the article on a local page, on a computer and a phone.
7. **Publish:** a pull request with one file in `website/src/pages/blog`. It goes live after the maintainer merges it.
8. **Results:** write into the issue which angle the article took, and later how many people read it.

## How We Choose the Songs
The first rule that comes to mind is only one way to look at the data. (C)

1. **Try different limits.** Example "forgotten": never in the Hot 100, or never in its top 40, top 20 or top 10. Someone who only knew the top of the chart may have missed all of these songs.
2. **Try different data:** another genre chart, two charts together, or other years.
3. **Compare the lists:** how many songs, which ones are new, and does the list surprise a person who reads it?
4. **The maintainer chooses** the rule and the songs.
5. **The article names the rule** and claims only what it proves. A song that never reached the top 10 may still have been in the Hot 100.

- Do not change a rule until a certain song appears.
- Write all rules that we tried into the issue, so that nobody has to try them again.
- If different ways of counting give different winners, that can be the story.
- An article about a decade needs its own count. The rankings in our videos slowly forget old songs, so they are not all-time lists.

## Which Angle We Take
Different angles are worth a test. (C)

| Angle | Example |
|---|---|
| Provocative | "Ten rock songs of the 2000s that never entered the Hot 100" |
| Useful | "One rock song for each year you were at university" |
| A surprising change | "When did hip-hop overtake rock in the Hot 100?" |

## What the Reader Can Do
Decided by the maintainer. (C)

- **Listen while reading:** one play button per song and one small player that stays visible. It is the player of YouTube, because it plays whole songs without an account. We prefer the version with the album cover, because moving pictures distract from the text.
- **Open a song elsewhere:** YouTube Music, Spotify and Apple Music.
- **Answer:** one button below the question leads to our post where people can reply. We try X and Threads and compare where more people answer. (P)
- **Computer first, phone too:** we expect people to read on a computer, but the page has to work well on a phone.
- Nothing is loaded from YouTube before the first click.

A few good articles are better than hundreds of generated ones.

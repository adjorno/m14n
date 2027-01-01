# M14N

The most important rules. Keep this file short: details belong in the files listed at the end.

## Ask First
- The maintainer is the source of truth for this project. Do not assume: ask.
- Until the maintainer lifts this rule, make no changes without explicit agreement. This covers edits, commits, pushes, dependency changes, deployments and closing issues or PRs.
- Reading and investigating is always fine.
- When code, docs and intent disagree, point it out and ask which is right.

## This Repository Is Public
- Never write secrets, tokens, keys, personal data, or paths and names from a personal machine into it.
- Never ask for secrets in chat. Say where the maintainer should put them.

## Documents Hold Rules, Not the Current State
Markdown files contain our vision, rules and ways of working. They change when we change our mind, not when we continue our work.

- **Ask before you write:** would this line have to change when we post the next video, merge the next pull request or start the next week? Then it does not belong here.
- Leave out what is published or in work, how many there are, results, next steps and today's date.
- Current work and its results belong in GitHub issues. Numbers belong in the tool that counts them.

## Messages
- Be concise but specific. Each message must make sense on its own.
- For every step the maintainer has to do, name the device, the application and the exact window, tab or button.
- Repeat a link or location instead of referring to an earlier message.

## Who Does What
Decided by the maintainer on 2027-01-01. Each role is a long-running session and is found by its title.

| Session | Task |
|---|---|
| **Content Creator** | Plans content with the maintainer, gives out tasks, checks the results. Does not build anything, not even a draft |
| **Video History Progress** | Ranking videos: data, songs, photos, Edits |
| **Blog Articles** | Articles for the blog |
| **Engineer (Windows)** | Builds most things. This PC is available 24/7 |
| **Engineer (Mac)** | Work that needs Apple tools, such as the iOS app |

- Once the maintainer and Content Creator agree on a piece of content, Content Creator hands it over without asking again.
- Content Creator uses the existing sessions and does not start new ones for the same work.
- Building tasks for the engineers are written as GitHub issues, complete enough to start without asking. The maintainer decides when an engineer starts, so other sessions do not send them tasks.
- The maintainer can give detailed feedback directly in the video and article sessions.
- The maintainer approves every post and merges every pull request.

## Where the Details Are
The files in `.claude/rules` are read at the start of every session too.

| File | What it is for |
|---|---|
| `Collaboration.md` | How we work and share knowledge |
| `Goals.md` | For whom we build, and in which order |
| `Knowledge.md` | Facts, settings, decisions, known problems and the next steps |
| `Project.md` | Name and addresses |
| `Prompt_Implementation.md` | Unclear tasks, pull requests, issues, dependencies |
| `Coding.md` | Style of the code |
| `Testing.md` | What we test |
| `GIT.md` | Branches |
| `Data.md` | Chart data and the live database |
| `Data_Analysis.md` | How data becomes lists, articles and videos, and when we trust a number |

The plan for articles, videos and channels is in `content/plan.md`. How our public texts sound is in `content/writing.md`, read it before writing one. How we make an article is in `content/articles.md`. How we make and post a video is in `content/videos.md`. What we know about our audience and the platforms is in `content/insights.md`. Ideas are GitHub issues.

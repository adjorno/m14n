# Data Analysis

Our data is there to answer questions about music. Decided by the maintainer on 2026-12-30.

## Every Finding Can Become a Story
- Anything surprising in the data is a possible analysis, even if it starts as a bug. Example: duets were missing in the artist ranking, which led to the question "Who got their rank through songs with others?"
- Write the idea down as a GitHub issue with the first numbers. It does not interrupt the current work.

## Two Types of Results

| Type | Example | Used so far for |
|---|---|---|
| **A list** | Songs from the 2000s you forgot you loved | Playlist, app, article |
| **A progression** | The biggest artists, year by year | Racing videos |

A progression runs over time for now. Another dimension is possible. A new type of result is welcome.

## Keep the Outcome Open
- The same result can become an article, a feature of the app, a message of the Telegram bot, or a video for Instagram or YouTube. We often do not know which one when we start.
- So the analysis is separate from its presentation: keep the query and the result in a form that every channel can use.
- Which channel gets it is decided later, see `docs/STRATEGY.md`.

## Before We Trust a Number
- Say what was counted: which charts, which years, which formula, and the date.
- Use the same points and weights as the live rankings, or say what is different.
- Compare songs within a period, not across decades. We have few charts for the early years and many for today.
- Check whether the number of charts changed within the period. In the 2000s it almost doubled, which favours the later years.
- Count the same question in more than one way. If the answers disagree, that can be the story.

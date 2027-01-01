---
name: post
description: Write a social media post about recent development work, from facts to a checked draft. Target platform is X (Twitter) in English.
allowed-tools: Task, AskUserQuestion, Read
argument-hint: [optional: topic or "auto" to analyze recent work]
---

# post: a post about our development work

`/post "topic"` writes about a topic. `/post` or `/post auto` looks for one in the conversation.

Read `content/writing.md` first. It says how our texts sound and how they are checked.

1. **Collect facts** from the conversation: numbers, tools, results, the problem, and the exact words of the maintainer. If there are not enough, stop and ask for the missing ones.
2. **Write:** a separate agent gets only the facts and `content/writing.md`. At most 280 characters, a thread only if it is needed. No hashtags, unless the maintainer asks for them.
3. **Check:** another agent follows "Before It Is Published" in `content/writing.md`.
4. **Show the maintainer** the text, the number of characters, the facts and the result of the check. Nothing is posted without their approval.

## Example

> Built 5 custom Claude Code skills for my Kotlin workflow today:
>
> /ktlint-fix - auto-format + verify
> /full-check - run all CI checks locally
> /new-feature - scaffolds iteration plan (200 LOC max)
> /compose-screen - ViewModel + UI state boilerplate
>
> Each skill took ~15min to write. Now my entire CI pipeline runs in one command.

It names tools and numbers, and it could not be about any other project.

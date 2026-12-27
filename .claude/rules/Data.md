# Data Rules

Confirmed by the maintainer on 2026-12-25, updated on 2026-12-27.

## What Matters Most
- The main value of M14N is the links between artists and the unbroken history of each song over the years.
- A consistent database matters more than correcting single entries.

## Source of Truth
- The JSON files in `adjorno/billibdata` are the source of truth. The data should flow from Billboard to the JSON files to the database.
- **This is not the case yet:** the backend writes new charts directly into the database, and the files are added later by hand (#178).
- Our own data wins over later changes by Billboard. Never overwrite existing files or entries with newly downloaded data.
- Corrections are stored separately and never change the original files.

| Decisions | Where in `adjorno/billibdata` |
|---|---|
| Links between artists, approved and rejected | `artist-links/decisions.tsv` |
| Artists that were added for these links | `artist-links/new-artists.tsv` |
| Duplicate songs and artists | `duplicates/songs.tsv`, `duplicates/artists.tsv` |

## After New Charts
Run the scripts in `scripts/` in this order:

1. `import-charts.sql`
2. `fix-last-week-positions.sql`
3. `merge-duplicate-songs.sql`
4. `merge-duplicate-artists.sql`
5. `add-artists.sql`
6. `apply-artist-links.sql`

Each script only shows what would change, until it is called with `-v apply=yes`. Which ones were run and when is in `Knowledge.md`.

## Changing the Live Database
1. Show the change without saving, and test it on a restored copy.
2. Get the approval of the maintainer. Every change needs a new one.
3. Make a backup.
4. Save the change and compare the result with the copy.
5. Record the script and the date in `Knowledge.md`.

## Suspicious Data
- Billboard is inconsistent and changes old charts. Before calling data wrong, compare it with the original chart, using the tools in `libraries/data-source/billboard`.
- **The maintainer runs these tools.** Claude does not download anything from Billboard.
- `OneChartReader.kt` overwrites the JSON file. Do not use it only to compare.
- A new chart that looks wrong should be held back and reported, while all others are imported normally. This is not built yet (#202).

## Approval
- Links and duplicates are checked by Claude, with rules and open databases. The maintainer approves clear cases as a group and does not review samples.
- Doubtful cases are left out until they are clear.
- Every decision is saved with its reason, is not asked again, and can be undone.
- Mistakes that are found later are corrected then (#218, #219, #220).

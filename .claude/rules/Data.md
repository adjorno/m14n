# Data Rules

Confirmed by the maintainer on 2026-12-25.

## What Matters Most
- The main value of M14N is the links between artists and the unbroken history of each song over the years.
- A consistent database matters more than correcting single entries.

## Source of Truth
- The JSON files in `adjorno/billibdata` are the source of truth. The data flows from Billboard to the JSON files to the database.
- Our own data wins over later changes by Billboard. Never overwrite existing files or entries with newly downloaded data.
- Corrections, such as confirmed duplicates, are stored separately and never change the original files.

## Suspicious Data
- Billboard is inconsistent and changes old charts. Before calling data wrong, download the chart with the tools in `libraries/data-source/billboard` and compare it.
- `OneChartReader.kt` overwrites the JSON file. Do not use it only to compare.
- A new chart that looks wrong is held back and reported. All other charts are imported normally.

## Approval
- The maintainer confirms every duplicate and every link between artists once. The decision is saved and not asked again.
- The live database is not changed without the maintainer's approval.

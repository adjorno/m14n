#!/usr/bin/env bash
set -euo pipefail

readonly BASE=$1
readonly HEAD=$2
readonly LIMIT=200
readonly PRODUCTION='(/src/([A-Za-z]+M|m)ain/.*\.(kt|java|swift|sql|sq|js|mjs|html)|/iosApp/.*\.swift)$'

# Git shows a changed line as one added and one deleted line, so added lines cover both.
added_lines=$(
    git -c core.quotePath=false diff --numstat --find-renames "$BASE...$HEAD" |
        sed -E 's/\{[^}]* => ([^}]*)\}/\1/; s/\t[^\t]* => /\t/; s#//#/#g' |
        awk -F '\t' '$1 != "-" { print $1 "\t" $3 }'
)
production=$(grep -E "$PRODUCTION" <<<"$added_lines" | sort -rn || true)
count=$(awk '{ sum += $1 } END { print sum + 0 }' <<<"$production")
total=$(awk '{ sum += $1 } END { print sum + 0 }' <<<"$added_lines")

echo "Production code: $count changed or added lines. The limit is fewer than $LIMIT."
echo "Everything else, which does not count: $((total - count)) lines."

if ((count >= LIMIT)); then
    echo
    echo "Largest files:"
    head -n 10 <<<"$production"
    echo
    echo "::error::This pull request changes or adds $count lines of production code. Split it into smaller steps with fewer than $LIMIT lines each."
    exit 1
fi

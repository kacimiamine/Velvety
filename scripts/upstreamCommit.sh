#!/usr/bin/env bash
# Commits an upstream Paper update. Requires git, curl, jq.
set -euo pipefail

# $1 = "-" (old hash) or "+" (new hash), diff on stdin
hash_from() {
    sed -n "s/^$1[[:space:]]*paperCommit[[:space:]]*=[[:space:]]*\([[:alnum:]]*\).*/\1/p"
}

# Unstaged change first, staged as fallback
diff=$(git diff -- gradle.properties)
[[ -n $(hash_from + <<<"$diff") ]] || diff=$(git diff --cached -- gradle.properties)

old=$(hash_from - <<<"$diff")
new=$(hash_from + <<<"$diff")
[[ -n $old && -n $new ]] || { echo "No paperCommit change in gradle.properties" >&2; exit 1; }

commits=$(curl -fsSL -H "Accept: application/vnd.github+json" \
    "https://api.github.com/repos/PaperMC/Paper/compare/$old...$new" |
    jq -r '.commits[] | "PaperMC/Paper@\(.sha[:8]) \(.commit.message | split("\n")[0] | rtrimstr("\r"))" | gsub("\\[ci[ -]skip]"; "[ci/skip]")')
[[ -n $commits ]] || { echo "No commits between $old and $new" >&2; exit 1; }

git add -A
git commit -F - <<EOF_MSG
upstream: Updated Upstream (Paper)

Upstream has released updates that appear to apply and compile correctly

Paper Changes:
$commits
EOF_MSG

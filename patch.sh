#!/usr/bin/env bash
# Put this in the repo root. Requires git, curl, jq.
set -euo pipefail
cd "$(dirname "$0")"

api=https://api.github.com/repos/PaperMC/Paper
key='^[[:space:]]*paperCommit[[:space:]]*=[[:space:]]*'

current() {
    local hash
    hash=$(sed -n "s/$key\([[:alnum:]]*\).*/\1/p" gradle.properties)
    [[ -n $hash ]] || { echo "paperCommit not found in gradle.properties" >&2; return 1; }
    echo "$hash"
}

case "${1:-}" in
    log)
        old=$(current)
        curl -fsSL "$api/compare/$old...${2:-main}" |
            jq -r '.commits[] | "PaperMC/Paper@\(.sha[:8]) \(.commit.message | split("\n")[0] | rtrimstr("\r"))"'
        ;;
    bump)
        old=$(current)
        # commit wins over branch; either one can be passed alone
        new=$(curl -fsSL -H "Accept: application/vnd.github.sha" "$api/commits/${3:-${2:-main}}")
        [[ $new =~ ^[0-9a-f]{40}$ ]] || { echo "Unexpected response: $new" >&2; exit 1; }
        # -i.bak works with both GNU and BSD sed
        sed -i.bak "s/\($key\)$old/\1$new/" gradle.properties
        rm gradle.properties.bak
        echo "paperCommit: $old -> $new"
        ;;
    commit)
        exec bash scripts/upstreamCommit.sh
        ;;
    *)
        echo "Usage: $0 log [branch] | bump [branch] [commit] | commit" >&2
        exit 1
        ;;
esac

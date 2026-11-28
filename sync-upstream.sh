#!/usr/bin/env bash
# Merge upstream without rewriting the published branch history.
set -euo pipefail
cd "$(dirname "$0")"
if [ -n "$(git status --porcelain)" ]; then
    echo "Working tree is not clean; commit or stash changes first." >&2
    exit 1
fi
if ! git remote get-url upstream >/dev/null 2>&1; then
    git remote add upstream https://github.com/Jessire/XiaoCanPurify.git
fi
git fetch upstream --tags
if git merge-base --is-ancestor upstream/main HEAD; then
    echo "Already up to date with upstream/main."
    exit 0
fi
echo "Merging upstream/main; resolve conflicts manually if necessary."
if git merge --no-ff upstream/main; then
    echo "Sync complete. Review and test before: git push origin main"
else
    echo "Resolve conflicts and run git add <files> && git commit; or git merge --abort." >&2
    exit 1
fi

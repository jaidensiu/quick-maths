#!/bin/sh
set -eu

cd "$(dirname "$0")/.."
[ -e .git ] || exit 0

# Older checkouts set this repository-local override during Gradle configuration.
if [ "$(git config --local --get core.hooksPath || :)" = ".githooks" ]; then
    git config --local --unset core.hooksPath
fi
if hooks_path=$(git config --get core.hooksPath); then
    printf 'Git uses core.hooksPath=%s. Add scripts/pre-commit to that hook setup.\n' "$hooks_path" >&2
    exit 1
else
    status=$?
    [ "$status" -eq 1 ] || exit "$status"
fi

hooks_dir=$(git rev-parse --git-path hooks)
target=$hooks_dir/pre-commit
mkdir -p "$hooks_dir"
if [ -L "$target" ] || { [ -e "$target" ] && ! grep -Fxq '# Managed by Quick Maths from scripts/pre-commit.' "$target"; }; then
    printf 'Preserving existing %s. Add scripts/pre-commit to that hook.\n' "$target" >&2
    exit 1
fi
if [ -x "$target" ] && cmp -s scripts/pre-commit "$target"; then
    exit 0
fi

temp=$(mktemp "$hooks_dir/.pre-commit.XXXXXX")
trap 'rm -f "$temp"' EXIT
install -m 755 scripts/pre-commit "$temp"
mv -f "$temp" "$target"

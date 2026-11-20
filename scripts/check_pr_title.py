"""Validate the Conventional Commit subject used for squash merging."""

import os
import re
import sys


SUBJECT = re.compile(
    r"(feat|fix|docs|test|ci|chore|refactor|perf|build|revert|style)"
    r"(\([a-z0-9]+(?:-[a-z0-9]+)*\))?!?: \S[^\r\n]*"
)


def valid_title(title: str) -> bool:
    return SUBJECT.fullmatch(title) is not None and title == title.strip()


if __name__ == "__main__":
    title = os.environ.get("PR_TITLE", "")
    if not valid_title(title):
        print("PR title must use Conventional Commits, e.g. feat(author): add grouped reports",
              file=sys.stderr)
        sys.exit(1)
    print("PR title follows Conventional Commits.")

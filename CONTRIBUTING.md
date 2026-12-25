# Contributing Guide

[English](CONTRIBUTING.md) | [日本語](CONTRIBUTING.ja.md)

## Issues and pull requests

- Create one issue per small topic. Split large work into small topics,
  open an issue for each, and link the child issues from the parent issue,
  which keeps only the overall picture.
- As work progresses, add memo comments to the issue at each milestone:
  progress, decisions and their reasons, verification results, and
  remaining work. Before closing an issue, comment the outcome (commits,
  tests/CI, anything unverified) so the issue alone tells the story.
- Use the issue templates (bug report / feature request / task).
  Labels: type `bug` / `enhancement` / `task` / `documentation`,
  priority `priority: high` / `priority: low`,
  state `blocked` / `needs decision`.
- Keep pull requests small and scoped to one issue; link it with
  `Closes #<number>`. Write verification results in the pull request
  and merge only with CI green.
- Commit messages are in English
  [Conventional Commits](https://www.conventionalcommits.org/) format
  and commits are GPG-signed.
- Never write secrets or personal information in issues or pull
  requests; mask them first.

## Dependency updates

- There are no library dependencies; external dependencies are GitHub
  Actions and the version-pinned toolchain (JDK, Android SDK, Kotlin, etc.).
  Keep toolchain versions pinned in workflows and build scripts, and verify
  downloads (for example by SHA-256).
- Action updates arrive as Dependabot PRs (weekly; minor/patch grouped,
  major separate). Merge only when CI is green, and review major updates
  before merging.
- If you add a library dependency, add its declaration and lockfile
  (transitive pins), lockfile-exact install, and a CI dependency audit in
  the same change. Audit exclusions are allowed one at a time, only when
  no fixed version exists, with the reason and confirmation date recorded.
- To roll back, revert the update commit. If a declaration and lockfile
  exist, revert them together, never only one.

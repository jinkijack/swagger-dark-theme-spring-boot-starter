# Contributing

Thanks for your interest in contributing! This project follows a **GitFlow** model
with automated validation and release pipelines. Please read this before opening a PR.

## TL;DR

1. Branch off **`develop`** (never off `main`).
2. Make your change.
3. **Add an entry under `## [Unreleased]` in `CHANGELOG.md`** — CI fails without it.
4. Open a PR **into `develop`**.
5. Make sure all checks pass (build, CodeQL, dependency review, changelog) and get a
   Code Owner approval.

## Branching model (GitFlow)

| Branch | Purpose | Accepts PRs from |
|--------|---------|------------------|
| `develop` | Integration of all ongoing work | feature/fix branches |
| `release` | Release candidate / staging | `develop` |
| `main`    | Production; every commit here is published to Maven Central | `release` |

- **Feature/fix work:** `feature/<short-desc>` or `fix/<short-desc>` off `develop`.
- **Promotion** `develop → release` and `release → main` is done via the
  **Promote** workflow (Actions tab) or a normal PR.
- See [`docs/GITFLOW.md`](docs/GITFLOW.md) for the full release flow.

## Building

The full reactor requires **JDK 21** (the `jakarta` module targets Java 21):

```bash
./mvnw clean verify
```

The legacy module alone builds on a JDK 8 toolchain:

```bash
./mvnw -pl starter-legacy clean verify
```

## Changelog (required)

Every PR must update `CHANGELOG.md` under `## [Unreleased]`, using a
[Keep a Changelog](https://keepachangelog.com/) category
(`Added`, `Changed`, `Deprecated`, `Removed`, `Fixed`, `Security`). The CI
**Changelog** check enforces this.

If a PR genuinely needs no changelog entry (e.g. CI-only tweak), add the
`skip-changelog` label.

## Commit messages

Use [Conventional Commits](https://www.conventionalcommits.org/): `feat:`, `fix:`,
`docs:`, `chore:`, `build:`, `ci:`, `refactor:`, `test:`.

## Code style

- Match the surrounding code; keep the existing Javadoc density.
- `.editorconfig` defines indentation/encoding — enable EditorConfig in your IDE.

## Reporting security issues

Do **not** open a public issue. See [`SECURITY.md`](SECURITY.md).
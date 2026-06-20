# GitFlow & Release Pipeline

This repo uses a simplified **GitFlow** with three long-lived branches and fully
automated release + changelog handling.

```
feature/* ─PR▶ develop ─PR▶ release ─PR▶ main ─▶ Deploy (publish + tag + release)
                  ▲           │  └ finalize CHANGELOG here (on release)
                  └ back-sync PR ┘
```

Each step is triggered automatically by merging the previous PR:

- merge into **develop** → opens the **develop → release** PR (`Promote`)
- merge into **release** → **finalizes the CHANGELOG on `release`** and opens the
  **release → main** + **release → develop** PRs (`Release (prepare)`)
- merge into **main** → **`Deploy`** only: builds/publishes, creates tag `vX.Y.Z` and
  the GitHub Release. **Automation never writes to the `main` branch ref** — `main`
  only receives the PR, so no branch-protection bypass is needed there.

## Branches

| Branch | Role | Protected | Receives |
|--------|------|-----------|----------|
| `develop` | Integration of all ongoing work | yes | `feature/*`, `fix/*`, Dependabot |
| `release` | Release candidate / staging | yes | `develop` |
| `main` | Production; each release is tagged & published | yes | `release` |

## Day-to-day contribution flow

1. Branch off `develop`: `git switch develop && git switch -c feature/my-change`.
2. Make the change **and** add an entry under `## [Unreleased]` in `CHANGELOG.md`.
3. Open a PR into `develop`. Required checks:
   - **CI** — full reactor build on JDK 21 (`mvnw verify`).
   - **PR Validation / Changelog updated** — fails if `CHANGELOG.md` wasn't touched
     (bypass with the `skip-changelog` label).
   - **PR Validation / Dependency review** — blocks known-vulnerable dependencies.
   - **CodeQL** — static analysis.
   - **Code Owner approval** (enforced by branch protection).

## Cutting a release

1. **Merge work into `develop`.** This auto-opens (or updates) the
   **develop → release** PR. Review and merge it.
2. **Merging into `release` runs `Release (prepare)`**, which:
   - confirms `## [Unreleased]` has content (otherwise it does nothing);
   - reads the version from the aggregator `pom.xml`;
   - rewrites `## [Unreleased]` → `## [X.Y.Z] - <date>` + a fresh empty
     `## [Unreleased]` and **commits it to `release`**;
   - opens the **release → main** PR and the **release → develop** back-sync PR.
3. **Merge the `release → main` PR.** That runs **`Deploy`**, which:
   - builds, GPG-signs and **deploys both artifacts to Maven Central** (only if the
     publishing secrets are configured — see below);
   - creates tag `vX.Y.Z` and the GitHub Release (no commit to `main`).
4. **Merge the `release → develop` back-sync PR** so `develop` carries the finalized
   changelog. Done — all three branches are aligned.

> The release version is whatever the poms currently declare. Bump the `<version>`
> in `pom.xml`, `starter/pom.xml` and `starter-legacy/pom.xml` (on `develop`) when you
> want the next release to carry a new number.

## Required repository configuration

### Branch protection (Settings → Branches), for `main`, `release`, `develop`
- Require a pull request before merging + ≥1 approval + Code Owner review.
- Require status checks: `Build & verify (JDK 21)`, `Changelog updated`,
  `Dependency review`, `Analyze (Java)`.
- Block force pushes and deletions.
- Allow the release automation to push to `main`: either add `github-actions[bot]`
  to the bypass list, **or** provide a `RELEASE_TOKEN` PAT (see below) and allow it.

### Secrets (Settings → Secrets and variables → Actions)
Needed for the publishing step of `Release` (see [`PUBLISHING.md`](../PUBLISHING.md)):
- `CENTRAL_TOKEN_USERNAME`, `CENTRAL_TOKEN_PASSWORD`
- `GPG_PRIVATE_KEY`, `GPG_PASSPHRASE`
- `RELEASE_TOKEN` *(optional)* — a fine-grained PAT with `contents: write` +
  `pull-requests: write`, used so the release commit/tag can land on the protected
  `main`. If absent, the default `GITHUB_TOKEN` is used (works only if the actions
  bot is allowed to push to `main`).

If the Central/GPG secrets are absent, `Release` still finalizes the changelog,
tags, and back-syncs — it just **builds without deploying**, so you can adopt the
flow before finishing the Maven Central setup.

## Labels used
- `skip-changelog` — exempt a PR from the changelog check.
- `dependencies`, `ci` — applied by Dependabot.
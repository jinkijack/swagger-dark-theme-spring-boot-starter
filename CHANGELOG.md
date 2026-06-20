# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

> **How this file is maintained**
> Every pull request into `develop` must add an entry under `## [Unreleased]` (this is
> enforced by CI). When a `develop → release` PR is merged, the Release pipeline
> automatically converts `## [Unreleased]` into a versioned section on `release` and
> opens a fresh, empty `## [Unreleased]`, then back-syncs it to `develop`. Do not edit
> released sections by hand.

## [Unreleased]

## [1.0.5] - 2026-06-20

### Fixed

- Removed the `central-publishing-maven-plugin` from the build aggregator's
  `pom.xml`: it isn't published, but the plugin's `publish` goal still ran
  against it (the `excludeArtifacts` workaround had invalid syntax for plugin
  0.11.0 — `<artifact>` must be a plain string, not a nested element — and
  isn't needed now that `starter`/`starter-legacy` each publish themselves).
  Version bump because 1.0.4 was already published to GitHub Packages by the
  earlier, partially-successful attempt.

## [1.0.4] - 2026-06-20

### Fixed

- fix deploy maven central

## [1.0.3] - 2026-06-20

### Fixed

- Added the `central-publishing-maven-plugin` to the `starter` and
  `starter-legacy` release profiles (it previously only lived in the build
  aggregator's pom, which neither module inherits from, so `deploy` fell back
  to the plain `maven-deploy-plugin` with no repository configured). Version
  bump to 1.0.3 because 1.0.2 was already published to GitHub Packages
  (immutable) by the failed attempt.

## [1.0.2] - 2026-06-20

### Changed

- No functional changes; version bump to trigger the first Maven Central
  publication now that the `dev.tiagocarvalho` namespace and signing
  credentials are configured.

## [1.0.1] - 2026-06-20

### Fixed

- Increased the spacing between the theme toggle button and the Swagger UI search
  bar in the topbar (the button was flush against the search input).

## [1.0.0] - 2026-06-20

### Added

- Dark theme and light/dark toggle button for the springdoc-openapi Swagger UI.
- `swagger-dark-theme-spring-boot-starter` for Spring Boot 3/4 (`jakarta`, springdoc 2.x).
- `swagger-dark-theme-spring-boot2-starter` for Spring Boot 2.x (`javax`, springdoc 1.x).

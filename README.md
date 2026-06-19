# Swagger Dark Theme — Spring Boot Starter

[![CI](https://github.com/jinkijack/swagger-dark-theme-spring-boot-starter/actions/workflows/ci.yml/badge.svg)](https://github.com/jinkijack/swagger-dark-theme-spring-boot-starter/actions/workflows/ci.yml)
[![CodeQL](https://github.com/jinkijack/swagger-dark-theme-spring-boot-starter/actions/workflows/codeql.yml/badge.svg)](https://github.com/jinkijack/swagger-dark-theme-spring-boot-starter/actions/workflows/codeql.yml)
[![Maven Central](https://img.shields.io/maven-central/v/dev.tiagocarvalho/swagger-dark-theme-spring-boot-starter.svg?label=Maven%20Central)](https://central.sonatype.com/artifact/dev.tiagocarvalho/swagger-dark-theme-spring-boot-starter)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

Adds a **dark theme** and a **toggle button** (🌙/☀️) to the springdoc-openapi
Swagger UI via auto-configuration. No code required in the consuming project.

> **Contributing & releases:** this repo uses GitFlow with automated CI and
> publishing. See [`CONTRIBUTING.md`](CONTRIBUTING.md), [`docs/GITFLOW.md`](docs/GITFLOW.md)
> and [`PUBLISHING.md`](PUBLISHING.md).

## Usage

Pick the artifact that matches your Spring Boot line. They are **separate
artifacts** on purpose, so an automated dependency bump never silently moves a
Spring Boot 2 app onto the `jakarta` build (which would fail at runtime).

**Spring Boot 3 / 4** (`jakarta.servlet`, springdoc-openapi **2.x**):

```xml
<dependency>
    <groupId>dev.tiagocarvalho</groupId>
    <artifactId>swagger-dark-theme-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

**Spring Boot 2.x** (`javax.servlet`, springdoc-openapi **1.x**):

```xml
<dependency>
    <groupId>dev.tiagocarvalho</groupId>
    <artifactId>swagger-dark-theme-spring-boot2-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

Start the application and open the Swagger UI. The theme button appears in the
header and the choice (light/dark) is persisted in the browser's `localStorage`.

## What it does automatically

- **Auto-configuration** (`SwaggerThemeAutoConfiguration`): injects the theme CSS
  and the toggle script into the Swagger UI HTML and serves the static resources
  under `/swagger-ui-theme/**`. Only activates when springdoc-openapi is on the
  classpath.
- **Security** (`SwaggerThemeSecurityConfiguration`): permits `/swagger-ui-theme/**`
  in the Spring Security chain via a `WebSecurityCustomizer`. Only activates when
  Spring Security is present — the consumer does not touch its own `SecurityConfig`.
- **Context-path aware**: the CSS/JS URLs use `request.getContextPath()`, so it
  works with any `server.servlet.context-path`.

## Compatibility

| Artifact                                   | Spring Boot | Servlet stack    | springdoc | Auto-config registration | Min. JVM |
|--------------------------------------------|-------------|------------------|-----------|--------------------------|----------|
| `swagger-dark-theme-spring-boot-starter`   | 3.0 – 4.x   | `jakarta.servlet`| 2.x       | `AutoConfiguration.imports` | Java 21 |
| `swagger-dark-theme-spring-boot2-starter`  | 2.x         | `javax.servlet`  | 1.x       | `spring.factories`       | Java 8   |

Notes:

- Both artifacts require **springdoc-openapi `webmvc`-ui** (Spring MVC; WebFlux is
  not supported). The auto-configuration only activates when springdoc is on the
  classpath.
- On the legacy artifact, the security helper relies on `WebSecurityCustomizer`,
  which only exists from **Spring Security 5.4+ (Spring Boot 2.4+)**. On Spring
  Boot 2.2 / 2.3 it stays inactive and you must permit `/swagger-ui-theme/**` in
  your own security config (e.g. `web.ignoring().antMatchers("/swagger-ui-theme/**")`).

## Project layout

This is a Maven multi-module reactor; each module has its own Spring Boot parent:

```
pom.xml             aggregator (packaging=pom, not published)
starter/            jakarta build — Spring Boot 3/4
starter-legacy/     javax build   — Spring Boot 2.x
```

## Build / publish

The full reactor must be built with **JDK 21** (the `jakarta` module targets Java
21; the legacy module is cross-compiled to Java 8 via `--release`):

```bash
./mvnw clean install            # build & install both modules to ~/.m2
```

To build only the legacy module (works on a JDK 8 toolchain):

```bash
./mvnw -pl starter-legacy clean install
```

The `dev.tiagocarvalho` namespace maps to the `tiagocarvalho.dev` domain, which
allows verifying it on Maven Central (via a DNS TXT record) should you want to
publish the artifacts publicly.

## Customization

The theme is plain CSS in `starter/src/main/resources/static/swagger-ui-theme/theme.css`
(and the matching copy under `starter-legacy/...`). Adjust colors/shades there and
release a new version of the artifact.

## Repository governance (public repo prep)

This repository includes:

- Issue templates (`.github/ISSUE_TEMPLATE/*`)
- Discussion templates (`.github/DISCUSSION_TEMPLATE/*`)
- Pull request template (`.github/pull_request_template.md`)
- Code owners (`.github/CODEOWNERS`) with `@jinkijack` as required reviewer

To fully enforce branch rules in GitHub, configure branch protection (or a ruleset)
for your default branch with these options:

1. Require a pull request before merging
2. Require approvals (minimum 1) and require review from Code Owners
3. Restrict who can push directly to the protected branch to `@jinkijack` only
4. Block force pushes and branch deletions
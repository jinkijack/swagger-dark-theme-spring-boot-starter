# Swagger Dark Theme — Spring Boot Starter

Adds a **dark theme** and a **toggle button** (🌙/☀️) to the springdoc-openapi
Swagger UI via auto-configuration. No code required in the consuming project.

## Usage

Add the dependency to your API's `pom.xml`:

```xml
<dependency>
    <groupId>dev.tiagocarvalho</groupId>
    <artifactId>swagger-dark-theme-spring-boot-starter</artifactId>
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

## Requirements

- Spring Boot 3+/4 (`AutoConfiguration.imports` mechanism)
- springdoc-openapi **webmvc**-ui (Spring MVC; WebFlux is not supported)

## Build / publish

```bash
./mvnw clean install   # install to the local ~/.m2
```

The `dev.tiagocarvalho` namespace maps to the `tiagocarvalho.dev` domain, which
allows verifying it on Maven Central (via a DNS TXT record) should you want to
publish the artifact publicly.

## Customization

The theme is plain CSS in `src/main/resources/static/swagger-ui-theme/theme.css`.
Adjust colors/shades there and release a new version of the artifact.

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
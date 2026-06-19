# Security Policy

## Supported versions

| Artifact | Branch line | Supported |
|----------|-------------|-----------|
| `swagger-dark-theme-spring-boot-starter` (Spring Boot 3/4) | latest minor | ✅ |
| `swagger-dark-theme-spring-boot2-starter` (Spring Boot 2.x) | latest minor | ✅ |

Only the latest released version of each line receives security fixes.

## Reporting a vulnerability

**Please do not report security vulnerabilities through public GitHub issues,
discussions, or pull requests.**

Instead, use **GitHub's private vulnerability reporting**:

1. Go to the repository's **Security** tab → **Report a vulnerability**.
2. Provide a description, affected version(s), and reproduction steps if possible.

If you cannot use that channel, contact the maintainer privately via the email on
their GitHub profile (`@jinkijack`).

You can expect an initial acknowledgement within a few business days. Please give us
a reasonable window to release a fix before any public disclosure.

## Scope

This library injects CSS/JS into the Swagger UI page and exposes static resources
under `/swagger-ui-theme/**`. Reports about XSS, resource exposure, or security
misconfiguration in that surface are especially relevant.
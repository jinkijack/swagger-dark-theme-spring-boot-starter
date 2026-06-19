# Publishing Guide — Maven Central & Open Source Setup

This guide is split into three clearly separated blocks so you always know **who
does what and when**:

- **Block A — Actions on `central.sonatype.com` (and your machine).** Only you can
  do these; they cannot be automated in the repo.
- **Block B — Changes that can be done in code right now.** No dependency on Block A;
  safe to commit immediately.
- **Block C — Code/config that only works *after* Block A is done.** These steps wire
  in the credentials/keys produced by Block A and perform the actual deploy.

Reading order: do **B** now (scaffolding) → do **A** (accounts, namespace, key) →
do **C** (wire credentials and release).

Artifacts being published (same `groupId` `dev.tiagocarvalho`):

| Artifact | Spring Boot | Stack |
|---|---|---|
| `swagger-dark-theme-spring-boot-starter` | 3 / 4 | `jakarta` |
| `swagger-dark-theme-spring-boot2-starter` | 2.x | `javax` |

The aggregator `swagger-dark-theme-build` is a build reactor only and is **not**
published.

---

## Block A — What YOU must do (cannot be done in the repo)

### A1. On `central.sonatype.com` (the Central Portal)

> The legacy OSSRH / `oss.sonatype.org` was retired in 2025. Use the Central Portal.

1. **Create an account / sign in** at <https://central.sonatype.com> (you can log in
   with GitHub).
2. **Register the namespace** `dev.tiagocarvalho`:
   - Go to *Account → Namespaces → Add Namespace* and enter `dev.tiagocarvalho`.
   - The Portal will show a **verification code**.
3. **Verify domain ownership via DNS** (because the namespace maps to your domain
   `tiagocarvalho.dev`):
   - Add a **TXT record** to the `tiagocarvalho.dev` DNS zone with the verification
     code as its value (host `@` / root).
   - Back on the Portal, click **Verify**. Propagation can take minutes to hours.
   - Check propagation with: `dig +short TXT tiagocarvalho.dev`
4. **Generate a publishing token** (*Account → Generate User Token*). You get a
   **username** and **password** pair. Treat it like a secret — you'll paste it into
   `settings.xml` (local) and/or GitHub Actions secrets (CI) in **Block C**.

### A2. On your machine — GPG signing key

Maven Central requires every artifact to be GPG-signed.

1. Generate a key (RSA 4096 recommended):
   ```bash
   gpg --full-generate-key
   ```
2. Find the key id:
   ```bash
   gpg --list-secret-keys --keyid-format long
   # look for the long id after "sec   rsa4096/XXXXXXXXXXXXXXXX"
   ```
3. Publish the **public** key to a keyserver (Central validates signatures against it):
   ```bash
   gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
   ```
4. Keep the **passphrase** safe — you'll need it in Block C.
5. For CI, export the private key (Block C explains where to put it):
   ```bash
   gpg --armor --export-secret-keys <KEY_ID> > private-key.asc
   ```
   ⚠️ Never commit `private-key.asc`. Delete it after copying into a secret.

### A3. On GitHub (repository settings)

These are repo-admin actions, not code:

1. **Make the repo public** (Settings → General → Danger Zone → Change visibility),
   once you're ready.
2. **Branch protection / ruleset** on `main` (Settings → Branches):
   - Require a pull request before merging.
   - Require ≥1 approval and review from Code Owners.
   - Restrict direct pushes to `@jinkijack`.
   - Block force pushes and branch deletions.
3. **Enable Discussions** (Settings → General → Features) — the repo already ships
   discussion templates.
4. **Add Actions secrets** (Settings → Secrets and variables → Actions) — these are
   *consumed* by the release workflow added in Block B, but the values come from
   Block A, so set them in **Block C**:
   - `CENTRAL_TOKEN_USERNAME`, `CENTRAL_TOKEN_PASSWORD` (from A1.4)
   - `GPG_PRIVATE_KEY` (contents of `private-key.asc` from A2.5)
   - `GPG_PASSPHRASE` (from A2.4)
   - `RELEASE_TOKEN` *(optional)* — a fine-grained PAT (`contents: write` +
     `pull-requests: write`) so the `Release` workflow can push the release commit/tag
     to the protected `main`. If you instead allow `github-actions[bot]` to bypass
     branch protection on `main`, you can skip this.

---

## Block B — Changes that can be done in code NOW

> ✅ **Already implemented in this repo.** The plugins, hygiene files, CI/CD
> workflows, Dependabot and the GitFlow setup ([`docs/GITFLOW.md`](docs/GITFLOW.md))
> are committed. The section below documents what was added; nothing here requires
> Block A. The actual signed deploy still needs Block A + C.

These are safe to commit before you have any account/key. They make the build
**ready** to publish; the actual signed deploy still needs Block A + C.

> Because the two modules have **different Spring Boot parents**, they do not inherit
> from the aggregator. So the per-artifact plugins (`source`, `javadoc`, `gpg`) must
> be added to **both** `starter/pom.xml` and `starter-legacy/pom.xml`. The
> reactor-level publishing plugin goes in the **aggregator** `pom.xml`.

### B1. Per-module plugins — add to BOTH `starter/pom.xml` and `starter-legacy/pom.xml`

Add a `<build>` section (if a module doesn't have one yet) and a `release` profile.
Keeping `gpg`/`javadoc` inside a profile avoids signing on every local build.

```xml
<build>
    <plugins>
        <!-- -sources.jar (required by Central) -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-source-plugin</artifactId>
            <version>3.3.1</version>
            <executions>
                <execution>
                    <id>attach-sources</id>
                    <goals><goal>jar-no-fork</goal></goals>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>

<profiles>
    <profile>
        <id>release</id>
        <build>
            <plugins>
                <!-- -javadoc.jar (required by Central) -->
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-javadoc-plugin</artifactId>
                    <version>3.11.2</version>
                    <executions>
                        <execution>
                            <id>attach-javadocs</id>
                            <goals><goal>jar</goal></goals>
                        </execution>
                    </executions>
                </plugin>
                <!-- GPG signatures (.asc) for every artifact -->
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-gpg-plugin</artifactId>
                    <version>3.2.7</version>
                    <executions>
                        <execution>
                            <id>sign-artifacts</id>
                            <phase>verify</phase>
                            <goals><goal>sign</goal></goals>
                        </execution>
                    </executions>
                </plugin>
            </plugins>
        </build>
    </profile>
</profiles>
```

> Versions above are known-good as of 2025; bump to the latest when you add them.

### B2. Reactor publishing plugin — add to the aggregator `pom.xml`

```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.sonatype.central</groupId>
            <artifactId>central-publishing-maven-plugin</artifactId>
            <version>0.7.0</version>
            <extensions>true</extensions>
            <configuration>
                <publishingServerId>central</publishingServerId>
                <!-- false = upload to Portal, then publish manually from the UI
                     after you've reviewed the validation. Set true to auto-release. -->
                <autoPublish>false</autoPublish>
                <!-- Do not publish the aggregator pom itself.
                     Confirm this parameter name against the plugin version docs. -->
                <excludeArtifacts>
                    <artifact>
                        <groupId>dev.tiagocarvalho</groupId>
                        <artifactId>swagger-dark-theme-build</artifactId>
                    </artifact>
                </excludeArtifacts>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### B3. Hardening (aggregator `pom.xml`) — optional but recommended

```xml
<properties>
    <!-- Reproducible builds (Central best practice). Use your release date/commit. -->
    <project.build.outputTimestamp>2026-01-01T00:00:00Z</project.build.outputTimestamp>
</properties>
```

Optionally add `maven-enforcer-plugin` (require Java 21 for the reactor) so the build
fails fast on the wrong JDK instead of producing the cryptic "wrong version 52.0"
error.

### B4. Open-source hygiene files (pure docs, commit now)

- `CONTRIBUTING.md` — how to build (**JDK 21 for the full reactor**, JDK 8 ok for the
  legacy module alone), branch/PR flow, code style.
- `CODE_OF_CONDUCT.md` — Contributor Covenant.
- `SECURITY.md` — how to report a vulnerability (private channel).
- `CHANGELOG.md` — follow *Keep a Changelog* + Semantic Versioning.
- `.editorconfig` — consistent formatting.
- README badges — build status, Maven Central version, license.

### B5. CI workflows (commit now; secrets wired in Block C)

- `.github/workflows/build.yml` — on push/PR: `actions/setup-java` with **JDK 21**,
  then `./mvnw -B verify`. This also fixes your current inability to compile the
  `jakarta` module locally (this machine only has JDK 8/11).
- `.github/workflows/release.yml` — on tag `v*`: set up JDK 21, import the GPG key,
  run `./mvnw -B -Prelease deploy` with the Central token. The workflow references
  the secrets, but they are only populated in Block C.
- `.github/dependabot.yml` — weekly updates for `maven` and `github-actions`.

### B6. `.gitignore`

Make sure nothing sensitive can be committed:
```
private-key.asc
**/private-key.asc
```

---

## Block C — Steps that need Block A finished

These cannot work until the namespace is verified, the token exists, and the GPG key
is generated/published.

### C1. Local `~/.m2/settings.xml` (uses the token from A1.4)

```xml
<settings>
  <servers>
    <server>
      <id>central</id>
      <username>${env.CENTRAL_TOKEN_USERNAME}</username>
      <password>${env.CENTRAL_TOKEN_PASSWORD}</password>
    </server>
  </servers>
</settings>
```
(You can hardcode the values instead of `${env...}`, but prefer env vars / never commit this.)

### C2. First manual release from your machine

Requires: namespace **verified** (A1.3) + GPG key present (A2) + `settings.xml` (C1).

```bash
# Must run on JDK 21 (JAVA_HOME pointing to a 21 JDK)
export CENTRAL_TOKEN_USERNAME=... CENTRAL_TOKEN_PASSWORD=...
./mvnw -Prelease clean deploy -Dgpg.passphrase="<your passphrase>"
```

With `autoPublish=false`, this **uploads** a deployment to the Portal. Then:
- Go to <https://central.sonatype.com> → *Deployments*, review the validation
  (signatures, javadoc, sources, pom checks), and click **Publish**.
- After publishing, artifacts appear on Maven Central within ~15–30 min (search
  index can take a few hours).

### C3. Populate GitHub Actions secrets (enables `release.yml`)

In *Settings → Secrets and variables → Actions*, add the values produced in Block A:
- `CENTRAL_TOKEN_USERNAME`, `CENTRAL_TOKEN_PASSWORD` (A1.4)
- `GPG_PRIVATE_KEY` = full contents of `private-key.asc` (A2.5)
- `GPG_PASSPHRASE` (A2.4)

After this, cutting a release is just:
```bash
git tag v1.0.0 && git push origin v1.0.0
```
and `release.yml` builds, signs, and deploys automatically.

---

## Quick checklist for cutting a release

1. Update version in `starter/pom.xml`, `starter-legacy/pom.xml` (and aggregator).
2. Update `CHANGELOG.md`.
3. Commit + open PR + merge.
4. `git tag vX.Y.Z && git push origin vX.Y.Z` (CI) — or run C2 manually.
5. Verify on <https://central.sonatype.com> → *Deployments*, then Publish.
6. Confirm on <https://central.sonatype.com/artifact/dev.tiagocarvalho/swagger-dark-theme-spring-boot-starter>.

## Troubleshooting

- **`gpg: signing failed: Inappropriate ioctl for device`** → `export GPG_TTY=$(tty)`.
- **`401 Unauthorized` on deploy** → token wrong/expired, or `<id>` in `settings.xml`
  doesn't match `publishingServerId`.
- **Namespace not verified** → DNS TXT not propagated yet; re-check with `dig`.
- **`wrong version 52.0` during build** → you're on JDK 8/11; the `jakarta` module
  needs JDK 21.
- **Validation rejects the deployment** → usually a missing `-sources`/`-javadoc` jar
  or signature; confirm the `release` profile was active (`-Prelease`).
# iservport-plugin-api

Shared Java SPI for Iservport backend plugins, copied from
`iservport-root/helianto/src/main/scala/com/iservport/plugin` with the original
package names and signatures preserved.

## Contents

- `com.iservport.plugin`: adapter, credential, OAuth, recovery and usage ports,
  credential parsers, and synchronous workload tracing.
- `com.iservport.plugin.domain.api`: immutable requests, results and projections.
- `com.iservport.plugin.domain.enums`: shared lifecycle and outcome enums.
- `com.iservport.plugin.domain`: `CredentialMaterial`, `PluginFailure` and
  `PluginValues`, required by the contracts and DTO validation.
- `com.iservport.plugin.service`: the `UsageBillingOrderAuthorizer` and
  `UsageDocumentReader` integration ports.

Persistence entities, repositories, Spring services, provider adapters and
database migrations remain in `iservport-root`. Jackson and NetworkNT JSON
Schema Validator use the same versions as that project; no Scala or Spring
runtime is required by adapters. `spring-tx` is a provided dependency to preserve
the existing `UsageLedger` transaction annotation; ledger hosts supply Spring.

## Build

Requires JDK 17 or newer and sbt 1.10.0. Sources use the standard
`src/main/java` layout and compile for Java 17.

```sh
sbt clean compile test package doc
sbt publishLocal
```

## Use from GitHub Packages

Consumers use plain Maven coordinates, without a Scala version suffix. Add this
to the consuming project's `build.sbt`:

```scala
resolvers += "Iservport GitHub Packages" at
  "https://maven.pkg.github.com/iservport/iservport-plugin-api"

libraryDependencies += "com.iservport" % "iservport-plugin-api" % "0.1.0"

credentials += Credentials(
  "GitHub Package Registry",
  "maven.pkg.github.com",
  sys.env("GITHUB_USERNAME"),
  sys.env("GITHUB_PACKAGES_TOKEN")
)
```

Set `GITHUB_USERNAME` to the token owner's GitHub username and
`GITHUB_PACKAGES_TOKEN` to a personal access token (classic) with `read:packages`.
[GitHub requires authentication even for public Maven packages](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-apache-maven-registry).
Keep credentials in environment variables or local sbt settings, outside version
control.

## Publish

GitHub Packages publishing follows sibling projects. Set `PUBLISH_TOKEN` to a
personal access token (classic) with `write:packages`, then run `sbt publish`.
`GITHUB_TOKEN` is also supported when `PUBLISH_TOKEN` is unset, including for a
GitHub Actions job with `packages: write` permission. The token owner's username
comes from `GITHUB_ACTOR` or `GITHUB_USERNAME`, defaulting to `iservport`.
Each release uses a new version in `build.sbt`.

This is a copy of the SPI. Before adding this dependency to `iservport-root`,
remove the corresponding original classes there so each fully qualified class
has one owner on the classpath.

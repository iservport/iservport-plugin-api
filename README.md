# iservport-plugin-api

Shared Java SPI for Iservport backend plugins. Core contracts were extracted from
`iservport-root/helianto/src/main/scala/com/iservport/plugin` with the original
package names and signatures preserved. The additive banking extension is described below.

## Contents

- `com.iservport.plugin`: adapter, credential, OAuth, recovery and usage ports,
  credential parsers, and synchronous workload tracing.
- `com.iservport.plugin.domain.api`: immutable requests, results and projections.
- `com.iservport.plugin.domain.enums`: shared lifecycle and outcome enums.
- `com.iservport.plugin.domain`: `CredentialMaterial`, `PluginFailure` and
  `PluginValues`, required by the contracts and DTO validation.
- `com.iservport.plugin.bankcharge`: typed bank-charge preparation/execution contracts, optional capabilities and immutable records, available from version `0.2.0`.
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

libraryDependencies += "com.iservport" % "iservport-plugin-api" % "0.2.1"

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

`iservport-root` consumes the shared SPI dependency and has removed the original
copies, so each fully qualified class has one owner on the classpath.

## Typed bank-charge SPI (0.2.0)

Version `0.2.0` adds the `com.iservport.plugin.bankcharge` package. The existing
`0.1.0` contracts are unchanged. Existing consumers remain on `0.1.0` until
explicitly migrated; the new release does not change Finance execution wiring.

Package layout follows the existing SPI conventions:

```text
com.iservport.plugin.bankcharge
  BankChargePlugin / BankChargeCancellation / BankChargeRecovery / BankChargeDocuments
  domain.api       Java records and package-private validation
  domain.enums     capabilities, modes, species, statuses and submission disposition
```

The SPI interfaces stay at the package root; data contracts and semantic enums
have separate subpackages. One named type remains in each file.

`BankChargePlugin` extends `PluginAdapter` with local `capabilities`/`prepare`,
one-attempt `issue`, and read-only `query`. Optional `BankChargeCancellation`,
`BankChargeRecovery`, and `BankChargeDocuments` are implemented by the same installed
provider instance. Advertise their capabilities only where the connection supports
them. Implementation support grants no execution authority and is not a guarantee
that the bank accepts a particular request. The existing generic plugin interfaces
and their signatures are unchanged.

The preparation/execution sequence is:

1. Resolve a validated, nonsecret `BankConnectionSnapshot` and explicit
   `BankChargePreferences`. Providers validate their versioned scope codec locally;
   scope and handle strings are never arbitrary HTTP destinations or credential loaders.
2. Prepare a `BankChargeRequest` containing the original reference, exact `Money`,
   due date, immutable payer/address snapshots, and mandatory `DocumentSpecies`.
   Shared species are semantic values, not provider wire tokens; for example the
   future Sicredi mapping must explicitly translate `DUPLICATA_MERCANTIL` into its
   `DUPLICATA_MERCANTIL_INDICACAO` token. Reject unsupported species instead of defaulting.
   Hybrid/Pix is a resolved preference in preparation, independently of its future
   UI/settings persistence location.
3. `prepare` performs local validation/encoding only, without bank or vault I/O.
   Persist the request, preparation context and exact `PreparedBankCharge` together
   before bank dispatch. The provider payload contains no authentication secrets.
4. After current authorization and a durable mutation claim, construct
   `BankExecutionContext` from the current `PluginInvocation` and the original
   preparation/payload. Set `PluginInvocation.inputFingerprint` to
   `BankChargeRequest.fingerprint()`. Current subscription, account and credential
   validity remain separate live checks; the record is not bearer authority.
5. Call `requireService` against the installed adapter definition and
   `requirePrepared` or `requireHandle` before I/O. Providers verify live
   credential scope against the accepted connection and use the exact prepared
   payload. Never regenerate historical payloads or select today's settings on replay.
6. The host verifies reference, provider identifier, amount/currency, payer, dates
   and financial association before accepting observations or posting settlement.
   It alone schedules recovery, applies leases/claims, manages batch membership,
   and changes financial state. Recovery is read-only and cannot submit again.

Fingerprints use SHA-256 with length-framed UTF-8 components and explicit v1 domain
tags. Connection scope, format and schema version are bound exactly. Preparation
also binds the resolved mode; prepared work binds service, context, business input,
reference, payload codec and exact payload text. Handles bind provider identifiers
and document retrieval data to that prepared fingerprint. Constructors reject stale
digests, and factories calculate them. These are change detectors, not signatures:
anyone can recompute a hash, so they replace no authorization or persisted-work check.
Request money is canonicalized only for fingerprint comparison using exact numeric
value/currency; no amount is rounded or converted.

`BankSubmissionResult` describes command knowledge, separately from `BankChargeStatus`:

| Disposition | Meaning |
| --- | --- |
| `NOT_SENT` | Proven no mutation request was dispatched; carries no bank command/result/evidence. |
| `REJECTED` | Confirmed rejection of that command, not necessarily rejection of an existing charge. |
| `ACCEPTED` | Command acknowledged; cancellation may still be pending and no receipt is posted. |
| `UNKNOWN` | Submission/effect uncertain; query or review rather than blind replay. |

No disposition authorizes an automatic resend. An unclassified exception also is
not proof of `NOT_SENT`. Safe codes use a fixed provider vocabulary; raw error or
authentication bodies must not become codes or evidence. `BankChargeObservation`
retains incomplete/mismatched facts for review, without inventing identifiers or
amounts. Unknown payment adjustments remain null; they cannot imply nominal-only
payment. Private provider evidence belongs in protected backend audit storage,
not public responses/logs. Sensitive record diagnostics are redacted.

V1 bounds: nonsecret scope and handle data 64 KiB, prepared payload 1 MiB, private
evidence and documents 8 MiB. Text content bounds count UTF-8 bytes. Binary
documents clone their byte arrays; capability sets are immutable. Providers impose
their actual narrower limits. Prepared/handle envelopes currently support version 1;
their provider codec identifiers and scope schema versions remain explicit.

Each named type has its own Java source file. Tests use two synthetic providers
and no live bank, vault, database or network. No Finance entities, Spring services
or Sicredi wire models are included. Existing `connection.use` authorization may
be retained during a staged migration; granular operation grants require explicit
scope changes and acceptance. The new SPI does not bypass generic invocation
guards, implement an invoice lifecycle, or change batch orchestration.

## Operation configuration (0.3.0-SNAPSHOT)

`PluginOperationConfiguration` stores `{schema,schemaVersion,options}`. An installed adapter may
implement the optional `PluginOperationConfigurationSupport` to expose an operation descriptor
and validate values locally. `PluginOperationConfigurationDescriptor` carries draft-07 JSON Schema,
ordered declarative `uiSchema.fields` hints and `translations[locale][key]`. It is independent of
Formly, Finance persistence, instance configuration and credential schemas. Metadata grants no authority.

The initial UI vocabulary uses property, control (checkbox/select/text/number/textarea), labelKey,
helpKey and optionLabelPrefix. Configuration values are persisted separately from these descriptors.
The schema version describes the document format; the host's entity version still controls edits.

Bank adapters can override additive `BankChargePlugin.configurationPreparation` and
`configurationDocumentSpecies` methods. Preparation runs only in the host's authorized credential
callback and returns nonsecret existing SPI types; it never performs bank I/O. Unsupported adapters
retain their existing methods and reject this optional path. Hosts persist accepted configuration,
connection and prepared payload before dispatch and retain exact historical inputs on replay.

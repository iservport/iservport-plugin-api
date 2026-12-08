# Shared Java SPI

Use one named type per file and Java records for immutable data carriers. Keep
existing published interface signatures compatible. Numeric domain/reference IDs
use int/Integer; no Finance entities or persistence dependencies belong here.
Field annotations belong on separate lines. Never log credentials, private bank
payloads or personal data; redact diagnostics. Capability data is not authority.

Bank mutation contracts require one attempt, explicit submission certainty, and
host-owned durable claims/recovery/settlement. Tests use synthetic local fixtures.
Verify with sbt compile test package and forced Compile/doc generation.
Keep new contracts in a new local snapshot version; do not overwrite a release.

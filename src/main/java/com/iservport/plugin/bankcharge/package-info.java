/**
 * Typed bank-charge extension of the installed plugin SPI. Finance owns admission, durable claims,
 * authorization, association, recovery scheduling and settlement. Providers own local codecs,
 * authentication, one-attempt mutations and normalized observations. No Finance persistence types cross this boundary.
 * <p>Preparation and capability inspection are local. Persist the request, preparation context and exact prepared
 * payload atomically before bank I/O. Execution contexts and SHA-256 fingerprints are not bearer authority.
 * Revalidate current grants and credential bindings independently on every use. An accepted cancellation command
 * is not a cancelled charge; a paid observation is not a receipt. Uncertain mutations are query/review-only.
 * <p>Optional operation interfaces must be implemented by the same installed BankChargePlugin instance and
 * advertised only for supported connections. Capabilities never widen accepted grants. Existing connection.use
 * scope may be retained during migration; new granular operation grants require an explicit authorization migration.
 * Generic PluginAdapter invocation/recovery must not bypass durable banking orchestration.
 */
package com.iservport.plugin.bankcharge;

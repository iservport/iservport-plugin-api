package com.iservport.plugin.domain.enums;

/** Chosen from an installed adapter's trusted allowlist, never inferred from an uploaded document.
 * OWNER_OAUTH_REFRESH_TOKEN excludes platform OAuth client material, which is infrastructure-owned.
 * Authentication-free plugins simply omit the credential reference.
 */
public enum CredentialAuthenticationType { API_KEY, OWNER_OAUTH_REFRESH_TOKEN, SERVICE_ACCOUNT, BASIC_AUTH }

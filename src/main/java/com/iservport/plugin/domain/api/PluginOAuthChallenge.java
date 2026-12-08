package com.iservport.plugin.domain.api;

/** Public random state for a provider consent URL. No owner/session/credential metadata escapes. */
public record PluginOAuthChallenge(String state, int expiresInSeconds) {}

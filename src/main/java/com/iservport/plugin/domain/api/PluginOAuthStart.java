package com.iservport.plugin.domain.api;

/** Contains only the public provider consent URL and the expiry interval. */
public record PluginOAuthStart(String authorizationUrl, int expiresInSeconds) {}

package com.iservport.plugin.domain.api;

/** Backend-only consumed binding; provider services revalidate it around token exchange/rotation. */
@com.fasterxml.jackson.annotation.JsonIgnoreType
public record PluginOAuthBinding(String stateDigest, Integer instanceId, int credentialId, long generation, long instanceConfigurationVersion) {}

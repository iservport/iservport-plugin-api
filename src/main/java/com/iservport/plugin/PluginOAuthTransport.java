package com.iservport.plugin;

/** Exchange/revocation runs outside database transactions. Implementations never log codes/tokens. */
public interface PluginOAuthTransport {
    String exchange(String code, String redirectUri);
    boolean revoke(String refreshToken);
}

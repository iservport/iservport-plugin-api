package com.iservport.plugin;

import java.util.Set;
/** Infrastructure-owned secret source. Implementations may read a platform vault/config secret;
 * never use the owner credential vault payload as a platform OAuth client. */
public interface PluginOAuthClient {
    String clientId();
    String clientSecret();
    Set<String> redirectUris();
}

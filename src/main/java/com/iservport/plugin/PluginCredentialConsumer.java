package com.iservport.plugin;

import com.iservport.plugin.domain.api.PluginCredentialBinding;
import java.util.Optional;

/** Installed, trusted backend credential consumer.
 * binding derives a deployment-configured owner instance; subscription optionally derives an exact
 * subscriber binding from persisted workload records. Neither method trusts caller-supplied authority.
 * Current owner/subscriber grants and credential versions are revalidated by core and Crypto.
 * This port does not itself grant dispatch, quotas or billing authorization. */
public interface PluginCredentialConsumer {
    String consumerKey();
    String serviceKey();
    String operation();
    Optional<PluginCredentialBinding> binding(int entityId);
    String resource(String configuration);

    /** Optional subscription binding derived by trusted backend code from a persisted workload.
     * The reference is correlation, not authority: implementations must load and validate the job.
     * Existing deployment-bound owner consumers do not opt into subscriber credential access. */
    default Optional<Integer> subscription(int entityId, String workloadReference) {
        return Optional.empty();
    }
}

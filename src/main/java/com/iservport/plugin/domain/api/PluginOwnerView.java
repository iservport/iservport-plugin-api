package com.iservport.plugin.domain.api;

/** Owner-only administration projection. configuration must contain nonsecret settings only. */
@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.ALWAYS)
public record PluginOwnerView(int instanceId, String serviceKey, String label, String configuration,
        int schemaVersion, long configurationVersion, Integer credentialId, String lifecycle, boolean shared, long version,
        String managedKey, String imageUrl) {
    public PluginOwnerView(int id,String service,String label,String configuration,int schema,long configurationVersion,Integer credential,String lifecycle,boolean shared,long version,String managedKey) {
        this(id,service,label,configuration,schema,configurationVersion,credential,lifecycle,shared,version,managedKey,null);
    }
    public PluginOwnerView(int id,String service,String label,String configuration,int schema,long configurationVersion,Integer credential,String lifecycle,boolean shared,long version) {
        this(id,service,label,configuration,schema,configurationVersion,credential,lifecycle,shared,version,null,null);
    }
}

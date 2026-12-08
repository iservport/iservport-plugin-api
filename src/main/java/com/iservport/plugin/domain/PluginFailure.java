package com.iservport.plugin.domain;

import com.iservport.plugin.domain.enums.PluginStatus;

/** Core service rejection; transport layers map status without exposing persistence exceptions. */
public final class PluginFailure extends RuntimeException {
    private final PluginStatus status;
    public PluginFailure(PluginStatus status, String code) { super(code); this.status = status; }
    public PluginStatus getStatus() { return status; }
}

package com.iservport.plugin.domain.enums;

/** Independent of operation outcome: deferred/disputed entries require a durable decision before closing. */
public enum ReconciliationState { PENDING, MATCHED, ACCEPTED, DISPUTED, DEFERRED }

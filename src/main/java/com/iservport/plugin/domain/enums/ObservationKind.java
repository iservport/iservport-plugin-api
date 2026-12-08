package com.iservport.plugin.domain.enums;

/** Balances are control evidence, never consumption. Adjustments retain their own classification. */
public enum ObservationKind { CONSUMPTION, BALANCE, TOP_UP, CREDIT, FEE, EXPIRY, ADJUSTMENT }

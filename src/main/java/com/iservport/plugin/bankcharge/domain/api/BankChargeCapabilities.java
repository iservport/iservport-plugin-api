package com.iservport.plugin.bankcharge.domain.api;

import com.iservport.plugin.bankcharge.domain.enums.BankChargeCapability;
import com.iservport.plugin.bankcharge.domain.enums.BankChargeMode;
import com.iservport.plugin.bankcharge.domain.enums.DocumentSpecies;
import java.util.Set;

/** Local support description. Nonempty modes/species are explicit; collections are immutable. */
public record BankChargeCapabilities(Set<BankChargeCapability> optionalOperations,
        Set<BankChargeMode> modes, Set<DocumentSpecies> documentSpecies) {
    public BankChargeCapabilities {
        optionalOperations = Set.copyOf(optionalOperations);
        modes = Set.copyOf(modes);
        documentSpecies = Set.copyOf(documentSpecies);
        if (modes.isEmpty() || documentSpecies.isEmpty()) throw BankChargeValues.invalid();
    }
}

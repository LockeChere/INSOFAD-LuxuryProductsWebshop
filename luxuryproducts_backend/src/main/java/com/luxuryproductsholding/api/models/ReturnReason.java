package com.luxuryproductsholding.api.models;

/**
 * Enum voor vooraf gedefinieerde retourredenen
 * Deze redenen worden gebruikt in de frontend en moeten consistent zijn met de backend
 */
public enum ReturnReason {
    DAMAGED_ON_ARRIVAL("Product beschadigd ontvangen bij levering"),
    WRONG_ITEM("Verkeerd product ontvangen"),
    QUALITY_ISSUE("Kwaliteitsprobleem met het product"),
    SIZE_NOT_FITTING("Maat past niet"),
    COLOR_NOT_MATCHING("Kleur komt niet overeen met de website"),
    DEFECTIVE_PRODUCT("Product is defect"),
    NOT_AS_DESCRIBED("Product komt niet overeen met de beschrijving"),
    OTHER("Andere reden");

    private final String description;

    ReturnReason(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Controleert of een gegeven reden overeenkomt met een vooraf gedefinieerde reden
     * @param reason De te controleren reden
     * @return true als de reden overeenkomt met een vooraf gedefinieerde reden
     */
    public static boolean isValidPredefinedReason(String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            return false;
        }
        
        // Check if it's an enum value
        try {
            ReturnReason.valueOf(reason.trim());
            return true;
        } catch (IllegalArgumentException e) {
            // Not an enum value, check if it's a description
            for (ReturnReason predefinedReason : values()) {
                if (predefinedReason.getDescription().equalsIgnoreCase(reason.trim())) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * Haalt de ReturnReason enum waarde op basis van de beschrijving of enum naam
     * @param reason De reden (beschrijving of enum naam)
     * @return De ReturnReason enum waarde, of null als deze niet gevonden wordt
     */
    public static ReturnReason fromString(String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            return null;
        }
        
        // Try to get enum value directly
        try {
            return ReturnReason.valueOf(reason.trim());
        } catch (IllegalArgumentException e) {
            // Not an enum value, try to find by description
            for (ReturnReason predefinedReason : values()) {
                if (predefinedReason.getDescription().equalsIgnoreCase(reason.trim())) {
                    return predefinedReason;
                }
            }
            return null;
        }
    }
} 
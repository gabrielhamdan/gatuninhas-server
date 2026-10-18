package org.gatuninhas.api.model;

public enum ConditionType {
    DISEASE("doença crônica"),
    SPECIAL_CONDITION("condição especial");
    
    public final String DESCRIPTION;
	
	ConditionType(String description) {
        DESCRIPTION = description;
    }
    
}

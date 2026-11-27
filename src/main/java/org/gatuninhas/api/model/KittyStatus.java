package org.gatuninhas.api.model;

import java.util.Set;

public enum KittyStatus {

	QUARANTINE,
    UNDER_TREATMENT,
    FOR_ADOPTION,
    ADOPTED,
    MISSING,
    DECEASED;
	
	public static final Set<KittyStatus> INACTIVE = Set.of(ADOPTED, DECEASED, MISSING);
	
}

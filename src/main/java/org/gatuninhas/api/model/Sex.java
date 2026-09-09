package org.gatuninhas.api.model;

public enum Sex {
	
	MALE("masculino"),
	FEMALE("feminino"),
	INTERSEX("intersexo");
	
	public final String DESCRIPTION;
	
	Sex(String description) {
        DESCRIPTION = description;
    }

}

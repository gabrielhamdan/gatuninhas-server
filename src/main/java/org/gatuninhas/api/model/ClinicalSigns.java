package org.gatuninhas.api.model;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class ClinicalSigns {

    private boolean respiratory;
    private boolean ocular;
    private boolean vomiting;
    private boolean diarrhea;

}
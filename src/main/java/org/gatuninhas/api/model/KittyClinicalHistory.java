package org.gatuninhas.api.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "kitty_clinical_histories")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public class KittyClinicalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kitty_id", nullable = false, unique = true)
    private Kitty kitty;

    @Embedded
    private ClinicalSigns clinicalSigns = new ClinicalSigns();

    @OneToMany(mappedBy = "clinicalHistory",
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MedicalTreatment> medicalTreatments = new ArrayList<>();

    @OneToMany(mappedBy = "clinicalHistory",
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MedicalCondition> medicalConditions = new ArrayList<>();

    @OneToMany(mappedBy = "clinicalHistory",
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MedicalTest> medicalTests = new ArrayList<>();
    
    @OneToMany(mappedBy = "clinicalHistory",
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MedicalPrescription> medicalPrescriptions = new ArrayList<>();
    
}
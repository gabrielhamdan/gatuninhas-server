package org.gatuninhas.api.service;

import java.time.LocalDate;
import java.util.UUID;

import org.gatuninhas.api.dto.CreateMedicalPrescriptionRequest;
import org.gatuninhas.api.dto.MedicalPrescriptionDetailRequest;
import org.gatuninhas.api.dto.MedicalPrescriptionDetailResponse;
import org.gatuninhas.api.model.MedicalPrescription;
import org.gatuninhas.api.model.MedicationRegimen;
import org.gatuninhas.api.repository.KittyClinicalHistoryRepository;
import org.gatuninhas.api.repository.KittyRepository;
import org.gatuninhas.api.repository.MedicalPrescriptionRepository;
import org.gatuninhas.api.repository.MedicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicalPrescriptionService {

    private final KittyClinicalHistoryRepository kittyClinicalHistoryRepository;
    
    private final MedicationRepository medicationRepository;
    
    private final MedicalPrescriptionRepository medicalPrescriptionRepository;
    
    private final KittyRepository kittyRepository;

    @Transactional
    public MedicalPrescriptionDetailResponse create(CreateMedicalPrescriptionRequest request) {
        var history = kittyClinicalHistoryRepository.findById(request.historyId()).orElseThrow(EntityNotFoundException::new);
        var medication = medicationRepository.findById(request.medicationId()).orElseThrow(EntityNotFoundException::new);

        var prescription = MedicalPrescription.builder()
                .clinicalHistory(history)
                .medication(medication)
                .regimen(request.regimen())
                .startDate(request.startDate())
                .endDate(endDateFor(request.regimen(), request.endDate()))
                .dose(request.dose())
                .frequency(request.frequency())
                .batch(request.batch())
                .build();

        kittyRepository.touch(history.getKitty().getId());
        return MedicalPrescriptionDetailResponse.of(medicalPrescriptionRepository.save(prescription));
    }

    @Transactional
    public MedicalPrescriptionDetailResponse update(MedicalPrescriptionDetailRequest request) {
        var prescription = medicalPrescriptionRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);
        var medication = medicationRepository.findById(request.medicationId()).orElseThrow(EntityNotFoundException::new);

        prescription.setMedication(medication);
        prescription.setRegimen(request.regimen());
        prescription.setStartDate(request.startDate());
        prescription.setEndDate(endDateFor(request.regimen(), request.endDate()));
        prescription.setDose(request.dose());
        prescription.setFrequency(request.frequency());
        prescription.setBatch(request.batch());

        kittyRepository.touch(prescription.getClinicalHistory().getKitty().getId());
        return MedicalPrescriptionDetailResponse.of(medicalPrescriptionRepository.save(prescription));
    }

    @Transactional
    public void delete(UUID id) {
        var prescription = medicalPrescriptionRepository.findById(id).orElseThrow(EntityNotFoundException::new);

        kittyRepository.touch(prescription.getClinicalHistory().getKitty().getId());
        medicalPrescriptionRepository.delete(prescription);
    }

    private LocalDate endDateFor(MedicationRegimen regimen, LocalDate endDate) {
        return regimen == MedicationRegimen.PERIOD ? endDate : null;
    }
}

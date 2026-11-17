package org.gatuninhas.api.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.BoosterCandidateResponse;
import org.gatuninhas.api.dto.CreateMedicalPrescriptionRequest;
import org.gatuninhas.api.dto.MedicalPrescriptionDetailRequest;
import org.gatuninhas.api.dto.MedicalPrescriptionDetailResponse;
import org.gatuninhas.api.dto.PendingBoosterResponse;
import org.gatuninhas.api.exception.ApiErrorException;
import org.gatuninhas.api.model.KittyStatus;
import org.gatuninhas.api.model.MedicalPrescription;
import org.gatuninhas.api.model.MedicationRegimen;
import org.gatuninhas.api.repository.KittyClinicalHistoryRepository;
import org.gatuninhas.api.repository.KittyRepository;
import org.gatuninhas.api.repository.MedicalPrescriptionRepository;
import org.gatuninhas.api.repository.MedicationRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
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
    
    private static final Set<KittyStatus> INACTIVE_STATUSES = Set.of(KittyStatus.ADOPTED, KittyStatus.DECEASED, KittyStatus.MISSING);

    @Transactional
    public MedicalPrescriptionDetailResponse create(CreateMedicalPrescriptionRequest request) {
        var history = kittyClinicalHistoryRepository.findById(request.historyId()).orElseThrow(EntityNotFoundException::new);
        var medication = medicationRepository.findById(request.medicationId()).orElseThrow(EntityNotFoundException::new);
        var previous = resolvePrevious(request.previousPrescriptionId(), history.getId(), null);

        var prescription = MedicalPrescription.builder()
                .clinicalHistory(history)
                .medication(medication)
                .regimen(request.regimen())
                .startDate(request.startDate())
                .endDate(endDateFor(request.regimen(), request.endDate()))
                .boosterDate(request.boosterDate())
                .dose(request.dose())
                .frequency(request.frequency())
                .batch(request.batch())
                .previousPrescription(previous)
                .build();

        kittyRepository.touch(history.getKitty().getId());
        return MedicalPrescriptionDetailResponse.of(medicalPrescriptionRepository.save(prescription));
    }
  
    @Transactional
    public MedicalPrescriptionDetailResponse update(MedicalPrescriptionDetailRequest request) {
        var prescription = medicalPrescriptionRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);
        var medication = medicationRepository.findById(request.medicationId()).orElseThrow(EntityNotFoundException::new);
        var previous = resolvePrevious(request.previousPrescriptionId(), prescription.getClinicalHistory().getId(), prescription.getId());

        prescription.setMedication(medication);
        prescription.setRegimen(request.regimen());
        prescription.setStartDate(request.startDate());
        prescription.setEndDate(endDateFor(request.regimen(), request.endDate()));
        prescription.setBoosterDate(request.boosterDate());
        prescription.setDose(request.dose());
        prescription.setFrequency(request.frequency());
        prescription.setBatch(request.batch());
        prescription.setPreviousPrescription(previous);

        kittyRepository.touch(prescription.getClinicalHistory().getKitty().getId());
        return MedicalPrescriptionDetailResponse.of(medicalPrescriptionRepository.save(prescription));
    }

    @Transactional
    public void delete(UUID id) {
        var prescription = medicalPrescriptionRepository.findById(id).orElseThrow(EntityNotFoundException::new);

        kittyRepository.touch(prescription.getClinicalHistory().getKitty().getId());
        medicalPrescriptionRepository.delete(prescription);
    }
    
    @Transactional(readOnly = true)
    public List<BoosterCandidateResponse> findBoosterCandidates(UUID historyId, UUID editingId) {
    	return medicalPrescriptionRepository.findBoosterCandidates(historyId, editingId).stream()
    	        .map(BoosterCandidateResponse::of)
    	        .toList();
    }
    
    @Transactional(readOnly = true)
    public ApiPaginationDto<PendingBoosterResponse> findOverdueBoosters(Pageable pageable) {
        var page = medicalPrescriptionRepository.findOverdueBoosters(LocalDate.now(), INACTIVE_STATUSES, pageable);

        return new ApiPaginationDto<>(page, PendingBoosterResponse::of);
    }

    private LocalDate endDateFor(MedicationRegimen regimen, LocalDate endDate) {
        return regimen == MedicationRegimen.PERIOD ? endDate : null;
    }
    
    private MedicalPrescription resolvePrevious(UUID previousId, UUID historyId, UUID currentId) {
        if (previousId == null)
            return null;
        
        if (previousId.equals(currentId))
            throw new ApiErrorException(HttpStatus.BAD_REQUEST, "Uma prescrição não pode ser o reforço dela mesma");

        var previous = medicalPrescriptionRepository.findById(previousId).orElseThrow(EntityNotFoundException::new);

        if (!previous.getClinicalHistory().getId().equals(historyId))
            throw new ApiErrorException(HttpStatus.BAD_REQUEST, "A prescrição informada pertence a outro histórico");

        if (previous.getBoosterDate() == null)
            throw new ApiErrorException(HttpStatus.BAD_REQUEST, "A prescrição informada não tem reforço previsto");

        boolean alreadyClosed = currentId == null
                ? medicalPrescriptionRepository.existsByPreviousPrescriptionId(previousId)
                : medicalPrescriptionRepository.existsByPreviousPrescriptionIdAndIdNot(previousId, currentId);

        if (alreadyClosed)
            throw new ApiErrorException(HttpStatus.CONFLICT, "O reforço desta prescrição já foi registrado");

        return previous;
    }
    
}

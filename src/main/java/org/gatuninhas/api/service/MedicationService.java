package org.gatuninhas.api.service;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.CreateMedicationRequest;
import org.gatuninhas.api.dto.MedicationDetailRequest;
import org.gatuninhas.api.dto.MedicationDetailResponse;
import org.gatuninhas.api.model.Medication;
import org.gatuninhas.api.repository.MedicalPrescriptionRepository;
import org.gatuninhas.api.repository.MedicationRepository;
import org.gatuninhas.api.repository.MedicationTypeRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicationService {

    private final MedicationRepository medicationRepository;
    private final MedicationTypeRepository medicationTypeRepository;
    private final MedicalPrescriptionRepository medicalPrescriptionRepository;

    @Transactional(readOnly = true)
    public ApiPaginationDto<MedicationDetailResponse> findAll(Pageable pageable) {
        var medications = medicationRepository.findAll(pageable);

        return new ApiPaginationDto<>(medications, MedicationDetailResponse::new);
    }

    @Transactional(readOnly = true)
    public MedicationDetailResponse findById(UUID id) {
        return MedicationDetailResponse.of(medicationRepository.findById(id).orElseThrow(EntityNotFoundException::new));
    }

    @Transactional
    public MedicationDetailResponse create(CreateMedicationRequest request) {
        var type = medicationTypeRepository.findById(request.typeId()).orElseThrow(EntityNotFoundException::new);

        if (medicationRepository.existsByNameIgnoreCaseAndLaboratoryIgnoreCase(request.name(), request.laboratory()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma medicação com este nome e laboratório");

        var medication = Medication.builder()
                .name(request.name())
                .laboratory(request.laboratory())
                .type(type)
                .build();

        return MedicationDetailResponse.of(medicationRepository.save(medication));
    }

    @Transactional
    public MedicationDetailResponse update(MedicationDetailRequest request) {
        var medication = medicationRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);
        var type = medicationTypeRepository.findById(request.typeId()).orElseThrow(EntityNotFoundException::new);

        if (medicationRepository.existsByNameIgnoreCaseAndLaboratoryIgnoreCaseAndIdNot(request.name(), request.laboratory(), request.id()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma medicação com este nome e laboratório");

        medication.setName(request.name());
        medication.setLaboratory(request.laboratory());
        medication.setType(type);

        return MedicationDetailResponse.of(medicationRepository.save(medication));
    }

    @Transactional
    public void delete(UUID id) {
        var medication = medicationRepository.findById(id).orElseThrow(EntityNotFoundException::new);

        if (medicalPrescriptionRepository.existsByMedicationId(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Medicação em uso, não pode ser excluída");

        medicationRepository.delete(medication);
    }
}

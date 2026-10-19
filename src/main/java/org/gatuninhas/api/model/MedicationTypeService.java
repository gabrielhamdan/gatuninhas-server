package org.gatuninhas.api.model;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.CreateMedicationTypeRequest;
import org.gatuninhas.api.dto.MedicationTypeDetailRequest;
import org.gatuninhas.api.dto.MedicationTypeDetailResponse;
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
public class MedicationTypeService {

    private final MedicationTypeRepository medicationTypeRepository;
    private final MedicationRepository medicationRepository;

    @Transactional(readOnly = true)
    public ApiPaginationDto<MedicationTypeDetailResponse> findAll(Pageable pageable) {
    	var types = medicationTypeRepository.findAll(pageable);
    	
        return new ApiPaginationDto<>(types, MedicationTypeDetailResponse::new);
    }

    @Transactional(readOnly = true)
    public MedicationTypeDetailResponse findById(UUID id) {
        return MedicationTypeDetailResponse.of(medicationTypeRepository.findById(id).orElseThrow(EntityNotFoundException::new));
    }

    @Transactional
    public MedicationTypeDetailResponse create(CreateMedicationTypeRequest request) {
        if (medicationTypeRepository.existsByNameIgnoreCase(request.name()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um tipo de medicação com este nome");

        var type = new MedicationType();
        type.setName(request.name());

        return MedicationTypeDetailResponse.of(medicationTypeRepository.save(type));
    }

    @Transactional
    public MedicationTypeDetailResponse update(MedicationTypeDetailRequest request) {
        var type = medicationTypeRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);

        if (medicationTypeRepository.existsByNameIgnoreCaseAndIdNot(request.name(), request.id()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um tipo de medicação com este nome");

        type.setName(request.name());

        return MedicationTypeDetailResponse.of(medicationTypeRepository.save(type));
    }

    @Transactional
    public void delete(UUID id) {
        var type = medicationTypeRepository.findById(id).orElseThrow(EntityNotFoundException::new);

        if (medicationRepository.existsByTypeId(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tipo de medicação em uso, não pode ser excluído");

        medicationTypeRepository.delete(type);
    }
}

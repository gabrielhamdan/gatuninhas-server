package org.gatuninhas.api.service;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.CreateTestTypeRequest;
import org.gatuninhas.api.dto.TestTypeDetailRequest;
import org.gatuninhas.api.dto.TestTypeDetailResponse;
import org.gatuninhas.api.model.TestType;
import org.gatuninhas.api.repository.MedicalTestRepository;
import org.gatuninhas.api.repository.TestTypeRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TestTypeService {

    private final TestTypeRepository testTypeRepository;
    private final MedicalTestRepository medicalTestRepository;

    @Transactional(readOnly = true)
    public ApiPaginationDto<TestTypeDetailResponse> findAll(Pageable pageable) {
    	var types = testTypeRepository.findAll(pageable);
    	
        return new ApiPaginationDto<>(types, TestTypeDetailResponse::new);
    }

    @Transactional
    public TestTypeDetailResponse create(CreateTestTypeRequest request) {
        if (testTypeRepository.existsByNameIgnoreCase(request.name()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um tipo de exame com este nome");

        var testType = new TestType();
        testType.setName(request.name());

        return TestTypeDetailResponse.of(testTypeRepository.save(testType));
    }

    @Transactional
    public TestTypeDetailResponse update(TestTypeDetailRequest request) {
        var testType = testTypeRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);

        if (testTypeRepository.existsByNameIgnoreCaseAndIdNot(request.name(), request.id()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um tipo de exame com este nome");

        testType.setName(request.name());

        return TestTypeDetailResponse.of(testTypeRepository.save(testType));
    }

    @Transactional
    public void delete(UUID id) {
        var testType = testTypeRepository.findById(id).orElseThrow(EntityNotFoundException::new);

        if (medicalTestRepository.existsByTestTypeId(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tipo de exame em uso, não pode ser excluído");

        testTypeRepository.delete(testType);
    }
}

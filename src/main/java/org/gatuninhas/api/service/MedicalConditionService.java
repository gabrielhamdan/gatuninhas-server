package org.gatuninhas.api.service;

import java.util.UUID;

import org.gatuninhas.api.dto.CreateMedicalConditionRequest;
import org.gatuninhas.api.dto.MedicalConditionDetailRequest;
import org.gatuninhas.api.dto.MedicalConditionDetailResponse;
import org.gatuninhas.api.model.MedicalCondition;
import org.gatuninhas.api.repository.KittyClinicalHistoryRepository;
import org.gatuninhas.api.repository.KittyRepository;
import org.gatuninhas.api.repository.MedicalConditionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicalConditionService {

    private final KittyClinicalHistoryRepository kittyClinicalHistoryRepository;
    
    private final MedicalConditionRepository medicalConditionRepository;
    
    private final KittyRepository kittyRepository;

    @Transactional
    public MedicalConditionDetailResponse create(CreateMedicalConditionRequest request) {
        var history = kittyClinicalHistoryRepository.findById(request.historyId()).orElseThrow(EntityNotFoundException::new);

        var condition = MedicalCondition.builder()
                .clinicalHistory(history)
                .name(request.name())
                .description(request.description())
                .type(request.type())
                .build();

        kittyRepository.touch(history.getKitty().getId());
        return MedicalConditionDetailResponse.of(medicalConditionRepository.save(condition));
    }

    @Transactional
    public MedicalConditionDetailResponse update(MedicalConditionDetailRequest request) {
        var condition = medicalConditionRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);

        condition.setName(request.name());
        condition.setDescription(request.description());
        condition.setType(request.type());

        kittyRepository.touch(condition.getClinicalHistory().getKitty().getId());
        return MedicalConditionDetailResponse.of(medicalConditionRepository.save(condition));
    }

    @Transactional
    public void delete(UUID id) {
        var condition = medicalConditionRepository.findById(id).orElseThrow(EntityNotFoundException::new);

        kittyRepository.touch(condition.getClinicalHistory().getKitty().getId());
        medicalConditionRepository.delete(condition);
    }
    
}

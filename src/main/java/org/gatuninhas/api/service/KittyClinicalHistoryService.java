package org.gatuninhas.api.service;

import java.util.UUID;

import org.gatuninhas.api.dto.ClinicalSignsUpdateRequest;
import org.gatuninhas.api.dto.KittyClinicalHistoryDetailResponse;
import org.gatuninhas.api.repository.KittyClinicalHistoryRepository;
import org.gatuninhas.api.repository.KittyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KittyClinicalHistoryService {
	
	private final KittyClinicalHistoryRepository clinicalHistoryRepository;
	
	private final KittyRepository kittyRepository;
	
	@Transactional(readOnly = true)
	public KittyClinicalHistoryDetailResponse findByKittyId(UUID kittyId) {
		var history = clinicalHistoryRepository.findByKittyId(kittyId).orElseThrow(EntityNotFoundException::new);
		
		return KittyClinicalHistoryDetailResponse.of(history);
	}

	@Transactional
	public void updateSigns(@Valid ClinicalSignsUpdateRequest request) {
		var history = clinicalHistoryRepository.findByKittyId(request.kittyId()).orElseThrow(EntityNotFoundException::new);
		
		var signs = history.getClinicalSigns();
		
		signs.setRespiratory(request.respiratory());
		signs.setOcular(request.ocular());
		signs.setVomiting(request.vomiting());
		signs.setDiarrhea(request.diarrhea());
		
		history.setClinicalSigns(signs);
		
		clinicalHistoryRepository.save(history);
		kittyRepository.touch(history.getKitty().getId());
	}

}

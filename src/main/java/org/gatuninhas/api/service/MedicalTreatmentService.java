package org.gatuninhas.api.service;

import java.util.UUID;

import org.gatuninhas.api.dto.CreateMedicalTreatmentRequest;
import org.gatuninhas.api.dto.MedicalTreatmentDetailRequest;
import org.gatuninhas.api.dto.MedicalTreatmentDetailResponse;
import org.gatuninhas.api.model.MedicalTreatment;
import org.gatuninhas.api.repository.KittyClinicalHistoryRepository;
import org.gatuninhas.api.repository.KittyRepository;
import org.gatuninhas.api.repository.MedicalTreatmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MedicalTreatmentService {

	private final KittyClinicalHistoryRepository kittyClinicalHistoryRepository;
	
	private final MedicalTreatmentRepository medicalTreatmentRepository;
	
	private final KittyRepository kittyRepository;
	
	@Transactional
	public MedicalTreatmentDetailResponse create(CreateMedicalTreatmentRequest request) {
		var history = kittyClinicalHistoryRepository.findById(request.historyId()).orElseThrow(EntityNotFoundException::new);
		
		var treatment = MedicalTreatment
					.builder()
					.clinicalHistory(history)
					.description(request.description())
					.startDate(request.startDate())
					.endDate(request.endDate())
					.build();
		
		kittyRepository.touch(history.getKitty().getId());
		return MedicalTreatmentDetailResponse.of(medicalTreatmentRepository.save(treatment));
	}
	
	@Transactional
	public MedicalTreatmentDetailResponse update(MedicalTreatmentDetailRequest request) {
		var treatment = medicalTreatmentRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);
		
		treatment.setDescription(request.description());
		treatment.setStartDate(request.startDate());
		treatment.setEndDate(request.endDate());
		
		kittyRepository.touch(treatment.getClinicalHistory().getKitty().getId());
		return MedicalTreatmentDetailResponse.of(medicalTreatmentRepository.save(treatment));
	}
	
	@Transactional
	public void delete(UUID id) {
		var treatment = medicalTreatmentRepository.findById(id).orElseThrow(EntityNotFoundException::new);
		
		kittyRepository.touch(treatment.getClinicalHistory().getKitty().getId());
		medicalTreatmentRepository.delete(treatment);
	}
	
}

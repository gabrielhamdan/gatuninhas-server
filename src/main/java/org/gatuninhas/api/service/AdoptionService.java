package org.gatuninhas.api.service;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.adoption.AdoptionDetailResponse;
import org.gatuninhas.api.dto.adoption.CreateAdoptionRequest;
import org.gatuninhas.api.dto.adoption.ReturnAdoptionRequest;
import org.gatuninhas.api.exception.ApiErrorException;
import org.gatuninhas.api.model.Adoption;
import org.gatuninhas.api.model.KittyStatus;
import org.gatuninhas.api.repository.AdopterRepository;
import org.gatuninhas.api.repository.AdoptionRepository;
import org.gatuninhas.api.repository.KittyRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdoptionService {

	private final AdoptionRepository adoptionRepository;
	private final KittyRepository kittyRepository;
	private final AdopterRepository adopterRepository;

	@Transactional
	public AdoptionDetailResponse adopt(CreateAdoptionRequest request) {
		var kitty = kittyRepository.findById(request.kittyId()).orElseThrow(EntityNotFoundException::new);
		var adopter = adopterRepository.findById(request.adopterId()).orElseThrow(EntityNotFoundException::new);

		if (adoptionRepository.existsByKittyIdAndReturnDateIsNull(kitty.getId()))
			throw new ApiErrorException(HttpStatus.CONFLICT, "Este gatinho já foi adotado");

		var adoption = Adoption.builder()
				.kitty(kitty)
				.adopter(adopter)
				.adoptionDate(request.adoptionDate())
				.build();

		kitty.setStatus(KittyStatus.ADOPTED);

		return AdoptionDetailResponse.of(adoptionRepository.save(adoption));
	}

	@Transactional
	public AdoptionDetailResponse returnKitty(UUID id, ReturnAdoptionRequest request) {
		var adoption = adoptionRepository.findById(id).orElseThrow(EntityNotFoundException::new);

		if (adoption.getReturnDate() != null)
			throw new ApiErrorException(HttpStatus.CONFLICT, "Esta adoção já foi desfeita");

		if (request.returnDate().isBefore(adoption.getAdoptionDate()))
			throw new ApiErrorException(HttpStatus.BAD_REQUEST, "A data de devolução não pode ser anterior à data da adoção");

		adoption.setReturnDate(request.returnDate());
		adoption.setReturnReason(request.returnReason());
		adoption.getKitty().setStatus(KittyStatus.QUARANTINE);

		return AdoptionDetailResponse.of(adoptionRepository.save(adoption));
	}

	@Transactional(readOnly = true)
	public ApiPaginationDto<AdoptionDetailResponse> findAll(Pageable pageable) {
		return new ApiPaginationDto<>(adoptionRepository.findAll(pageable), AdoptionDetailResponse::new);
	}

	@Transactional(readOnly = true)
	public ApiPaginationDto<AdoptionDetailResponse> findByKitty(UUID kittyId, Pageable pageable) {
		if (!kittyRepository.existsById(kittyId))
			throw new EntityNotFoundException();

		return new ApiPaginationDto<>(adoptionRepository.findByKittyId(kittyId, pageable), AdoptionDetailResponse::new);
	}

	@Transactional(readOnly = true)
	public ApiPaginationDto<AdoptionDetailResponse> findByAdopter(UUID adopterId, Pageable pageable) {
		if (!adopterRepository.existsById(adopterId))
			throw new EntityNotFoundException();

		return new ApiPaginationDto<>(adoptionRepository.findByAdopterId(adopterId, pageable), AdoptionDetailResponse::new);
	}
}

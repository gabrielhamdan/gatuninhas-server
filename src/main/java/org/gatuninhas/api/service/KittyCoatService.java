package org.gatuninhas.api.service;

import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.KittyCoatDetailResponse;
import org.gatuninhas.api.dto.KittyCoatRequest;
import org.gatuninhas.api.exception.ApiErrorException;
import org.gatuninhas.api.model.KittyCoat;
import org.gatuninhas.api.repository.KittyCoatRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KittyCoatService {
	
	private final KittyCoatRepository kittyCoatRepository;

	public ApiPaginationDto<KittyCoatDetailResponse> findAll(Pageable pageable) {
		var coatList = kittyCoatRepository.findAll(pageable);
		
		return new ApiPaginationDto<>(coatList, KittyCoatDetailResponse::new);
	}

	public KittyCoatDetailResponse findById(Long id) {
		var coat = kittyCoatRepository.findById(id).orElseThrow(EntityNotFoundException::new);
		
		return KittyCoatDetailResponse.of(coat);
	}

	public KittyCoatDetailResponse create(@Valid KittyCoatRequest request) {
		var type = request.type().toLowerCase().trim();
		var coat = kittyCoatRepository.findByType(type).orElse(null);
		
		if (coat != null)
			throw new ApiErrorException(HttpStatus.CONFLICT, "Pelagem já cadastrada.");
		
		coat = KittyCoat.builder().type(type).build();
		
		return KittyCoatDetailResponse.of(kittyCoatRepository.save(coat));
	}

	public KittyCoatDetailResponse update(@Valid KittyCoatRequest request) {
		var coat = kittyCoatRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);
		coat.setType(request.type().toLowerCase().trim());
		
		return KittyCoatDetailResponse.of(kittyCoatRepository.save(coat)); // TODO resolver questão de update com nome já existente
	}

	public void delete(Long id) {
		kittyCoatRepository.deleteById(id);
	}

}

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
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KittyCoatService {
	
	private final KittyCoatRepository kittyCoatRepository;

	public ApiPaginationDto<KittyCoatDetailResponse> findAll(String type, Pageable pageable) {
	    var coatList = (type == null || type.isBlank())
	        ? kittyCoatRepository.findAll(pageable)
	        : kittyCoatRepository.findByTypeContainingIgnoreCase(type, pageable);
	    return new ApiPaginationDto<>(coatList, KittyCoatDetailResponse::new);
	}

	public KittyCoatDetailResponse findById(Long id) {
		var coat = kittyCoatRepository.findById(id).orElseThrow(EntityNotFoundException::new);
		
		return KittyCoatDetailResponse.of(coat);
	}

	public KittyCoatDetailResponse create(@Valid KittyCoatRequest request) {
		var coat = validateCoatByType(request.type());
		
		return KittyCoatDetailResponse.of(kittyCoatRepository.save(coat));
	}

	public KittyCoatDetailResponse update(@Valid KittyCoatRequest request) {
		var coat = kittyCoatRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);
		coat.setType(request.type().toLowerCase().trim());
		
		return KittyCoatDetailResponse.of(kittyCoatRepository.save(coat));
	}

	public void delete(Long id) {
		kittyCoatRepository.deleteById(id);
	}

	public KittyCoat findOrCreate(KittyCoatRequest request) {
		return kittyCoatRepository.findByType(request.type().toLowerCase().trim()).orElseGet(() -> kittyCoatRepository.save(validateCoatByType(request.type())));
	}
	
	private KittyCoat validateCoatByType(String type) {
		type = type.toLowerCase().trim();
		var coat = kittyCoatRepository.findByType(type).orElse(null);
		
		if (coat != null)
			throw new ApiErrorException(HttpStatus.CONFLICT, String.format("Pelagem [%s] já cadastrada.", type));
		
		return KittyCoat.builder().type(type).build();
	}

}

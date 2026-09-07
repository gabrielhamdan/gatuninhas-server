package org.gatuninhas.api.service;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.CreateKittyRequest;
import org.gatuninhas.api.dto.KittyDetailResponse;
import org.gatuninhas.api.dto.ListKittiesResponse;
import org.gatuninhas.api.model.Kitty;
import org.gatuninhas.api.model.KittyImage;
import org.gatuninhas.api.repository.KittyRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KittyService {

	private final KittyImageService kitImageService;
	
	private final KittyRepository kittyRepository;
	
	public ApiPaginationDto<ListKittiesResponse> findAll(Pageable pageable) {
		var kitties = kittyRepository.findAll(pageable);
		
		return new ApiPaginationDto<>(kitties, ListKittiesResponse::new);
	}

	@Transactional(readOnly = true)
	public KittyDetailResponse findById(UUID id) {
		var kitty = kittyRepository.findById(id).orElseThrow(EntityNotFoundException::new);
		
		return new KittyDetailResponse(kitty);
	}

	public void create(CreateKittyRequest request) {
		var kitty = Kitty.builder()
				.name(request.name())
				.sex(request.sex())
				.intakeNotes(request.intakeNotes())
				.temperament(request.temperament())
				.build();
		
		kitty = kittyRepository.save(kitty);
		
		if(request.profileImage() != null) {			
			var kittyImage = kitImageService.saveProfileImage(request.profileImage(), kitty);
			
			kitty.setProfileImage(kittyImage);
			kitty = kittyRepository.save(kitty);
		}
	}
	
}

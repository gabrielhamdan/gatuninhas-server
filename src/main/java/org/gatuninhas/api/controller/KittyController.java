package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.CreateKittyRequest;
import org.gatuninhas.api.dto.KittyDetailResponse;
import org.gatuninhas.api.dto.ListKittiesResponse;
import org.gatuninhas.api.service.KittyService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.websocket.server.PathParam;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/kitty")
@RequiredArgsConstructor
public class KittyController {
	
	private final KittyService kittyService;

	@GetMapping
	public ResponseEntity<ApiPaginationDto<ListKittiesResponse>> findAll(@PageableDefault(sort = {"id"}) Pageable pageable) {
		return ResponseEntity.ok(kittyService.findAll(pageable));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<KittyDetailResponse> findAll(@PathParam("id") UUID id) {
		return ResponseEntity.ok(kittyService.findById(id));
	}
	
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiGenericResponse> save(@ModelAttribute @Valid CreateKittyRequest request) {
		kittyService.create(request);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(new ApiGenericResponse(
					HttpStatus.CREATED, "Gatinho criado com sucesso"
				));
	}
	
}

package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.adoption.AdoptionDetailResponse;
import org.gatuninhas.api.dto.adoption.CreateAdoptionRequest;
import org.gatuninhas.api.dto.adoption.ReturnAdoptionRequest;
import org.gatuninhas.api.service.AdoptionService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Adoções", description = "Registro de adoções e devoluções, e consulta do histórico")
@RestController
@RequestMapping("/adoption")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdoptionController {

	private final AdoptionService adoptionService;

	@Operation(summary = "Registra adoção", description = "Registra a adoção de um gatinho e altera o status dele para ADOPTED.")
	@PostMapping
	public ResponseEntity<AdoptionDetailResponse> adopt(@Valid @RequestBody CreateAdoptionRequest request) {
		return ResponseEntity.ok(adoptionService.adopt(request));
	}

	@Operation(summary = "Registra devolução", description = "Registra a devolução de um gatinho adotado e altera o status dele para QUARANTINE.")
	@PostMapping("/{id}/return")
	public ResponseEntity<AdoptionDetailResponse> returnKitty(@PathVariable("id") UUID id,
			@Valid @RequestBody ReturnAdoptionRequest request) {
		return ResponseEntity.ok(adoptionService.returnKitty(id, request));
	}

	@Operation(summary = "Histórico geral de adoções", description = "Lista todas as adoções, devolvidas ou não, da mais recente para a mais antiga.")
	@GetMapping
	public ResponseEntity<ApiPaginationDto<AdoptionDetailResponse>> findAll(
			@ParameterObject @PageableDefault(sort = "adoptionDate", direction = Sort.Direction.DESC) Pageable pageable) {
		return ResponseEntity.ok(adoptionService.findAll(pageable));
	}

	@Operation(summary = "Histórico de adoções de um gatinho", description = "Lista as adoções de um gatinho, devolvidas ou não.")
	@GetMapping("/kitty/{kittyId}")
	public ResponseEntity<ApiPaginationDto<AdoptionDetailResponse>> findByKitty(@PathVariable("kittyId") UUID kittyId,
			@ParameterObject @PageableDefault(sort = "adoptionDate", direction = Sort.Direction.DESC) Pageable pageable) {
		return ResponseEntity.ok(adoptionService.findByKitty(kittyId, pageable));
	}

	@Operation(summary = "Histórico de adoções de um adotante", description = "Lista as adoções de um adotante, devolvidas ou não.")
	@GetMapping("/adopter/{adopterId}")
	public ResponseEntity<ApiPaginationDto<AdoptionDetailResponse>> findByAdopter(@PathVariable("adopterId") UUID adopterId,
			@ParameterObject @PageableDefault(sort = "adoptionDate", direction = Sort.Direction.DESC) Pageable pageable) {
		return ResponseEntity.ok(adoptionService.findByAdopter(adopterId, pageable));
	}
}

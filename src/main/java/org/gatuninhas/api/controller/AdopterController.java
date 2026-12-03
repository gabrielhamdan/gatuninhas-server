package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.adopter.AdopterDetailRequest;
import org.gatuninhas.api.dto.adopter.CreateAdopterRequest;
import org.gatuninhas.api.dto.adoption.AdopterDetailResponse;
import org.gatuninhas.api.service.AdopterService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Cadastro de adotantes", description = "CRUD principal relacionado ao cadastro de adotantes")
@RestController
@RequestMapping("/adopter")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdopterController {

	private final AdopterService adopterService;

	@Operation(summary = "Lista adotantes", description = "Lista os adotantes cadastrados, em ordem alfabética.")
	@GetMapping
	public ResponseEntity<ApiPaginationDto<AdopterDetailResponse>> findAll(
			@RequestParam(name = "search", required = false) String search,
			@ParameterObject @PageableDefault(sort = "name") Pageable pageable) {
		return ResponseEntity.ok(adopterService.findAll(search, pageable));
	}

	@Operation(summary = "Pesquisa adotante", description = "Pesquisa um adotante com seu ID.")
	@GetMapping("/{id}")
	public ResponseEntity<AdopterDetailResponse> findById(@PathVariable("id") UUID id) {
		return ResponseEntity.ok(adopterService.findById(id));
	}

	@Operation(summary = "Inclui adotante", description = "Cadastra um novo adotante.")
	@PostMapping
	public ResponseEntity<AdopterDetailResponse> create(@Valid @RequestBody CreateAdopterRequest request) {
		return ResponseEntity.ok(adopterService.create(request));
	}

	@Operation(summary = "Altera adotante", description = "Altera os dados de um adotante.")
	@PutMapping
	public ResponseEntity<AdopterDetailResponse> update(@Valid @RequestBody AdopterDetailRequest request) {
		return ResponseEntity.ok(adopterService.update(request));
	}

	@Operation(summary = "Exclui adotante", description = "Exclui um adotante.")
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiGenericResponse> delete(@PathVariable("id") UUID id) {
		adopterService.delete(id);
		return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Adotante excluído com sucesso"));
	}
	
}

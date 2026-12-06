package org.gatuninhas.api.controller;

import java.io.IOException;
import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.CreateKittyRequest;
import org.gatuninhas.api.dto.KittyDetailResponse;
import org.gatuninhas.api.dto.KittyPersonalityReqRes;
import org.gatuninhas.api.dto.ListKittiesResponse;
import org.gatuninhas.api.dto.PendingNeuterResponse;
import org.gatuninhas.api.dto.UpdateKittyRequest;
import org.gatuninhas.api.dto.UpdateKittyStatusRequest;
import org.gatuninhas.api.service.KittyService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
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

@Tag(name = "Cadastro de gatinhos", description = "CRUD principal relacionado ao cadastro de gatinhos")
@RestController
@RequestMapping("/kitty")
@RequiredArgsConstructor
public class KittyController {
	
	private final KittyService kittyService;

	@Operation(summary = "Pesquisa gatinhos", description = "Pesquisa todos os gatinhos cadastrados e devolve num objeto paginado.")
	@GetMapping
	public ResponseEntity<ApiPaginationDto<ListKittiesResponse>> findAll(
			@RequestParam(name = "search", required = false) String search,
			@RequestParam(name = "adoptable", required = false) Boolean adoptable,
			@ParameterObject @PageableDefault(sort = {"id"}) Pageable pageable) {
		return ResponseEntity.ok(kittyService.findAll(search, adoptable, pageable));
	}
	
	@Operation(summary = "Pesquisa gatinho", description = "Pesquisa um gatinho por ID.")
	@GetMapping("/{id}")
	public ResponseEntity<KittyDetailResponse> findById(@PathVariable("id") UUID id) {
		return ResponseEntity.ok(kittyService.findById(id));
	}
	
	@Operation(summary = "Cadastra gatinho", description = "Cadastra um novo gatinho.")
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<KittyDetailResponse> create(@Valid @ModelAttribute CreateKittyRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(kittyService.create(request));
	}
	
	@Operation(summary = "Altera gatinho", description = "Altera o cadastro de um gatinho.")
	@PutMapping
	public ResponseEntity<KittyDetailResponse> update(@Valid @RequestBody UpdateKittyRequest request) {
		return ResponseEntity.ok(kittyService.update(request));
	}

	@Operation(summary = "Altera status", description = "Altera o status de um gatinho.")
	@PatchMapping("/{id}/status")
	public ResponseEntity<KittyDetailResponse> updateStatus(
			@PathVariable("id") UUID id,
			@Valid @RequestBody UpdateKittyStatusRequest request) {
		return ResponseEntity.ok(kittyService.updateStatus(id, request.status()));
	}
	
	@Operation(summary = "Exclui gatinho", description = "Exclui um gatinho do sistema.")
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiGenericResponse> delete(@PathVariable("id") UUID id) {
		kittyService.delete(id);
		
		return ResponseEntity.status(HttpStatus.OK).body(new ApiGenericResponse(
				HttpStatus.OK, "Gatinho excluído com sucesso."
			));
	}
	
	@Operation(summary = "Ajusta personalidade", description = "Ajusta um ou mais traços de personalidade de um gatinho.")
	@PostMapping("/{id}/personality")
	public ResponseEntity<ApiGenericResponse> setPersonality(@Valid @RequestBody KittyPersonalityReqRes req) {
		kittyService.setPersonality(req);
		
		return ResponseEntity.status(HttpStatus.OK).body(new ApiGenericResponse(
				HttpStatus.OK, "Traço de personalidade alterado com sucesso."
			));
	}
	
	@Operation(summary = "Lista gatinhos para castração", description = "Lista os gatinhos ativos, ainda não castrados, que já atingiram a idade de castração.")
	@GetMapping("/pending-neuter")
	public ResponseEntity<ApiPaginationDto<PendingNeuterResponse>> findPendingNeuter(
	        @ParameterObject @PageableDefault(sort = "birthDate.date") Pageable pageable) {
	    return ResponseEntity.ok(kittyService.findPendingNeuter(pageable));
	}
	
	@Operation(summary = "Exporta ficha", description = "Exporta a ficha de um gatinho para PDF.")
	@GetMapping("/{id}/pdf")
	public ResponseEntity<byte[]> exportKittyData(@PathVariable("id") UUID id) throws IOException {
	    byte[] pdf = kittyService.exportKittyData(id);
	    
	    return ResponseEntity.ok()
	        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=ficha-" + id + ".pdf")
	        .contentType(MediaType.APPLICATION_PDF)
	        .body(pdf);
	}
	
}

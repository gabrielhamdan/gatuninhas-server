package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.CreateKittyRequest;
import org.gatuninhas.api.dto.KittyCoatDetailResponse;
import org.gatuninhas.api.dto.KittyCoatRequest;
import org.gatuninhas.api.dto.KittyDetailResponse;
import org.gatuninhas.api.dto.UpdateKittyRequest;
import org.gatuninhas.api.service.KittyCoatService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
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

@Tag(name = "Cadastro de pelagem", description = "CRUD principal relacionado ao cadastro de pelagem")
@RestController
@RequestMapping("/kitty-coat")
@RequiredArgsConstructor
public class KittyCoatController {
	
	private final KittyCoatService kittyCoatService;
	
	@GetMapping
	public ResponseEntity<ApiPaginationDto<KittyCoatDetailResponse>> findAll(@RequestParam(required = false) String type, @PageableDefault(sort = {"type"}) Pageable pageable) {
	    return ResponseEntity.ok(kittyCoatService.findAll(type, pageable));
	}
	
	@Operation(summary = "Pesquisa pelagem", description = "Pesquisa um tipo de pelagem por ID.")
	@GetMapping("/{id}")
	public ResponseEntity<KittyCoatDetailResponse> findById(@PathVariable("id") Long id) {
		return ResponseEntity.ok(kittyCoatService.findById(id));
	}
	
	@Operation(summary = "Cadastra pelagem", description = "Cadastra uma nova pelagem.")
	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<KittyCoatDetailResponse> create(@Valid @ModelAttribute KittyCoatRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(kittyCoatService.create(request));
	}
	
	@Operation(summary = "Altera pelagem", description = "Altera o tipo de pelagem.")
	@PutMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<KittyCoatDetailResponse> update(@Valid @RequestBody KittyCoatRequest request) {
		return ResponseEntity.ok(kittyCoatService.update(request));
	}
	
	@Operation(summary = "Exclui pelagem", description = "Exclui um tipo de pelagem do sistema.")
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiGenericResponse> delete(@PathVariable("id") Long id) {
		kittyCoatService.delete(id);
		
		return ResponseEntity.status(HttpStatus.OK).body(new ApiGenericResponse(
				HttpStatus.OK, "Pelagem excluída com sucesso"
			));
	}

}

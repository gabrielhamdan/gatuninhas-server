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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.websocket.server.PathParam;
import lombok.RequiredArgsConstructor;

@Tag(name = "Cadastro de gatinhos", description = "CRUD principal relacionado ao cadastro de gatinhos")
@RestController
@RequestMapping("/kitty")
@RequiredArgsConstructor
public class KittyController {
	
	private final KittyService kittyService;

	@Operation(summary = "Pesquisa gatinhos", description = "Pesquisa todos os gatinhos cadastrados e devolve num objeto paginado.")
	@GetMapping
	public ResponseEntity<ApiPaginationDto<ListKittiesResponse>> findAll(@PageableDefault(sort = {"id"}) Pageable pageable) {
		return ResponseEntity.ok(kittyService.findAll(pageable));
	}
	
	@Operation(summary = "Pesquisa gatinho", description = "Pesquisa um gatinho por ID.")
	@GetMapping("/{id}")
	public ResponseEntity<KittyDetailResponse> findAll(@PathParam("id") UUID id) {
		return ResponseEntity.ok(kittyService.findById(id));
	}
	
	@Operation(summary = "Cadastra gatinho", description = "Cadastra um novo gatinho.")
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<ApiGenericResponse> create(@ModelAttribute @Valid CreateKittyRequest request) {
		kittyService.create(request);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(new ApiGenericResponse(
					HttpStatus.CREATED, "Gatinho criado com sucesso"
				));
	}
	
}

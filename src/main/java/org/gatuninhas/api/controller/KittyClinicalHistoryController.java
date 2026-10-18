package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.ClinicalSignsUpdateRequest;
import org.gatuninhas.api.dto.KittyClinicalHistoryDetailResponse;
import org.gatuninhas.api.service.KittyClinicalHistoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

@Tag(name = "Cadastro de histórico clínico", description = "CRUD principal relacionado ao cadastro de histórico clínico dos gatinhos")
@RestController
@RequestMapping("/history")
@RequiredArgsConstructor
public class KittyClinicalHistoryController {
	
	private final KittyClinicalHistoryService clinicalHistoryService;

	@Operation(summary = "Pesquisa histórico", description = "Pesquisa o histórico de um gatinho com seu ID.")
	@GetMapping("/{id}")
	public ResponseEntity<KittyClinicalHistoryDetailResponse> findById(@PathVariable("id") UUID kittyId) {
		return ResponseEntity.ok(clinicalHistoryService.findByKittyId(kittyId));
	}
	
	@Operation(summary = "Pesquisa histórico", description = "Pesquisa o histórico de um gatinho com seu ID.")
	@PostMapping("/signs")
	public ResponseEntity<ApiGenericResponse> updateSigns(@Valid @RequestBody ClinicalSignsUpdateRequest request) {
		clinicalHistoryService.updateSigns(request);
		return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Sinal alterado com sucesso"));
	}
	
}

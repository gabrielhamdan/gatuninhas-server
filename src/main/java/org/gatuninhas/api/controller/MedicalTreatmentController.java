package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.CreateMedicalTreatmentRequest;
import org.gatuninhas.api.dto.MedicalTreatmentDetailRequest;
import org.gatuninhas.api.dto.MedicalTreatmentDetailResponse;
import org.gatuninhas.api.service.MedicalTreatmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Cadastro de tratamentos", description = "CRUD principal relacionado ao cadastro de tratamentos médicos")
@RestController
@RequestMapping("/treatment")
@RequiredArgsConstructor
public class MedicalTreatmentController {
	
	private final MedicalTreatmentService medicalTreatmentService;
	
	@Operation(summary = "Inclui tratamento", description = "Inclui um tratamento no histórico clínico de um gatinho.")
	@PostMapping
	public ResponseEntity<MedicalTreatmentDetailResponse> create(@Valid @RequestBody CreateMedicalTreatmentRequest request) {
		return ResponseEntity.ok(medicalTreatmentService.create(request));
	}

	@Operation(summary = "Altera tratamento", description = "Altera um tratamento no histórico clínico de um gatinho.")
	@PutMapping
	public ResponseEntity<MedicalTreatmentDetailResponse> update(@Valid @RequestBody MedicalTreatmentDetailRequest request) {
		return ResponseEntity.ok(medicalTreatmentService.update(request));
	}

	@Operation(summary = "Exclui tratamento", description = "Exclui um tratamento do histórico clínico de um gatinho.")
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiGenericResponse> delete(@PathVariable("id") UUID id) {
		medicalTreatmentService.delete(id);
		return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Tratamento excluído com sucesso"));
	}

}

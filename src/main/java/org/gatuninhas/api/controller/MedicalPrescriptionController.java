package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.CreateMedicalPrescriptionRequest;
import org.gatuninhas.api.dto.MedicalPrescriptionDetailRequest;
import org.gatuninhas.api.dto.MedicalPrescriptionDetailResponse;
import org.gatuninhas.api.service.MedicalPrescriptionService;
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

@Tag(name = "Cadastro de prescrições", description = "CRUD principal relacionado ao cadastro de prescrições de medicação")
@RestController
@RequestMapping("/medical-prescription")
@RequiredArgsConstructor
public class MedicalPrescriptionController {

    private final MedicalPrescriptionService medicalPrescriptionService;

    @Operation(summary = "Inclui prescrição", description = "Inclui uma prescrição no histórico clínico de um gatinho.")
    @PostMapping
    public ResponseEntity<MedicalPrescriptionDetailResponse> create(@Valid @RequestBody CreateMedicalPrescriptionRequest request) {
        return ResponseEntity.ok(medicalPrescriptionService.create(request));
    }

    @Operation(summary = "Altera prescrição", description = "Altera uma prescrição no histórico clínico de um gatinho.")
    @PutMapping
    public ResponseEntity<MedicalPrescriptionDetailResponse> update(@Valid @RequestBody MedicalPrescriptionDetailRequest request) {
        return ResponseEntity.ok(medicalPrescriptionService.update(request));
    }

    @Operation(summary = "Exclui prescrição", description = "Exclui uma prescrição do histórico clínico de um gatinho.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiGenericResponse> delete(@PathVariable("id") UUID id) {
        medicalPrescriptionService.delete(id);
        return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Prescrição excluída com sucesso"));
    }
}

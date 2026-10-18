package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.CreateMedicalConditionRequest;
import org.gatuninhas.api.dto.MedicalConditionDetailRequest;
import org.gatuninhas.api.dto.MedicalConditionDetailResponse;
import org.gatuninhas.api.service.MedicalConditionService;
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

@Tag(name = "Cadastro de condições médicas", description = "CRUD principal relacionado ao cadastro de condições médicas")
@RestController
@RequestMapping("/condition")
@RequiredArgsConstructor
public class MedicalConditionController {

    private final MedicalConditionService medicalConditionService;

    @Operation(summary = "Inclui condição", description = "Inclui uma condição médica no histórico clínico de um gatinho.")
    @PostMapping
    public ResponseEntity<MedicalConditionDetailResponse> create(@Valid @RequestBody CreateMedicalConditionRequest request) {
        return ResponseEntity.ok(medicalConditionService.create(request));
    }

    @Operation(summary = "Altera condição", description = "Altera uma condição médica no histórico clínico de um gatinho.")
    @PutMapping
    public ResponseEntity<MedicalConditionDetailResponse> update(@Valid @RequestBody MedicalConditionDetailRequest request) {
        return ResponseEntity.ok(medicalConditionService.update(request));
    }

    @Operation(summary = "Exclui condição", description = "Exclui uma condição médica do histórico clínico de um gatinho.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiGenericResponse> delete(@PathVariable("id") UUID id) {
        medicalConditionService.delete(id);
        return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Condição excluída com sucesso"));
    }
    
}
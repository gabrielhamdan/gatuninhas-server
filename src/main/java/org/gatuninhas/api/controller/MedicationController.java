package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.CreateMedicationRequest;
import org.gatuninhas.api.dto.MedicationDetailRequest;
import org.gatuninhas.api.dto.MedicationDetailResponse;
import org.gatuninhas.api.service.MedicationService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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

@Tag(name = "Cadastro de medicações", description = "CRUD principal relacionado ao cadastro de medicações")
@RestController
@RequestMapping("/medication")
@RequiredArgsConstructor
public class MedicationController {

    private final MedicationService medicationService;

    @Operation(summary = "Lista medicações", description = "Lista todas as medicações cadastradas, em ordem alfabética.")
    @GetMapping
    public ResponseEntity<ApiPaginationDto<MedicationDetailResponse>> findAll(@ParameterObject @PageableDefault(sort = "name") Pageable pageable) {
        return ResponseEntity.ok(medicationService.findAll(pageable));
    }

    @Operation(summary = "Pesquisa medicação", description = "Pesquisa uma medicação com seu ID.")
    @GetMapping("/{id}")
    public ResponseEntity<MedicationDetailResponse> findById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(medicationService.findById(id));
    }

    @Operation(summary = "Inclui medicação", description = "Cadastra uma nova medicação.")
    @PostMapping
    public ResponseEntity<MedicationDetailResponse> create(@Valid @RequestBody CreateMedicationRequest request) {
        return ResponseEntity.ok(medicationService.create(request));
    }

    @Operation(summary = "Altera medicação", description = "Altera nome, laboratório e tipo de uma medicação.")
    @PutMapping
    public ResponseEntity<MedicationDetailResponse> update(@Valid @RequestBody MedicationDetailRequest request) {
        return ResponseEntity.ok(medicationService.update(request));
    }

    @Operation(summary = "Exclui medicação", description = "Exclui uma medicação que não esteja em uso por nenhuma prescrição.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiGenericResponse> delete(@PathVariable("id") UUID id) {
        medicationService.delete(id);
        return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Medicação excluída com sucesso"));
    }
}

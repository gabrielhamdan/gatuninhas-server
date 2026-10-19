package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.CreateMedicationTypeRequest;
import org.gatuninhas.api.dto.MedicationTypeDetailRequest;
import org.gatuninhas.api.dto.MedicationTypeDetailResponse;
import org.gatuninhas.api.model.MedicationTypeService;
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

@Tag(name = "Cadastro de tipos de medicação", description = "CRUD principal relacionado ao cadastro de tipos de medicação")
@RestController
@RequestMapping("/medication-type")
@RequiredArgsConstructor
public class MedicationTypeController {

    private final MedicationTypeService medicationTypeService;

    @Operation(summary = "Lista tipos de medicação", description = "Lista todos os tipos de medicação, em ordem alfabética.")
    @GetMapping
    public ResponseEntity<ApiPaginationDto<MedicationTypeDetailResponse>> findAll(@ParameterObject @PageableDefault(sort = "name") Pageable pageable) {
        return ResponseEntity.ok(medicationTypeService.findAll(pageable));
    }

    @Operation(summary = "Pesquisa tipo de medicação", description = "Pesquisa um tipo de medicação com seu ID.")
    @GetMapping("/{id}")
    public ResponseEntity<MedicationTypeDetailResponse> findById(@PathVariable("id") UUID id) {
        return ResponseEntity.ok(medicationTypeService.findById(id));
    }

    @Operation(summary = "Inclui tipo de medicação", description = "Cadastra um novo tipo de medicação.")
    @PostMapping
    public ResponseEntity<MedicationTypeDetailResponse> create(@Valid @RequestBody CreateMedicationTypeRequest request) {
        return ResponseEntity.ok(medicationTypeService.create(request));
    }

    @Operation(summary = "Altera tipo de medicação", description = "Altera o nome de um tipo de medicação.")
    @PutMapping
    public ResponseEntity<MedicationTypeDetailResponse> update(@Valid @RequestBody MedicationTypeDetailRequest request) {
        return ResponseEntity.ok(medicationTypeService.update(request));
    }

    @Operation(summary = "Exclui tipo de medicação", description = "Exclui um tipo de medicação que não esteja em uso.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiGenericResponse> delete(@PathVariable("id") UUID id) {
        medicationTypeService.delete(id);
        return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Tipo de medicação excluído com sucesso"));
    }
    
}
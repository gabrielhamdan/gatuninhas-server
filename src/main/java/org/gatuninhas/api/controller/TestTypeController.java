package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.CreateTestTypeRequest;
import org.gatuninhas.api.dto.TestTypeDetailRequest;
import org.gatuninhas.api.dto.TestTypeDetailResponse;
import org.gatuninhas.api.service.TestTypeService;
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

@Tag(name = "Cadastro de tipos de exame", description = "CRUD principal relacionado ao cadastro de tipos de exame")
@RestController
@RequestMapping("/test-type")
@RequiredArgsConstructor
public class TestTypeController {

    private final TestTypeService testTypeService;

    @Operation(summary = "Lista tipos de exame", description = "Lista todos os tipos de exame cadastrados, em ordem alfabética.")
    @GetMapping
    public ResponseEntity<ApiPaginationDto<TestTypeDetailResponse>> findAll(@PageableDefault(sort = {"id"}) Pageable pageable) {
        return ResponseEntity.ok(testTypeService.findAll(pageable));
    }

    @Operation(summary = "Inclui tipo de exame", description = "Cadastra um novo tipo de exame.")
    @PostMapping
    public ResponseEntity<TestTypeDetailResponse> create(@Valid @RequestBody CreateTestTypeRequest request) {
        return ResponseEntity.ok(testTypeService.create(request));
    }

    @Operation(summary = "Altera tipo de exame", description = "Altera o nome de um tipo de exame.")
    @PutMapping
    public ResponseEntity<TestTypeDetailResponse> update(@Valid @RequestBody TestTypeDetailRequest request) {
        return ResponseEntity.ok(testTypeService.update(request));
    }

    @Operation(summary = "Exclui tipo de exame", description = "Exclui um tipo de exame que não esteja em uso por nenhum exame.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiGenericResponse> delete(@PathVariable("id") UUID id) {
        testTypeService.delete(id);
        return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Tipo de exame excluído com sucesso"));
    }
}

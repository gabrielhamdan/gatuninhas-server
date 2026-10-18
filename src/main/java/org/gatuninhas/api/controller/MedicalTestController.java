package org.gatuninhas.api.controller;

import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.CreateMedicalTestRequest;
import org.gatuninhas.api.dto.MedicalTestDetailRequest;
import org.gatuninhas.api.dto.MedicalTestDetailResponse;
import org.gatuninhas.api.service.MedicalTestService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Cadastro de exames", description = "CRUD principal relacionado ao cadastro de exames médicos")
@RestController
@RequestMapping("/medical-test")
@RequiredArgsConstructor
public class MedicalTestController {

    private final MedicalTestService medicalTestService;

    @Operation(summary = "Inclui exame", description = "Inclui um exame no histórico clínico de um gatinho.")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MedicalTestDetailResponse> create(@Valid CreateMedicalTestRequest request) {
        return ResponseEntity.ok(medicalTestService.create(request));
    }

    @Operation(summary = "Altera exame", description = "Altera um exame do histórico clínico de um gatinho.")
    @PutMapping
    public ResponseEntity<MedicalTestDetailResponse> update(@Valid @RequestBody MedicalTestDetailRequest request) {
        return ResponseEntity.ok(medicalTestService.update(request));
    }

    @Operation(summary = "Exclui exame", description = "Exclui um exame do histórico clínico de um gatinho.")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiGenericResponse> delete(@PathVariable("id") UUID id) {
        medicalTestService.delete(id);
        return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Exame excluído com sucesso"));
    }
    
    @Operation(summary = "Download de anexo", description = "Faz download do anexo de um exame do histórico clínico de um gatinho.")
    @GetMapping("/{id}/document")
    public ResponseEntity<Resource> downloadDocument(@PathVariable UUID id) {
        var file = medicalTestService.loadDocument(id);
        return ResponseEntity.ok()
                .contentType(file.mediaType())
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .body(file.resource());
    }
    
    @Operation(summary = "Inclui anexo", description = "Inclui anexo de um exame do histórico clínico de um gatinho.")
    @PutMapping(path = "/{id}/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiGenericResponse> saveDocument(@PathVariable UUID id, @RequestPart("file") MultipartFile file) {
        medicalTestService.saveDocument(id, file);
        return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Comprovante salvo com sucesso"));
    }

    @Operation(summary = "Exclui anexo", description = "Exclui anexo de um exame do histórico clínico de um gatinho.")
    @DeleteMapping("/{id}/document")
    public ResponseEntity<ApiGenericResponse> deleteDocument(@PathVariable UUID id) {
        medicalTestService.deleteDocument(id);
        return ResponseEntity.ok(new ApiGenericResponse(HttpStatus.OK, "Comprovante excluído com sucesso"));
    }
    
}

package org.gatuninhas.api.controller;

import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.dto.ApiGenericResponse;
import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.BoosterCandidateResponse;
import org.gatuninhas.api.dto.CreateMedicalPrescriptionRequest;
import org.gatuninhas.api.dto.MedicalPrescriptionDetailRequest;
import org.gatuninhas.api.dto.MedicalPrescriptionDetailResponse;
import org.gatuninhas.api.dto.PendingBoosterResponse;
import org.gatuninhas.api.service.MedicalPrescriptionService;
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
import org.springframework.web.bind.annotation.RequestParam;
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
    
    @Operation(summary = "Lista candidatas a reforço", description = "Lista as receitas do histórico com reforço previsto e ainda não registrado, para a caixa de seleção do reforço.")
    @GetMapping("/history/{historyId}/booster-candidates")
    public ResponseEntity<List<BoosterCandidateResponse>> findBoosterCandidates(
            @PathVariable UUID historyId,
            @RequestParam(required = false) UUID editingId) {
        return ResponseEntity.ok(medicalPrescriptionService.findBoosterCandidates(historyId, editingId));
    }
    
    @Operation(summary = "Lista reforços vencidos", description = "Lista as receitas com reforço vencido e ainda não registrado, de gatinhos ativos.")
    @GetMapping("/overdue-boosters")
    public ResponseEntity<ApiPaginationDto<PendingBoosterResponse>> findOverdueBoosters(
            @ParameterObject @PageableDefault(sort = "boosterDate") Pageable pageable) {
        return ResponseEntity.ok(medicalPrescriptionService.findOverdueBoosters(pageable));
    }
    
}

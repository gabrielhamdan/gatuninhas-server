package org.gatuninhas.api.controller;

import org.gatuninhas.api.dto.dashboard.DashboardSummaryResponse;
import org.gatuninhas.api.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Dashboard")
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {
	
	private final DashboardService dashboardService;
	
	@Operation(summary = "Resumo informativo", description = "Estatísticas básicas sobre o Projeto Gatuninhas")
	@GetMapping("/summary")
	public ResponseEntity<DashboardSummaryResponse> summarize() {
		return ResponseEntity.ok(dashboardService.summarize());
	}

}

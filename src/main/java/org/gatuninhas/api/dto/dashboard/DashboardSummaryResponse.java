package org.gatuninhas.api.dto.dashboard;

public record DashboardSummaryResponse(
			Integer activeKitties,
			DashboardSummaryKittiesByStatus kittiesByStatus,
			Integer adoptionsThisMonth,
			Integer totalAdoptions
		) {

	public static DashboardSummaryResponse of(int size, DashboardSummaryKittiesByStatus kittiesByStatus,
			int adoptionsThisMonth, int totalAdoptions) {
		return new DashboardSummaryResponse(size, kittiesByStatus, adoptionsThisMonth, totalAdoptions);
	}



}
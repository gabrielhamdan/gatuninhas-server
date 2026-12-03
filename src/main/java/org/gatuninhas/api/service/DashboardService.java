package org.gatuninhas.api.service;

import java.time.LocalDate;

import org.gatuninhas.api.dto.dashboard.DashboardSummaryKittiesByStatus;
import org.gatuninhas.api.dto.dashboard.DashboardSummaryResponse;
import org.gatuninhas.api.model.KittyStatus;
import org.gatuninhas.api.repository.AdoptionRepository;
import org.gatuninhas.api.repository.KittyRepository;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class DashboardService {
	
	private final KittyRepository kittyRepository;
	private final AdoptionRepository adoptionRepository;
	
	public DashboardSummaryResponse summarize() {
	    LocalDate today = LocalDate.now();
	    LocalDate startOfMonth = today.withDayOfMonth(1);

	    int totalActiveKitties = kittyRepository.countByStatusNotIn(KittyStatus.INACTIVE);

	    var kittiesByStatus = new DashboardSummaryKittiesByStatus(
	            kittyRepository.countByStatus(KittyStatus.FOR_ADOPTION),
	            kittyRepository.countByStatus(KittyStatus.UNDER_TREATMENT),
	            kittyRepository.countByStatus(KittyStatus.QUARANTINE)
	    );

	    int adoptionsThisMonth = adoptionRepository.countByAdoptionDateBetweenAndReturnDateIsNull(startOfMonth, today);
	    int totalAdoptions = (int) adoptionRepository.countByReturnDateIsNull();

	    return DashboardSummaryResponse.of(
	            totalActiveKitties,
	            kittiesByStatus,
	            adoptionsThisMonth,
	            totalAdoptions
	    );
	}


}

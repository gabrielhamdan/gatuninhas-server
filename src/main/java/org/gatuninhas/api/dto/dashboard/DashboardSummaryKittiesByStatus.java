package org.gatuninhas.api.dto.dashboard;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.gatuninhas.api.model.Kitty;
import org.gatuninhas.api.model.KittyStatus;

public record DashboardSummaryKittiesByStatus(Integer forAdoption, Integer underTreatment, Integer quarantine) {

	public static DashboardSummaryKittiesByStatus of(List<Kitty> kitties) {
		Map<KittyStatus, Integer> counts = kitties.stream()
                .filter(k -> k.getStatus() != null)
                .collect(Collectors.groupingBy(
                        Kitty::getStatus,
                        () -> new EnumMap<>(KittyStatus.class),
                        Collectors.summingInt(k -> 1)
                ));

        return new DashboardSummaryKittiesByStatus(
                counts.getOrDefault(KittyStatus.FOR_ADOPTION, 0),
                counts.getOrDefault(KittyStatus.UNDER_TREATMENT, 0),
                counts.getOrDefault(KittyStatus.QUARANTINE, 0)
        );
	}

}

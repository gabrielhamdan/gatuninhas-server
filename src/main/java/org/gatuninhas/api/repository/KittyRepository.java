package org.gatuninhas.api.repository;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;

import org.gatuninhas.api.model.Kitty;
import org.gatuninhas.api.model.KittyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KittyRepository extends JpaRepository<Kitty, UUID>{
	
	@Modifying
	@Query("update Kitty k set k.lastModified = :now where k.id = :id")
	void touch(@Param("id") UUID id, @Param("now") Instant now);
	
	@Query("""
	        select k from Kitty k
	        where k.neuteredDate is null
	          and k.birthDate.precision <> org.gatuninhas.api.model.BirthDatePrecision.UNKNOWN
	          and k.birthDate.date <= :cutoff
	          and k.status not in :excluded
	        """)
	Page<Kitty> findPendingNeuter(@Param("cutoff") LocalDate cutoff,
	                              @Param("excluded") Collection<KittyStatus> excluded,
	                              Pageable pageable);

	@Query("""
	        select k from Kitty k
	        where (:term = '' or lower(k.name) like lower(concat('%', :term, '%')))
	          and (:excludeInactive = false or k.status not in :inactiveStatuses)
	        """)
	Page<Kitty> search(@Param("term") String term,
	                   @Param("excludeInactive") boolean excludeInactive,
	                   @Param("inactiveStatuses") Collection<KittyStatus> inactiveStatuses,
	                   Pageable pageable);

	default void touch(UUID id) {
	    touch(id, Instant.now());
	}
	
	int countByStatus(KittyStatus status);

    int countByStatusNotIn(Collection<KittyStatus> statuses);

}

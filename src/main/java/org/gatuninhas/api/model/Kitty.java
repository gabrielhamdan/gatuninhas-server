package org.gatuninhas.api.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "kitties")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Kitty {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;
	
	@Column(nullable = false)
    private String name;
	
	@Enumerated(EnumType.STRING)
    private Sex sex;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	@Builder.Default
	private KittyStatus status = KittyStatus.QUARANTINE;
	
	private KittyBirthDate birthDate;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "coat_id")
	private KittyCoat coat;
	
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "profile_image_id")
	private KittyImage profileImage;
	
	@Builder.Default
	@OneToMany(mappedBy = "kitty", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<KittyImage> kittyImages = new ArrayList<>();
	
	@Column(columnDefinition = "TEXT")
	private String intakeNotes;
	
	@Column(columnDefinition = "TEXT")
	private String temperament;

	@Column(columnDefinition = "TEXT")
	private String observations;

	@Builder.Default
	@OneToOne(mappedBy = "kitty", cascade = CascadeType.ALL, orphanRemoval = true)
	private KittyPersonality personality = new KittyPersonality();
	
	@Builder.Default
	@OneToOne(mappedBy = "kitty", cascade = CascadeType.ALL, orphanRemoval = true)
	private KittyClinicalHistory clinicalHistory = new KittyClinicalHistory();
	
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "last_modified")
	private Instant lastModified;
	
	@Column(name = "neutered_date")
	private LocalDate neuteredDate;

	@PrePersist
	void onCreate() {
	    createdAt = Instant.now();
	}

	@PreUpdate
	void onUpdate() {
	    lastModified = Instant.now();
	}
	
}

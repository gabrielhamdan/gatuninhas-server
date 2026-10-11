package org.gatuninhas.api.model;

import java.util.UUID;

import org.gatuninhas.api.dto.KittyPersonalityReqRes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "kitty_personality")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KittyPersonality {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "kitty_id", nullable = false, unique = true)
	private Kitty kitty;

	@Min(1) @Max(5) @Column(nullable = false)
	private int affection = 3;

	@Min(1) @Max(5) @Column(nullable = false)
	private int energy = 3;

	@Min(1) @Max(5) @Column(nullable = false)
	private int curiosity = 3;

	@Min(1) @Max(5) @Column(nullable = false)
	private int shyness = 3;

	@Min(1) @Max(5) @Column(nullable = false)
	private int sleepiness = 3;

	@Min(1) @Max(5) @Column(nullable = false)
	private int fear = 3;

	public void update(KittyPersonalityReqRes req) {
		this.affection = req.affection();
		this.energy = req.energy();
		this.curiosity = req.curiosity();
		this.shyness = req.shyness();
		this.sleepiness = req.sleepiness();
		this.fear = req.fear();
	}
	
}
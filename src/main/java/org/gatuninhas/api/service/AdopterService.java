package org.gatuninhas.api.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.adopter.AdopterDetailRequest;
import org.gatuninhas.api.dto.adopter.CreateAdopterRequest;
import org.gatuninhas.api.dto.adoption.AdopterDetailResponse;
import org.gatuninhas.api.exception.ApiErrorException;
import org.gatuninhas.api.model.Adopter;
import org.gatuninhas.api.repository.AdopterRepository;
import org.gatuninhas.api.repository.AdoptionRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdopterService {

	private final AdopterRepository adopterRepository;
	private final AdoptionRepository adoptionRepository;

	@Transactional(readOnly = true)
	public ApiPaginationDto<AdopterDetailResponse> findAll(String search, Pageable pageable) {
		var term = search == null ? "" : search.trim();
		var digits = onlyDigits(term);
		var page = term.isEmpty()
				? adopterRepository.findAll(pageable)
				: digits.isEmpty()
						? adopterRepository.findByNameContainingIgnoreCase(term, pageable)
						: adopterRepository.findByNameContainingIgnoreCaseOrCpfContaining(term, digits, pageable);
		var ids = page.getContent().stream().map(Adopter::getId).toList();
		var adptions = adoptionRepository.findByAdopterIdIn(ids).stream()
				.collect(Collectors.groupingBy(a -> a.getAdopter().getId()));

		return new ApiPaginationDto<>(page,
				a -> AdopterDetailResponse.of(a, adptions.getOrDefault(a.getId(), List.of())));
	}

	@Transactional(readOnly = true)
	public AdopterDetailResponse findById(UUID id) {
		var adopter = adopterRepository.findById(id).orElseThrow(EntityNotFoundException::new);

		return toResponse(adopter);
	}

	@Transactional
	public AdopterDetailResponse create(CreateAdopterRequest request) {
		var cpf = onlyDigits(request.cpf());

		if (adopterRepository.existsByCpf(cpf))
			throw new ApiErrorException(HttpStatus.CONFLICT, "Já existe um adotante com este CPF");

		var adopter = Adopter.builder()
				.name(request.name())
				.birthDate(request.birthDate())
				.phone(request.phone())
				.address(request.address())
				.instagram(request.instagram())
				.cpf(cpf)
				.email(request.email())
				.profession(request.profession())
				.build();

		return AdopterDetailResponse.of(adopterRepository.save(adopter), List.of());
	}

	@Transactional
	public AdopterDetailResponse update(AdopterDetailRequest request) {
		var adopter = adopterRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);
		var cpf = onlyDigits(request.cpf());

		if (adopterRepository.existsByCpfAndIdNot(cpf, request.id()))
			throw new ApiErrorException(HttpStatus.CONFLICT, "Já existe um adotante com este CPF");

		adopter.setName(request.name());
		adopter.setBirthDate(request.birthDate());
		adopter.setPhone(request.phone());
		adopter.setAddress(request.address());
		adopter.setInstagram(request.instagram());
		adopter.setCpf(cpf);
		adopter.setEmail(request.email());
		adopter.setProfession(request.profession());

		return toResponse(adopterRepository.save(adopter));
	}

	@Transactional
	public void delete(UUID id) {
		var adopter = adopterRepository.findById(id).orElseThrow(EntityNotFoundException::new);

		if (adoptionRepository.existsByAdopterId(id))
			throw new ApiErrorException(HttpStatus.CONFLICT, "Adotante com adoções registradas não pode ser excluído");

		adopterRepository.delete(adopter);
	}

	private AdopterDetailResponse toResponse(Adopter adopter) {
		var active = adoptionRepository.findByAdopterIdOrderByAdoptionDateDesc(adopter.getId());

		return AdopterDetailResponse.of(adopter, active);
	}

	private String onlyDigits(String cpf) {
		return cpf.replaceAll("\\D", "");
	}
}

package org.gatuninhas.api.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;

import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.CreateKittyRequest;
import org.gatuninhas.api.dto.KittyDetailResponse;
import org.gatuninhas.api.dto.KittyPersonalityReqRes;
import org.gatuninhas.api.dto.ListKittiesResponse;
import org.gatuninhas.api.dto.PendingNeuterResponse;
import org.gatuninhas.api.dto.UpdateKittyRequest;
import org.gatuninhas.api.exception.ApiErrorException;
import org.gatuninhas.api.model.Kitty;
import org.gatuninhas.api.model.KittyBirthDate;
import org.gatuninhas.api.model.KittyImage;
import org.gatuninhas.api.model.KittyPersonality;
import org.gatuninhas.api.model.KittyStatus;
import org.gatuninhas.api.repository.KittyRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KittyService {
	
	private static final int NEUTER_AGE_MONTHS = 6;

	private final KittyImageService kittyImageService;
	
	private final KittyCoatService kittyCoatService;
	
	private final KittyRepository kittyRepository;
	
	private final SpringTemplateEngine templateEngine;
		
	public ApiPaginationDto<ListKittiesResponse> findAll(String search, Boolean adoptable, Pageable pageable) {
		var term = search == null ? "" : search.trim();
		var onlyAdoptable = Boolean.TRUE.equals(adoptable);
		var kitties = term.isEmpty() && !onlyAdoptable
				? kittyRepository.findAll(pageable)
				: kittyRepository.search(term, onlyAdoptable, KittyStatus.INACTIVE, pageable);
		
		return new ApiPaginationDto<>(kitties, ListKittiesResponse::new);
	}

	@Transactional(readOnly = true)
	public KittyDetailResponse findById(UUID id) {
		var kitty = kittyRepository.findById(id).orElseThrow(EntityNotFoundException::new);
		
		return new KittyDetailResponse(kitty);
	}

	@Transactional
	public KittyDetailResponse create(CreateKittyRequest request) {		
		var kitty = Kitty.builder()
				.name(request.name())
				.sex(request.sex())
				.birthDate(
							KittyBirthDate.builder()
								.precision(request.dob().precision())
								.date(request.dob().date())
								.build()
						)
				.coat(kittyCoatService.findOrCreate(request.coat()))
				.neuteredDate(request.neuteredDate())
				.intakeNotes(request.intakeNotes())
				.temperament(request.temperament())
				.observations(request.observations())
				.build();
		
		kitty.getPersonality().setKitty(kitty);
		kitty.getClinicalHistory().setKitty(kitty);
		kitty = kittyRepository.save(kitty);
		
		if(request.profileImage() != null) {			
			var kittyImage = kittyImageService.saveProfileImage(request.profileImage(), kitty);
			
			kitty.setProfileImage(kittyImage);
			kitty = kittyRepository.save(kitty);
		}
		
		return new KittyDetailResponse(kitty);
	}
	
	@Transactional
	public KittyDetailResponse update(@Valid UpdateKittyRequest request) {
		var kitty = kittyRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);
		validateStatusTransition(kitty.getStatus(), request.status());

		kitty.setName(request.name());
		kitty.setStatus(request.status());
		kitty.setSex(request.sex());
		kitty.setBirthDate(
				KittyBirthDate.builder()
					.precision(request.dob().precision())
					.date(request.dob().date())
					.build()
			);
		kitty.setCoat(kittyCoatService.findOrCreate(request.coat()));
		kitty.setNeuteredDate(request.neuteredDate());
		kitty.setIntakeNotes(request.intakeNotes());
		kitty.setTemperament(request.temperament());
		kitty.setObservations(request.observations());
		
		return new KittyDetailResponse(kittyRepository.save(kitty));
	}

	@Transactional
	public KittyDetailResponse updateStatus(UUID id, KittyStatus status) {
		var kitty = kittyRepository.findById(id).orElseThrow(EntityNotFoundException::new);
		validateStatusTransition(kitty.getStatus(), status);
		kitty.setStatus(status);
		return new KittyDetailResponse(kittyRepository.save(kitty));
	}

	private void validateStatusTransition(KittyStatus current, KittyStatus next) {
		if (next == KittyStatus.ADOPTED && current != KittyStatus.ADOPTED) {
			throw new ApiErrorException(HttpStatus.BAD_REQUEST, "Para alterar para adotado, registre uma adoção");
		}
		if (current == KittyStatus.ADOPTED && next != KittyStatus.ADOPTED) {
			throw new ApiErrorException(HttpStatus.BAD_REQUEST, "Para alterar o status de um gatinho adotado, registre uma devolução");
		}
	}
	
	@Transactional
	public void delete(UUID id) {
		var kitty = kittyRepository.findById(id).orElseThrow(EntityNotFoundException::new);
		
		kitty.setProfileImage(null); // para não conflitar com a deleção em cascata, uma vez que a imagem de perfil já faz parte da lista de imagens da entidade
		kitty.getKittyImages().forEach(image -> kittyImageService.deleteImage(String.format("%s.%s", image.getId().toString(), image.getExt()))); // deleta os arquivos das imagens
		
		kittyRepository.delete(kitty);
	}

	@Transactional
	public void setPersonality(@Valid KittyPersonalityReqRes req) {
		var kitty = kittyRepository.findById(req.id()).orElseThrow(EntityNotFoundException::new);
		var personality = kitty.getPersonality();

		if (personality == null) {
			personality = new KittyPersonality();
			personality.setKitty(kitty);
			kitty.setPersonality(personality);
		}

		personality.update(req);
		kittyRepository.save(kitty);
	}
	
	@Transactional(readOnly = true)
	public ApiPaginationDto<PendingNeuterResponse> findPendingNeuter(Pageable pageable) {
	    var page = kittyRepository.findPendingNeuter(LocalDate.now().minusMonths(NEUTER_AGE_MONTHS), KittyStatus.INACTIVE, pageable);

	    return new ApiPaginationDto<>(page, PendingNeuterResponse::of);
	}
	
	@Transactional(readOnly = true)
	public byte[] exportKittyData(UUID id) throws IOException {
		var kitty = kittyRepository.findById(id).orElseThrow(EntityNotFoundException::new);

		String photo = null;
		KittyImage image = kitty.getProfileImage();
		if (image != null) {
			Resource resource = kittyImageService.findByFileName(image.getId() + "." + image.getExt());
			String type = image.getExt().equals("jpg") ? "jpeg" : image.getExt();
			photo = "data:image/" + type + ";base64,"
					+ Base64.getEncoder().encodeToString(resource.getContentAsByteArray());
		}
		String logo = "data:image/png;base64," + Base64.getEncoder().encodeToString(new ClassPathResource("logo.png").getContentAsByteArray());;

		Context ctx = new Context(Locale.forLanguageTag("pt-BR"));
		ctx.setVariable("kitty", kitty);
		ctx.setVariable("photo", photo);
		ctx.setVariable("logo", logo);

		String html = templateEngine.process("kitty/kitty-sheet", ctx);

		try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			PdfRendererBuilder builder = new PdfRendererBuilder();
			builder.useFastMode();
			builder.withHtmlContent(html, null);
			builder.toStream(out);
			builder.run();
			return out.toByteArray();
		}
	}
	
}

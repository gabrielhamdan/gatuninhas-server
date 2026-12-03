package org.gatuninhas.api.service;

import org.gatuninhas.api.dto.KittyDetailResponse;
import org.gatuninhas.api.exception.ApiErrorException;
import org.gatuninhas.api.model.Kitty;
import org.gatuninhas.api.model.KittyImage;
import org.gatuninhas.api.repository.KittyImageRepository;
import org.gatuninhas.api.repository.KittyRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.List;
import java.util.UUID;
import org.apache.commons.io.FilenameUtils;

@Service
public class KittyImageService {
	
	private final List<String> SUPPORTED_EXT;
	
	private final String UPLOAD_DIR;
	
	private final KittyImageRepository kittyImageRepository;
	
	private final KittyRepository kittyRepository;
	
	public KittyImageService(
			@Value("#{'${kitty.img.extensions}'.split(',')}") List<String> supportedExt,
			@Value("${app.upload-dir}") String uploadDir,
			KittyImageRepository kittyImageRepository,
			KittyRepository kittyRepository) {
		this.SUPPORTED_EXT = supportedExt;
		this.UPLOAD_DIR = uploadDir;
		this.kittyImageRepository = kittyImageRepository;
		this.kittyRepository = kittyRepository;
	}
	
	@Transactional
	public KittyImage saveProfileImage(MultipartFile imageFile, Kitty kitty) {
		return saveImage(imageFile, kitty);
	}

	@Transactional
	public KittyDetailResponse replaceProfileImage(UUID kittyId, MultipartFile imageFile) {
		var kitty = kittyRepository.findById(kittyId).orElseThrow(EntityNotFoundException::new);
		var previous = kitty.getProfileImage();
		var newImage = saveImage(imageFile, kitty);

		kitty.setProfileImage(newImage);
		if (previous != null) {
			kitty.getKittyImages().remove(previous);
		}
		kitty = kittyRepository.saveAndFlush(kitty);

		if (previous != null) {
			deleteImage(String.format("%s.%s", previous.getId(), previous.getExt()));
		}

		return new KittyDetailResponse(kitty);
	}

	@Transactional
	public KittyDetailResponse addImages(UUID kittyId, List<MultipartFile> imageFiles) {
		if (imageFiles == null || imageFiles.isEmpty()) {
			throw new ApiErrorException(HttpStatus.BAD_REQUEST, "Envie ao menos uma imagem");
		}
		var kitty = kittyRepository.findById(kittyId).orElseThrow(EntityNotFoundException::new);

		for (var file : imageFiles) {
			saveImage(file, kitty);
		}

		return new KittyDetailResponse(kittyRepository.saveAndFlush(kitty));
	}

	@Transactional
	public KittyDetailResponse deleteGalleryImage(String fileName) {
		UUID imageId;
		try {
			imageId = UUID.fromString(FilenameUtils.getBaseName(fileName));
		} catch (IllegalArgumentException e) {
			throw new EntityNotFoundException("Imagem não encontrada");
		}

		var image = kittyImageRepository.findById(imageId)
				.orElseThrow(() -> new EntityNotFoundException("Imagem não encontrada"));
		var kitty = image.getKitty();

		if (kitty.getProfileImage() != null && image.getId().equals(kitty.getProfileImage().getId())) {
			throw new ApiErrorException(HttpStatus.BAD_REQUEST, "Para alterar a foto de perfil, envie uma nova foto");
		}

		var storedFileName = String.format("%s.%s", image.getId(), image.getExt());
		kitty.getKittyImages().removeIf(img -> img.getId().equals(imageId));
		kittyRepository.touch(kitty.getId());
		kitty = kittyRepository.saveAndFlush(kitty);
		deleteImage(storedFileName);

		return new KittyDetailResponse(kitty);
	}

	private KittyImage saveImage(MultipartFile imageFile, Kitty kitty) {
		if (imageFile == null || imageFile.isEmpty()) {
			throw new ApiErrorException(HttpStatus.BAD_REQUEST, "Arquivo de imagem obrigatório");
		}
		var rawExt = FilenameUtils.getExtension(imageFile.getOriginalFilename());
		var ext = rawExt == null ? "" : rawExt.toLowerCase();

		if (!SUPPORTED_EXT.contains(ext)) {
			throw new ApiErrorException(HttpStatus.BAD_REQUEST, "Extensão de imagem inválida");
		}

		var kittyImage = KittyImage.builder()
				.ext(ext)
				.kitty(kitty)
				.build();

		kittyImage = kittyImageRepository.save(kittyImage);
		kitty.getKittyImages().add(kittyImage);
		kittyRepository.touch(kitty.getId());

		try {
			var uploadPath = Paths.get(UPLOAD_DIR);
			Files.createDirectories(uploadPath);
			imageFile.transferTo(uploadPath.resolve(String.format("%s.%s", kittyImage.getId(), ext)));
		} catch (IOException e) {
			throw new RuntimeException("Erro ao salvar imagem", e);
		}

		return kittyImage;
	}

	public Resource findByFileName(String fileName) {
		var path = Paths.get(UPLOAD_DIR, fileName);
		Resource resource;

		try {
			resource = new UrlResource(path.toUri());
		} catch (MalformedURLException e) {
			throw new RuntimeException("URL inválida", e);
		}

		if (!resource.exists() || !resource.isReadable())
			throw new EntityNotFoundException("Imagem não encontrada");

		return resource;
	}
	
	public void deleteImage(String fileName) {
		var f = Paths.get(UPLOAD_DIR, fileName).toFile();
		
		if (f.exists())
			f.delete();
	}

}

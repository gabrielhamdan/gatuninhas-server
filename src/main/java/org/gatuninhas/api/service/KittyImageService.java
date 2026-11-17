package org.gatuninhas.api.service;

import org.gatuninhas.api.model.Kitty;
import org.gatuninhas.api.model.KittyImage;
import org.gatuninhas.api.repository.KittyImageRepository;
import org.gatuninhas.api.repository.KittyRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.List;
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
		var ext = FilenameUtils.getExtension(imageFile.getOriginalFilename());

		if (!SUPPORTED_EXT.contains(ext))
			throw new IllegalArgumentException("Extensão de imagem inválida");
				
		var kittyImage = KittyImage.builder()
				.ext(ext)
				.kitty(kitty)
				.build();
		
		kittyImage = kittyImageRepository.save(kittyImage);
		kittyRepository.touch(kitty.getId());
		
		try {
			imageFile.transferTo(Paths.get(UPLOAD_DIR, String.format("%s.%s", kittyImage.getId(), ext)));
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

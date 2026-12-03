package org.gatuninhas.api.controller;

import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.dto.KittyDetailResponse;
import org.gatuninhas.api.service.KittyImageService;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Imagens de gatinhos", description = "CRUD relacionado às imagens dos cadastros de gatinhos")
@RestController
@RequestMapping("/kitty-images")
@RequiredArgsConstructor
public class KittyImageController {
	
	private final KittyImageService kiImageService;
	
	@Operation(summary = "Pesquisa imagem por nome", description = "Pesquisa a imagem de um gatinho a partir do nome do arquivo.")
	@GetMapping("/{fileName}")
	public ResponseEntity<Resource> findByFileName(@PathVariable String fileName) {
		var resource = kiImageService.findByFileName(fileName);
		
		return ResponseEntity.ok()
				.contentType(MediaTypeFactory.getMediaType(resource).orElse(MediaType.APPLICATION_OCTET_STREAM))
				.body(resource);
	}

	@Operation(summary = "Altera foto de perfil", description = "Substitui a foto de perfil de um gatinho.")
	@PutMapping(value = "/kitty/{kittyId}/profile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<KittyDetailResponse> updateProfileImage(
			@PathVariable("kittyId") UUID kittyId,
			@RequestParam("file") MultipartFile file) {
		return ResponseEntity.ok(kiImageService.replaceProfileImage(kittyId, file));
	}

	@Operation(summary = "Adiciona imagens", description = "Adiciona uma ou mais imagens à galeria do gatinho.")
	@PostMapping(value = "/kitty/{kittyId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<KittyDetailResponse> addImages(
			@PathVariable("kittyId") UUID kittyId,
			@RequestParam("files") List<MultipartFile> files) {
		return ResponseEntity.ok(kiImageService.addImages(kittyId, files));
	}

	@Operation(summary = "Exclui imagem da galeria", description = "Remove uma imagem da galeria de um gatinho.")
	@DeleteMapping("/{fileName}")
	public ResponseEntity<KittyDetailResponse> deleteGalleryImage(@PathVariable String fileName) {
		return ResponseEntity.ok(kiImageService.deleteGalleryImage(fileName));
	}

}

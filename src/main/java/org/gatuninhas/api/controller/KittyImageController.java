package org.gatuninhas.api.controller;

import org.gatuninhas.api.service.KittyImageService;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}

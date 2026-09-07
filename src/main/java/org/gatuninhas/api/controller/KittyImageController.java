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

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/kitty-images")
@RequiredArgsConstructor
public class KittyImageController {
	
	private final KittyImageService kiImageService;
	
	@GetMapping("/{fileName}")
	public ResponseEntity<Resource> findByFileName(@PathVariable String fileName) {
		var resource = kiImageService.findByFileName(fileName);
		
		return ResponseEntity.ok()
				.contentType(MediaTypeFactory.getMediaType(resource).orElse(MediaType.APPLICATION_OCTET_STREAM))
				.body(resource);
	}

}

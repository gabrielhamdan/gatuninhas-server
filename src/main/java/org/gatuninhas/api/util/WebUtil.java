package org.gatuninhas.api.util;

import java.net.URI;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public class WebUtil {
	
	public static URI toServerUrl(String... pathSegments) {
		return ServletUriComponentsBuilder.fromCurrentContextPath()
				.pathSegment(pathSegments)
				.build()
				.toUri();
	}

}

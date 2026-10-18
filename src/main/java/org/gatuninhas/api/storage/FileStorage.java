package org.gatuninhas.api.storage;

import java.util.Set;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorage {

    String save(String folder, MultipartFile file, Set<String> allowedTypes);

    Resource load(String folder, String key);

    void delete(String folder, String key);
}

package org.gatuninhas.api.storage;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityNotFoundException;

@Component
public class LocalFileStorage implements FileStorage {

    private static final Tika TIKA = new Tika();

    private final Path root;

    public LocalFileStorage(@Value("${app.upload-dir}") Path root) {
        this.root = root.toAbsolutePath().normalize();
    }

    @Override
    public String save(String folder, MultipartFile file, Set<String> allowedTypes) {
        try (InputStream in = file.getInputStream()) {
            String type = TIKA.detect(in);
            if (!allowedTypes.contains(type))
                throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de arquivo não permitido");

            Path dir = resolveFolder(folder);
            Files.createDirectories(dir);
            
            String extension = MediaTypeFactory.getMediaType(file.getResource())
            	    .map(MediaType::getSubtype)
            	    .orElse("");

            String key = UUID.randomUUID().toString() + (extension.isEmpty() ? "" : String.format(".%s", extension));
            file.transferTo(dir.resolve(key));
            return key;
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao salvar arquivo", e);
        }
    }

    @Override
    public Resource load(String folder, String key) {
        Path path = resolveFile(folder, key);
        if (!Files.exists(path))
            throw new EntityNotFoundException();
        return new FileSystemResource(path);
    }

    @Override
    public void delete(String folder, String key) {
        try {
            Files.deleteIfExists(resolveFile(folder, key));
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao excluir arquivo", e);
        }
    }

    private Path resolveFolder(String folder) {
        Path dir = root.resolve(folder).normalize();
        if (!dir.startsWith(root))
            throw new IllegalArgumentException("Pasta inválida");
        return dir;
    }

    private Path resolveFile(String folder, String key) {
        Path dir = resolveFolder(folder);
        Path path = dir.resolve(key).normalize();
        if (!path.startsWith(dir))
            throw new IllegalArgumentException("Chave inválida");
        return path;
    }
}

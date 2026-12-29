package com.gocoffe.api.coffees.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Component
public class PhotoStorage {

    private static final Logger log = LoggerFactory.getLogger(PhotoStorage.class);

    private final Path directory;

    public PhotoStorage(@Value("${gocoffe.photos.directory}") Path directory) {
        this.directory = directory;
    }

    public String save(byte[] content, String extension) {
        try {
            String filename = UUID.randomUUID() + "." + extension;

            Files.createDirectories(directory);

            Path pathFile = directory.resolve(filename);

            Files.write(pathFile, content);

            return filename;
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Não foi possível salvar o arquivo no servidor.", e
            );
        }
    }

    public void delete(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }

        try {
            Files.deleteIfExists(directory.resolve(filename));
        } catch (IOException e) {
            log.warn("Não foi possível apagar a foto {}.", filename, e);
        }
    }
}

package com.gocoffe.api.coffees.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhotoStorageTest {

    private static final byte[] CONTENT = {1, 2, 3};

    @TempDir
    private Path tempDir;

    private Path directory;
    private PhotoStorage photoStorage;

    @BeforeEach
    void setUp() {
        // A pasta ainda não existe: o save precisa criá-la.
        directory = tempDir.resolve("uploads/photos");
        photoStorage = new PhotoStorage(directory);
    }

    @Test
    void shouldSaveContentInDirectory() throws Exception {
        String filename = photoStorage.save(CONTENT, "jpg");

        assertArrayEquals(CONTENT, Files.readAllBytes(directory.resolve(filename)));
    }

    @Test
    void shouldReturnOnlyGeneratedFilename() throws Exception {
        String filename = photoStorage.save(CONTENT, "jpg");

        assertTrue(filename.matches("[0-9a-f-]{36}\\.jpg"), "Nome inesperado: " + filename);
    }

    @Test
    void shouldGenerateDifferentFilenamesForSameContent() throws Exception {
        String first = photoStorage.save(CONTENT, "jpg");
        String second = photoStorage.save(CONTENT, "jpg");

        assertNotEquals(first, second);
        assertTrue(Files.exists(directory.resolve(first)));
        assertTrue(Files.exists(directory.resolve(second)));
    }

    @Test
    void shouldThrowExceptionWhenDirectoryCannotBeCreated() throws Exception {
        // Existe um arquivo no lugar onde deveria ficar a pasta.
        Path file = Files.createFile(tempDir.resolve("occupied"));
        PhotoStorage brokenStorage = new PhotoStorage(file);

        assertThrows(UncheckedIOException.class, () -> brokenStorage.save(CONTENT, "jpg"));
    }

    @Test
    void shouldDeletePhoto() {
        String filename = photoStorage.save(CONTENT, "jpg");

        photoStorage.delete(filename);

        assertFalse(Files.exists(directory.resolve(filename)));
    }

    @Test
    void shouldIgnoreDeleteWhenThereIsNoPhoto() {
        assertDoesNotThrow(() -> photoStorage.delete(null));
        assertDoesNotThrow(() -> photoStorage.delete("missing.jpg"));
    }

    @Test
    void shouldNotThrowExceptionWhenPhotoCannotBeDeleted() throws Exception {
        // Uma pasta com conteúdo não pode ser apagada: provoca o IOException.
        Path locked = Files.createDirectories(directory.resolve("locked"));
        Files.createFile(locked.resolve("file.txt"));

        assertDoesNotThrow(() -> photoStorage.delete("locked"));
        assertTrue(Files.exists(locked));
    }
}

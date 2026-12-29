package com.gocoffe.api.coffees.model;

import com.gocoffe.api.common.InvalidPhotoException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PhotoTypeTest {

    @Test
    void shouldDetectJpeg() {
        PhotoType type = PhotoType.detect(hex("FFD8FFE000104A46"));

        assertEquals(PhotoType.JPEG, type);
        assertEquals("jpg", type.getExtension());
    }

    @Test
    void shouldDetectPng() {
        PhotoType type = PhotoType.detect(hex("89504E470D0A1A0A0000000D"));

        assertEquals(PhotoType.PNG, type);
        assertEquals("png", type.getExtension());
    }

    @Test
    void shouldDetectWebp() {
        PhotoType type = PhotoType.detect(text("RIFF1234WEBPVP8 "));

        assertEquals(PhotoType.WEBP, type);
        assertEquals("webp", type.getExtension());
    }

    @Test
    void shouldRejectWavEvenStartingWithRiff() {
        assertInvalid(text("RIFF1234WAVEfmt "));
    }

    @Test
    void shouldRejectExecutable() {
        assertInvalid(hex("4D5A90000300000004000000"));
    }

    @Test
    void shouldRejectIncompleteSignature() {
        assertInvalid(hex("FFD8"));
        assertInvalid(hex("89504E47"));
        assertInvalid(text("RIFF1234WEB"));
    }

    @Test
    void shouldRejectEmptyOrNullContent() {
        assertInvalid(new byte[0]);
        assertInvalid(null);
    }

    private static void assertInvalid(byte[] content) {
        InvalidPhotoException exception = assertThrows(
                InvalidPhotoException.class,
                () -> PhotoType.detect(content)
        );

        assertEquals("A foto deve ser JPEG, PNG ou WebP.", exception.getMessage());
    }

    private static byte[] hex(String value) {
        return HexFormat.of().parseHex(value);
    }

    private static byte[] text(String value) {
        return value.getBytes(StandardCharsets.US_ASCII);
    }
}

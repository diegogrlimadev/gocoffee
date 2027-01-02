package com.gocoffe.api.coffees.model;

import com.gocoffe.api.common.InvalidPhotoException;

public enum PhotoType {
    JPEG("jpg"),
    PNG("png"),
    WEBP("webp");

    private final String extension;

    PhotoType(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }


    public static PhotoType detect(byte[] content) {

        if (matches(content, 0, 0xFF, 0xD8, 0xFF)) {
            return JPEG;
        }

        if(matches(content,0, 0x89, 0x50, 0x4E, 0x47,
                0x0D, 0x0A, 0x1A, 0x0A)){
            return PNG;
        }

        if (matches(content, 0, 'R', 'I', 'F', 'F')
                && matches(content, 8, 'W', 'E', 'B', 'P')) {
            return WEBP;
        }

        throw new InvalidPhotoException(
                "A foto deve ser JPEG, PNG ou WebP."
        );
    }

    private static boolean matches(
            byte[] content, int offset, int... signature) {

        if (content == null
                || offset < 0
                || offset > content.length - signature.length) {
            return false;
        }

        for (int i = 0; i < signature.length; i++) {
            if (Byte.toUnsignedInt(content[offset + i])
                    != signature[i]) {
                return false;
            }
        }

        return true;
    }
}

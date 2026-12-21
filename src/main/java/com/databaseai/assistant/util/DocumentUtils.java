package com.databaseai.assistant.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

public final class DocumentUtils {

    private DocumentUtils() {

    }

    public static String generateDocumentId(
            String databaseName,
            String schemaName,
            String tableName
    ) {

        String identity = "DATABASE_SCHEMA:"
                + databaseName
                + ":"
                + schemaName
                + ":"
                + tableName;

        return UUID.nameUUIDFromBytes(
                identity.getBytes(StandardCharsets.UTF_8)
        ).toString();

    }

    public static String generateFingerPrint(
            String content
    ) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "Unable to generate document fingerprint",
                    exception
            );
        }

    }

}

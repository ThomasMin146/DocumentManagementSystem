package sk.thomas.document.dto;

import java.util.UUID;

public record DocumentResponse(
        UUID id,
        String name,
        String description,
        String fileName,
        String contentType,
        long size,
        String status
) {}

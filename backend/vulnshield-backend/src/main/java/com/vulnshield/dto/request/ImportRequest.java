package com.vulnshield.dto.request;

import com.vulnshield.entity.ImportSource;

/** Metadata for an import. The actual CSV file is sent as multipart file data. */
public record ImportRequest(
        ImportSource source,
        String fileName,
        boolean validateOnly
) {
}

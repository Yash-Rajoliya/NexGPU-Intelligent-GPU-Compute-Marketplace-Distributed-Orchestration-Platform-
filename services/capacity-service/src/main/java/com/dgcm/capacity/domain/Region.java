package com.dgcm.capacity.domain;

import java.util.Locale;

public record Region(
        String code,
        String displayName,
        String geography,
        boolean active
) {
    public Region {
        code = code != null ? code.trim().toLowerCase(Locale.ROOT) : "us-east-1";
        displayName = (displayName != null && !displayName.isBlank()) ? displayName.trim() : code;
        geography = (geography != null && !geography.isBlank()) ? geography.trim() : "Global";
    }

    public static Region ofCode(String code) {
        String normalized = (code != null && !code.isBlank()) ? code.trim().toLowerCase(Locale.ROOT) : "us-east-1";
        return new Region(normalized, normalized, "Global", true);
    }
}
package com.recruitcrm.candidate.util;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Utility helpers for normalizing user inputs (emails, skill names, currency codes).
 */
public final class NormalizationUtil {

    private NormalizationUtil() {
    }

    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public static String normalizeSkillName(String name) {
        if (name == null) {
            return null;
        }
        return name.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    public static List<String> normalizeSkillList(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return Collections.emptyList();
        }
        return skills.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(NormalizationUtil::normalizeSkillName)
                .distinct()
                .toList();
    }

    public static String normalizeCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            return "USD";
        }
        return currency.trim().toUpperCase(Locale.ROOT);
    }
}

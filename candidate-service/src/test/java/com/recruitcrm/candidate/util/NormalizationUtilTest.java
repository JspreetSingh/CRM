package com.recruitcrm.candidate.util;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NormalizationUtilTest {

    @Test
    void normalizeEmail_trimsAndLowercases() {
        assertEquals("alice@example.com", NormalizationUtil.normalizeEmail("  Alice@Example.COM  "));
        assertNull(NormalizationUtil.normalizeEmail(null));
    }

    @Test
    void normalizeSkillName_collapsesSpacesAndLowercases() {
        assertEquals("spring boot", NormalizationUtil.normalizeSkillName("  Spring   Boot  "));
    }

    @Test
    void normalizeSkillList_filtersBlanksAndDeduplicates() {
        List<String> result = NormalizationUtil.normalizeSkillList(
                Arrays.asList("Java", "  java ", "", null, "Spring  Boot", "spring boot")
        );
        assertEquals(List.of("java", "spring boot"), result);
    }

    @Test
    void normalizeCurrency_defaultsToUsd() {
        assertEquals("USD", NormalizationUtil.normalizeCurrency("   "));
        assertEquals("USD", NormalizationUtil.normalizeCurrency(null));
        assertEquals("INR", NormalizationUtil.normalizeCurrency("inr"));
    }
}

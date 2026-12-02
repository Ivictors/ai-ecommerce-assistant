package com.victor.ecommerce.application.chat;

public record EnglishCoachingOptions(EnglishCoachingMode mode, EnglishCorrectionIntensity intensity,
                                     EnglishExplanationLanguage explanationLanguage) {
    public EnglishCoachingOptions {
        if (mode == null || intensity == null || explanationLanguage == null) {
            throw new IllegalArgumentException("English coaching options are required");
        }
    }
}

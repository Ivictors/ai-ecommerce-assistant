package com.victor.ecommerce.infrastructure.ai.dto;

import java.util.List;

public record EnglishCoachingResponse(String originalText, String correctedText, String explanation,
                                      List<String> alternatives, String classification) {
}

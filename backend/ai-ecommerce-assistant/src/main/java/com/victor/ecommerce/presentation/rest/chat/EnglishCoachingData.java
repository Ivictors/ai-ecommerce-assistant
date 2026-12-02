package com.victor.ecommerce.presentation.rest.chat;

import java.util.List;

public record EnglishCoachingData(String originalText, String correctedText, String explanation,
                                  List<String> alternatives, String classification) {
}

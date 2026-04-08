package com.vijay.springai.model;

import java.util.List;

public record AnalysisResult(
        String sentiment,
        List<String> keyPoints,
        String suggestedAction,
        Double confidence
) {
}

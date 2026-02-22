package com.freeai.customresume.model;

import lombok.Data;

import java.util.Set;

@Data
public class AnalyzeResponse {
    private int matchScore;
    private Set<String> matchedKeywords;
    private Set<String> missingKeywords;
    private String suggestionsRaw;
}
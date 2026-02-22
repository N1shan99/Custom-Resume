package com.freeai.customresume.model;

import lombok.Data;
import java.util.List;

@Data
public class ApplyRequest {
    private String resume;
    private List<Suggestion> approvedSuggestions;
}
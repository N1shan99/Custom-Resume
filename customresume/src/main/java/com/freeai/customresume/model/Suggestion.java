package com.freeai.customresume.model;

import lombok.Data;

@Data
public class Suggestion {

    private String section;
    private String type;
    private String description;
    private String latex_path;

    // For apply logic
    public String getImprovement() {
        return description;
    }
}
package com.freeai.customresume.model;

import lombok.Data;

@Data
public class ApplyResponse {
    private String updatedResume;
    private String diff;
    private boolean modified;
}
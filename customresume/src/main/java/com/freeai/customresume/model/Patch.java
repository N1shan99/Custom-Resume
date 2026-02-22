package com.freeai.customresume.model;

import lombok.Data;

@Data
public class Patch {
    private String before;
    private String after;
    private boolean modify;
}
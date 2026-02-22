package com.freeai.customresume.util;

import java.util.*;
import java.util.regex.*;

public class KeywordUtil {

    private static final List<String> TECH_KEYWORDS = List.of(
            "java", "spring", "spring boot", "kafka",
            "microservices", "mysql", "mongodb",
            "docker", "kubernetes", "aws",
            "rest", "api", "event-driven",
            "redis", "ci/cd", "git", "react"
    );

    public static Set<String> extractKeywords(String text) {

        String lower = text.toLowerCase();
        Set<String> found = new HashSet<>();

        for (String keyword : TECH_KEYWORDS) {
            if (lower.contains(keyword)) {
                found.add(keyword);
            }
        }

        return found;
    }
}
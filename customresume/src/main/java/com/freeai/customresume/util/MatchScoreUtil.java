package com.freeai.customresume.util;

import java.util.*;

public class MatchScoreUtil {

    public static int calculateScore(Set<String> resumeKeywords,
                                     Set<String> jdKeywords) {

        if (jdKeywords.isEmpty()) return 0;

        int matched = 0;

        for (String keyword : jdKeywords) {
            if (resumeKeywords.contains(keyword)) {
                matched++;
            }
        }

        double score = ((double) matched / jdKeywords.size()) * 100;

        return (int) Math.round(score);
    }
}
package com.freeai.customresume.util;

import com.github.difflib.DiffUtils;
import com.github.difflib.patch.AbstractDelta;
import com.github.difflib.patch.Patch;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DiffUtil {

    public static String generateDiff(String original, String revised) {

        List<String> originalLines = Arrays.asList(original.split("\n"));
        List<String> revisedLines = Arrays.asList(revised.split("\n"));

        Patch<String> patch = DiffUtils.diff(originalLines, revisedLines);

        StringBuilder diffBuilder = new StringBuilder();

        for (AbstractDelta<String> delta : patch.getDeltas()) {
            diffBuilder.append("Change Type: ")
                       .append(delta.getType())
                       .append("\n");

            diffBuilder.append("Original: ")
                       .append(delta.getSource().getLines())
                       .append("\n");

            diffBuilder.append("Revised: ")
                       .append(delta.getTarget().getLines())
                       .append("\n\n");
        }

        return diffBuilder.toString();
    }

    public static String generateSectionDiff(String original, String updated) {

        Map<String, String> originalSections = extractSections(original);
        Map<String, String> updatedSections = extractSections(updated);

        StringBuilder diff = new StringBuilder();

        for (String section : originalSections.keySet()) {

            String before = originalSections.get(section);
            String after = updatedSections.get(section);

            if (after != null && !before.equals(after)) {
                diff.append("Section Modified: ").append(section).append("\n");
                diff.append("Before:\n").append(before).append("\n\n");
                diff.append("After:\n").append(after).append("\n\n");
            }
        }

        return diff.toString();
    }

    private static Map<String, String> extractSections(String latex) {

        Map<String, String> sections = new LinkedHashMap<>();

        Pattern pattern = Pattern.compile(
                "\\\\section\\*\\{([^}]*)\\}([\\s\\S]*?)(?=\\\\section\\*\\{|\\\\end\\{document\\})"
        );

        Matcher matcher = pattern.matcher(latex);

        while (matcher.find()) {
            String sectionName = matcher.group(1).trim();
            String content = matcher.group(2).trim();
            sections.put(sectionName, content);
        }

        return sections;
    }
}
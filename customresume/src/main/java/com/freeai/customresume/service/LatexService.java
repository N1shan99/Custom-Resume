package com.freeai.customresume.service;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class LatexService {

    public Map<String, String> extractSections(String latex) {

        Map<String, String> sections = new LinkedHashMap<>();

        Pattern pattern = Pattern.compile(
                "\\\\section\\*\\{([^}]+)}([\\s\\S]*?)(?=\\\\section\\*\\{|\\\\end\\{document\\})"
        );

        Matcher matcher = pattern.matcher(latex);

        while (matcher.find()) {
            sections.put(
                    matcher.group(1).trim(),
                    matcher.group(2).trim()
            );
        }

        return sections;
    }

    public String replaceSection(
            String latex,
            String sectionName,
            String newContent
    ) {

        Pattern pattern = Pattern.compile(
                "(\\\\section\\*\\{" + Pattern.quote(sectionName) + "\\})([\\s\\S]*?)(?=\\\\section\\*\\{|\\\\end\\{document\\})"
        );

        Matcher matcher = pattern.matcher(latex);

        if (matcher.find()) {
            return matcher.replaceFirst(
                    matcher.group(1) + "\n" + newContent + "\n"
            );
        }

        return latex;
    }

    public String applyPatches(
            String section,
            java.util.List<com.freeai.customresume.model.Patch> patches
    ) {

        String updated = section;

        for (var patch : patches) {
            if (patch.isModify()) {
                updated = updated.replace(
                        patch.getBefore(),
                        patch.getAfter()
                );
            }
        }

        return updated;
    }
}
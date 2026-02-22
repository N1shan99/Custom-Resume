package com.freeai.customresume.controller;

import com.freeai.customresume.model.Patch;
import com.freeai.customresume.service.GroqService;
import com.freeai.customresume.service.LatexService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.*;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ResumeController {

    private final LatexService latexService;
    private final GroqService groqService;

    @GetMapping("/")
    public String uploadPage() {
        return "upload";
    }

    @PostMapping("/upload")
    public String uploadResume(
            @RequestParam MultipartFile resumeFile,
            Model model
    ) throws Exception {

        String resume =
                new String(resumeFile.getBytes());

        Map<String, String> sections =
                latexService.extractSections(resume);

        model.addAttribute("resume", resume);
        model.addAttribute("sections", sections);

        return "select-section";
    }

    @PostMapping("/generate-patches")
    public String generatePatches(
            @RequestParam String resume,
            @RequestParam String sectionName,
            @RequestParam String jobDesc,
            Model model
    ) throws Exception {

        String sectionContent =
                latexService.extractSections(resume)
                        .get(sectionName);

        String patchesJson =
                groqService.generateSectionPatches(
                        sectionName,
                        sectionContent,
                        jobDesc
                );

        log.info("Generated patches JSON: {}", patchesJson);

        // 🔥 1. Remove markdown fences
        patchesJson = patchesJson
                .replace("```json", "")
                .replace("```", "")
                .trim();

        // 🔥 2. Fix LaTeX backslash escaping
        patchesJson = fixLatexEscapes(patchesJson);

        log.info("Generated patches SANITIZED: {}", patchesJson);

        ObjectMapper mapper = new ObjectMapper();

        List<Patch> patches =
                mapper.readValue(
                        patchesJson,
                        new TypeReference<List<Patch>>() {}
                );

        model.addAttribute("resume", resume);
        model.addAttribute("sectionName", sectionName);
        model.addAttribute("patches", patches);

        return "patches";
    }

    private String fixLatexEscapes(String json) {

        // Replace single backslashes that are not valid JSON escapes
        return json.replaceAll(
                "(?<!\\\\)\\\\(?![\"\\\\/bfnrtu])",
                "\\\\\\\\"
        );
    }
}
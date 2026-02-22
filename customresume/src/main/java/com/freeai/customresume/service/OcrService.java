package com.freeai.customresume.service;

import net.sourceforge.tess4j.Tesseract;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@Service
public class OcrService {

    public String extractText(MultipartFile file) throws Exception {
//        File convFile = File.createTempFile("upload", ".png");
        File convFile = File.createTempFile("upload", file.getOriginalFilename());
        file.transferTo(convFile);

        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath("D:\\project8\\tesseract\\tessdata");
        tesseract.setLanguage("eng");

        return tesseract.doOCR(convFile);
    }
}
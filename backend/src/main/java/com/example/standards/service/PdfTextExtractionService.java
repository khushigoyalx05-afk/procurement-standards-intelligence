package com.example.standards.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class PdfTextExtractionService {

    public String extractText(MultipartFile file)
            throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "PDF file is empty"
            );
        }

        String contentType =
                file.getContentType();

        if (contentType == null
                || !contentType.equalsIgnoreCase(
                "application/pdf")) {

            throw new IllegalArgumentException(
                    "Only PDF files are supported"
            );
        }

        try (PDDocument document =
                     Loader.loadPDF(file.getBytes())) {

            PDFTextStripper stripper =
                    new PDFTextStripper();

            String text =
                    stripper.getText(document);

            if (text == null || text.isBlank()) {
                throw new IllegalArgumentException(
                        "No extractable text found in the PDF"
                );
            }

            return text.trim();
        }
    }
}
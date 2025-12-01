package com.rupa.complianceai.service.impl;

import com.rupa.complianceai.service.PdfProcessingService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



import java.io.File;
import java.io.IOException;

@Service
@Slf4j
public class PdfProcessingServiceImpl implements PdfProcessingService {
    private static final Logger log = LoggerFactory.getLogger(PdfProcessingServiceImpl.class);

    @Override
    public String extractText(String pdfFilePath) throws IOException {
        File file = new File(pdfFilePath);

        if (!file.exists()) {
            throw new IOException("PDF file not found: " + pdfFilePath);
        }

        try (PDDocument document = PDDocument.load(file)) {

            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);

            log.info("Extracted {} characters from PDF {}", text.length(), pdfFilePath);

            return text;

        } catch (Exception e) {
            log.error("Error extracting text from PDF: {}", e.getMessage());
            throw new IOException("Failed to process PDF", e);
        }
    }
}

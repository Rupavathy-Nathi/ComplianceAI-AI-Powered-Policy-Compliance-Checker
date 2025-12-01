package com.rupa.complianceai.service;

import java.io.IOException;

public interface PdfProcessingService {

    String extractText(String pdfFilePath) throws IOException;

}

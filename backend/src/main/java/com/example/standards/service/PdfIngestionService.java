package com.example.standards.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class PdfIngestionService {

    private final VectorStore vectorStore;

    public PdfIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public int ingestPdf(MultipartFile file) throws IOException {

        InputStreamResource resource =
                new InputStreamResource(file.getInputStream());

        PdfDocumentReaderConfig config =
                PdfDocumentReaderConfig.builder()
                        .withPagesPerDocument(1)
                        .build();

        PagePdfDocumentReader reader =
                new PagePdfDocumentReader(
                        resource,
                        config
                );

        List<Document> documents = reader.get();

        TokenTextSplitter splitter =
                TokenTextSplitter.builder()
                        .build();

        List<Document> chunks =
                splitter.apply(documents);

        for (Document document : chunks) {
            document.getMetadata().put(
                    "source",
                    file.getOriginalFilename()
            );

            document.getMetadata().put(
                    "sourceType",
                    "PROCUREMENT_DOCUMENT"
            );


        }

        vectorStore.add(chunks);

        return chunks.size();
    }
}
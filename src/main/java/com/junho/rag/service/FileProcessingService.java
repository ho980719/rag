package com.junho.rag.service;

import com.junho.rag.model.Document;
import com.junho.rag.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileProcessingService {
    private static final int CHUNK_SIZE = 4000; // 한 row 최대 문자수

    private final DocumentRepository documentRepository;

    public List<Document> processFile(MultipartFile file) throws Exception {
        String fileName = file.getOriginalFilename();
        String fileType = getFileType(fileName);
        String content = "";

        if ("pdf".equalsIgnoreCase(fileType)) {
            content = extractTextFromPDF(file.getInputStream());
        } else if ("xlsx".equalsIgnoreCase(fileType) || "xls".equalsIgnoreCase(fileType)) {
            content = extractTextFromExcel(file.getInputStream());
        } else {
            throw new IllegalArgumentException("지원하지 않는 파일 형식: " + fileType);
        }

        // UTF-8 보장
        content = new String(content.getBytes(), StandardCharsets.UTF_8);

        // 청크 단위 분할
        List<Document> chunks = splitToChunks(fileName, fileType, content);

        // DB 저장
        return documentRepository.saveAll(chunks);
    }

    private String getFileType(String fileName) {
        int idx = fileName.lastIndexOf('.');
        return idx > 0 ? fileName.substring(idx + 1) : "";
    }

    private String extractTextFromPDF(InputStream is) throws Exception {
        try (PDDocument pdf = PDDocument.load(is)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(pdf);
        }
    }

    private String extractTextFromExcel(InputStream is) throws Exception {
        StringBuilder sb = new StringBuilder();
        Workbook workbook = WorkbookFactory.create(is);
        for (Sheet sheet : workbook) {
            for (Row row : sheet) {
                for (Cell cell : row) {
                    sb.append(cell.toString()).append(" ");
                }
                sb.append("\n");
            }
        }
        workbook.close();
        return sb.toString();
    }

    private List<Document> splitToChunks(String fileName, String fileType, String content) {
        List<Document> chunks = new ArrayList<>();
        int start = 0;
        int chunkIndex = 0;

        while (start < content.length()) {
            int end = Math.min(start + CHUNK_SIZE, content.length());
            String chunkContent = content.substring(start, end);
            chunks.add(Document.builder()
                    .fileName(fileName)
                    .fileType(fileType)
                    .content(chunkContent)
                    .chunkIndex(chunkIndex++)
                    .build());
            start = end;
        }

        return chunks;
    }
}

package com.recruitment.documentocr.service;

import com.recruitment.documentocr.entity.Document;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.List;
import java.util.Map;

@Service
public class ExportService {

    /**
     * Export a list of key-value OCR results to CSV format.
     */
    public byte[] exportToCsv(Map<String, String> data) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, "UTF-8"))) {
            writer.println("Field,Value");
            for (Map.Entry<String, String> entry : data.entrySet()) {
                String field = escapeCsv(entry.getKey());
                String value = escapeCsv(entry.getValue());
                writer.println(field + "," + value);
            }
        }
        return baos.toByteArray();
    }

    /**
     * Export a list of documents to CSV.
     */
    public byte[] exportDocumentsToCsv(List<Document> documents) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, "UTF-8"))) {
            writer.println("ID,Name,Content,CreatedAt");
            for (Document doc : documents) {
                writer.println(
                    doc.getId() + "," +
                    escapeCsv(doc.getName()) + "," +
                    escapeCsv(doc.getContent()) + "," +
                    doc.getCreatedAt()
                );
            }
        }
        return baos.toByteArray();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}

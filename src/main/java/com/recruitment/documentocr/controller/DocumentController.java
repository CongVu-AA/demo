package com.recruitment.documentocr.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.documentocr.dto.OcrRegionDto;
import com.recruitment.documentocr.entity.Document;
import com.recruitment.documentocr.repository.DocumentRepository;
import com.recruitment.documentocr.service.ExportService;
import com.recruitment.documentocr.service.OcrLocalService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;

@Controller
public class DocumentController {

    private final OcrLocalService ocrLocalService;
    private final DocumentRepository documentRepository;
    private final ExportService exportService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DocumentController(OcrLocalService ocrLocalService,
                               DocumentRepository documentRepository,
                               ExportService exportService) {
        this.ocrLocalService = ocrLocalService;
        this.documentRepository = documentRepository;
        this.exportService = exportService;
    }

    @GetMapping("/")
    public String form(Model model) {
        model.addAttribute("data", new HashMap<String, String>());
        model.addAttribute("documents", documentRepository.findAllByOrderByCreatedAtDesc());
        return "form";
    }

    @PostMapping("/scan")
    public String scan(
            @RequestParam MultipartFile image,
            @RequestParam(required = false, defaultValue = "[]") String regions,
            Model model) throws Exception {

        File file = File.createTempFile("img_", ".png");
        image.transferTo(file);

        BufferedImage original = ImageIO.read(file);

        List<OcrRegionDto> regionList = objectMapper.readValue(
                regions,
                new TypeReference<List<OcrRegionDto>>() {}
        );

        Map<String, String> data = new LinkedHashMap<>();

        for (OcrRegionDto r : regionList) {
            int x1 = r.getX();
            int y1 = r.getY();
            int x2 = r.getX() + r.getW();
            int y2 = r.getY() + r.getH();
            int x = Math.min(x1, x2);
            int y = Math.min(y1, y2);
            int w = Math.abs(x2 - x1);
            int h = Math.abs(y2 - y1);

            if (w <= 0 || h <= 0) {
                System.out.println("SKIP: w/h <= 0 for field=" + r.getField());
                continue;
            }
            if (x < 0 || y < 0 ||
                    x + w > original.getWidth() ||
                    y + h > original.getHeight()) {
                System.out.println("SKIP: out of bounds for field=" + r.getField());
                continue;
            }

            BufferedImage crop = original.getSubimage(x, y, w, h);
            File tmp = File.createTempFile("crop_", ".png");
            ImageIO.write(crop, "png", tmp);

            String text = ocrLocalService.scanImage(tmp);
            data.put(r.getField(), text);
        }

        model.addAttribute("data", data);
        model.addAttribute("documents", documentRepository.findAllByOrderByCreatedAtDesc());
        return "form";
    }

    @PostMapping("/save")
    public String save(Document document) {
        documentRepository.save(document);
        return "redirect:/";
    }

    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportCsv(@RequestParam Long id) throws Exception {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found"));

        // Parse stored content as map if available
        Map<String, String> data = new LinkedHashMap<>();
        data.put("name", doc.getName());
        data.put("content", doc.getContent());

        byte[] csv = exportService.exportToCsv(data);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=document_" + id + ".csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }

    @GetMapping("/documents")
    public String listDocuments(Model model) {
        model.addAttribute("documents", documentRepository.findAllByOrderByCreatedAtDesc());
        return "documents";
    }
}

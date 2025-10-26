package com.rujarainc.video.analyser.controller;

import com.rujarainc.video.analyser.service.VideoAnalysisService;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
    @RequestMapping("/api/video")
@CrossOrigin(origins = "*")
public class VideoAnalysisController {

    @Autowired
    private VideoAnalysisService videoAnalysisService;

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> analyzeVideo(
            @RequestParam("file") @NotNull MultipartFile file,
            @RequestParam(value = "analysisType", defaultValue = "general") String analysisType) {

        try {
            // Validate file type
            if (!isValidVideoFile(file)) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid file type. Only MP4 files are supported."));
            }

            // Validate file size (limit to 100MB)
            if (file.getSize() > 100 * 1024 * 1024) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "File size exceeds 100MB limit."));
            }

            String analysisResult = videoAnalysisService.analyzeVideo(file, analysisType);

            return ResponseEntity.ok(Map.of(
                "status", "success",
                "filename", file.getOriginalFilename(),
                "analysisType", analysisType,
                "result", analysisResult
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                .body(Map.of(
                    "status", "error",
                    "message", "Failed to analyze video: " + e.getMessage()
                ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "healthy", "service", "video-analysis-api"));
    }

    private boolean isValidVideoFile(MultipartFile file) {
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();

        return (contentType != null && contentType.equals("video/mp4")) ||
               (filename != null && filename.toLowerCase().endsWith(".mp4"));
    }
}

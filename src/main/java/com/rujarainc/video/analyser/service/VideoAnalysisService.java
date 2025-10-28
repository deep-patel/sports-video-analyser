package com.rujarainc.video.analyser.service;

import com.google.cloud.vertexai.api.Content;
import com.google.cloud.vertexai.api.GenerateContentResponse;
import com.google.cloud.vertexai.api.Part;
import com.google.cloud.vertexai.generativeai.GenerativeModel;
import com.google.protobuf.ByteString;
import com.rujarainc.video.analyser.constants.Prompts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class VideoAnalysisService {

    private static final String EXTRA_INSTRUCTION = "Extra Instruction: {EXTRA_INSTRUCTION}";

    @Autowired
    private GenerativeModel generativeModel;

    public String analyzeVideo(MultipartFile videoFile, String extraInstructions) throws IOException {
        try {
            // Convert video file to ByteString
            ByteString videoData = ByteString.copyFrom(videoFile.getBytes());

            // Create video part
            Part videoPart = Part.newBuilder()
                    .setInlineData(com.google.cloud.vertexai.api.Blob.newBuilder()
                            .setMimeType("video/mp4")
                            .setData(videoData)
                            .build())
                    .build();

//            // Create text part with prompt
            Part textPart = Part.newBuilder()
                    .setText(EXTRA_INSTRUCTION.replace("EXTRA_INSTRUCTION", extraInstructions))
                    .build();

            List<Part> parts = new ArrayList<>();
            parts.add(videoPart);
            if (StringUtils.hasText(extraInstructions)) {
                parts.add(textPart);
            }

            // Create content with both video and text parts
            Content content = Content.newBuilder()
                    .addAllParts(parts)
                    .setRole("user")
                    .build();

            // Generate response from Gemini
            GenerateContentResponse response = generativeModel
                    .withSystemInstruction(Content.newBuilder()
                            .addParts(Part.newBuilder()
                                    .setText(Prompts.VIDEO_SUMMARY_PROMPT)).build())
                    .generateContent(content);

            // Extract and return the text response
            if (response.getCandidatesCount() > 0) {
                return response.getCandidates(0).getContent().getParts(0).getText();
            } else {
                throw new RuntimeException("No response generated from Gemini model");
            }

        } catch (Exception e) {
            throw new IOException("Failed to analyze video with Gemini: " + e.getMessage(), e);
        }
    }
}

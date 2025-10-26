package com.rujarainc.video.analyser.service;

import com.google.cloud.vertexai.api.Content;
import com.google.cloud.vertexai.api.GenerateContentResponse;
import com.google.cloud.vertexai.api.Part;
import com.google.cloud.vertexai.generativeai.GenerativeModel;
import com.google.protobuf.ByteString;
import com.rujarainc.video.analyser.constants.Prompts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Service
public class VideoAnalysisService {

    @Autowired
    private GenerativeModel generativeModel;

    public String analyzeVideo(MultipartFile videoFile, String analysisType) throws IOException {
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
//            Part textPart = Part.newBuilder()
//                    .setText(createAnalysisPrompt(analysisType))
//                    .build();

            // Create content with both video and text parts
            Content content = Content.newBuilder()
                    .addAllParts(List.of(videoPart))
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

    private String createAnalysisPrompt(String analysisType) {
        return switch (analysisType.toLowerCase()) {
            case "sports" -> """
                Analyze this sports video and provide detailed insights including:
                1. Sport type and key activities identified
                2. Player movements and techniques observed
                3. Game situations and strategies
                4. Performance highlights and areas for improvement
                5. Technical analysis of form and execution
                
                Please provide a comprehensive analysis in a structured format.
                """;

            case "general" -> """
                Analyze this video and provide a comprehensive description including:
                1. Overall content and context
                2. Key events and activities
                3. People or objects in the video
                4. Setting and environment
                5. Any notable patterns or movements
                
                Please provide detailed observations about what you see in the video.
                """;

            case "technical" -> """
                Provide a technical analysis of this video including:
                1. Video quality and production aspects
                2. Camera movements and angles
                3. Lighting and visual composition
                4. Audio elements (if any)
                5. Technical recommendations for improvement
                
                Focus on the technical and production aspects of the video.
                """;

            case "safety" -> """
                Analyze this video for safety aspects including:
                1. Potential safety hazards or risks
                2. Safety equipment usage
                3. Proper techniques and form
                4. Environmental safety factors
                5. Recommendations for safer practices
                
                Focus on identifying safety-related observations and recommendations.
                """;

            default -> """
                Analyze this video and provide insights about:
                1. Main content and activities shown
                2. Key observations and details
                3. Context and setting
                4. Any patterns or notable elements
                5. Overall summary and conclusions
                
                Please provide a thorough analysis of the video content.
                """;
        };
    }
}

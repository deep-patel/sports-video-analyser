package com.rujarainc.video.analyser.config;

import com.google.cloud.vertexai.VertexAI;
import com.google.cloud.vertexai.generativeai.GenerativeModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiConfig {

    @Value("${google.cloud.project-id}")
    private String projectId;

    @Value("${google.cloud.location:us-central1}")
    private String location;

    @Value("${google.cloud.vertex.model:gemini-2.5-pro}")
    private String modelName;

    @Bean
    public VertexAI vertexAI() {
        // Uses Application Default Credentials (set GOOGLE_APPLICATION_CREDENTIALS env var)
        return new VertexAI(projectId, location);
    }

    @Bean
    public GenerativeModel generativeModel(VertexAI vertexAI) {
        // Model name now configurable via application.properties or env var GOOGLE_CLOUD_VERTEX_MODEL
        return new GenerativeModel(modelName, vertexAI);
    }
}

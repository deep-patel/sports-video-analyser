package com.rujarainc.video.analyser.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.rujarainc.video.analyser.service.VideoAnalysisService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(VideoAnalysisController.class)
public class VideoAnalysisControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VideoAnalysisService videoAnalysisService;

    @Test
    public void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/video/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("healthy"))
                .andExpect(jsonPath("$.service").value("video-analysis-api"));
    }
}

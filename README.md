# Sports Video Analyser API

A Spring Boot API service that accepts MP4 video files and analyzes them using Google's Gemini 2.5 Pro model through Spring AI.

## Features

- Upload MP4 video files via REST API
- Multiple analysis types: sports, general, technical, safety
- Integration with Google Gemini 2.5 Pro using Spring AI
- File size validation (100MB limit)
- Comprehensive error handling
- Health check endpoint

## Prerequisites

1. Java 17 or higher
2. Maven 3.6+
3. Google Cloud Project with Vertex AI enabled
4. Service Account with Vertex AI permissions

## Setup

### 1. Google Cloud Configuration

1. Create a Google Cloud project
2. Enable the Vertex AI API
3. Create a service account with Vertex AI User role
4. Download the service account key JSON file
5. Set environment variable: `GOOGLE_APPLICATION_CREDENTIALS=path/to/service-account-key.json`
6. Set your project ID: `GOOGLE_CLOUD_PROJECT_ID=your-project-id`

### 2. Application Configuration

Update `src/main/resources/application.properties`:
```properties
spring.ai.vertex-ai.project-id=your-actual-project-id
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

## API Endpoints

### 1. Analyze Video
**POST** `/api/video/analyze`

Upload an MP4 file for analysis.

**Parameters:**
- `file` (required): MP4 video file (max 100MB)
- `analysisType` (optional): Type of analysis
  - `sports` - Sports-specific analysis
  - `general` - General video content analysis (default)
  - `technical` - Technical video quality analysis
  - `safety` - Safety-focused analysis

**Example Request:**
```bash
curl -X POST http://localhost:8080/api/video/analyze \
  -F "file=@video.mp4" \
  -F "analysisType=sports"
```

**Example Response:**
```json
{
  "status": "success",
  "filename": "video.mp4",
  "analysisType": "sports",
  "result": "Detailed analysis from Gemini 2.5 Pro..."
}
```

### 2. Health Check
**GET** `/api/video/health`

Check if the service is running.

**Example Response:**
```json
{
  "status": "healthy",
  "service": "video-analysis-api"
}
```

## Error Handling

The API returns appropriate HTTP status codes and error messages:

- `400 Bad Request`: Invalid file type or size
- `500 Internal Server Error`: Analysis processing errors

**Error Response Format:**
```json
{
  "status": "error",
  "message": "Error description"
}
```

## Development

### Build
```bash
mvn clean compile
```

### Test
```bash
mvn test
```

### Package
```bash
mvn clean package
```

## Dependencies

- Spring Boot 3.2.0
- Spring AI 1.0.0-M3
- Vertex AI Gemini integration
- JavaCV for video processing support
- Commons FileUpload for file handling

# Intelligent Log Summarizer API

This Spring Boot API endpoint analyzes application logs and stack traces using Google Gemini API to provide:
- **Root Cause**: Explanation of what caused the error
- **Suggested Fix**: Concrete steps to resolve the issue
- **Summary**: Brief overall summary of the problem

## API Endpoints

### 1. Summarize Logs from File
**Endpoint:** `POST /api/logs/summarize`

**Description:** Upload a log file for analysis

**Request:**
- Method: `POST`
- Content-Type: `multipart/form-data`
- Parameter: `file` (the log file to analyze)

**Example using cURL:**
```bash
curl -X POST http://localhost:8080/api/logs/summarize \
  -F "file=@/path/to/logfile.log"
```

**Response:**
```json
{
  "rootCause": "NullPointerException occurred in UserService.fetchUser() when null reference was accessed",
  "suggestedFix": "Add null check before accessing user object. Validate input parameters and handle the null case appropriately",
  "summary": "Null reference error in user fetching logic"
}
```

### 2. Summarize Logs from Text
**Endpoint:** `POST /api/logs/summarize-text`

**Description:** Send raw log content as text parameter

**Request:**
- Method: `POST`
- Parameter: `logContent` (raw log content as URL parameter or request body)

**Example using cURL:**
```bash
curl -X POST "http://localhost:8080/api/logs/summarize-text?logContent=<encoded_log_content>"
```

## Building the Project

```bash
./mvnw clean compile
```

## Running the Application

```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## Running Tests

```bash
./mvnw test
```

## Configuration

### API Key Setup

The Gemini API key is **NOT** hardcoded in the repository for security reasons. You must configure it locally using one of the following methods:

#### Method 1: Using Environment Variable (Recommended)

Set the environment variable before running the application:

**Windows (PowerShell):**
```powershell
$env:GEMINI_API_KEY = "your_api_key_here"
.\mvnw spring-boot:run
```

**Windows (Command Prompt):**
```cmd
set GEMINI_API_KEY=your_api_key_here
mvnw.cmd spring-boot:run
```

**Linux/Mac:**
```bash
export GEMINI_API_KEY=your_api_key_here
./mvnw spring-boot:run
```

#### Method 2: Using .env File

1. Copy `.env.example` to `.env`:
```bash
cp .env.example .env
```

2. Edit `.env` and add your actual API key:
```env
GEMINI_API_KEY=your_api_key_here
```

3. The `.env` file is ignored by Git and won't be committed to the repository.

#### Method 3: Using Local Profile Configuration

1. Copy `src/main/resources/application-local.example.yaml` to `src/main/resources/application-local.yaml`:
```bash
cp src/main/resources/application-local.example.yaml src/main/resources/application-local.yaml
```

2. Edit `application-local.yaml` and add your actual API key:
```yaml
gemini:
  api-key: your_api_key_here
```

3. Run the application with the `local` profile:
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
```

4. The `application-local.yaml` file is also ignored by Git.

**Default Configuration:**
The main `application.yaml` uses environment variable substitution:
```yaml
gemini:
  api-key: ${GEMINI_API_KEY:}
  api-endpoint: https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent
```

## Project Structure

```
com.nj.ilsa/
├── controller/
│   └── LogSummarizerController.java          # REST endpoints
├── service/
│   └── LogSummarizerService.java             # Business logic for log summarization
├── dto/
│   ├── LogSummaryResponse.java               # Response DTO
│   └── gemini/
│       ├── GeminiRequest.java                # Gemini API request structure
│       └── GeminiResponse.java               # Gemini API response structure
├── config/
│   ├── GeminiProperties.java                 # Configuration properties
│   └── RestClientConfig.java                 # REST client configuration
└── IntelligentLogSummarizerApiApplication.java  # Main application class
```

## Dependencies

- Java 17
- Spring Boot 4.0.6
- Lombok
- Gson (for JSON parsing)

## Example Log Analysis

**Input Log:**
```
Exception in thread "main" java.lang.NullPointerException
  at com.example.UserService.fetchUser(UserService.java:45)
  at com.example.UserController.getUser(UserController.java:20)
  Caused by: java.sql.SQLException: Connection refused
```

**Expected Output:**
```json
{
  "rootCause": "NullPointerException in UserService.fetchUser() - attempting to access a null user object, caused by database connection failure",
  "suggestedFix": "1. Add null validation before accessing user object; 2. Implement database connection retry logic with exponential backoff; 3. Add proper error handling and logging; 4. Consider using Optional or defensive programming patterns",
  "summary": "Database connection failure leading to null pointer exception in user service"
}
```

## Notes

- Max file size for uploads: 10MB
- Max request size: 10MB
- The API uses Google Gemini Flash model for fast and efficient log analysis
- All responses are returned as JSON

## Support

For issues or questions, please check the application logs at the INFO level for detailed debugging information.


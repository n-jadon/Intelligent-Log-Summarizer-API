# API Usage Examples

## 1. Summarize Logs from Text Parameter

### Using curl (if available on your system):
```bash
curl -X POST "http://localhost:8080/api/logs/summarize-text?logContent=java.lang.NullPointerException%20at%20UserService.java%3A45%20Caused%20by%20database%20connection%20failure"
```

### Using PowerShell:
```powershell
$logContent = @"
Exception in thread "main" java.lang.NullPointerException
  at com.example.UserService.fetchUser(UserService.java:45)
  at com.example.UserController.getUser(UserController.java:20)

Caused by: java.sql.SQLException: Connection refused
  at com.mysql.jdbc.ConnectionImpl.createNewIO(ConnectionImpl.java:2309)
"@

$encodedContent = [System.Uri]::EscapeDataString($logContent)
$uri = "http://localhost:8080/api/logs/summarize-text?logContent=$encodedContent"

$response = Invoke-WebRequest -Uri $uri -Method POST -UseBasicParsing
Write-Host $response.Content | ConvertFrom-Json | Format-List
```

## 2. Summarize Logs from File Upload

### Using PowerShell (multipart file upload):
```powershell
# Create a function to upload file
function Upload-LogFile {
    param(
        [string]$FilePath,
        [string]$ApiUrl = "http://localhost:8080/api/logs/summarize"
    )
    
    Add-Type -AssemblyName System.Net.Http
    
    $httpClient = New-Object System.Net.Http.HttpClient
    $form = New-Object System.Net.Http.MultipartFormDataContent
    
    $fileStream = [System.IO.File]::OpenRead($FilePath)
    $fileContent = New-Object System.Net.Http.StreamContent($fileStream)
    $form.Add($fileContent, "file", (Split-Path $FilePath -Leaf))
    
    $response = $httpClient.PostAsync($ApiUrl, $form).Result
    $response.Content.ReadAsStringAsync().Result | ConvertFrom-Json
}

# Usage:
$result = Upload-LogFile -FilePath "C:\path\to\logfile.txt"
$result | Format-List
```

## 3. Test with Sample Log Files

### Create a test log file:
```powershell
$testLog = @"
[ERROR] 2024-05-11 10:23:45,123 - Application startup failed
java.lang.NullPointerException
  at com.nj.ilsa.service.UserService.getUserById(UserService.java:45)
  at com.nj.ilsa.controller.UserController.getUser(UserController.java:20)
  at sun.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
  at sun.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:62)

Caused by: java.sql.SQLException: Cannot get a connection, pool error Timeout waiting for idle object
  at com.mysql.jdbc.SQLError.createSQLException(SQLError.java:1073)
  at com.mysql.jdbc.ConnectionImpl.createNewIO(ConnectionImpl.java:2309)
  at com.mysql.jdbc.ConnectionImpl.<init>(ConnectionImpl.java:79)
"@

$testLog | Out-File -FilePath "test_log.txt" -Encoding UTF8
```

## Expected Response Format

```json
{
  "rootCause": "NullPointerException occurred in UserService.getUserById() when accessing database connection pool that has timed out",
  "suggestedFix": "1. Increase database connection pool size; 2. Implement connection timeout retry logic with exponential backoff; 3. Add health checks for database connectivity; 4. Validate null objects before access",
  "summary": "Database connection pool exhaustion causing null pointer exception"
}
```

## Running the Application

### Using Maven:
```bash
# Build
./mvnw clean compile

# Run with Spring Boot Maven plugin
./mvnw spring-boot:run

# Run with DevTools (auto-reload on file changes)
./mvnw spring-boot:run

# Run tests
./mvnw test
```

### Or build and run the jar directly:
```bash
./mvnw clean package
java -jar target/ILSA-0.0.1-SNAPSHOT.jar
```

## Troubleshooting

### Port already in use:
```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (Windows)
taskkill /PID <PID> /F
```

### Check if API is responding:
```powershell
# Simple endpoint check
Invoke-WebRequest -Uri "http://localhost:8080" -UseBasicParsing
```

### Check logs:
The application logs are sent to stdout with INFO level logging for the `com.nj.ilsa` package.

## Supported Log Formats

The API accepts any text-based log format:
- Java stack traces
- Application error logs
- System logs
- Spring Boot logs
- Docker logs
- Kubernetes logs
- Any raw text containing error information

The Gemini API will analyze the content and provide insights regardless of the format.

## Rate Limiting Considerations

This endpoint calls the Google Gemini API in real-time. Consider:
- Gemini API rate limits
- API quota and billing
- Response time (typically 2-5 seconds)

## Security Notes

- Store API keys in environment variables, not in code (see Spring Cloud Config)
- The API.key file should be added to .gitignore
- Consider adding authentication/authorization to API endpoints
- Validate file sizes (currently limited to 10MB)
- Add rate limiting for production use


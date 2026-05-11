# Quick Start Guide

## 🚀 Get Started in 3 Steps

### Step 1: Build the Project
```bash
cd "C:\Users\nitin\IdeaProjects\Intelligent Log Summarizer API"
.\mvnw.cmd clean compile
```

**Expected Output:** `BUILD SUCCESS`

### Step 2: Run the Application
```bash
.\mvnw.cmd spring-boot:run
```

**Expected Output:**
```
...
Started IntelligentLogSummarizerApiApplication in X.XXX seconds
```

The API is now running on `http://localhost:8080`

### Step 3: Test the API

#### Option A: Send log text directly
```powershell
$log = "java.lang.NullPointerException at UserService.java:45"
$encoded = [System.Uri]::EscapeDataString($log)
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/logs/summarize-text?logContent=$encoded" -Method POST -UseBasicParsing
$response.Content | ConvertFrom-Json | Format-List
```

#### Option B: Upload a log file
```powershell
# Create test log file
@"
Exception in thread "main" java.lang.NullPointerException
  at com.example.UserService.fetchUser(UserService.java:45)
Caused by: java.sql.SQLException: Connection refused
"@ | Out-File test.log -Encoding UTF8

# Upload and analyze
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$filePath = "$(Get-Location)\test.log"
$fileStream = [System.IO.File]::OpenRead($filePath)
$uri = "http://localhost:8080/api/logs/summarize"

try {
    $httpClient = New-Object System.Net.Http.HttpClient
    $form = New-Object System.Net.Http.MultipartFormDataContent
    $fileContent = New-Object System.Net.Http.StreamContent($fileStream)
    $form.Add($fileContent, "file", "test.log")
    $response = $httpClient.PostAsync($uri, $form).Result
    $response.Content.ReadAsStringAsync().Result | ConvertFrom-Json | Format-List
} finally {
    $fileStream.Dispose()
}
```

## 📋 Expected Response Format

```json
{
  "rootCause": "NullPointerException when accessing database connection",
  "suggestedFix": "Add null checks and retry logic for database connections",
  "summary": "Database connection failure"
}
```

## 🔧 Key Files

| File | Purpose |
|------|---------|
| `src/main/java/com/nj/ilsa/controller/LogSummarizerController.java` | REST API endpoints |
| `src/main/java/com/nj/ilsa/service/LogSummarizerService.java` | Core logic for Gemini API |
| `src/main/resources/application.yaml` | Configuration & API key |
| `README.md` | Full documentation |
| `API_USAGE_EXAMPLES.md` | Detailed usage examples |

## ✅ What's Working

- ✅ API endpoints (`/api/logs/summarize` and `/api/logs/summarize-text`)
- ✅ Google Gemini API integration
- ✅ Structured JSON responses
- ✅ Constructor injection
- ✅ Lombok annotations
- ✅ Java 17 & Spring Boot 4
- ✅ Error handling
- ✅ Logging

## 📚 Learn More

For detailed information, see:
- **README.md** - Complete API documentation
- **API_USAGE_EXAMPLES.md** - Code examples with curl and PowerShell
- **IMPLEMENTATION_SUMMARY.md** - Architecture overview

## 🆘 Troubleshooting

### Application won't start?
```bash
# Check port 8080 is available
netstat -ano | findstr :8080

# If occupied, kill the process:
taskkill /PID <PID> /F
```

### Maven not found?
```bash
# Use the wrapper included in project
.\mvnw.cmd clean compile  # Windows
./mvnw clean compile      # Linux/Mac
```

### API returns error?
- Verify internet connection (calls Google Gemini API)
- Check `application.yaml` has correct API key
- View logs for detailed error messages
- Ensure log content is not empty

## 📞 Support

For issues:
1. Check the application console logs
2. Review logs in `src/main/resources/application.yaml` logging section
3. See detailed documentation in `API_USAGE_EXAMPLES.md`

---

**You're all set! 🎉**

Start the application with `.\mvnw.cmd spring-boot:run` and test with the examples above.


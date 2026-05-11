# Security Setup Guide

## API Key Configuration

The Gemini API key has been removed from the codebase to prevent accidental exposure in version control. This document explains how to properly configure the API key for local development and different deployment scenarios.

## File Structure

```
project-root/
├── .env.example                              # Template for environment variables (committed)
├── .env                                       # Your local environment (NOT committed - auto-generated)
├── api.key                                    # Optional: contains API key (NOT committed)
├── src/main/resources/
│   ├── application.yaml                       # Main config with env var substitution (committed)
│   ├── application-local.example.yaml         # Template for local profile (committed)
│   └── application-local.yaml                 # Your local config (NOT committed)
├── .gitignore                                 # Includes *.key, *.env, application-local.yaml
└── pom.xml
```

## Security Features

✅ **What is protected:**
- `api.key` file is ignored by Git (pattern: `*.key`)
- `.env` files are ignored by Git (pattern: `*.env`)
- `application-local.yaml` is not committed
- API key is NOT hardcoded in any committed files

✅ **How it works:**
1. Main `application.yaml` uses environment variable: `${GEMINI_API_KEY:}`
2. If env var is not set, the code tries to read from `api.key` file
3. Spring profiles can use `application-local.yaml` as override

## Setup Instructions

### Option 1: Environment Variable (Recommended for CI/CD)

**For Development:**

Windows PowerShell:
```powershell
$env:GEMINI_API_KEY = "<gemini_api_key>"
.\mvnw spring-boot:run
```

Windows Command Prompt:
```cmd
set GEMINI_API_KEY=<gemini_api_key>
mvnw.cmd spring-boot:run
```

Linux/Mac (Bash):
```bash
export GEMINI_API_KEY=<gemini_api_key>
./mvnw spring-boot:run
```

**For Production/CI:**
Set the environment variable in your deployment platform:
- AWS: Set in Lambda environment variables or ECS task definition
- Docker: Pass as `--env` or in `.env` file during build
- Kubernetes: Set in ConfigMap or Secret
- GitHub Actions: Set in repository secrets

### Option 2: Using api.key File (Local Development)

1. Create an `api.key` file in the project root:
```
project-root/
└── api.key
```

2. Add your API key to the file:
```
<gemini_api_key>
```

3. The file will be automatically ignored by Git (pattern: `*.key`)

4. Run the application:
```bash
./mvnw spring-boot:run
```

The code will automatically detect and use the API key from this file.

### Option 3: Using .env File with Environment Variable Plugin

1. Copy the example file:
```bash
cp .env.example .env
```

2. Edit `.env` and add your API key:
```env
GEMINI_API_KEY=<gemini_api_key>
```

3. Install Maven plugin support (optional):
- The plugin will read `.env` and set environment variables automatically
- Or manually set env var before running: `export $(cat .env | xargs)`

4. Run the application:
```bash
./mvnw spring-boot:run
```

### Option 4: Using Spring Local Profile

1. Copy the example configuration:
```bash
cp src/main/resources/application-local.example.yaml src/main/resources/application-local.yaml
```

2. Edit `application-local.yaml` and add your API key:
```yaml
gemini:
  api-key: <gemini_api_key>
  api-endpoint: https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent

logging:
  level:
    com.nj.ilsa: DEBUG
```

3. Run with the `local` profile:
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
```

Or in IDE, set: `SPRING_PROFILES_ACTIVE=local`

## Priority Order for API Key Resolution

The application tries to load the API key in this order:

1. **Environment Variable**: `GEMINI_API_KEY` (highest priority)
2. **Spring Profile Config**: `application-{profile}.yaml`
3. **api.key File**: `api.key` in project root (lowest priority)

So if you set the environment variable, it will always be used regardless of other sources.

## Verification

To verify the API key is loaded correctly, check the application logs:

```
INFO c.n.i.config.GeminiProperties - Gemini API key successfully configured
```

If not configured:
```
WARN c.n.i.config.GeminiProperties - Gemini API key is not configured. Please set GEMINI_API_KEY environment variable or provide api.key file
```

## Best Practices

✅ **DO:**
- Use environment variables for production deployments
- Use `.env` file for local development
- Use `api.key` file for quick local testing
- Add `*.key`, `*.env` to `.gitignore` (already done)
- Keep `.env.example` and `application-local.example.yaml` in Git as templates
- Document API key setup in your team wiki

❌ **DON'T:**
- Commit `api.key` file
- Commit `.env` file
- Commit `application-local.yaml`
- Hardcode API keys in Java source code
- Share API keys in Slack, email, or version control
- Use same API key across dev, staging, and production

## Troubleshooting

**"API key is not configured"**
- Make sure `GEMINI_API_KEY` environment variable is set
- Or create `api.key` file with your key
- Or create `application-local.yaml` with your key

**"Connection refused" or API errors**
- Verify the API key is valid and not expired
- Check if the API is enabled in Google Cloud Console
- Verify the API endpoint URL is correct

**"File not found: api.key"**
- This is just a debug message, not an error
- The code gracefully handles missing `api.key` file
- Make sure environment variable or Spring config is set

## Git Safety Check

To verify that secrets are not accidentally committed:

```bash
# Check what files would be committed
git status

# Look for .key, .env, application-local.yaml files
# They should show as "untracked" not "modified"

# Verify .gitignore includes secrets
cat .gitignore | grep -E "\.key|\.env"
```


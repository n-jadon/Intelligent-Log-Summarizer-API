# Quick Reference - API Key Setup

## TL;DR - Three Ways to Run the App

### 1️⃣ **Fastest: Environment Variable**
```powershell
# Windows
$env:GEMINI_API_KEY = "<gemini_api_key>"
.\mvnw spring-boot:run
```

### 2️⃣ **Simplest: API Key File**
```bash
# Create file with your key
echo "<gemini_api_key>" > api.key

# Run
./mvnw spring-boot:run
```

### 3️⃣ **Preferred: .env File**
```bash
# Copy template
cp .env.example .env

# Edit with your key
# GEMINI_API_KEY=<gemini_api_key>

# Run (sets env var automatically)
./mvnw spring-boot:run
```

## Build & Test

```bash
# Compile
./mvnw clean compile

# Build JAR
./mvnw clean package

# Run tests
./mvnw test

# Run app
./mvnw spring-boot:run
```

## Security Check

```bash
# Verify no secrets committed
git status | grep -E "\.key|\.env|application-local"
# Should show "nothing to commit"

# Check .gitignore
cat .gitignore | grep -E "key|env"
# Should show *.key, *.env, application-local.yaml
```

## Key Files

| File | Purpose | Committed? |
|------|---------|:----------:|
| `application.yaml` | Main config | ✅ Yes |
| `api.key` | Your API key | ❌ No |
| `.env` | Environment vars | ❌ No |
| `application-local.yaml` | Local profile | ❌ No |
| `.env.example` | Template | ✅ Yes |
| `application-local.example.yaml` | Template | ✅ Yes |

## IDE Setup (IntelliJ)

1. **Edit Configuration**
2. **Environment variables:** `GEMINI_API_KEY=your_key_here`
3. **Or** create `api.key` file in project root
4. **Run** → Spring Boot app starts with configured key

## Troubleshooting

❌ **"API key is not configured"**
- Set `GEMINI_API_KEY` env var, OR
- Create `api.key` file in project root

❌ **"File not found: api.key"**
- This is just debug output, not an error
- The app continues trying other config sources

✅ **"API key successfully configured"**
- Great! API key is loaded and ready

## Deployment

### Docker
```dockerfile
ENV GEMINI_API_KEY=your_key
```

### GitHub Actions
```yaml
env:
  GEMINI_API_KEY: ${{ secrets.GEMINI_API_KEY }}
```

### Kubernetes
```yaml
env:
  - name: GEMINI_API_KEY
    valueFrom:
      secretKeyRef:
        name: gemini-secret
        key: api-key
```

## Documentation

- 📘 `README.md` - Full setup instructions
- 🔐 `SECURITY_SETUP.md` - Detailed security guide
- 📋 `SECURITY_IMPLEMENTATION.md` - Implementation details

---

**API Key Removed:** ✅
**Configuration System:** ✅
**Documentation:** ✅
**Ready to Deploy:** ✅


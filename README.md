# Screenshot to Code Pro

AI-powered screenshot-to-code generator for a final-year academic project and resume portfolio.

## What it does

Upload a UI screenshot and generate an editable HTML/CSS/JavaScript implementation. The application provides authentication, project history, live preview, ZIP export, and a pluggable vision-provider architecture.

**Core flow:** Screenshot → Vision Provider → Generated Code → Editor → Live Preview → ZIP Export

## Architecture

```text
React + Tailwind UI
        |
        | REST / multipart
        v
Spring Boot API
  |      |       |
  |      |       +--> JPA/H2 (users, projects)
  |      |
  |      +--> JWT Security
  |
  +--> VisionProvider abstraction
          |-- MockVisionProvider (default, no API key)
          |-- OpenAiVisionProvider
          |-- GeminiVisionProvider
          +-- AnthropicVisionProvider
```

## Technology stack

| Layer | Technology |
|---|---|
| Frontend | React 18, Vite, Tailwind CSS, Monaco Editor, Axios |
| Backend | Java 21, Spring Boot 3.5.x, Spring Security, Spring Data JPA |
| Persistence | H2 by default; PostgreSQL-ready configuration |
| Authentication | JWT (JJWT) |
| AI | Provider-neutral HTTP integration for OpenAI, Gemini, Anthropic |
| Testing | JUnit 5, Mockito, Spring Boot Test, Vitest |
| Quality | JaCoCo coverage, ESLint, deterministic mock provider |

## Requirements

- Java 21+
- Maven 3.9+ (or use your Maven installation)
- Node.js 20+
- npm 10+
- API key only if using a real vision provider

> The supplied environment used for this delivery does not contain Maven and cannot resolve Maven Central, so the Java dependency graph could not be compiled here. The backend has been statically reviewed and includes tests/configuration for a normal Maven environment. Frontend dependency installation may likewise require network access.

## Quick start

### 1. Backend

```bash
cd backend
mvn clean verify
mvn spring-boot:run
```

Default API: `http://localhost:8080`

Default profile uses `MOCK`, so no AI key is required.

### 2. Frontend

```bash
cd frontend
npm install
npm run build
npm run dev
```

Open the Vite URL shown in the terminal, normally `http://localhost:5173`.

### Demo credentials

The UI can create a new account from the register screen. A mock generation does not require an external provider key.

## Configuration

Backend environment variables:

```text
VISION_PROVIDER=MOCK
JWT_SECRET=replace-with-a-long-random-secret-at-least-32-bytes
OPENAI_API_KEY=
OPENAI_MODEL=gpt-4o-mini
GEMINI_API_KEY=
GEMINI_MODEL=gemini-2.0-flash
ANTHROPIC_API_KEY=
ANTHROPIC_MODEL=claude-3-5-sonnet-latest
```

For a real deployment, use a secret manager instead of committing keys.

## API overview

- `POST /api/auth/register` — create an account
- `POST /api/auth/login` — receive a JWT
- `GET /api/projects` — list current user's projects
- `GET /api/projects/{id}` — get one project
- `DELETE /api/projects/{id}` — delete one project
- `POST /api/generate` — upload screenshot and generate code
- `POST /api/projects/{id}/regenerate` — regenerate using saved screenshot metadata
- `GET /api/projects/{id}/download` — download HTML/CSS/JS as ZIP

## Security and validation

- Passwords are hashed with BCrypt.
- JWT is required for project/generation endpoints.
- User data is isolated by authenticated principal.
- Uploads are limited to PNG/JPEG/WebP and 5 MB.
- Generated HTML is rendered inside a sandboxed iframe in the frontend.
- Provider errors are normalized into API error responses.
- No API key is returned to the browser.

## Project structure

```text
screenshot-to-code-pro/
├── backend/
│   ├── src/main/java/com/screenshot2code/
│   ├── src/main/resources/
│   └── src/test/java/
├── frontend/
│   ├── src/components/
│   ├── src/pages/
│   ├── src/lib/
│   └── public/
├── assets/
├── docs/
└── scripts/
```

## Academic documentation

See `docs/` for the problem statement, objectives, modules, architecture, testing strategy, limitations, and future enhancements.

## Resume-ready description

> Developed an AI-powered Screenshot-to-Code platform using Java Spring Boot and React that converts UI screenshots into editable responsive HTML/CSS/JavaScript, with JWT authentication, project history, live sandboxed preview, ZIP export, and pluggable vision-model providers.

## Important limitation

The mock provider is deliberately deterministic for demonstrations and testing. Real providers depend on their current API contracts, model availability, network access, and valid credentials. Provider adapters isolate those changes from the rest of the application.

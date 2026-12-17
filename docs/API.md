# API Contract

All endpoints except `/api/auth/*` require `Authorization: Bearer <JWT>`.

## Register
`POST /api/auth/register`

```json
{"name":"Alex","email":"alex@example.com","password":"password123"}
```

## Login
`POST /api/auth/login`

```json
{"email":"alex@example.com","password":"password123"}
```

## Generate
`POST /api/generate` as multipart form data:
- `screenshot`: image file
- `provider`: MOCK, OPENAI, GEMINI, ANTHROPIC
- `projectName`: optional name

## Projects
`GET /api/projects`
`GET /api/projects/{id}`
`DELETE /api/projects/{id}`
`GET /api/projects/{id}/download`

## Health
`GET /api/health` returns a public readiness-style response for local checks.

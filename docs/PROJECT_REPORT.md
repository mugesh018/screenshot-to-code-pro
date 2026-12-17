# Screenshot to Code Pro — Academic Project Notes

## Problem statement
Manual recreation of a web interface from a visual reference is repetitive and error-prone. This project investigates an AI-assisted workflow that transforms a screenshot into editable front-end code.

## Objectives
1. Accept common UI screenshot formats.
2. Analyze visual structure using a vision-language provider.
3. Generate semantic HTML, maintainable CSS and optional JavaScript.
4. Provide a live preview and editable source code.
5. Persist projects securely per authenticated user.
6. Export generated code as a portable ZIP archive.
7. Keep the AI integration provider-neutral for maintainability.

## Modules
- Authentication and authorization
- Screenshot ingestion and validation
- Vision provider abstraction
- Code generation
- Project management
- Code editing
- Sandboxed preview
- ZIP export

## Innovation / contribution
The main engineering contribution is not training a foundation model. It is the provider-neutral application pipeline, deterministic demo mode, validation, secure project isolation, editable output, and deployment-friendly architecture around multimodal generation.

## Testing strategy
Backend tests cover deterministic mock generation, ZIP packaging and authentication registration. JaCoCo enforces a minimum bundle line coverage threshold during Maven `verify`. Frontend includes a Vitest test for the API authentication interceptor. Add additional controller/integration tests before production deployment.

## Limitations
- Visual fidelity depends on the selected provider/model.
- External providers require network access and credentials.
- Generated JavaScript is not executed with parent-page privileges; the preview uses an iframe sandbox.
- The default H2 file database is intended for academic/demo use; PostgreSQL should be used for a multi-user production deployment.

## Future enhancements
- Visual regression scoring between source screenshot and generated preview.
- Component extraction into React/Tailwind components.
- Accessibility checks (ARIA, contrast, keyboard navigation).
- OCR-aware typography matching.
- Background job queue for long AI requests.
- PostgreSQL + object storage for production.
- Role-based administration and usage quotas.

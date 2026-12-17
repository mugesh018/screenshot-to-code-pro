# Verification and Testing

## Backend

Run:

```bash
cd backend
mvn clean verify
```

This runs unit tests and JaCoCo coverage checks.

## Frontend

Run:

```bash
cd frontend
npm install
npm test
npm run build
npm run lint
```

## Environment verification performed for this delivery

- Java 21 is available.
- Maven is **not installed** in the supplied sandbox.
- Maven Central DNS/network access is unavailable in the supplied sandbox.
- Therefore a real Maven compilation/test run could not honestly be claimed.
- The frontend package manifests and source tree were created, but package installation/build also requires the npm registry if dependencies are not already cached.

No claim of a successful Java build is made where the environment could not execute it.

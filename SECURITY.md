# Security Policy

This is a starter template, not a hosted service. Even so, security defaults
matter — anyone cloning this repo to ship a real API inherits the choices
made here.

## Reporting a vulnerability

If you discover a security issue in the template itself (an insecure default,
a missing validation, a dependency known to be vulnerable), please report it
privately rather than opening a public issue:

- **Email:** aayushrathod521@gmail.com
- Include a clear description, the affected file/path, and any reproduction steps.
- I aim to acknowledge within 72 hours.

I'll work with you to confirm the issue and ship a fix in a follow-up release.
Public disclosure happens after a fix is merged.

## Hardening reminders before shipping anything based on this template

This template is intentionally simple. Before deploying to production,
review the items in `docs/design-notes.md` and at minimum:

- Move `app.jwt.secret` to a secret manager (AWS Secrets Manager, HashiCorp
  Vault, etc.) — never commit it.
- Replace the in-memory user store with a real persistence layer or an
  external IdP (Keycloak, Cognito, Okta, Auth0).
- Add refresh-token rotation and revocation.
- Add rate limiting on the login endpoint (Bucket4j or an API gateway).
- Configure CORS explicitly for the origins that should access the API.
- Enable HTTPS-only at the ingress (the template assumes TLS termination
  upstream).
- Run a dependency scan (Snyk, Dependabot, OSS Index) and pin all versions.
- Audit logs should not include token contents — strip Authorization
  headers before logging.

## Out of scope

The demo credentials (`alice`, `admin`) are seeded at boot for local testing.
Do not deploy this template with those credentials enabled. Disable or
replace the in-memory seed before going to any shared environment.

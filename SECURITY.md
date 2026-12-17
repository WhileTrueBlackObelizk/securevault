# Security Policy

## Reporting Security Vulnerabilities

⚠️ **Do NOT open public issues for security vulnerabilities.**

Please report security vulnerabilities privately to: **[MAINTAINER_EMAIL]**

Include:
- Type of vulnerability
- Location (file, line number)
- Steps to reproduce
- Potential impact
- Suggested fix (optional)

We will respond within 48 hours and provide updates every 5 days.

---

## Known Security Measures

### Encryption & Hashing
- ✅ **AES-256-GCM** for vault entries (authenticated encryption)
- ✅ **BCrypt (cost 12)** for password storage
- ✅ **HMAC-SHA** JWT signing (variant chosen by secret length; 64-byte secret gives HS512)
- ✅ **Random 12-byte IV** per encrypted entry
- ℹ️ The AES key is server-side (`ENCRYPTION_KEY`): this is encryption at rest, not zero-knowledge. Only entry content is encrypted; title, category and URL are not.

### Authentication & Authorization
- ✅ **Stateless JWT** with 24-hour expiration
- ✅ **CSRF protection** disabled (stateless SPA)
- ✅ **CORS configured** for same-origin only
- ✅ **Input validation** on all endpoints

### Application Security
- ✅ **Global exception handler** (no stack trace leaks)
- ✅ **SQL injection protection** via Spring Data JPA
- ✅ **XXE protection** (Spring Security default)
- ✅ **Dependency scanning** in CI/CD

### Deployment Security
- ✅ **Non-root container user** in Docker
- ✅ **Multi-stage Docker build** (no build tools in final image)
- ✅ **Health check** endpoint for monitoring
- ✅ **Secrets via environment variables** (not in code)

---

## Security Checklist for Deployment

Before going to production, verify:

- [ ] Generate unique `ENCRYPTION_KEY` and `JWT_SECRET`
- [ ] Set `SPRING_PROFILES_ACTIVE=prod`
- [ ] Remove `.env` file before `git push`
- [ ] Use HTTPS/TLS certificate
- [ ] Keep Docker image updated
- [ ] Enable container restart policy
- [ ] Setup regular backups
- [ ] Monitor application logs
- [ ] Update dependencies regularly
- [ ] Run vulnerability scans (`mvn dependency-check:check`)

---

## Vulnerability Disclosure Timeline

1. **Report received** → Acknowledge within 24 hours
2. **Investigation** → Verify and assess impact
3. **Development** → Create fix and tests
4. **Review** → Security and code review
5. **Release** → Publish patch
6. **Disclosure** → Public credit (if desired)

---

## Security Updates

We follow [Semantic Versioning](https://semver.org/):
- **PATCH** (1.0.1) → Security fixes
- **MINOR** (1.1.0) → New features
- **MAJOR** (2.0.0) → Breaking changes

Subscribe to [releases](https://github.com/your-org/securevault/releases) for updates.

---

## Testing Security

### Local Testing
```bash
# Run with security vulnerabilities check
mvn clean verify dependency-check:check

# OWASP Top 10 scan
mvn org.owasp:dependency-maven-plugin:check

# Static code analysis
mvn spotbugs:check
```

### Penetration Testing
- Manual API testing with invalid inputs
- Authentication bypass attempts
- Encryption key rotation tests
- Database backup/restore procedures

---

## References

- 🔐 [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- 📚 [Spring Security](https://spring.io/projects/spring-security)
- 🛡️ [NIST Cryptographic Standards](https://csrc.nist.gov/)
- 🔑 [JWT Best Practices](https://tools.ietf.org/html/rfc8725)

---

## Questions?

Contact: **[MAINTAINER_EMAIL]**

Thank you for helping keep SecureVault secure! 🔒

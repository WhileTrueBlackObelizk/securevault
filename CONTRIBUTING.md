# Contributing to SecureVault

Thank you for your interest in contributing! Here are guidelines to help you get started.

## Getting Started

1. Fork the repository
2. Clone your fork: `git clone https://github.com/your-username/securevault.git`
3. Create a feature branch: `git checkout -b feature/your-feature-name`
4. Set up environment: `cp .env.example .env` and add your test keys

## Development Workflow

### Before coding:
```bash
# Generate test keys
ENCRYPTION_KEY=$(openssl rand -base64 32)
JWT_SECRET=$(openssl rand -base64 64)

# Update .env
sed -i "s|your-base64-encoded-32-byte-key-here|$ENCRYPTION_KEY|" .env
sed -i "s|your-base64-encoded-jwt-secret-here|$JWT_SECRET|" .env

# Set dev profile
echo "SPRING_PROFILES_ACTIVE=dev" >> .env
```

### During development:
```bash
# Build and run tests
mvn clean verify

# Run the application
mvn spring-boot:run

# Run only tests
mvn test

# Format code
mvn spotless:apply
```

## Code Standards

### Java
- Follow [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- Use meaningful variable names
- Add Javadoc for public methods
- Keep methods focused (single responsibility)

### Frontend (JavaScript)
- Use modern ES6+ syntax
- Keep functions pure where possible
- Clear, descriptive variable names
- Comments for complex logic

### Commits
- Use conventional commits: `feat:`, `fix:`, `docs:`, `test:`, `refactor:`
- Example: `feat: add password strength validator`
- Keep commits atomic and focused

## Testing

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=AuthServiceTest

# Generate coverage report
mvn jacoco:report
# View: target/site/jacoco/index.html
```

## Pull Request Process

1. **Before submitting:**
   ```bash
   # Update main branch
   git fetch origin
   git rebase origin/main
   
   # Run full test suite
   mvn clean verify
   ```

2. **Submit PR with:**
   - Clear title describing changes
   - Description of what and why
   - Reference related issues (#123)
   - Screenshot/demo if UI changes

3. **PR checks must pass:**
   - ✅ All tests passing
   - ✅ No security vulnerabilities
   - ✅ Code follows style guidelines

## Reporting Issues

### Bug Reports
Include:
- OS and Java version
- Steps to reproduce
- Expected vs actual behavior
- Error logs (if applicable)

### Feature Requests
Include:
- Use case / motivation
- Proposed implementation (optional)
- Potential drawbacks

## Security Considerations

When adding features:
- ✅ Always validate input
- ✅ Sanitize user data
- ✅ Use parameterized queries
- ✅ Never hardcode secrets
- ✅ Handle errors gracefully
- ✅ Add authentication checks where needed

## License

By contributing, you agree that your contributions will be licensed under the MIT License.

---

**Questions?** Open a discussion or issue on GitHub!

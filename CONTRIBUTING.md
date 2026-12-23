# Contributing

Thanks for considering a contribution!

## Development setup

- JDK 17 or newer
- Maven 3.6.3 or newer

```bash
mvn -B verify
```

## Pull requests

1. Fork the repository and create a branch from `main`.
2. Keep changes focused; add or update tests for behavior changes.
3. Make sure `mvn -B verify` passes.
4. Describe the motivation and behavior in the PR description.

## Reporting issues

Use the issue templates and include:

- `pom-conflict --version`, Java version, Maven version, OS
- the command you ran
- relevant `mvn dependency:tree` output (redact private coordinates if needed)
- expected vs actual output

## Code style

- 4 spaces for Java, 2 spaces for XML/YAML/Markdown
- No tabs, UTF-8, LF line endings
- Keep dependencies minimal

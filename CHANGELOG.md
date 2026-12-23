# Changelog

All notable changes to this project will be documented in this file.

## [0.1.0] - 2026-12-23

### Added

- Parse `mvn dependency:tree -Dverbose -DoutputType=text` output and detect version conflicts.
- Report selected version, competing versions, full dependency paths, and a
  `<dependencyManagement>` pinning suggestion.
- `text`, `json`, and `markdown` output formats.
- `--from-file` offline mode and `--fail-on-conflict` CI exit code.
- `--mvn` option for custom Maven executable path.

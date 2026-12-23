# pom-conflict

**Find and explain Maven dependency version conflicts from `mvn dependency:tree` output.**

`pom-conflict` runs Maven's dependency tree in verbose mode, parses it, and reports every
artifact that is requested in more than one version — which version Maven actually selected,
where each version came from, and a ready-to-paste `<dependencyManagement>` snippet that pins
the selection explicitly. It also works offline on saved tree output, and exits non-zero for CI.

中文文档：[README.zh-CN.md](README.zh-CN.md)

## Features

- Detects version conflicts (including versions hidden in `-Dverbose` trees as
  `omitted for conflict with ...`).
- Shows the selected version and the full path for each competing version.
- Generates a `<dependencyManagement>` block for the selected version.
- Output formats: `text`, `json`, `markdown`.
- `--from-file` parses saved `dependency:tree` output — no Maven run needed.
- `--fail-on-conflict` makes it usable as a CI gate.
- Single self-contained jar, Java 17+.

## Build

```bash
mvn -B package
```

The runnable jar is produced at `target/pom-conflict.jar`.

## Usage

```bash
# Analyze the current directory with Maven from PATH
java -jar target/pom-conflict.jar

# Point at a specific project or pom
java -jar target/pom-conflict.jar /path/to/project
java -jar target/pom-conflict.jar /path/to/project/pom.xml

# Custom Maven executable (useful on Windows)
java -jar target/pom-conflict.jar . --mvn "D:/apache-maven-3.9.1/bin/mvn.cmd"

# Parse existing mvn dependency:tree -Dverbose output
java -jar target/pom-conflict.jar --from-file tree.txt

# Machine-readable output and CI gate
java -jar target/pom-conflict.jar --format json --fail-on-conflict
java -jar target/pom-conflict.jar --format markdown > conflicts.md
```

Run `java -jar target/pom-conflict.jar --help` for all options.

### Options

| Option | Description |
|--------|-------------|
| `PROJECT` | Project directory or `pom.xml` path (default: current directory) |
| `-f, --from-file FILE` | Parse saved `dependency:tree` output instead of running Maven |
| `--mvn COMMAND` | Maven executable (default: `mvn` / `mvn.cmd`) |
| `--format FORMAT` | `text` (default), `json`, or `markdown` |
| `--fail-on-conflict` | Exit code `1` when conflicts are found |
| `-h, --help` | Show help |
| `-V, --version` | Show version |

### Exit codes

| Code | Meaning |
|------|---------|
| `0` | Analysis succeeded, no conflicts (or conflicts found without `--fail-on-conflict`) |
| `1` | Conflicts found and `--fail-on-conflict` was set |
| `2` | Error (Maven failed, file missing, output not recognized) |

### Example output

```text
Project: com.example:demo:jar:1.0.0
Dependencies: 8
Conflicts: 1

1. com.fasterxml.jackson.core:jackson-databind
   Selected: 2.15.2
   Versions: 2.15.2, 2.13.3
   - 2.15.2 (selected)
     via com.example:demo:1.0.0 > com.fasterxml.jackson.core:jackson-databind:2.15.2
   - 2.13.3 (omitted for conflict with 2.15.2)
     via com.example:demo:1.0.0 > com.example:legacy-client:1.0.0 > com.fasterxml.jackson.core:jackson-databind:2.13.3
   Suggested dependencyManagement:
     <dependencyManagement>
       <dependencies>
         <dependency>
           <groupId>com.fasterxml.jackson.core</groupId>
           <artifactId>jackson-databind</artifactId>
           <version>2.15.2</version>
         </dependency>
       </dependencies>
     </dependencyManagement>
```

## GitHub Actions

```yaml
- name: Check Maven dependency conflicts
  run: |
    curl -sSL -o pom-conflict.jar \
      https://github.com/duduldu/pom-conflict/releases/latest/download/pom-conflict.jar
    java -jar pom-conflict.jar . --fail-on-conflict
```

## Limitations

- Parses the text output of `mvn dependency:tree -Dverbose`; relies on Maven's standard
  tree format. Custom Maven output formats or non-standard `mvn` wrappers may not parse.
- `version managed from ...` nodes are informational, not counted as conflicts.
- Does not resolve conflicts for you; it reports them and suggests a pin for the version
  Maven already selected.

## Contributing

Issues and pull requests are welcome — see [CONTRIBUTING.md](CONTRIBUTING.md).

## License

[Apache License 2.0](LICENSE)

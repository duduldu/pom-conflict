# pom-conflict

**从 `mvn dependency:tree` 输出中找出并解释 Maven 依赖版本冲突。**

`pom-conflict` 以 verbose 模式运行 Maven 依赖树，解析冲突节点，列出 Maven 实际选中的版本、
每个版本来自哪条依赖路径，并生成可直接粘贴的 `<dependencyManagement>` 锁定片段。
支持离线解析已有输出文件，也支持在 CI 中作为门禁使用。

English: [README.md](README.md)

## 功能

- 发现同一坐标的多个版本冲突（包括 `-Dverbose` 中被
  `omitted for conflict with ...` 隐藏的版本）。
- 展示最终选中版本，以及每个竞争版本的完整依赖路径。
- 生成锁定选中版本的 `<dependencyManagement>` 片段。
- 支持 `text`、`json`、`markdown` 三种输出格式。
- `--from-file` 离线解析已保存的依赖树输出，不启动 Maven。
- `--fail-on-conflict` 有冲突时返回退出码 1，可用于 CI。

## 构建

```bash
mvn -B package
```

可执行 jar 输出在 `target/pom-conflict.jar`。

## 使用

```bash
# 分析当前目录（使用 PATH 中的 Maven）
java -jar target/pom-conflict.jar

# 指定项目目录或 pom.xml
java -jar target/pom-conflict.jar /path/to/project

# 指定 Maven 可执行文件（Windows 常用）
java -jar target/pom-conflict.jar . --mvn "D:/apache-maven-3.9.1/bin/mvn.cmd"

# 解析已有的 mvn dependency:tree -Dverbose 输出
java -jar target/pom-conflict.jar --from-file tree.txt

# JSON 输出 + CI 门禁
java -jar target/pom-conflict.jar --format json --fail-on-conflict
```

### 参数

| 参数 | 说明 |
|------|------|
| `PROJECT` | 项目目录或 `pom.xml` 路径（默认当前目录） |
| `-f, --from-file FILE` | 解析已保存的依赖树输出，不运行 Maven |
| `--mvn COMMAND` | Maven 可执行文件（默认 `mvn` / `mvn.cmd`） |
| `--format FORMAT` | `text`（默认）、`json`、`markdown` |
| `--fail-on-conflict` | 发现冲突时退出码为 1 |
| `-h, --help` | 帮助 |
| `-V, --version` | 版本 |

### 退出码

| 退出码 | 含义 |
|------|------|
| `0` | 分析成功，无冲突（或发现冲突但未加 `--fail-on-conflict`） |
| `1` | 发现冲突且指定了 `--fail-on-conflict` |
| `2` | 出错（Maven 失败、文件不存在、输出无法识别） |

## 限制

- 解析的是 `mvn dependency:tree -Dverbose` 的标准文本格式；非标准输出可能无法识别。
- `version managed from ...` 只是提示信息，不计入冲突。
- 工具只报告冲突并给出锁定建议，不自动修改 POM。

## 参与贡献

欢迎提交 Issue 和 Pull Request，详见 [CONTRIBUTING.md](CONTRIBUTING.md)。

## 许可证

[Apache License 2.0](LICENSE)

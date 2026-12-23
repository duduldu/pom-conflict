package io.github.duduldu.pomconflict.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.duduldu.pomconflict.Main;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PomConflictCommandTest {

    private CommandResult run(String... args) {
        StringWriter buffer = new StringWriter();
        int exitCode = new CommandLine(new PomConflictCommand(new PrintWriter(buffer)))
                .setCaseInsensitiveEnumValuesAllowed(true)
                .execute(args);
        return new CommandResult(exitCode, buffer.toString());
    }

    private Path sampleFile(Path dir) throws Exception {
        Path file = dir.resolve("tree.txt");
        try (var in = Main.class.getResourceAsStream("/sample-tree.txt")) {
            Files.write(file, in.readAllBytes());
        }
        return file;
    }

    @Test
    void textReportContainsConflict(@TempDir Path tempDir) throws Exception {
        CommandResult result = run("--from-file", sampleFile(tempDir).toString());
        assertEquals(0, result.exitCode());
        assertTrue(result.output().contains("Conflicts: 1"));
        assertTrue(result.output().contains("com.fasterxml.jackson.core:jackson-databind"));
        assertTrue(result.output().contains("Selected: 2.15.2"));
    }

    @Test
    void failOnConflictReturnsOne(@TempDir Path tempDir) throws Exception {
        CommandResult result = run(
                "--from-file", sampleFile(tempDir).toString(), "--fail-on-conflict");
        assertEquals(1, result.exitCode());
    }

    @Test
    void jsonReportIsMachineReadable(@TempDir Path tempDir) throws Exception {
        CommandResult result = run(
                "--from-file", sampleFile(tempDir).toString(), "--format", "json");
        assertEquals(0, result.exitCode());
        JsonNode root = new ObjectMapper().readTree(result.output());
        assertEquals(1, root.get("conflictCount").asInt());
        assertEquals("2.15.2", root.get("conflicts").get(0).get("selectedVersion").asText());
    }

    @Test
    void markdownReportHasTable(@TempDir Path tempDir) throws Exception {
        CommandResult result = run(
                "--from-file", sampleFile(tempDir).toString(), "--format", "markdown");
        assertEquals(0, result.exitCode());
        assertTrue(result.output().contains("| # | Dependency | Selected | Versions |"));
    }

    @Test
    void missingFileReturnsTwo() {
        CommandResult result = run("--from-file", "does-not-exist.txt");
        assertEquals(2, result.exitCode());
    }

    record CommandResult(int exitCode, String output) {
    }
}

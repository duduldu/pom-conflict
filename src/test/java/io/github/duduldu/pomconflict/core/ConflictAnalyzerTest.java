package io.github.duduldu.pomconflict.core;

import io.github.duduldu.pomconflict.model.AnalysisReport;
import io.github.duduldu.pomconflict.model.Conflict;
import io.github.duduldu.pomconflict.model.Occurrence;
import io.github.duduldu.pomconflict.parse.DependencyTreeParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConflictAnalyzerTest {

    private AnalysisReport analyzeSample() throws IOException {
        String sample;
        try (InputStream in = getClass().getResourceAsStream("/sample-tree.txt")) {
            sample = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        DependencyTreeParser.ParseResult parsed = new DependencyTreeParser().parse(sample);
        return new ConflictAnalyzer().analyze(parsed.root(), parsed.nodes());
    }

    @Test
    void detectsConflictAndIgnoresDuplicate() throws IOException {
        AnalysisReport report = analyzeSample();

        assertEquals("com.example:demo:jar:1.0.0", report.project());
        assertEquals(1, report.conflictCount());
        assertEquals(8, report.dependencyCount());

        Conflict conflict = report.conflicts().get(0);
        assertEquals("com.fasterxml.jackson.core:jackson-databind", conflict.ga());
        assertEquals("2.15.2", conflict.selectedVersion());
        assertEquals(2, conflict.versions().size());
        assertEquals(2, conflict.occurrences().size());

        Occurrence selected = conflict.occurrences().stream()
                .filter(Occurrence::selected)
                .findFirst()
                .orElseThrow();
        assertEquals("2.15.2", selected.version());
        assertFalse(selected.path().isEmpty());

        Occurrence omitted = conflict.occurrences().stream()
                .filter(o -> !o.selected())
                .findFirst()
                .orElseThrow();
        assertEquals("2.13.3", omitted.version());
        assertTrue(omitted.omittedReason().contains("omitted for conflict"));
    }

    @Test
    void suggestsDependencyManagementPinnedToSelectedVersion() throws IOException {
        Conflict conflict = analyzeSample().conflicts().get(0);
        assertTrue(conflict.dependencyManagementSnippet().contains("<dependencyManagement>"));
        assertTrue(conflict.dependencyManagementSnippet().contains("<version>2.15.2</version>"));
        assertTrue(conflict.dependencyManagementSnippet().contains(
                "<artifactId>jackson-databind</artifactId>"));
    }

    @Test
    void reportsNoConflictForCleanTree() {
        String tree = "g:a:jar:1.0\n"
                + "+- org.slf4j:slf4j-api:jar:1.7.36:compile\n"
                + "\\- org.slf4j:slf4j-api:jar:1.7.36:compile\n";
        DependencyTreeParser.ParseResult parsed = new DependencyTreeParser().parse(tree);
        AnalysisReport report = new ConflictAnalyzer().analyze(parsed.root(), parsed.nodes());
        assertEquals(0, report.conflictCount());
        assertTrue(report.conflicts().isEmpty());
    }
}

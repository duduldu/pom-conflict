package io.github.duduldu.pomconflict.parse;

import io.github.duduldu.pomconflict.model.DependencyNode;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DependencyTreeParserTest {

    private String sample() throws IOException {
        try (InputStream in = getClass().getResourceAsStream("/sample-tree.txt")) {
            assertNotNull(in);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void parsesRootAndHierarchy() throws IOException {
        DependencyTreeParser.ParseResult result = new DependencyTreeParser().parse(sample());

        assertNotNull(result.root());
        assertEquals("com.example:demo:1.0.0", result.root().coordinates().gav());
        assertEquals("jar", result.root().coordinates().type());
        assertEquals(10, result.nodes().size());

        DependencyNode commonsLogging = result.nodes().stream()
                .filter(n -> n.coordinates().artifactId().equals("commons-logging"))
                .findFirst()
                .orElseThrow();
        assertEquals(1, commonsLogging.depth());
        assertNotNull(commonsLogging.parent());
        assertEquals("spring-core", commonsLogging.parent().coordinates().artifactId());
    }

    @Test
    void parsesOmittedConflictNode() throws IOException {
        DependencyTreeParser.ParseResult result = new DependencyTreeParser().parse(sample());

        DependencyNode omitted = result.nodes().stream()
                .filter(n -> n.coordinates().artifactId().equals("jackson-databind")
                        && n.coordinates().version().equals("2.13.3"))
                .findFirst()
                .orElseThrow();
        assertTrue(omitted.omitted());
        assertEquals("omitted for conflict with 2.15.2", omitted.omittedReason());
        assertEquals("compile", omitted.coordinates().scope());
        assertEquals("com.example:legacy-client:1.0.0", omitted.parent().coordinates().ga()
                + ":" + omitted.parent().coordinates().version());
        assertTrue(omitted.path().contains("legacy-client:1.0.0 > "
                + "com.fasterxml.jackson.core:jackson-databind:2.13.3"));
    }

    @Test
    void parsesManagedVersion() throws IOException {
        DependencyTreeParser.ParseResult result = new DependencyTreeParser().parse(sample());

        DependencyNode slf4j = result.nodes().stream()
                .filter(n -> n.coordinates().artifactId().equals("slf4j-api")
                        && !n.omitted())
                .findFirst()
                .orElseThrow();
        assertEquals("1.7.36", slf4j.coordinates().version());
        assertEquals("1.7.30", slf4j.managedFrom());
        assertFalse(slf4j.omitted());
    }

    @Test
    void parsesClassifierCoordinate() {
        DependencyTreeParser.ParseResult result = new DependencyTreeParser().parse(
                "g:a:jar:1.0.0\n"
                        + "+- x:y:jar:tests:2.0:test\n");
        DependencyNode node = result.nodes().get(0);
        assertEquals("tests", node.coordinates().classifier());
        assertEquals("2.0", node.coordinates().version());
        assertEquals("test", node.coordinates().scope());
    }

    @Test
    void returnsEmptyWhenNoTree() {
        DependencyTreeParser.ParseResult result = new DependencyTreeParser().parse("[INFO] BUILD FAILURE\n");
        assertEquals(List.of(), result.nodes());
        org.junit.jupiter.api.Assertions.assertNull(result.root());
    }
}

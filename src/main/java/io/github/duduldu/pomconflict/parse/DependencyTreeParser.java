package io.github.duduldu.pomconflict.parse;

import io.github.duduldu.pomconflict.model.Coordinates;
import io.github.duduldu.pomconflict.model.DependencyNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class DependencyTreeParser {

    private static final Pattern ANSI = Pattern.compile("\u001B\\[[;\\d]*m");
    private static final Pattern INFO_PREFIX = Pattern.compile("^\\s*\\[INFO\\]\\s?");
    private static final Pattern TREE_LINE = Pattern.compile("^((?:\\|  |   )*)[+\\\\]- (.*)$");
    private static final Pattern ROOT_LINE = Pattern.compile(
            "^([A-Za-z0-9_.\\-]+):([A-Za-z0-9_.\\-]+):([A-Za-z0-9_.\\-]+):([^:\\s]+)$");
    private static final Pattern OMITTED_CONFLICT = Pattern.compile("omitted for conflict with ([^\\s,;)]+)");
    private static final Pattern MANAGED_FROM = Pattern.compile("version managed from ([^\\s,;)]+)");

    private static final Set<String> SCOPES = Set.of(
            "compile", "provided", "runtime", "test", "system", "import");

    public ParseResult parse(String output) {
        DependencyNode root = null;
        List<DependencyNode> nodes = new ArrayList<>();
        List<DependencyNode> stack = new ArrayList<>();

        for (String rawLine : output.split("\\R")) {
            String line = ANSI.matcher(rawLine).replaceAll("");
            line = INFO_PREFIX.matcher(line).replaceFirst("").trim();
            if (line.isEmpty()) {
                continue;
            }

            Matcher treeMatcher = TREE_LINE.matcher(line);
            if (treeMatcher.matches()) {
                int depth = treeMatcher.group(1).length() / 3;
                String nodeText = treeMatcher.group(2).trim();
                DependencyNode parent = null;
                if (depth == 0) {
                    parent = root;
                } else if (depth - 1 < stack.size()) {
                    parent = stack.get(depth - 1);
                }
                DependencyNode node = parseNode(nodeText, depth, parent, line);
                if (node != null) {
                    nodes.add(node);
                    while (stack.size() > depth) {
                        stack.remove(stack.size() - 1);
                    }
                    while (stack.size() < depth) {
                        stack.add(null);
                    }
                    if (stack.size() == depth) {
                        stack.add(node);
                    }
                }
                continue;
            }

            if (root == null) {
                Matcher rootMatcher = ROOT_LINE.matcher(line);
                if (rootMatcher.matches()) {
                    Coordinates coordinates = new Coordinates(
                            rootMatcher.group(1),
                            rootMatcher.group(2),
                            rootMatcher.group(3),
                            null,
                            rootMatcher.group(4),
                            "");
                    root = new DependencyNode(coordinates, true, false, null, null, line, 0, null);
                }
            }
        }

        return new ParseResult(root, nodes);
    }

    private DependencyNode parseNode(String text, int depth, DependencyNode parent, String raw) {
        String coordinatesPart;
        String annotations = "";

        if (text.startsWith("(") && text.endsWith(")")) {
            String inner = text.substring(1, text.length() - 1).trim();
            int separator = inner.indexOf(" - ");
            if (separator >= 0) {
                coordinatesPart = inner.substring(0, separator).trim();
                annotations = inner.substring(separator + 3).trim();
            } else {
                coordinatesPart = inner;
            }
        } else {
            int annotationStart = text.indexOf(" (");
            if (annotationStart >= 0) {
                coordinatesPart = text.substring(0, annotationStart).trim();
                annotations = text.substring(annotationStart + 2).trim();
                if (annotations.endsWith(")")) {
                    annotations = annotations.substring(0, annotations.length() - 1);
                }
            } else {
                coordinatesPart = text;
            }
        }

        Coordinates coordinates = parseCoordinates(coordinatesPart);
        if (coordinates == null) {
            return null;
        }

        boolean omitted = annotations.contains("omitted");
        String omittedReason = null;
        if (omitted) {
            omittedReason = annotations;
        }
        String managedFrom = null;
        Matcher managedMatcher = MANAGED_FROM.matcher(annotations);
        if (managedMatcher.find()) {
            managedFrom = managedMatcher.group(1);
        }

        return new DependencyNode(
                coordinates, false, omitted, omittedReason, managedFrom, raw, depth, parent);
    }

    private Coordinates parseCoordinates(String text) {
        String[] parts = text.split(":", -1);
        if (parts.length < 4) {
            return null;
        }
        for (String part : parts) {
            if (part.isBlank()) {
                return null;
            }
        }
        String groupId = parts[0];
        String artifactId = parts[1];
        String type = parts[2];
        String classifier = null;
        String version;
        String scope;

        if (parts.length == 4) {
            version = parts[3];
            scope = "compile";
        } else if (parts.length == 5) {
            version = parts[3];
            scope = parts[4];
        } else {
            classifier = parts[3];
            version = parts[4];
            scope = parts[5];
        }

        if (!SCOPES.contains(scope) && parts.length == 5) {
            classifier = parts[3];
            version = parts[4];
            scope = "compile";
        }

        return new Coordinates(groupId, artifactId, type, classifier, version, scope);
    }

    public record ParseResult(DependencyNode root, List<DependencyNode> nodes) {
    }
}

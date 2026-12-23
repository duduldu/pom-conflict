package io.github.duduldu.pomconflict.core;

import io.github.duduldu.pomconflict.model.AnalysisReport;
import io.github.duduldu.pomconflict.model.Conflict;
import io.github.duduldu.pomconflict.model.Coordinates;
import io.github.duduldu.pomconflict.model.DependencyNode;
import io.github.duduldu.pomconflict.model.Occurrence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ConflictAnalyzer {

    public AnalysisReport analyze(DependencyNode root, List<DependencyNode> nodes) {
        Map<String, List<DependencyNode>> byGa = new LinkedHashMap<>();
        int dependencyCount = 0;
        for (DependencyNode node : nodes) {
            if (node.root() || node.omitted()) {
                continue;
            }
            dependencyCount++;
            byGa.computeIfAbsent(node.coordinates().ga(), key -> new ArrayList<>()).add(node);
        }
        for (DependencyNode node : nodes) {
            if (!node.root() && node.omitted() && node.omittedReason() != null
                    && node.omittedReason().contains("conflict")) {
                byGa.computeIfAbsent(node.coordinates().ga(), key -> new ArrayList<>()).add(node);
            }
        }

        List<Conflict> conflicts = new ArrayList<>();
        for (List<DependencyNode> group : byGa.values()) {
            Conflict conflict = analyzeGroup(group);
            if (conflict != null) {
                conflicts.add(conflict);
            }
        }

        String project = root == null
                ? "unknown"
                : root.coordinates().groupId() + ":" + root.coordinates().artifactId()
                        + ":" + root.coordinates().type() + ":" + root.coordinates().version();
        return new AnalysisReport(project, conflicts.size(), dependencyCount, conflicts);
    }

    private Conflict analyzeGroup(List<DependencyNode> nodes) {
        Set<String> versions = new LinkedHashSet<>();
        for (DependencyNode node : nodes) {
            versions.add(node.coordinates().version());
        }
        if (versions.size() <= 1) {
            return null;
        }

        String selectedVersion = null;
        for (DependencyNode node : nodes) {
            if (!node.omitted()) {
                selectedVersion = node.coordinates().version();
                break;
            }
        }
        if (selectedVersion == null) {
            selectedVersion = nodes.get(0).coordinates().version();
        }

        List<Occurrence> occurrences = new ArrayList<>();
        for (DependencyNode node : nodes) {
            occurrences.add(new Occurrence(
                    node.coordinates().version(),
                    !node.omitted(),
                    node.omittedReason(),
                    node.path()));
        }

        Coordinates sample = nodes.get(0).coordinates();
        String snippet = suggestion(sample, selectedVersion);
        return new Conflict(
                sample.groupId(),
                sample.artifactId(),
                selectedVersion,
                new ArrayList<>(versions),
                occurrences,
                snippet);
    }

    private String suggestion(Coordinates coordinates, String selectedVersion) {
        Coordinates pinned = new Coordinates(
                coordinates.groupId(),
                coordinates.artifactId(),
                coordinates.type(),
                coordinates.classifier(),
                selectedVersion,
                coordinates.scope());
        return "<dependencyManagement>\n"
                + "  <dependencies>\n"
                + "    " + pinned.dependencyXml().replace("\n", "\n    ") + "\n"
                + "  </dependencies>\n"
                + "</dependencyManagement>";
    }
}

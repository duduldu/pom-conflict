package io.github.duduldu.pomconflict.model;

import java.util.List;

public record AnalysisReport(
        String project,
        int conflictCount,
        int dependencyCount,
        List<Conflict> conflicts) {
}

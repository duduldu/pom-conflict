package io.github.duduldu.pomconflict.report;

import io.github.duduldu.pomconflict.model.AnalysisReport;
import io.github.duduldu.pomconflict.model.Conflict;
import io.github.duduldu.pomconflict.model.Occurrence;

public final class TextReporter {

    public String render(AnalysisReport report) {
        StringBuilder out = new StringBuilder();
        out.append("Project: ").append(report.project()).append('\n');
        out.append("Dependencies: ").append(report.dependencyCount()).append('\n');
        out.append("Conflicts: ").append(report.conflictCount()).append('\n');

        if (report.conflicts().isEmpty()) {
            out.append('\n');
            out.append("No dependency version conflicts found.").append('\n');
            return out.toString();
        }

        int index = 1;
        for (Conflict conflict : report.conflicts()) {
            out.append('\n');
            out.append(index++).append(". ").append(conflict.ga()).append('\n');
            out.append("   Selected: ").append(conflict.selectedVersion()).append('\n');
            out.append("   Versions: ").append(String.join(", ", conflict.versions())).append('\n');
            for (Occurrence occurrence : conflict.occurrences()) {
                out.append("   - ").append(occurrence.version());
                if (occurrence.selected()) {
                    out.append(" (selected)");
                } else {
                    out.append(" (").append(occurrence.omittedReason()).append(')');
                }
                out.append('\n');
                out.append("     via ").append(occurrence.path()).append('\n');
            }
            out.append("   Suggested dependencyManagement:").append('\n');
            for (String line : conflict.dependencyManagementSnippet().split("\\R")) {
                out.append("     ").append(line).append('\n');
            }
        }
        return out.toString();
    }
}

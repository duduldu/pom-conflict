package io.github.duduldu.pomconflict.report;

import io.github.duduldu.pomconflict.model.AnalysisReport;
import io.github.duduldu.pomconflict.model.Conflict;

public final class MarkdownReporter {

    public String render(AnalysisReport report) {
        StringBuilder out = new StringBuilder();
        out.append("## Maven dependency conflicts: ").append(report.project()).append("\n\n");
        out.append("Dependencies: ").append(report.dependencyCount())
                .append(" | Conflicts: ").append(report.conflictCount()).append("\n\n");
        if (report.conflicts().isEmpty()) {
            out.append("No dependency version conflicts found.\n");
            return out.toString();
        }
        out.append("| # | Dependency | Selected | Versions |\n");
        out.append("|---|------------|----------|----------|\n");
        int index = 1;
        for (Conflict conflict : report.conflicts()) {
            out.append("| ").append(index++).append(" | `").append(conflict.ga())
                    .append("` | `").append(conflict.selectedVersion())
                    .append("` | ").append(String.join(", ", conflict.versions())).append(" |\n");
        }
        out.append('\n');
        index = 1;
        for (Conflict conflict : report.conflicts()) {
            out.append("### ").append(index++).append(". ").append(conflict.ga()).append("\n\n");
            out.append("```xml\n").append(conflict.dependencyManagementSnippet()).append("\n```\n\n");
        }
        return out.toString();
    }
}

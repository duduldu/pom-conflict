package io.github.duduldu.pomconflict.model;

import java.util.List;

public record Conflict(
        String groupId,
        String artifactId,
        String selectedVersion,
        List<String> versions,
        List<Occurrence> occurrences,
        String dependencyManagementSnippet) {

    public String ga() {
        return groupId + ":" + artifactId;
    }
}

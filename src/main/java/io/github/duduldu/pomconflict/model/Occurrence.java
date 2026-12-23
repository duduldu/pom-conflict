package io.github.duduldu.pomconflict.model;

public record Occurrence(
        String version,
        boolean selected,
        String omittedReason,
        String path) {
}

package io.github.duduldu.pomconflict.model;

public record Coordinates(
        String groupId,
        String artifactId,
        String type,
        String classifier,
        String version,
        String scope) {

    public String ga() {
        return groupId + ":" + artifactId;
    }

    public String gav() {
        return groupId + ":" + artifactId + ":" + version;
    }

    public boolean hasClassifier() {
        return classifier != null && !classifier.isBlank();
    }

    public String dependencyXml() {
        StringBuilder xml = new StringBuilder();
        xml.append("<dependency>\n");
        xml.append("  <groupId>").append(groupId).append("</groupId>\n");
        xml.append("  <artifactId>").append(artifactId).append("</artifactId>\n");
        if (hasClassifier()) {
            xml.append("  <classifier>").append(classifier).append("</classifier>\n");
        }
        if (type != null && !type.isBlank() && !"jar".equals(type)) {
            xml.append("  <type>").append(type).append("</type>\n");
        }
        xml.append("  <version>").append(version).append("</version>\n");
        xml.append("</dependency>");
        return xml.toString();
    }
}

package io.github.duduldu.pomconflict.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DependencyNode {

    private final Coordinates coordinates;
    private final boolean root;
    private final boolean omitted;
    private final String omittedReason;
    private final String managedFrom;
    private final String raw;
    private final int depth;
    private final DependencyNode parent;
    private final List<DependencyNode> children = new ArrayList<>();

    public DependencyNode(
            Coordinates coordinates,
            boolean root,
            boolean omitted,
            String omittedReason,
            String managedFrom,
            String raw,
            int depth,
            DependencyNode parent) {
        this.coordinates = coordinates;
        this.root = root;
        this.omitted = omitted;
        this.omittedReason = omittedReason;
        this.managedFrom = managedFrom;
        this.raw = raw;
        this.depth = depth;
        this.parent = parent;
        if (parent != null) {
            parent.children.add(this);
        }
    }

    public Coordinates coordinates() {
        return coordinates;
    }

    public boolean root() {
        return root;
    }

    public boolean omitted() {
        return omitted;
    }

    public String omittedReason() {
        return omittedReason;
    }

    public String managedFrom() {
        return managedFrom;
    }

    public String raw() {
        return raw;
    }

    public int depth() {
        return depth;
    }

    public DependencyNode parent() {
        return parent;
    }

    public List<DependencyNode> children() {
        return children;
    }

    public String path() {
        List<String> segments = new ArrayList<>();
        DependencyNode current = this;
        while (current != null) {
            segments.add(current.root
                    ? current.coordinates.gav()
                    : current.coordinates.ga() + ":" + current.coordinates.version());
            current = current.parent;
        }
        Collections.reverse(segments);
        return String.join(" > ", segments);
    }
}

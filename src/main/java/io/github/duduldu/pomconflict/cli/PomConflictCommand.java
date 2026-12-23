package io.github.duduldu.pomconflict.cli;

import io.github.duduldu.pomconflict.core.ConflictAnalyzer;
import io.github.duduldu.pomconflict.model.AnalysisReport;
import io.github.duduldu.pomconflict.mvn.MavenRunner;
import io.github.duduldu.pomconflict.parse.DependencyTreeParser;
import io.github.duduldu.pomconflict.report.JsonReporter;
import io.github.duduldu.pomconflict.report.MarkdownReporter;
import io.github.duduldu.pomconflict.report.TextReporter;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(
        name = "pom-conflict",
        mixinStandardHelpOptions = true,
        version = "pom-conflict 0.1.0",
        description = "Detect Maven dependency version conflicts from dependency:tree output.")
public final class PomConflictCommand implements Callable<Integer> {

    @Parameters(
            index = "0",
            arity = "0..1",
            defaultValue = ".",
            paramLabel = "PROJECT",
            description = "Project directory or pom.xml (default: current directory).")
    private Path project;

    @Option(
            names = {"-f", "--from-file"},
            paramLabel = "FILE",
            description = "Parse an existing dependency:tree text output instead of running Maven.")
    private Path fromFile;

    @Option(
            names = "--mvn",
            paramLabel = "COMMAND",
            description = "Maven executable to run (default: mvn/mvn.cmd).")
    private String mvnCommand;

    @Option(
            names = "--format",
            defaultValue = "text",
            paramLabel = "FORMAT",
            description = "Output format: text, json, markdown (default: text).")
    private OutputFormat format;

    @Option(
            names = "--fail-on-conflict",
            description = "Exit with code 1 when conflicts are found (useful for CI).")
    private boolean failOnConflict;

    private final PrintWriter out;

    public PomConflictCommand(PrintWriter out) {
        this.out = out;
    }

    @Override
    public Integer call() {
        try {
            String treeOutput;
            if (fromFile != null) {
                treeOutput = Files.readString(fromFile, StandardCharsets.UTF_8);
            } else {
                treeOutput = new MavenRunner(mvnCommand).runDependencyTree(project);
            }

            DependencyTreeParser.ParseResult parsed = new DependencyTreeParser().parse(treeOutput);
            if (parsed.root() == null) {
                System.err.println("Could not find a Maven project root in dependency tree output.");
                return 2;
            }
            AnalysisReport report = new ConflictAnalyzer().analyze(parsed.root(), parsed.nodes());
            out.print(render(report));
            out.flush();
            if (failOnConflict && report.conflictCount() > 0) {
                return 1;
            }
            return 0;
        } catch (IOException e) {
            System.err.println(e.getMessage());
            return 2;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Interrupted while running Maven.");
            return 2;
        }
    }

    private String render(AnalysisReport report) {
        return switch (format) {
            case TEXT -> new TextReporter().render(report);
            case JSON -> new JsonReporter().render(report);
            case MARKDOWN -> new MarkdownReporter().render(report);
        };
    }

    public enum OutputFormat {
        TEXT, JSON, MARKDOWN
    }
}

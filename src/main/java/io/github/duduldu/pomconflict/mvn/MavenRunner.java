package io.github.duduldu.pomconflict.mvn;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class MavenRunner {

    private final String mavenExecutable;

    public MavenRunner(String mavenExecutable) {
        this.mavenExecutable = mavenExecutable == null || mavenExecutable.isBlank()
                ? defaultExecutable()
                : mavenExecutable;
    }

    public String runDependencyTree(Path projectDirectory) throws IOException, InterruptedException {
        Path pom = Files.isDirectory(projectDirectory)
                ? projectDirectory.resolve("pom.xml")
                : projectDirectory;
        if (!Files.exists(pom)) {
            throw new IOException("pom.xml not found: " + pom);
        }

        List<String> command = new ArrayList<>();
        if (isWindows() && (mavenExecutable.endsWith(".cmd") || mavenExecutable.endsWith(".bat"))) {
            command.add("cmd.exe");
            command.add("/c");
        }
        command.add(mavenExecutable);
        command.add("-B");
        command.add("-Dstyle.color=never");
        command.add("-f");
        command.add(pom.toAbsolutePath().toString());
        command.add("dependency:tree");
        command.add("-Dverbose");
        command.add("-DoutputType=text");

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(pom.toAbsolutePath().getParent().toFile());
        builder.redirectErrorStream(true);
        Process process = builder.start();
        String output;
        try {
            output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } finally {
            process.getInputStream().close();
        }
        boolean finished = process.waitFor(10, TimeUnit.MINUTES);
        if (!finished) {
            process.destroyForcibly();
            throw new IOException("Maven did not finish within 10 minutes");
        }
        if (process.exitValue() != 0) {
            throw new IOException("Maven exited with code " + process.exitValue()
                    + System.lineSeparator() + output);
        }
        return output;
    }

    private static String defaultExecutable() {
        return isWindows() ? "mvn.cmd" : "mvn";
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }
}

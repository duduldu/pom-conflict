package io.github.duduldu.pomconflict;

import io.github.duduldu.pomconflict.cli.PomConflictCommand;
import picocli.CommandLine;

import java.io.PrintWriter;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        PrintWriter out = new PrintWriter(System.out, true);
        int exitCode = new CommandLine(new PomConflictCommand(out))
                .setCaseInsensitiveEnumValuesAllowed(true)
                .execute(args);
        System.exit(exitCode);
    }
}

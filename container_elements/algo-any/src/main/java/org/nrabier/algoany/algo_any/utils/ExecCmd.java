package org.nrabier.algoany.algo_any.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutionException;

public class ExecCmd {

    public static String execAndWait(String cmd) throws IOException, ExecutionException, InterruptedException {
        ProcessBuilder builder = new ProcessBuilder();
        builder.command(new String[]{"bash", "-c", cmd});
        Process p = builder.start();
        BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
        p.onExit().get();
        StringBuilder result = new StringBuilder();
        r.lines().forEachOrdered(line -> result.append(line).append("\n"));
        if (p.exitValue() != 0) {
            System.err.println("CMD (" + cmd + ") exited with exit code " + p.exitValue());
            System.err.println(result.toString());
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getErrorStream()));
            reader.lines().forEachOrdered(System.err::println);
            reader.close();
            throw new RuntimeException("Process exited with code " + p.exitValue());
        }
        p.destroy();
        return result.toString();
    }

    public static Process exec(String cmd) throws IOException {
        ProcessBuilder builder = new ProcessBuilder();
        builder.command("bash", "-c", cmd);
        return builder.start();
    }
}

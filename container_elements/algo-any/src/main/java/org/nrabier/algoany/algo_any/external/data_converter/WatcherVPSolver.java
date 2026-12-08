package org.nrabier.algoany.algo_any.external.data_converter;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.file.*;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

import static java.nio.file.StandardWatchEventKinds.*;

public class WatcherVPSolver implements Runnable {
    private final WatchService watcher;
    private final Path resultDirectory;
    private final String prefixName;
    private final BufferedWriter writer;
    private final AtomicBoolean stop;
    private final AtomicBoolean takeKey;

    public WatcherVPSolver(Path resultDirectory, String prefixName, OutputStream outputStream, AtomicBoolean stop) {
        this.resultDirectory = resultDirectory;
        this.prefixName = prefixName;
        this.stop = stop;
        this.takeKey = new AtomicBoolean(false);
        try {
            this.watcher = FileSystems.getDefault().newWatchService();
            resultDirectory.register(this.watcher, ENTRY_CREATE, ENTRY_MODIFY);
            writer = new BufferedWriter(new OutputStreamWriter(outputStream));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void run() {
        Pattern pattern = Pattern.compile("^" +  prefixName + "_\\d");
        Set<Integer> resAlreadyConsidered = new HashSet<>();
        try {
            for (; ; ) {
                WatchKey key;
                try {
                    if ((key = watcher.poll()) == null) {
                        if (stop.get()) return;
                        takeKey.set(true);
                        key = watcher.take();
                        takeKey.set(false);
                    }
                } catch (InterruptedException e) {
                    return;
                }
                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();
                    if (kind == OVERFLOW) {
                        continue;
                    }
                    WatchEvent<Path> ev = (WatchEvent<Path>) event;
                    Path filename = ev.context();
                    if (kind == ENTRY_CREATE) {
                        continue;
                    }
                    if (pattern.matcher(filename.toString()).find()) {
                        int iRes = Integer.parseInt(filename.toString().replace(prefixName + "_", "").replace(".sol", ""));
                        if (!resAlreadyConsidered.contains(iRes)) {
                            try {
                                writer.write(filename + "," + System.currentTimeMillis());
                                writer.newLine();
                                writer.flush();
                                resAlreadyConsidered.add(iRes);
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }
                }
                boolean valid = key.reset();
                if (!valid) {
                    return;
                }
            }
        }
        finally {
            try {
                watcher.close();
                writer.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean isTakingKeyEmpty() {
        return takeKey.get() && watcher.poll() == null;
    }
}

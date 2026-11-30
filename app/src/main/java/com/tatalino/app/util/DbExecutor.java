package com.tatalino.app.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Runs Room operations on a background thread so the UI never freezes. */
public final class DbExecutor {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private DbExecutor() { }

    public static void run(Runnable task) {
        IO.execute(task);
    }
}

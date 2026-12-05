
package com.comp2042.util;

import javafx.application.Platform;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

public final class FxTestSupport {

    private static final int TIMEOUT_SECONDS = 15;

    private static boolean started;

    private FxTestSupport() {
    }

    // Initialise the JavaFX toolkit once for the test suite.

    public static synchronized void startToolkit()
            throws InterruptedException {

        if (started) {
            return;
        }

        CountDownLatch ready = new CountDownLatch(1);

        Runnable initialise = () -> {

            Platform.setImplicitExit(false);

            ready.countDown();
        };

        try {

            Platform.startup(initialise);

        } catch (IllegalStateException exception) {

            // JavaFX has already been initialised.

            Platform.runLater(initialise);
        }

        if (!ready.await(
                TIMEOUT_SECONDS,
                TimeUnit.SECONDS)) {

            throw new IllegalStateException(
                    "JavaFX toolkit failed to initialise."
            );
        }

        started = true;
    }

    // Execute test operations on the JavaFX Application Thread.

    public static void runAndWait(Runnable action)
            throws Exception {

        startToolkit();

        if (Platform.isFxApplicationThread()) {

            action.run();

            return;
        }

        FutureTask<Void> task =
                new FutureTask<>(action, null);

        Platform.runLater(task);

        try {

            task.get(
                    TIMEOUT_SECONDS,
                    TimeUnit.SECONDS
            );

        } catch (ExecutionException exception) {

            Throwable cause = exception.getCause();

            if (cause instanceof Error error) {

                throw error;
            }

            if (cause instanceof Exception failure) {

                throw failure;
            }

            throw new IllegalStateException(cause);
        }
    }
}

package lu.uni.modelling.monopoly.gui;

import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import javax.swing.SwingUtilities;

public final class Edt {

    private Edt() {
    }

    static <T> T call(Supplier<T> task) {
        if (SwingUtilities.isEventDispatchThread()) {
            return task.get();
        }

        AtomicReference<T> result = new AtomicReference<>();

        try {
            SwingUtilities.invokeAndWait(() -> result.set(task.get()));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (InvocationTargetException exception) {
            throw new IllegalStateException(exception.getCause());
        }

        return result.get();
    }

    static void run(Runnable task) {
        call(() -> {
            task.run();
            return null;
        });
    }
}

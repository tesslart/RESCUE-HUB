package rescuehub.controller;

import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Запуск обращения к базе в фоне. Работа выполняется в doInBackground,
 * а результат или ошибка передаются во View в done() — уже на потоке EDT.
 * get() вызывается только в done(), когда задача завершена, поэтому EDT не блокируется.
 */
final class Async {

    private Async() {
    }

    static <T> void run(Callable<T> job, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return job.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (ExecutionException e) {
                    onError.accept(e.getCause() != null ? e.getCause() : e);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    onError.accept(e);
                }
            }
        }.execute();
    }
}

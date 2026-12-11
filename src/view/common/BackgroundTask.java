package view.common;

import java.awt.Component;
import java.awt.Cursor;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dao.DataAccessException;
import service.BusinessException;

/**
 * Runs service/database work off the Event Dispatch Thread with SwingWorker,
 * then hands the result back on the EDT. Errors are reported to the user in one consistent way.
 */
public final class BackgroundTask {
    private static final Logger LOG = LoggerFactory.getLogger(BackgroundTask.class);

    private BackgroundTask() {
    }

    /**
     * @param parent    window that owns the task (wait cursor + error dialogs)
     * @param work      runs on a background thread
     * @param onSuccess runs on the EDT with the result of {@code work}
     * @param busy      components disabled while the task runs (e.g. the clicked button)
     */
    public static <T> void run(Component parent, Callable<T> work, Consumer<T> onSuccess, JComponent... busy) {
        setBusy(parent, busy, true);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }

            @Override
            protected void done() {
                setBusy(parent, busy, false);
                T result;
                try {
                    result = get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                } catch (ExecutionException e) {
                    showError(parent, e.getCause());
                    return;
                }
                onSuccess.accept(result);
            }
        }.execute();
    }

    private static void setBusy(Component parent, JComponent[] busy, boolean isBusy) {
        parent.setCursor(isBusy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : null);
        for (JComponent c : busy) {
            c.setEnabled(!isBusy);
        }
    }

    private static void showError(Component parent, Throwable error) {
        if (error instanceof BusinessException) {
            LOG.info("Rejected: {}", error.getMessage());
            JOptionPane.showMessageDialog(parent, error.getMessage());
        } else if (error instanceof DataAccessException) {
            LOG.error("Database operation failed", error);
            JOptionPane.showMessageDialog(parent,
                    "Database error: " + error.getMessage()
                            + "\nPlease check the MySQL server and config/db.properties.",
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        } else {
            LOG.error("Unexpected error in background task", error);
            JOptionPane.showMessageDialog(parent, "Unexpected error: " + error,
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

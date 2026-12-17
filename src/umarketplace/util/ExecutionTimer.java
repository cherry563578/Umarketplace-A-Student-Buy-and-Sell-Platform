package umarketplace.util;

import java.awt.Component;
import javax.swing.JOptionPane;

// Shows how long an algorithm took, measured with System.nanoTime()
public final class ExecutionTimer {

    private ExecutionTimer() {}

    public static void show(Component parent, String title, String summary, long nanos) {
        String message = "<html>" + summary
            + " (<b>" + String.format("%.6f", nanos / 1_000_000_000.0) + "</b> seconds)"
            + "<br>Execution time: " + String.format("%,d", nanos) + " ns</html>";
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    // Makes user text safe to place inside an HTML label.
    public static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
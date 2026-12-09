package svgviewer;

import svgviewer.ui.SvgViewerFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.File;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            applySystemLookAndFeel();
            SvgViewerFrame frame = new SvgViewerFrame();
            frame.setVisible(true);
            if (args.length > 0 && !args[0].isBlank()) {
                frame.loadFile(new File(args[0]));
            }
        });
    }

    private static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
}

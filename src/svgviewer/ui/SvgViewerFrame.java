package svgviewer.ui;

import svgviewer.model.SvgDocument;
import svgviewer.parser.SvgDomParser;
import svgviewer.parser.SvgParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.File;
import java.util.Locale;

public final class SvgViewerFrame extends JFrame {

    private final SvgDomParser parser;
    private final SvgCanvasPanel canvasPanel;
    private final JLabel statusLabel;
    private final JButton reloadButton;
    private final JMenuItem reloadMenuItem;

    private File currentFile;
    private File lastDirectory;

    public SvgViewerFrame() {
        super("Visualizador SVG - Java DOM y Java 2D");
        this.parser = new SvgDomParser();
        this.canvasPanel = new SvgCanvasPanel();
        this.statusLabel = new JLabel("Seleccione un archivo SVG para visualizar.");
        this.reloadButton = new JButton("Recargar");
        this.reloadMenuItem = new JMenuItem("Recargar");
        this.lastDirectory = new File(System.getProperty("user.dir"));

        initializeUi();
    }

    private void initializeUi() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        setJMenuBar(createMenuBar());
        add(createToolBar(), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(canvasPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        statusBar.add(statusLabel, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);

        reloadButton.setEnabled(false);
        reloadMenuItem.setEnabled(false);

        setMinimumSize(new Dimension(720, 520));
        setSize(900, 680);
        setLocationRelativeTo(null);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Archivo");

        JMenuItem openItem = new JMenuItem("Abrir SVG...");
        openItem.addActionListener(event -> openFileDialog());

        reloadMenuItem.addActionListener(event -> reloadCurrentFile());

        JMenuItem exitItem = new JMenuItem("Salir");
        exitItem.addActionListener(event -> dispose());

        fileMenu.add(openItem);
        fileMenu.add(reloadMenuItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        return menuBar;
    }

    private JToolBar createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        JButton openButton = new JButton("Abrir SVG...");
        openButton.addActionListener(event -> openFileDialog());

        reloadButton.addActionListener(event -> reloadCurrentFile());

        toolBar.add(openButton);
        toolBar.add(reloadButton);
        return toolBar;
    }

    private void openFileDialog() {
        JFileChooser chooser = new JFileChooser(lastDirectory);
        chooser.setDialogTitle("Seleccionar documento SVG");
        chooser.setFileFilter(new FileNameExtensionFilter("Documentos SVG (*.svg)", "svg"));
        chooser.setAcceptAllFileFilterUsed(true);

        int option = chooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File selected = chooser.getSelectedFile();
            if (selected != null) {
                lastDirectory = selected.getParentFile() != null ? selected.getParentFile() : lastDirectory;
                loadFile(selected);
            }
        }
    }

    private void reloadCurrentFile() {
        if (currentFile != null) {
            loadFile(currentFile);
        }
    }

    public boolean loadFile(File file) {
        try {
            SvgDocument document = parser.parse(file);
            currentFile = file;
            canvasPanel.setDocument(document);
            reloadButton.setEnabled(true);
            reloadMenuItem.setEnabled(true);
            setTitle("Visualizador SVG - " + file.getName());
            statusLabel.setText(String.format(
                    Locale.ROOT,
                    "Archivo: %s | Dimensiones: %.0f x %.0f | Figuras: %d",
                    file.getName(),
                    document.getWidth(),
                    document.getHeight(),
                    document.getShapes().size()
            ));
            return true;
        } catch (SvgParseException ex) {
            statusLabel.setText("Error al cargar el archivo: " + file.getName());
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error al interpretar documento SVG",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }
}

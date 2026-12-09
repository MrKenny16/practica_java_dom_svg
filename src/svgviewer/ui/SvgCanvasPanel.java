package svgviewer.ui;

import svgviewer.model.SvgDocument;
import svgviewer.model.SvgShape;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;

public final class SvgCanvasPanel extends JPanel {

    private static final Color BACKDROP_COLOR = new Color(236, 239, 244);
    private static final Color DOCUMENT_BORDER_COLOR = new Color(190, 196, 206);
    private static final int DEFAULT_WIDTH = 800;
    private static final int DEFAULT_HEIGHT = 600;

    private SvgDocument document;

    public SvgCanvasPanel() {
        setBackground(BACKDROP_COLOR);
        setPreferredSize(new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT));
    }

    public void setDocument(SvgDocument document) {
        this.document = document;
        if (document != null) {
            int width = Math.max(1, (int) Math.ceil(document.getWidth()));
            int height = Math.max(1, (int) Math.ceil(document.getHeight()));
            setPreferredSize(new Dimension(width, height));
        } else {
            setPreferredSize(new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT));
        }
        revalidate();
        repaint();
    }

    public SvgDocument getDocument() {
        return document;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (document == null) {
            return;
        }
        Graphics2D graphics = (Graphics2D) g.create();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            Rectangle2D.Double viewport = new Rectangle2D.Double(0.0, 0.0, document.getWidth(), document.getHeight());
            graphics.setColor(Color.WHITE);
            graphics.fill(viewport);
            graphics.setColor(DOCUMENT_BORDER_COLOR);
            graphics.draw(viewport);

            Shape previousClip = graphics.getClip();
            graphics.clip(viewport);
            for (SvgShape shape : document.getShapes()) {
                shape.draw(graphics);
            }
            graphics.setClip(previousClip);
        } finally {
            graphics.dispose();
        }
    }
}

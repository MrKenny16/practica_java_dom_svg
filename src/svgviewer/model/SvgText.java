package svgviewer.model;

import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Shape;
import java.awt.font.GlyphVector;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class SvgText extends AbstractSvgShape {

    private static final Set<String> AVAILABLE_FONTS = loadAvailableFontFamilies();

    private final double x;
    private final double y;
    private final String content;

    public SvgText(double x, double y, String content, SvgStyle style) {
        super(style);
        this.x = x;
        this.y = y;
        this.content = content != null ? content : "";
    }

    private static Set<String> loadAvailableFontFamilies() {
        String[] families = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        Set<String> set = new HashSet<>(families.length);
        for (String family : families) {
            set.add(family.toLowerCase(Locale.ROOT));
        }
        return set;
    }

    private static Font resolveFont(String familyList, double fontSize) {
        String resolvedFamily = SvgStyle.DEFAULT_FONT_FAMILY;
        if (familyList != null && !familyList.isBlank()) {
            String[] candidates = familyList.split(",");
            for (String rawCandidate : candidates) {
                String candidate = rawCandidate.trim().replace("'", "").replace("\"", "");
                if (candidate.isEmpty()) {
                    continue;
                }
                String normalized = candidate.toLowerCase(Locale.ROOT);
                if ("sans-serif".equals(normalized)) {
                    resolvedFamily = Font.SANS_SERIF;
                    break;
                }
                if ("serif".equals(normalized)) {
                    resolvedFamily = Font.SERIF;
                    break;
                }
                if ("monospace".equals(normalized)) {
                    resolvedFamily = Font.MONOSPACED;
                    break;
                }
                if (AVAILABLE_FONTS.contains(normalized)) {
                    resolvedFamily = candidate;
                    break;
                }
            }
        }
        return new Font(resolvedFamily, Font.PLAIN, 1).deriveFont((float) fontSize);
    }

    @Override
    public void draw(Graphics2D graphics) {
        if (content.isEmpty()) {
            return;
        }
        SvgStyle style = getStyle();
        Font font = resolveFont(style.getFontFamily(), style.getFontSize());
        graphics.setFont(font);
        if (style.hasFill()) {
            graphics.setColor(style.getFill());
            graphics.drawString(content, (float) x, (float) y);
        }
        if (style.hasStroke() && style.getStrokeWidth() > 0.0) {
            GlyphVector glyphVector = font.createGlyphVector(graphics.getFontRenderContext(), content);
            Shape outline = glyphVector.getOutline((float) x, (float) y);
            graphics.setColor(style.getStroke());
            graphics.setStroke(new BasicStroke(
                    (float) style.getStrokeWidth(),
                    BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER
            ));
            graphics.draw(outline);
        }
    }

    @Override
    public String getTagName() {
        return "text";
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public String getContent() {
        return content;
    }
}

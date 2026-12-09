package svgviewer.model;

import java.awt.Color;

public final class SvgStyle {

    public static final Color DEFAULT_FILL = Color.BLACK;
    public static final Color DEFAULT_STROKE = null;
    public static final double DEFAULT_STROKE_WIDTH = 1.0;
    public static final String DEFAULT_FONT_FAMILY = "SansSerif";
    public static final double DEFAULT_FONT_SIZE = 16.0;

    private final Color fill;
    private final Color stroke;
    private final double strokeWidth;
    private final String fontFamily;
    private final double fontSize;

    public SvgStyle(Color fill, Color stroke, double strokeWidth, String fontFamily, double fontSize) {
        this.fill = fill;
        this.stroke = stroke;
        this.strokeWidth = strokeWidth;
        this.fontFamily = fontFamily;
        this.fontSize = fontSize;
    }

    public static SvgStyle defaults() {
        return new SvgStyle(
                DEFAULT_FILL,
                DEFAULT_STROKE,
                DEFAULT_STROKE_WIDTH,
                DEFAULT_FONT_FAMILY,
                DEFAULT_FONT_SIZE
        );
    }

    public SvgStyle withOverrides(
            boolean hasFillAttr, Color newFill,
            boolean hasStrokeAttr, Color newStroke,
            Double newStrokeWidth,
            String newFontFamily,
            Double newFontSize
    ) {
        return new SvgStyle(
                hasFillAttr ? newFill : this.fill,
                hasStrokeAttr ? newStroke : this.stroke,
                newStrokeWidth != null ? newStrokeWidth : this.strokeWidth,
                newFontFamily != null ? newFontFamily : this.fontFamily,
                newFontSize != null ? newFontSize : this.fontSize
        );
    }

    public Color getFill() {
        return fill;
    }

    public boolean hasFill() {
        return fill != null;
    }

    public Color getStroke() {
        return stroke;
    }

    public boolean hasStroke() {
        return stroke != null;
    }

    public double getStrokeWidth() {
        return strokeWidth;
    }

    public String getFontFamily() {
        return fontFamily;
    }

    public double getFontSize() {
        return fontSize;
    }
}

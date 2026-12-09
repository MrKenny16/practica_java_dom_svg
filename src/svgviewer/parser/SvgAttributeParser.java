package svgviewer.parser;

import org.w3c.dom.Element;
import svgviewer.model.SvgStyle;

import java.awt.Color;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public final class SvgAttributeParser {

    private SvgAttributeParser() {
    }

    public static double parseDouble(Element element, String attrName, double defaultValue)
            throws SvgParseException {
        if (!element.hasAttribute(attrName)) {
            return defaultValue;
        }
        String raw = element.getAttribute(attrName).trim();
        return parseFiniteDouble(raw, attrName);
    }

    public static double parseNonNegativeDouble(Element element, String attrName, double defaultValue)
            throws SvgParseException {
        double value = parseDouble(element, attrName, defaultValue);
        if (value < 0.0) {
            throw new SvgParseException(
                    "El atributo '" + attrName + "' en <" + element.getTagName() + "> no puede ser negativo: " + value
            );
        }
        return value;
    }

    public static double parsePositiveDouble(Element element, String attrName, double defaultValue)
            throws SvgParseException {
        double value = parseDouble(element, attrName, defaultValue);
        if (value <= 0.0) {
            throw new SvgParseException(
                    "El atributo '" + attrName + "' en <" + element.getTagName() + "> debe ser mayor que cero: " + value
            );
        }
        return value;
    }

    public static List<Point2D.Double> parsePoints(Element element) throws SvgParseException {
        if (!element.hasAttribute("points")) {
            throw new SvgParseException("El elemento <polyline> requiere el atributo 'points'.");
        }
        String raw = element.getAttribute("points").trim();
        if (raw.isEmpty()) {
            throw new SvgParseException("El atributo 'points' de <polyline> no puede estar vacío.");
        }
        String[] tokens = raw.split("[\\s,]+");
        if (tokens.length < 2 || tokens.length % 2 != 0) {
            throw new SvgParseException("El atributo 'points' de <polyline> debe contener pares de coordenadas (x,y).");
        }
        List<Point2D.Double> points = new ArrayList<>(tokens.length / 2);
        for (int i = 0; i < tokens.length; i += 2) {
            double x = parseFiniteDouble(tokens[i], "points");
            double y = parseFiniteDouble(tokens[i + 1], "points");
            points.add(new Point2D.Double(x, y));
        }
        return points;
    }

    public static SvgStyle parseStyle(Element element, SvgStyle inheritedStyle) throws SvgParseException {
        boolean hasFillAttr = element.hasAttribute("fill");
        Color fill = hasFillAttr
                ? SvgColorParser.parseColor(element.getAttribute("fill"), "fill")
                : null;

        boolean hasStrokeAttr = element.hasAttribute("stroke");
        Color stroke = hasStrokeAttr
                ? SvgColorParser.parseColor(element.getAttribute("stroke"), "stroke")
                : null;

        Double strokeWidth = element.hasAttribute("stroke-width")
                ? parseNonNegativeDouble(element, "stroke-width", inheritedStyle.getStrokeWidth())
                : null;

        String fontFamily = null;
        if (element.hasAttribute("font-family")) {
            String rawFamily = element.getAttribute("font-family").trim();
            if (rawFamily.isEmpty()) {
                throw new SvgParseException("El atributo 'font-family' no puede estar vacío.");
            }
            fontFamily = rawFamily;
        }

        Double fontSize = element.hasAttribute("font-size")
                ? parsePositiveDouble(element, "font-size", inheritedStyle.getFontSize())
                : null;

        return inheritedStyle.withOverrides(
                hasFillAttr, fill,
                hasStrokeAttr, stroke,
                strokeWidth,
                fontFamily,
                fontSize
        );
    }

    private static double parseFiniteDouble(String raw, String attrName) throws SvgParseException {
        if (raw.isEmpty()) {
            throw new SvgParseException("El atributo numérico '" + attrName + "' está vacío.");
        }
        try {
            double value = Double.parseDouble(raw);
            if (!Double.isFinite(value)) {
                throw new SvgParseException("Valor numérico no finito en '" + attrName + "': '" + raw + "'.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new SvgParseException("Valor numérico inválido en '" + attrName + "': '" + raw + "'.", ex);
        }
    }
}

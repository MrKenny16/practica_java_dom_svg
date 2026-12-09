package svgviewer.parser;

public class SvgParseException extends Exception {

    public SvgParseException(String message) {
        super(message);
    }

    public SvgParseException(String message, Throwable cause) {
        super(message, cause);
    }
}

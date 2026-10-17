package org.teavm.classlib.java.io;

/** compat: java.io.CharConversionException (missing in TeaVM 0.16.0; Jackson's UTF32Reader throws it). */
public class TCharConversionException extends java.io.IOException {
    public TCharConversionException() {
    }

    public TCharConversionException(String s) {
        super(s);
    }
}

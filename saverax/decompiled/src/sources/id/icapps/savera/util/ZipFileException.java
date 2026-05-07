package id.icapps.savera.util;

/* loaded from: classes3.dex */
public class ZipFileException extends Exception {
    public ZipFileException(String message) {
        super(String.format("Error while reading ZIP file: %s", message));
    }

    public ZipFileException(String message, Throwable cause) {
        super(String.format("Error while reading ZIP file: %s", message), cause);
    }
}

package pl.droidsonroids.gif;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.PointerIconCompat;
import id.icapps.savera.devices.pebble.PebbleIconID;
import java.util.Locale;

/* loaded from: classes19.dex */
public enum GifError {
    NO_ERROR(0, "No error"),
    OPEN_FAILED(101, "Failed to open given input"),
    READ_FAILED(102, "Failed to read from given input"),
    NOT_GIF_FILE(103, "Data is not in GIF format"),
    NO_SCRN_DSCR(104, "No screen descriptor detected"),
    NO_IMAG_DSCR(105, "No image descriptor detected"),
    NO_COLOR_MAP(106, "Neither global nor local color map found"),
    WRONG_RECORD(107, "Wrong record type detected"),
    DATA_TOO_BIG(AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR, "Number of pixels bigger than width * height"),
    NOT_ENOUGH_MEM(AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR_OVERLAY, "Failed to allocate required memory"),
    CLOSE_FAILED(PebbleIconID.NOTIFICATION_FACETIME, "Failed to close given input"),
    NOT_READABLE(PebbleIconID.NOTIFICATION_AMAZON, "Given file was not opened for read"),
    IMAGE_DEFECT(112, "Image is defective, decoding aborted"),
    EOF_TOO_SOON(PebbleIconID.NOTIFICATION_GOOGLE_PHOTOS, "Image EOF detected before image complete"),
    NO_FRAMES(1000, "No frames found, at least one frame required"),
    INVALID_SCR_DIMS(1001, "Invalid screen size, dimensions must be positive"),
    INVALID_IMG_DIMS(PointerIconCompat.TYPE_HAND, "Invalid image size, dimensions must be positive"),
    IMG_NOT_CONFINED(PointerIconCompat.TYPE_HELP, "Image size exceeds screen size"),
    REWIND_FAILED(PointerIconCompat.TYPE_WAIT, "Input source rewind failed, animation stopped"),
    INVALID_BYTE_BUFFER(1005, "Invalid and/or indirect byte buffer specified"),
    UNKNOWN(-1, "Unknown error");

    public final String description;
    int errorCode;

    GifError(int code, String description) {
        this.errorCode = code;
        this.description = description;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static GifError fromCode(int code) {
        for (GifError err : values()) {
            if (err.errorCode == code) {
                return err;
            }
        }
        GifError unk = UNKNOWN;
        unk.errorCode = code;
        return unk;
    }

    public int getErrorCode() {
        return this.errorCode;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public String getFormattedDescription() {
        return String.format(Locale.ENGLISH, "GifError %d: %s", Integer.valueOf(this.errorCode), this.description);
    }
}

package id.icapps.savera.export;

import id.icapps.savera.model.ActivityTrack;
import java.io.File;
import java.io.IOException;

/* loaded from: classes6.dex */
public interface ActivityTrackExporter {

    /* loaded from: classes6.dex */
    public static class GPXTrackEmptyException extends Exception {
    }

    void performExport(ActivityTrack activityTrack, File file) throws IOException, GPXTrackEmptyException;
}

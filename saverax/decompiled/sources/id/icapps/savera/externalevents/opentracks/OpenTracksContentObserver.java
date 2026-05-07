package id.icapps.savera.externalevents.opentracks;

import android.app.Activity;
import android.content.Context;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import java.util.List;

/* loaded from: classes6.dex */
public class OpenTracksContentObserver extends ContentObserver {
    private Context mContext;
    private float previousDistanceMeter;
    private long previousTimeMillis;
    private int protocolVersion;
    private float totalDistanceMeter;
    private int totalTimeMillis;
    private Uri tracksUri;

    public int getTotalTimeMillis() {
        return this.totalTimeMillis;
    }

    public float getTotalDistanceMeter() {
        return this.totalDistanceMeter;
    }

    public long getTimeMillisChange() {
        long timeMillisDelta = System.currentTimeMillis() - this.previousTimeMillis;
        this.previousTimeMillis = System.currentTimeMillis();
        return timeMillisDelta;
    }

    public float getDistanceMeterChange() {
        float distanceMeterDelta = this.totalDistanceMeter - this.previousDistanceMeter;
        this.previousDistanceMeter = this.totalDistanceMeter;
        return distanceMeterDelta;
    }

    public OpenTracksContentObserver(Context context, Uri tracksUri, int protocolVersion) {
        super(new Handler());
        this.previousTimeMillis = 0L;
        this.previousDistanceMeter = 0.0f;
        this.mContext = context;
        this.tracksUri = tracksUri;
        this.protocolVersion = protocolVersion;
        this.previousTimeMillis = System.currentTimeMillis();
    }

    @Override // android.database.ContentObserver
    public void onChange(boolean selfChange, Uri uri) {
        if (uri != null && this.tracksUri.toString().startsWith(uri.toString())) {
            List<Track> tracks = Track.readTracks(this.mContext.getContentResolver(), this.tracksUri, this.protocolVersion);
            if (!tracks.isEmpty()) {
                TrackStatistics statistics = new TrackStatistics(tracks);
                this.totalTimeMillis = statistics.getTotalTimeMillis();
                this.totalDistanceMeter = statistics.getTotalDistanceMeter();
            }
        }
    }

    public void unregister() {
        if (this.mContext != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this);
        }
    }

    public void finish() {
        unregister();
        if (this.mContext != null) {
            ((Activity) this.mContext).finish();
            this.mContext = null;
        }
    }
}

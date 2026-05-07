package id.icapps.savera.externalevents.opentracks;

import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
class Track {
    public static final String NAME = "name";
    public static final String _ID = "_id";
    private final float avgMovingSpeedMeterPerSecond;
    private final float avgSpeedMeterPerSecond;
    private final String category;
    private final String description;
    private final float elevationGainMeter;

    /* renamed from: id, reason: collision with root package name */
    private final long f192id;
    private final float maxElevationMeter;
    private final float maxSpeedMeterPerSecond;
    private final float minElevationMeter;
    private final int movingTimeMillis;
    private final int startTimeEpochMillis;
    private final int stopTimeEpochMillis;
    private final float totalDistanceMeter;
    private final int totalTimeMillis;
    private final String trackname;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) Track.class);
    private static final String TAG = Track.class.getSimpleName();
    public static final String DESCRIPTION = "description";
    public static final String CATEGORY = "category";
    public static final String STARTTIME = "starttime";
    public static final String STOPTIME = "stoptime";
    public static final String TOTALDISTANCE = "totaldistance";
    public static final String TOTALTIME = "totaltime";
    public static final String MOVINGTIME = "movingtime";
    public static final String AVGSPEED = "avgspeed";
    public static final String AVGMOVINGSPEED = "avgmovingspeed";
    public static final String MAXSPEED = "maxspeed";
    public static final String MINELEVATION = "minelevation";
    public static final String MAXELEVATION = "maxelevation";
    public static final String ELEVATIONGAIN = "elevationgain";
    public static final String[] PROJECTION = {"_id", "name", DESCRIPTION, CATEGORY, STARTTIME, STOPTIME, TOTALDISTANCE, TOTALTIME, MOVINGTIME, AVGSPEED, AVGMOVINGSPEED, MAXSPEED, MINELEVATION, MAXELEVATION, ELEVATIONGAIN};

    public Track(long id2, String trackname, String description, String category, int startTimeEpochMillis, int stopTimeEpochMillis, float totalDistanceMeter, int totalTimeMillis, int movingTimeMillis, float avgSpeedMeterPerSecond, float avgMovingSpeedMeterPerSecond, float maxSpeedMeterPerSecond, float minElevationMeter, float maxElevationMeter, float elevationGainMeter) {
        this.f192id = id2;
        this.trackname = trackname;
        this.description = description;
        this.category = category;
        this.startTimeEpochMillis = startTimeEpochMillis;
        this.stopTimeEpochMillis = stopTimeEpochMillis;
        this.totalDistanceMeter = totalDistanceMeter;
        this.totalTimeMillis = totalTimeMillis;
        this.movingTimeMillis = movingTimeMillis;
        this.avgSpeedMeterPerSecond = avgSpeedMeterPerSecond;
        this.avgMovingSpeedMeterPerSecond = avgMovingSpeedMeterPerSecond;
        this.maxSpeedMeterPerSecond = maxSpeedMeterPerSecond;
        this.minElevationMeter = minElevationMeter;
        this.maxElevationMeter = maxElevationMeter;
        this.elevationGainMeter = elevationGainMeter;
    }

    public static List<Track> readTracks(ContentResolver resolver, Uri data, int protocolVersion) {
        LOG.info("Loading track(s) from " + data);
        ArrayList<Track> tracks = new ArrayList<>();
        try {
            Cursor cursor = resolver.query(data, PROJECTION, null, null, null);
            while (cursor.moveToNext()) {
                try {
                    long id2 = cursor.getLong(cursor.getColumnIndexOrThrow("_id"));
                    String trackname = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow(DESCRIPTION));
                    String category = cursor.getString(cursor.getColumnIndexOrThrow(CATEGORY));
                    int startTimeEpochMillis = cursor.getInt(cursor.getColumnIndexOrThrow(STARTTIME));
                    int stopTimeEpochMillis = cursor.getInt(cursor.getColumnIndexOrThrow(STOPTIME));
                    float totalDistanceMeter = cursor.getFloat(cursor.getColumnIndexOrThrow(TOTALDISTANCE));
                    int totalTimeMillis = cursor.getInt(cursor.getColumnIndexOrThrow(TOTALTIME));
                    int movingTimeMillis = cursor.getInt(cursor.getColumnIndexOrThrow(MOVINGTIME));
                    float avgSpeedMeterPerSecond = cursor.getFloat(cursor.getColumnIndexOrThrow(AVGSPEED));
                    float avgMovingSpeedMeterPerSecond = cursor.getFloat(cursor.getColumnIndexOrThrow(AVGMOVINGSPEED));
                    float maxSpeedMeterPerSecond = cursor.getFloat(cursor.getColumnIndexOrThrow(MAXSPEED));
                    float minElevationMeter = cursor.getFloat(cursor.getColumnIndexOrThrow(MINELEVATION));
                    float maxElevationMeter = cursor.getFloat(cursor.getColumnIndexOrThrow(MAXELEVATION));
                    float elevationGainMeter = cursor.getFloat(cursor.getColumnIndexOrThrow(ELEVATIONGAIN));
                    LOG.info("New Track data received: distance=" + totalDistanceMeter + " time=" + totalTimeMillis);
                    tracks.add(new Track(id2, trackname, description, category, startTimeEpochMillis, stopTimeEpochMillis, totalDistanceMeter, totalTimeMillis, movingTimeMillis, avgSpeedMeterPerSecond, avgMovingSpeedMeterPerSecond, maxSpeedMeterPerSecond, minElevationMeter, maxElevationMeter, elevationGainMeter));
                } finally {
                }
            }
            if (cursor != null) {
                cursor.close();
            }
        } catch (SecurityException e) {
            LOG.warn("No permission to read track", (Throwable) e);
        } catch (Exception e2) {
            LOG.warn("Reading track failed", (Throwable) e2);
        }
        return tracks;
    }

    public float getElevationGainMeter() {
        return this.elevationGainMeter;
    }

    public float getMaxElevationMeter() {
        return this.maxElevationMeter;
    }

    public float getMinElevationMeter() {
        return this.minElevationMeter;
    }

    public float getMaxSpeedMeterPerSecond() {
        return this.maxSpeedMeterPerSecond;
    }

    public float getAvgMovingSpeedMeterPerSecond() {
        return this.avgMovingSpeedMeterPerSecond;
    }

    public float getAvgSpeedMeterPerSecond() {
        return this.avgSpeedMeterPerSecond;
    }

    public int getMovingTimeMillis() {
        return this.movingTimeMillis;
    }

    public int getTotalTimeMillis() {
        return this.totalTimeMillis;
    }

    public float getTotalDistanceMeter() {
        return this.totalDistanceMeter;
    }

    public int getStopTimeEpochMillis() {
        return this.stopTimeEpochMillis;
    }

    public int getStartTimeEpochMillis() {
        return this.startTimeEpochMillis;
    }

    public String getCategory() {
        return this.category;
    }

    public String getDescription() {
        return this.description;
    }

    public String getTrackname() {
        return this.trackname;
    }

    public long getId() {
        return this.f192id;
    }
}

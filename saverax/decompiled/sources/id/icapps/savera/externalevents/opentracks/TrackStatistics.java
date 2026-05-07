package id.icapps.savera.externalevents.opentracks;

import java.util.List;

/* loaded from: classes6.dex */
class TrackStatistics {
    private float avgMovingSpeedMeterPerSecond;
    private float avgSpeedMeterPerSecond;
    private String category;
    private float elevationGainMeter;
    private float maxElevationMeter;
    private float maxSpeedMeterPerSecond;
    private float minElevationMeter;
    private int movingTimeMillis;
    private int startTimeEpochMillis;
    private int stopTimeEpochMillis;
    private float totalDistanceMeter;
    private int totalTimeMillis;

    public TrackStatistics(List<Track> tracks) {
        this.category = "unknown";
        if (tracks.isEmpty()) {
            return;
        }
        Track first = tracks.get(0);
        this.category = first.getCategory();
        this.startTimeEpochMillis = first.getStartTimeEpochMillis();
        this.stopTimeEpochMillis = first.getStopTimeEpochMillis();
        this.totalDistanceMeter = first.getTotalDistanceMeter();
        this.totalTimeMillis = first.getTotalTimeMillis();
        this.movingTimeMillis = first.getMovingTimeMillis();
        this.avgSpeedMeterPerSecond = first.getAvgSpeedMeterPerSecond();
        this.avgMovingSpeedMeterPerSecond = first.getAvgMovingSpeedMeterPerSecond();
        this.maxSpeedMeterPerSecond = first.getMaxSpeedMeterPerSecond();
        this.minElevationMeter = first.getMinElevationMeter();
        this.maxElevationMeter = first.getMaxElevationMeter();
        this.elevationGainMeter = first.getElevationGainMeter();
        if (tracks.size() > 1) {
            float totalAvgSpeedMeterPerSecond = this.avgSpeedMeterPerSecond;
            float totalAvgMovingSpeedMeterPerSecond = this.avgMovingSpeedMeterPerSecond;
            for (Track track : tracks.subList(1, tracks.size())) {
                if (!this.category.equals(track.getCategory())) {
                    this.category = "mixed";
                }
                this.startTimeEpochMillis = Math.min(this.startTimeEpochMillis, track.getStartTimeEpochMillis());
                this.stopTimeEpochMillis = Math.max(this.stopTimeEpochMillis, track.getStopTimeEpochMillis());
                this.totalDistanceMeter += track.getTotalDistanceMeter();
                this.totalTimeMillis += track.getTotalTimeMillis();
                this.movingTimeMillis += track.getMovingTimeMillis();
                totalAvgSpeedMeterPerSecond += track.getAvgSpeedMeterPerSecond();
                totalAvgMovingSpeedMeterPerSecond += track.getAvgMovingSpeedMeterPerSecond();
                this.maxSpeedMeterPerSecond = Math.max(this.maxSpeedMeterPerSecond, track.getMaxSpeedMeterPerSecond());
                this.minElevationMeter = Math.min(this.minElevationMeter, track.getMinElevationMeter());
                this.maxElevationMeter = Math.max(this.maxElevationMeter, track.getMaxElevationMeter());
                this.elevationGainMeter += track.getElevationGainMeter();
            }
            this.avgSpeedMeterPerSecond = totalAvgSpeedMeterPerSecond / tracks.size();
            this.avgMovingSpeedMeterPerSecond = totalAvgMovingSpeedMeterPerSecond / tracks.size();
        }
    }

    public String getCategory() {
        return this.category;
    }

    public int getStartTimeEpochMillis() {
        return this.startTimeEpochMillis;
    }

    public int getStopTimeEpochMillis() {
        return this.stopTimeEpochMillis;
    }

    public float getTotalDistanceMeter() {
        return this.totalDistanceMeter;
    }

    public int getTotalTimeMillis() {
        return this.totalTimeMillis;
    }

    public int getMovingTimeMillis() {
        return this.movingTimeMillis;
    }

    public float getAvgSpeedMeterPerSecond() {
        return this.avgSpeedMeterPerSecond;
    }

    public float getAvgMovingSpeedMeterPerSecond() {
        return this.avgMovingSpeedMeterPerSecond;
    }

    public float getMaxSpeedMeterPerSecond() {
        return this.maxSpeedMeterPerSecond;
    }

    public float getMinElevationMeter() {
        return this.minElevationMeter;
    }

    public float getMaxElevationMeter() {
        return this.maxElevationMeter;
    }

    public float getElevationGainMeter() {
        return this.elevationGainMeter;
    }
}

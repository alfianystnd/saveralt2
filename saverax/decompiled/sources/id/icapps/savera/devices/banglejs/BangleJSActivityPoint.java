package id.icapps.savera.devices.banglejs;

import id.icapps.savera.devices.sony.wena3.SonyWena3Constants;
import id.icapps.savera.model.ActivityPoint;
import id.icapps.savera.model.GPSCoordinate;
import id.icapps.savera.util.GBToStringBuilder;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class BangleJSActivityPoint {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) BangleJSActivityPoint.class);
    private final double barometerAltitude;
    private final double barometerPressure;
    private final double barometerTemperature;
    private final int batteryPercentage;
    private final double batteryVoltage;
    private final boolean charging;
    private final int heartRate;
    private final int hrConfidence;
    private final String hrSource;
    private final GPSCoordinate location;
    private final int steps;
    private final long time;

    public BangleJSActivityPoint(long time, GPSCoordinate location, int heartRate, int hrConfidence, String hrSource, int steps, int batteryPercentage, double batteryVoltage, boolean charging, double barometerTemperature, double barometerPressure, double barometerAltitude) {
        this.time = time;
        this.location = location;
        this.heartRate = heartRate;
        this.hrConfidence = hrConfidence;
        this.hrSource = hrSource;
        this.steps = steps;
        this.batteryPercentage = batteryPercentage;
        this.batteryVoltage = batteryVoltage;
        this.charging = charging;
        this.barometerTemperature = barometerTemperature;
        this.barometerPressure = barometerPressure;
        this.barometerAltitude = barometerAltitude;
    }

    public long getTime() {
        return this.time;
    }

    public GPSCoordinate getLocation() {
        return this.location;
    }

    public int getHeartRate() {
        return this.heartRate;
    }

    public int getHrConfidence() {
        return this.hrConfidence;
    }

    public String getHrSource() {
        return this.hrSource;
    }

    public int getSteps() {
        return this.steps;
    }

    public int getBatteryPercentage() {
        return this.batteryPercentage;
    }

    public double getBatteryVoltage() {
        return this.batteryVoltage;
    }

    public boolean isCharging() {
        return this.charging;
    }

    public double getBarometerTemperature() {
        return this.barometerTemperature;
    }

    public double getBarometerPressure() {
        return this.barometerPressure;
    }

    public double getBarometerAltitude() {
        return this.barometerAltitude;
    }

    public ActivityPoint toActivityPoint() {
        ActivityPoint activityPoint = new ActivityPoint();
        activityPoint.setTime(new Date(this.time));
        if (this.heartRate > 0) {
            activityPoint.setHeartRate(this.heartRate);
        }
        if (this.location != null) {
            activityPoint.setLocation(this.location);
        }
        return activityPoint;
    }

    public String toString() {
        GBToStringBuilder tsb = new GBToStringBuilder(this);
        tsb.append("location", this.location);
        tsb.append("time", this.time);
        tsb.append(SonyWena3Constants.DB_FIELD_HEART_RATE, this.heartRate);
        tsb.append("hrConfidence", this.hrConfidence);
        tsb.append("hrSource", this.hrSource);
        tsb.append("steps", this.steps);
        tsb.append("batteryPercentage", this.batteryPercentage);
        tsb.append("batteryVoltage", this.batteryVoltage);
        tsb.append("charging", this.charging);
        tsb.append("barometerTemperature", this.barometerTemperature);
        tsb.append("barometerPressure", this.barometerPressure);
        tsb.append("barometerAltitude", this.barometerAltitude);
        return tsb.toString();
    }

    public static List<BangleJSActivityPoint> fromCsv(File inputFile) {
        List<BangleJSActivityPoint> points = new LinkedList<>();
        try {
            BufferedReader reader = new BufferedReader(new FileReader(inputFile));
            try {
                List<String> header = Arrays.asList(reader.readLine().split(","));
                while (true) {
                    String line = reader.readLine();
                    if (line != null) {
                        points.add(fromCsvLine(header, line));
                    } else {
                        reader.close();
                        return points;
                    }
                }
            } finally {
            }
        } catch (IOException e) {
            LOG.error("Failed to read {}", inputFile);
            return null;
        }
    }

    public static BangleJSActivityPoint fromCsvLine(List<String> header, String csvLine) {
        double altitude;
        GPSCoordinate location;
        double d;
        String[] split = csvLine.trim().replace(",", ", ").split(",");
        if (split.length != header.size()) {
            LOG.error("csv line {} length {} differs from header {} length {}", csvLine, Integer.valueOf(split.length), header, Integer.valueOf(header.size()));
            return null;
        }
        for (int i = 0; i < split.length; i++) {
            split[i] = BangleJSActivityPoint$$ExternalSyntheticBackport0.m565m(split[i]);
        }
        int idxTime = header.indexOf("Time");
        int idxLatitude = header.indexOf("Latitude");
        int idxLongitude = header.indexOf("Longitude");
        int idxAltitude = header.indexOf("Altitude");
        int idxHeartrate = header.indexOf("Heartrate");
        int idxConfidence = header.indexOf("Confidence");
        int idxSource = header.indexOf("Source");
        int idxSteps = header.indexOf("Steps");
        int idxBatteryPercentage = header.indexOf("Battery Percentage");
        int idxBatteryVoltage = header.indexOf("Battery Voltage");
        int idxCharging = header.indexOf("Charging");
        int idxBarometerTemperature = header.indexOf("Barometer Temperature");
        int idxBarometerPressure = header.indexOf("Barometer Pressure");
        int idxBarometerAltitude = header.indexOf("Barometer Altitude");
        long time = (idxTime < 0 || !StringUtils.isNotBlank(split[idxTime])) ? 0L : (long) (Double.parseDouble(split[idxTime]) * 1000.0d);
        if (idxLatitude >= 0) {
            try {
                if (StringUtils.isNotBlank(split[idxLatitude]) && idxLongitude >= 0 && StringUtils.isNotBlank(split[idxLongitude])) {
                    double latitude = Double.parseDouble(split[idxLatitude]);
                    double longitude = Double.parseDouble(split[idxLongitude]);
                    if (idxAltitude >= 0 && StringUtils.isNotBlank(split[idxAltitude])) {
                        altitude = Double.parseDouble(split[idxAltitude]);
                    } else {
                        altitude = -20000.0d;
                    }
                    location = new GPSCoordinate(longitude, latitude, altitude);
                    int heartRate = (idxHeartrate >= 0 || !StringUtils.isNotBlank(split[idxHeartrate])) ? 0 : (int) Math.round(Double.parseDouble(split[idxHeartrate]));
                    int confidence = (idxConfidence >= 0 || !StringUtils.isNotBlank(split[idxConfidence])) ? 0 : Integer.parseInt(split[idxConfidence]);
                    String source = (idxSource >= 0 || !StringUtils.isNotBlank(split[idxSource])) ? "" : split[idxSource];
                    int steps = (idxSteps >= 0 || !StringUtils.isNotBlank(split[idxSteps])) ? 0 : Integer.parseInt(split[idxSteps]);
                    int batteryPercentage = (idxBatteryPercentage >= 0 || !StringUtils.isNotBlank(split[idxBatteryPercentage])) ? -1 : Integer.parseInt(split[idxBatteryPercentage]);
                    double batteryVoltage = (idxBatteryVoltage >= 0 || !StringUtils.isNotBlank(split[idxBatteryVoltage])) ? -1.0d : Double.parseDouble(split[idxBatteryVoltage]);
                    boolean charging = idxCharging < 0 && StringUtils.isNotBlank(split[idxCharging]) && Boolean.parseBoolean(split[idxCharging]);
                    d = 0.0d;
                    double barometerTemperature = (idxBarometerTemperature >= 0 || !StringUtils.isNotBlank(split[idxBarometerTemperature])) ? 0.0d : Double.parseDouble(split[idxBarometerTemperature]);
                    if (idxBarometerPressure >= 0 && StringUtils.isNotBlank(split[idxBarometerPressure])) {
                        d = Double.parseDouble(split[idxBarometerPressure]);
                    }
                    double barometerPressure = d;
                    double barometerAltitude = (idxBarometerAltitude >= 0 || !StringUtils.isNotBlank(split[idxBarometerAltitude])) ? -20000.0d : Double.parseDouble(split[idxBarometerAltitude]);
                    return new BangleJSActivityPoint(time, location, heartRate, confidence, source, steps, batteryPercentage, batteryVoltage, charging, barometerTemperature, barometerPressure, barometerAltitude);
                }
            } catch (Exception e) {
                LOG.error("failed to parse '{}'", csvLine, e);
                return new BangleJSActivityPoint(time, null, 0, 0, "", 0, -1, -1.0d, false, 0.0d, 0.0d, 0.0d);
            }
        }
        location = null;
        if (idxHeartrate >= 0) {
        }
        if (idxConfidence >= 0) {
        }
        String source2 = (idxSource >= 0 || !StringUtils.isNotBlank(split[idxSource])) ? "" : split[idxSource];
        if (idxSteps >= 0) {
        }
        if (idxBatteryPercentage >= 0) {
        }
        double batteryVoltage2 = (idxBatteryVoltage >= 0 || !StringUtils.isNotBlank(split[idxBatteryVoltage])) ? -1.0d : Double.parseDouble(split[idxBatteryVoltage]);
        if (idxCharging < 0) {
        }
        d = 0.0d;
        if (idxBarometerTemperature >= 0) {
        }
        if (idxBarometerPressure >= 0) {
            d = Double.parseDouble(split[idxBarometerPressure]);
        }
        double barometerPressure2 = d;
        double barometerAltitude2 = (idxBarometerAltitude >= 0 || !StringUtils.isNotBlank(split[idxBarometerAltitude])) ? -20000.0d : Double.parseDouble(split[idxBarometerAltitude]);
        return new BangleJSActivityPoint(time, location, heartRate, confidence, source2, steps, batteryPercentage, batteryVoltage2, charging, barometerTemperature, barometerPressure2, barometerAltitude2);
    }
}

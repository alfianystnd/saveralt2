package id.icapps.savera.devices.asteroidos;

import id.icapps.savera.model.WeatherSpec;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes10.dex */
public class AsteroidOSWeather {
    public String cityName;
    public ArrayList<Day> days = new ArrayList<>();

    /* loaded from: classes10.dex */
    public static class Day {
        public int condition;
        public int maxTemp;
        public int minTemp;

        public Day(WeatherSpec.Daily forecast) {
            this.minTemp = forecast.minTemp;
            this.maxTemp = forecast.maxTemp;
            this.condition = forecast.conditionCode;
        }

        public Day(WeatherSpec spec) {
            this.minTemp = spec.todayMinTemp;
            this.maxTemp = spec.todayMaxTemp;
            this.condition = spec.currentConditionCode;
        }
    }

    public AsteroidOSWeather(WeatherSpec spec) {
        this.cityName = spec.location;
        this.days.add(new Day(spec));
        for (int i = 1; i < spec.forecasts.size(); i++) {
            this.days.add(new Day(spec.forecasts.get(i - 1)));
        }
    }

    public byte[] getCityName() {
        return this.cityName.getBytes(StandardCharsets.UTF_8);
    }

    public byte[] getWeatherConditions() {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        Iterator<Day> it = this.days.iterator();
        while (it.hasNext()) {
            Day day = it.next();
            stream.write((byte) (day.condition >> 8));
            stream.write((byte) day.condition);
        }
        return stream.toByteArray();
    }

    public byte[] getMinTemps() {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        Iterator<Day> it = this.days.iterator();
        while (it.hasNext()) {
            Day day = it.next();
            stream.write((byte) (day.minTemp >> 8));
            stream.write((byte) day.minTemp);
        }
        return stream.toByteArray();
    }

    public byte[] getMaxTemps() {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        Iterator<Day> it = this.days.iterator();
        while (it.hasNext()) {
            Day day = it.next();
            stream.write((byte) (day.maxTemp >> 8));
            stream.write((byte) day.maxTemp);
        }
        return stream.toByteArray();
    }
}

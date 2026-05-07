package id.icapps.savera.service.devices.garmin.deviceevents;

import id.icapps.savera.deviceevents.GBDeviceEvent;

/* loaded from: classes14.dex */
public class WeatherRequestDeviceEvent extends GBDeviceEvent {
    private final int format;
    private final int hoursOfForecast;
    private final int latitude;
    private final int longitude;

    public WeatherRequestDeviceEvent(int format, int latitude, int longitude, int hoursOfForecast) {
        this.format = format;
        this.latitude = latitude;
        this.longitude = longitude;
        this.hoursOfForecast = hoursOfForecast;
    }
}

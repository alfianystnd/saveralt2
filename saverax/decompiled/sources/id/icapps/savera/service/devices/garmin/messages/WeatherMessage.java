package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.service.devices.garmin.deviceevents.WeatherRequestDeviceEvent;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import java.util.Collections;
import java.util.List;

/* loaded from: classes8.dex */
public class WeatherMessage extends GFDIMessage {
    private final WeatherRequestDeviceEvent weatherRequestDeviceEvent;

    public WeatherMessage(int format, int latitude, int longitude, int hoursOfForecast, GFDIMessage.GarminMessage garminMessage) {
        this.garminMessage = garminMessage;
        this.weatherRequestDeviceEvent = new WeatherRequestDeviceEvent(format, latitude, longitude, hoursOfForecast);
        this.statusMessage = getStatusMessage();
    }

    public static WeatherMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        int format = reader.readByte();
        int latitude = reader.readInt();
        int longitude = reader.readInt();
        int hoursOfForecast = reader.readByte();
        return new WeatherMessage(format, latitude, longitude, hoursOfForecast, garminMessage);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    public List<GBDeviceEvent> getGBDeviceEvent() {
        return Collections.singletonList(this.weatherRequestDeviceEvent);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        return false;
    }
}

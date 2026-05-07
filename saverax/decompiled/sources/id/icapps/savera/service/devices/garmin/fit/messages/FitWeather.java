package id.icapps.savera.service.devices.garmin.fit.messages;

import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionWeatherAqi;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionWeatherCondition;
import p010j$.time.DayOfWeek;

/* loaded from: classes10.dex */
public class FitWeather extends RecordData {
    public FitWeather(RecordDefinition recordDefinition, RecordHeader recordHeader) {
        super(recordDefinition, recordHeader);
        int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();
        if (globalNumber != 128) {
            throw new IllegalArgumentException("FitWeather expects global messages of 128, got " + globalNumber);
        }
    }

    public Integer getWeatherReport() {
        return (Integer) getFieldByNumber(0);
    }

    public Integer getTemperature() {
        return (Integer) getFieldByNumber(1);
    }

    public FieldDefinitionWeatherCondition.Condition getCondition() {
        return (FieldDefinitionWeatherCondition.Condition) getFieldByNumber(2);
    }

    public Integer getWindDirection() {
        return (Integer) getFieldByNumber(3);
    }

    public Float getWindSpeed() {
        return (Float) getFieldByNumber(4);
    }

    public Integer getPrecipitationProbability() {
        return (Integer) getFieldByNumber(5);
    }

    public Integer getTemperatureFeelsLike() {
        return (Integer) getFieldByNumber(6);
    }

    public Integer getRelativeHumidity() {
        return (Integer) getFieldByNumber(7);
    }

    public String getLocation() {
        return (String) getFieldByNumber(8);
    }

    public Long getObservedAtTime() {
        return (Long) getFieldByNumber(9);
    }

    public Long getObservedLocationLat() {
        return (Long) getFieldByNumber(10);
    }

    public Long getObservedLocationLong() {
        return (Long) getFieldByNumber(11);
    }

    public DayOfWeek getDayOfWeek() {
        return (DayOfWeek) getFieldByNumber(12);
    }

    public Integer getHighTemperature() {
        return (Integer) getFieldByNumber(13);
    }

    public Integer getLowTemperature() {
        return (Integer) getFieldByNumber(14);
    }

    public Integer getDewPoint() {
        return (Integer) getFieldByNumber(15);
    }

    public Float getUvIndex() {
        return (Float) getFieldByNumber(16);
    }

    public FieldDefinitionWeatherAqi.AQI_LEVELS getAirQuality() {
        return (FieldDefinitionWeatherAqi.AQI_LEVELS) getFieldByNumber(17);
    }

    public Long getTimestamp() {
        return (Long) getFieldByNumber(253);
    }
}

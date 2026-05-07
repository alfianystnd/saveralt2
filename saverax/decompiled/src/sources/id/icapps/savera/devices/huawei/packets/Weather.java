package id.icapps.savera.devices.huawei.packets;

import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/* loaded from: classes17.dex */
public class Weather {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f159id = 15;

    /* loaded from: classes17.dex */
    public enum HuaweiTemperatureFormat {
        CELSIUS,
        FAHRENHEIT
    }

    /* loaded from: classes17.dex */
    public enum MoonPhase {
        NEW_MOON,
        WAXING_CRESCENT,
        FIRST_QUARTER,
        WAXING_GIBBOUS,
        FULL_MOON,
        WANING_GIBBOUS,
        THIRD_QUARTER,
        WANING_CRESCENT
    }

    /* loaded from: classes17.dex */
    public static class Settings {
        public boolean weatherSupported = false;
        public boolean windSupported = false;
        public boolean pm25Supported = false;
        public boolean temperatureSupported = false;
        public boolean locationNameSupported = false;
        public boolean currentTemperatureSupported = false;
        public boolean unitSupported = false;
        public boolean airQualityIndexSupported = false;
        public boolean timeSupported = false;
        public boolean sourceSupported = false;
        public boolean weatherIconSupported = false;
        public boolean sunRiseSetSupported = false;
        public boolean moonPhaseSupported = false;
        public boolean uvIndexSupported = false;
    }

    /* loaded from: classes17.dex */
    public enum WeatherIcon {
        SUNNY,
        CLOUDY,
        OVERCAST,
        SHOWERS,
        THUNDERSTORMS,
        THUNDER_AND_HAIL,
        SLEET,
        LIGHT_RAIN,
        RAIN,
        HEAVY_RAIN,
        RAIN_STORM,
        HEAVY_RAIN_STORMS,
        SEVERE_RAIN_STORMS,
        SNOW_FLURRIES,
        LIGHT_SNOW,
        SNOW,
        HEAVY_SNOW,
        SNOWSTORMS,
        FOG,
        FREEZING_RAIN,
        DUST_STORM,
        LIGHT_TO_MODERATE_RAIN,
        MODERATE_TO_HEAVY_RAIN,
        HEAVY_TO_SEVERE_RAIN,
        HEAVY_TO_TORRENTIAL_RAIN,
        SEVERE_TO_TORRENTIAL_RAIN,
        LIGHT_TO_MODERATE_SNOW,
        MODERATE_TO_HEAVY_SNOW,
        HEAVY_SNOW_TO_BLIZZARD,
        DUST,
        SAND,
        SANDSTORMS,
        FREEZING,
        HOT,
        COLD,
        WINDY,
        HAZY,
        UNKNOWN
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static byte iconToByte(WeatherIcon weatherIcon) {
        switch (weatherIcon) {
            case SUNNY:
                return (byte) 0;
            case CLOUDY:
                return (byte) 1;
            case OVERCAST:
                return (byte) 2;
            case SHOWERS:
                return (byte) 3;
            case THUNDERSTORMS:
                return (byte) 4;
            case THUNDER_AND_HAIL:
                return (byte) 5;
            case SLEET:
                return (byte) 6;
            case LIGHT_RAIN:
                return (byte) 7;
            case RAIN:
                return (byte) 8;
            case HEAVY_RAIN:
                return (byte) 9;
            case RAIN_STORM:
                return (byte) 10;
            case HEAVY_RAIN_STORMS:
                return (byte) 11;
            case SEVERE_RAIN_STORMS:
                return (byte) 12;
            case SNOW_FLURRIES:
                return (byte) 13;
            case LIGHT_SNOW:
                return (byte) 14;
            case SNOW:
                return (byte) 15;
            case HEAVY_SNOW:
                return (byte) 16;
            case SNOWSTORMS:
                return (byte) 17;
            case FOG:
                return (byte) 18;
            case FREEZING_RAIN:
                return (byte) 19;
            case DUST_STORM:
                return (byte) 20;
            case LIGHT_TO_MODERATE_RAIN:
                return (byte) 21;
            case MODERATE_TO_HEAVY_RAIN:
                return (byte) 22;
            case HEAVY_TO_SEVERE_RAIN:
                return (byte) 23;
            case HEAVY_TO_TORRENTIAL_RAIN:
                return (byte) 24;
            case SEVERE_TO_TORRENTIAL_RAIN:
                return (byte) 25;
            case LIGHT_TO_MODERATE_SNOW:
                return (byte) 26;
            case MODERATE_TO_HEAVY_SNOW:
                return (byte) 27;
            case HEAVY_SNOW_TO_BLIZZARD:
                return (byte) 28;
            case DUST:
                return (byte) 29;
            case SAND:
                return (byte) 30;
            case SANDSTORMS:
                return (byte) 31;
            case FREEZING:
                return (byte) 32;
            case HOT:
                return (byte) 33;
            case COLD:
                return (byte) 34;
            case WINDY:
                return (byte) 35;
            case HAZY:
                return HPlusConstants.CMD_SET_ALLDAY_HRM;
            default:
                return (byte) 99;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static WeatherIcon byteToIcon(byte weatherIcon) {
        switch (weatherIcon) {
            case 0:
                return WeatherIcon.SUNNY;
            case 1:
                return WeatherIcon.CLOUDY;
            case 2:
                return WeatherIcon.OVERCAST;
            case 3:
                return WeatherIcon.SHOWERS;
            case 4:
                return WeatherIcon.THUNDERSTORMS;
            case 5:
                return WeatherIcon.THUNDER_AND_HAIL;
            case 6:
                return WeatherIcon.SLEET;
            case 7:
                return WeatherIcon.LIGHT_RAIN;
            case 8:
                return WeatherIcon.RAIN;
            case 9:
                return WeatherIcon.HEAVY_RAIN;
            case 10:
                return WeatherIcon.RAIN_STORM;
            case 11:
                return WeatherIcon.HEAVY_RAIN_STORMS;
            case 12:
                return WeatherIcon.SEVERE_RAIN_STORMS;
            case 13:
                return WeatherIcon.SNOW_FLURRIES;
            case 14:
                return WeatherIcon.LIGHT_SNOW;
            case 15:
                return WeatherIcon.SNOW;
            case 16:
                return WeatherIcon.HEAVY_SNOW;
            case 17:
                return WeatherIcon.SNOWSTORMS;
            case 18:
                return WeatherIcon.FOG;
            case 19:
                return WeatherIcon.FREEZING_RAIN;
            case 20:
                return WeatherIcon.DUST_STORM;
            case 21:
                return WeatherIcon.LIGHT_TO_MODERATE_RAIN;
            case 22:
                return WeatherIcon.MODERATE_TO_HEAVY_RAIN;
            case 23:
                return WeatherIcon.HEAVY_TO_SEVERE_RAIN;
            case 24:
                return WeatherIcon.HEAVY_TO_TORRENTIAL_RAIN;
            case 25:
                return WeatherIcon.SEVERE_TO_TORRENTIAL_RAIN;
            case 26:
                return WeatherIcon.LIGHT_TO_MODERATE_SNOW;
            case 27:
                return WeatherIcon.MODERATE_TO_HEAVY_SNOW;
            case 28:
                return WeatherIcon.HEAVY_SNOW_TO_BLIZZARD;
            case 29:
                return WeatherIcon.DUST;
            case 30:
                return WeatherIcon.SAND;
            case 31:
                return WeatherIcon.SANDSTORMS;
            case 32:
                return WeatherIcon.FREEZING;
            case 33:
                return WeatherIcon.HOT;
            case 34:
                return WeatherIcon.COLD;
            case 35:
                return WeatherIcon.WINDY;
            case 36:
            case 37:
            case 38:
            case 39:
            case 40:
            case 41:
            case 42:
            case 43:
            case 44:
            case 45:
            case 46:
            case 47:
            case 48:
            case 49:
            case 50:
            case 51:
            case 52:
            default:
                return WeatherIcon.UNKNOWN;
            case 53:
                return WeatherIcon.HAZY;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static byte temperatureFormatToByte(HuaweiTemperatureFormat temperatureFormat) {
        if (temperatureFormat == HuaweiTemperatureFormat.FAHRENHEIT) {
            return (byte) 1;
        }
        return (byte) 0;
    }

    public static MoonPhase degreesToMoonPhase(int degrees) {
        if (degrees < 0 || degrees > 360) {
            return null;
        }
        if (degrees >= 354 || degrees <= 6) {
            return MoonPhase.NEW_MOON;
        }
        if (degrees < 90) {
            return MoonPhase.WAXING_CRESCENT;
        }
        if (degrees <= 96) {
            return MoonPhase.FIRST_QUARTER;
        }
        if (degrees < 174) {
            return MoonPhase.WAXING_GIBBOUS;
        }
        if (degrees <= 186) {
            return MoonPhase.FULL_MOON;
        }
        if (degrees < 264) {
            return MoonPhase.WANING_GIBBOUS;
        }
        if (degrees <= 276) {
            return MoonPhase.THIRD_QUARTER;
        }
        return MoonPhase.WANING_CRESCENT;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static byte moonPhaseToByte(MoonPhase moonPhase) {
        switch (moonPhase) {
            case NEW_MOON:
                return (byte) 1;
            case WAXING_CRESCENT:
                return (byte) 2;
            case FIRST_QUARTER:
                return (byte) 3;
            case WAXING_GIBBOUS:
                return (byte) 4;
            case FULL_MOON:
                return (byte) 5;
            case WANING_GIBBOUS:
                return (byte) 6;
            case THIRD_QUARTER:
                return (byte) 7;
            case WANING_CRESCENT:
                return (byte) 8;
            default:
                return (byte) -1;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static MoonPhase byteToMoonPhase(byte moonPhase) {
        switch (moonPhase) {
            case 1:
                return MoonPhase.NEW_MOON;
            case 2:
                return MoonPhase.WAXING_CRESCENT;
            case 3:
                return MoonPhase.FIRST_QUARTER;
            case 4:
                return MoonPhase.WAXING_GIBBOUS;
            case 5:
                return MoonPhase.FULL_MOON;
            case 6:
                return MoonPhase.WANING_GIBBOUS;
            case 7:
                return MoonPhase.THIRD_QUARTER;
            case 8:
                return MoonPhase.WANING_CRESCENT;
            default:
                return null;
        }
    }

    /* loaded from: classes17.dex */
    public static class CurrentWeatherRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f160id = 1;

        public CurrentWeatherRequest(HuaweiPacket.ParamsProvider paramsProvider, Settings settings, WeatherIcon icon, Byte windDirection, Byte windSpeed, Byte lowestTemperature, Byte highestTemperature, Short pm25, String locationName, Byte currentTemperature, HuaweiTemperatureFormat temperatureUnit, Short airQualityIndex, Integer observationTime, Float uvIndex, String sourceName) {
            super(paramsProvider);
            this.serviceId = (byte) 15;
            this.commandId = (byte) 1;
            this.tlv = new HuaweiTLV();
            HuaweiTLV tlv81 = new HuaweiTLV();
            if (icon != null && settings.weatherIconSupported) {
                tlv81.put(2, Weather.iconToByte(icon));
            }
            if (settings.windSupported) {
                short wind = windSpeed != null ? windSpeed.byteValue() : (short) 0;
                if (windDirection != null) {
                    if (windDirection.byteValue() > 0) {
                        wind = (short) ((((short) ((windDirection.byteValue() * 8) / 360)) << 8) | wind);
                    } else {
                        wind = (short) ((((((short) (windDirection.byteValue() + 360)) * 8) / 360) << 8) | wind);
                    }
                }
                tlv81.put(3, wind);
            }
            if (settings.weatherIconSupported || settings.windSupported) {
                this.tlv.put(129, tlv81);
            }
            if (lowestTemperature != null && highestTemperature != null && settings.temperatureSupported) {
                this.tlv.put(133, new HuaweiTLV().put(6, lowestTemperature.byteValue()).put(7, highestTemperature.byteValue()));
            }
            if (windDirection != null && windSpeed != null && settings.windSupported) {
                this.tlv.put(3, (short) ((windDirection.byteValue() << 8) | windSpeed.byteValue()));
            }
            if (pm25 != null && settings.pm25Supported) {
                this.tlv.put(4, pm25.shortValue());
            }
            if (locationName != null && settings.locationNameSupported) {
                this.tlv.put(8, locationName);
            }
            if (currentTemperature != null && settings.currentTemperatureSupported) {
                this.tlv.put(9, currentTemperature.byteValue());
            }
            if (temperatureUnit != null && settings.unitSupported) {
                this.tlv.put(10, Weather.temperatureFormatToByte(temperatureUnit));
            }
            if (airQualityIndex != null && settings.airQualityIndexSupported) {
                this.tlv.put(11, airQualityIndex.shortValue());
            }
            if (observationTime != null && settings.timeSupported) {
                this.tlv.put(12, observationTime.intValue());
            }
            if (sourceName != null && settings.sourceSupported) {
                this.tlv.put(14, sourceName);
            }
            if (uvIndex != null && settings.uvIndexSupported) {
                this.tlv.put(15, uvIndex.byteValue());
            }
            this.isEncrypted = true;
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class WeatherSupport {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f166id = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 15;
                this.commandId = (byte) 2;
                this.tlv = new HuaweiTLV().put(1);
                this.isEncrypted = true;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public boolean airQualityIndexSupported;
            public boolean currentTemperatureSupported;
            public boolean locationNameSupported;
            public boolean pm25Supported;
            public byte supportedBitmap;
            public boolean temperatureSupported;
            public boolean unitSupported;
            public boolean weatherSupported;
            public boolean windSupported;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.supportedBitmap = (byte) 0;
                this.weatherSupported = false;
                this.windSupported = false;
                this.pm25Supported = false;
                this.temperatureSupported = false;
                this.locationNameSupported = false;
                this.currentTemperatureSupported = false;
                this.unitSupported = false;
                this.airQualityIndexSupported = false;
                this.serviceId = (byte) 15;
                this.commandId = (byte) 2;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (!this.tlv.contains(1)) {
                    throw new HuaweiPacket.MissingTagException(1);
                }
                this.supportedBitmap = this.tlv.getByte(1).byteValue();
                this.weatherSupported = (this.supportedBitmap & 1) != 0;
                this.windSupported = (this.supportedBitmap & 2) != 0;
                this.pm25Supported = (this.supportedBitmap & 4) != 0;
                this.temperatureSupported = (this.supportedBitmap & 8) != 0;
                this.locationNameSupported = (this.supportedBitmap & 16) != 0;
                this.currentTemperatureSupported = (this.supportedBitmap & 32) != 0;
                this.unitSupported = (this.supportedBitmap & 64) != 0;
                this.airQualityIndexSupported = (this.supportedBitmap & 128) != 0;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class WeatherDeviceRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f161id = 4;

        public WeatherDeviceRequest(HuaweiPacket.ParamsProvider paramsProvider, int responseValue) {
            super(paramsProvider);
            this.serviceId = (byte) 15;
            this.commandId = (byte) 4;
            this.tlv = new HuaweiTLV().put(1, responseValue);
            this.isEncrypted = false;
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class WeatherUnitRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f167id = 5;

        public WeatherUnitRequest(HuaweiPacket.ParamsProvider paramsProvider, HuaweiTemperatureFormat temperatureFormat) {
            super(paramsProvider);
            this.serviceId = (byte) 15;
            this.commandId = (byte) 5;
            this.tlv = new HuaweiTLV().put(1, Weather.temperatureFormatToByte(temperatureFormat));
            this.isEncrypted = true;
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class WeatherExtendedSupport {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f162id = 6;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 15;
                this.commandId = (byte) 6;
                this.tlv = new HuaweiTLV().put(1);
                this.isEncrypted = true;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public boolean sourceSupported;
            public short supportedBitmap;
            public boolean timeSupported;
            public boolean weatherIconSupported;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.supportedBitmap = (short) 0;
                this.timeSupported = false;
                this.sourceSupported = false;
                this.weatherIconSupported = false;
                this.serviceId = (byte) 15;
                this.commandId = (byte) 6;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (!this.tlv.contains(1)) {
                    throw new HuaweiPacket.MissingTagException(1);
                }
                this.supportedBitmap = this.tlv.getShort(1).shortValue();
                this.timeSupported = (this.supportedBitmap & 1) != 0;
                this.sourceSupported = (this.supportedBitmap & 2) != 0;
                this.weatherIconSupported = (this.supportedBitmap & 4) != 0;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class WeatherForecastData {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f163id = 8;

        /* loaded from: classes17.dex */
        public static class TimeData {
            public WeatherIcon icon;
            public Byte temperature;
            public int timestamp;

            public String toString() {
                String timestampStr = new Date(this.timestamp * 1000).toString();
                return "TimeData{timestamp=" + this.timestamp + ", timestamp=" + timestampStr + ", icon=" + this.icon + ", temperature=" + this.temperature + CoreConstants.CURLY_RIGHT;
            }
        }

        /* loaded from: classes17.dex */
        public static class DayData {
            public Byte highTemperature;
            public WeatherIcon icon;
            public Byte lowTemperature;
            public MoonPhase moonPhase;
            public Integer moonRiseTime;
            public Integer moonSetTime;
            public Integer sunriseTime;
            public Integer sunsetTime;
            public int timestamp;

            public String toString() {
                String timestampStr = new Date(this.timestamp * 1000).toString();
                return "DayData{timestamp=" + this.timestamp + ", timestamp=" + timestampStr + ", icon=" + this.icon + ", highTemperature=" + this.highTemperature + ", lowTemperature=" + this.lowTemperature + ", sunriseTime=" + this.sunriseTime + ", sunsetTime=" + this.sunsetTime + ", moonRiseTime=" + this.moonRiseTime + ", moonSetTime=" + this.moonSetTime + ", moonPhase=" + this.moonPhase + CoreConstants.CURLY_RIGHT;
            }
        }

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, Settings settings, List<TimeData> timeDataList, List<DayData> dayDataList) {
                super(paramsProvider);
                this.serviceId = (byte) 15;
                this.commandId = (byte) 8;
                this.tlv = new HuaweiTLV();
                if (timeDataList != null && !timeDataList.isEmpty()) {
                    HuaweiTLV timeDataTlv = new HuaweiTLV();
                    for (TimeData timeData : timeDataList) {
                        HuaweiTLV timeTlv = new HuaweiTLV();
                        timeTlv.put(3, timeData.timestamp);
                        if (timeData.icon != null && settings.weatherIconSupported) {
                            timeTlv.put(4, Weather.iconToByte(timeData.icon));
                        }
                        if (timeData.temperature != null && (settings.temperatureSupported || settings.currentTemperatureSupported)) {
                            timeTlv.put(5, timeData.temperature.byteValue());
                        }
                        timeDataTlv.put(130, timeTlv);
                    }
                    this.tlv.put(129, timeDataTlv);
                }
                if (dayDataList != null && !dayDataList.isEmpty()) {
                    HuaweiTLV dayDataTlv = new HuaweiTLV();
                    for (DayData dayData : dayDataList) {
                        HuaweiTLV dayTlv = new HuaweiTLV();
                        dayTlv.put(18, dayData.timestamp);
                        if (dayData.icon != null && settings.weatherIconSupported) {
                            dayTlv.put(19, Weather.iconToByte(dayData.icon));
                        }
                        if (settings.temperatureSupported) {
                            if (dayData.highTemperature != null) {
                                dayTlv.put(20, dayData.highTemperature.byteValue());
                            }
                            if (dayData.lowTemperature != null) {
                                dayTlv.put(21, dayData.lowTemperature.byteValue());
                            }
                        }
                        if (settings.sunRiseSetSupported) {
                            if (dayData.sunriseTime != null && dayData.sunriseTime.intValue() != 0) {
                                dayTlv.put(22, dayData.sunriseTime.intValue());
                            }
                            if (dayData.sunsetTime != null && dayData.sunsetTime.intValue() != 0) {
                                dayTlv.put(23, dayData.sunsetTime.intValue());
                            }
                            if (dayData.moonRiseTime != null && dayData.moonRiseTime.intValue() != 0) {
                                dayTlv.put(26, dayData.moonRiseTime.intValue());
                            }
                            if (dayData.moonSetTime != null && dayData.moonSetTime.intValue() != 0) {
                                dayTlv.put(27, dayData.moonSetTime.intValue());
                            }
                        }
                        if (dayData.moonPhase != null && settings.moonPhaseSupported) {
                            dayTlv.put(30, Weather.moonPhaseToByte(dayData.moonPhase));
                        }
                        dayDataTlv.put(145, dayTlv);
                    }
                    this.tlv.put(144, dayDataTlv);
                }
                this.isEncrypted = true;
                this.isSliced = true;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class OutgoingRequest extends HuaweiPacket {
            List<DayData> dayDataList;
            List<TimeData> timeDataList;

            public OutgoingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.complete = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.timeDataList = new ArrayList(this.tlv.getObject(129).getObjects(130).size());
                for (HuaweiTLV timeTlv : this.tlv.getObject(129).getObjects(130)) {
                    TimeData timeData = new TimeData();
                    timeData.timestamp = timeTlv.getInteger(3).intValue();
                    timeData.icon = Weather.byteToIcon(timeTlv.getByte(4).byteValue());
                    timeData.temperature = timeTlv.getByte(5);
                    this.timeDataList.add(timeData);
                }
                this.dayDataList = new ArrayList(this.tlv.getObject(144).getObjects(145).size());
                for (HuaweiTLV dayTlv : this.tlv.getObject(144).getObjects(145)) {
                    DayData dayData = new DayData();
                    dayData.timestamp = dayTlv.getInteger(18).intValue();
                    dayData.icon = Weather.byteToIcon(dayTlv.getByte(19).byteValue());
                    dayData.highTemperature = dayTlv.getByte(20);
                    dayData.lowTemperature = dayTlv.getByte(21);
                    dayData.sunriseTime = dayTlv.getInteger(22);
                    dayData.sunsetTime = dayTlv.getInteger(23);
                    dayData.moonRiseTime = dayTlv.getInteger(26);
                    dayData.moonSetTime = dayTlv.getInteger(27);
                    dayData.moonPhase = Weather.byteToMoonPhase(dayTlv.getByte(30).byteValue());
                    this.dayDataList.add(dayData);
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class WeatherStart {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f164id = 9;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 15;
                this.commandId = (byte) 9;
                this.tlv = new HuaweiTLV().put(1, (byte) 3);
                this.isEncrypted = true;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public boolean success;
            public int successCode;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.successCode = -1;
                this.success = false;
                this.serviceId = (byte) 15;
                this.commandId = (byte) 9;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.successCode = this.tlv.getInteger(127).intValue();
                this.success = this.successCode == 100000 || this.successCode == 100003;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class WeatherSunMoonSupport {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f165id = 10;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 15;
                this.commandId = (byte) 10;
                this.tlv = new HuaweiTLV().put(1);
                this.isEncrypted = true;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public boolean moonPhaseSupported;
            public boolean sunRiseSetSupported;
            public int supportedBitmap;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.supportedBitmap = 0;
                this.sunRiseSetSupported = false;
                this.moonPhaseSupported = false;
                this.serviceId = (byte) 15;
                this.commandId = (byte) 10;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (!this.tlv.contains(1)) {
                    throw new HuaweiPacket.MissingTagException(1);
                }
                this.supportedBitmap = this.tlv.getInteger(1).intValue();
                this.sunRiseSetSupported = (this.supportedBitmap & 1) != 0;
                this.moonPhaseSupported = (this.supportedBitmap & 2) != 0;
            }
        }
    }
}

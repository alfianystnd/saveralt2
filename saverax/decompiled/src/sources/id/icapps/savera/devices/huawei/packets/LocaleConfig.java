package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class LocaleConfig {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f135id = 12;

    /* loaded from: classes17.dex */
    public static class MeasurementSystem {
        public static final byte imperial = 1;
        public static final byte metric = 0;
    }

    /* loaded from: classes17.dex */
    public static class SetLanguageSetting extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f136id = 1;

        public SetLanguageSetting(HuaweiPacket.ParamsProvider paramsProvider, byte[] locale, byte measurement) {
            super(paramsProvider);
            this.serviceId = (byte) 12;
            this.commandId = (byte) 1;
            this.tlv = new HuaweiTLV().put(1, locale).put(2, measurement);
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class SetTemperatureUnitSetting extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f137id = 5;

        public SetTemperatureUnitSetting(HuaweiPacket.ParamsProvider paramsProvider, byte isFahrenheit) {
            super(paramsProvider);
            this.serviceId = (byte) 12;
            this.commandId = (byte) 5;
            this.tlv = new HuaweiTLV().put(1, isFahrenheit);
            this.complete = true;
        }
    }
}

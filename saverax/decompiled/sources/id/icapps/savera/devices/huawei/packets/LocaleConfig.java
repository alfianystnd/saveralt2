package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class LocaleConfig {

    /* renamed from: id */
    public static final byte f516id = 12;

    /* loaded from: classes17.dex */
    public static class MeasurementSystem {
        public static final byte imperial = 1;
        public static final byte metric = 0;
    }

    /* loaded from: classes17.dex */
    public static class SetLanguageSetting extends HuaweiPacket {

        /* renamed from: id */
        public static final byte f517id = 1;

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

        /* renamed from: id */
        public static final byte f518id = 5;

        public SetTemperatureUnitSetting(HuaweiPacket.ParamsProvider paramsProvider, byte isFahrenheit) {
            super(paramsProvider);
            this.serviceId = (byte) 12;
            this.commandId = (byte) 5;
            this.tlv = new HuaweiTLV().put(1, isFahrenheit);
            this.complete = true;
        }
    }
}

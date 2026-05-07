package id.icapps.savera.devices.huawei.packets;

import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes17.dex */
public class Alarms {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f33id = 8;

    /* loaded from: classes17.dex */
    public static class EventAlarm {
        public byte index;
        public String name;
        public byte repeat;
        public byte startHour;
        public byte startMinute;
        public boolean status;

        public EventAlarm(HuaweiTLV tlv) throws HuaweiPacket.ParseException {
            this.status = false;
            this.startHour = (byte) -1;
            this.startMinute = (byte) -1;
            this.repeat = (byte) 0;
            this.name = "Alarm";
            this.index = tlv.getByte(3).byteValue();
            if (tlv.contains(4)) {
                this.status = tlv.getBoolean(4).booleanValue();
            }
            if (this.status || tlv.contains(5)) {
                this.startHour = (byte) ((tlv.getShort(5).shortValue() >> 8) & 255);
                this.startMinute = (byte) (tlv.getShort(5).shortValue() & 255);
            }
            if (tlv.contains(6)) {
                this.repeat = tlv.getByte(6).byteValue();
            }
            if (tlv.contains(7)) {
                this.name = tlv.getString(7);
            }
        }

        public EventAlarm(byte index, boolean status, byte startHour, byte startMinute, byte repeat, String name) {
            this.status = false;
            this.startHour = (byte) -1;
            this.startMinute = (byte) -1;
            this.repeat = (byte) 0;
            this.name = "Alarm";
            this.index = index;
            this.status = status;
            this.startHour = startHour;
            this.startMinute = startMinute;
            this.repeat = repeat;
            this.name = name;
        }

        public HuaweiTLV asTlv() {
            return new HuaweiTLV().put(3, this.index).put(4, this.status).put(5, (short) ((this.startHour << 8) | (this.startMinute & 255))).put(6, this.repeat).put(7, this.name);
        }

        public String toString() {
            return "EventAlarm{index=" + ((int) this.index) + ", status=" + this.status + ", startHour=" + ((int) this.startHour) + ", startMinute=" + ((int) this.startMinute) + ", repeat=" + ((int) this.repeat) + ", name='" + this.name + CoreConstants.SINGLE_QUOTE_CHAR + CoreConstants.CURLY_RIGHT;
        }
    }

    /* loaded from: classes17.dex */
    public static class SmartAlarm {
        public byte aheadTime;
        public byte index;
        public byte repeat;
        public byte startHour;
        public byte startMinute;
        public boolean status;

        public SmartAlarm(HuaweiTLV tlv) throws HuaweiPacket.ParseException {
            this.index = tlv.getByte(3).byteValue();
            this.status = tlv.getBoolean(4).booleanValue();
            this.startHour = (byte) ((tlv.getShort(5).shortValue() >> 8) & 255);
            this.startMinute = (byte) (tlv.getShort(5).shortValue() & 255);
            this.repeat = tlv.getByte(6).byteValue();
            this.aheadTime = tlv.getByte(7).byteValue();
        }

        public SmartAlarm(boolean status, byte startHour, byte startMinute, byte repeat, byte aheadTime) {
            this.index = (byte) 1;
            this.status = status;
            this.startHour = startHour;
            this.startMinute = startMinute;
            this.repeat = repeat;
            this.aheadTime = aheadTime;
        }

        public HuaweiTLV asTlv() {
            return new HuaweiTLV().put(3, this.index).put(4, this.status).put(5, (short) ((this.startHour << 8) | (this.startMinute & 255))).put(6, this.repeat).put(7, this.aheadTime);
        }

        public String toString() {
            return "SmartAlarm{index=" + ((int) this.index) + ", status=" + this.status + ", startHour=" + ((int) this.startHour) + ", startMinute=" + ((int) this.startMinute) + ", repeat=" + ((int) this.repeat) + ", aheadTime=" + ((int) this.aheadTime) + CoreConstants.CURLY_RIGHT;
        }
    }

    /* loaded from: classes17.dex */
    public static class EventAlarmsRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f35id = 1;
        private final HuaweiTLV alarms;

        public EventAlarmsRequest(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.serviceId = (byte) 8;
            this.commandId = (byte) 1;
            this.alarms = new HuaweiTLV();
        }

        public void addEventAlarm(EventAlarm alarm) {
            this.alarms.put(130, alarm.asTlv());
        }

        @Override // id.icapps.savera.devices.huawei.HuaweiPacket
        public List<byte[]> serialize() throws HuaweiPacket.CryptoException {
            if (this.alarms.get().size() == 0) {
                this.alarms.put(130, new HuaweiTLV().put(3, (byte) 1));
            }
            this.tlv = new HuaweiTLV().put(129, this.alarms);
            this.complete = true;
            return super.serialize();
        }
    }

    /* loaded from: classes17.dex */
    public static class SmartAlarmRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final int f37id = 2;

        public SmartAlarmRequest(HuaweiPacket.ParamsProvider paramsProvider, SmartAlarm smartAlarm) {
            super(paramsProvider);
            this.serviceId = (byte) 8;
            this.commandId = (byte) 2;
            this.tlv = new HuaweiTLV().put(129, new HuaweiTLV().put(130, smartAlarm.asTlv()));
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class EventAlarmsList {

        /* renamed from: id, reason: collision with root package name */
        public static final int f34id = 3;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 8;
                this.commandId = (byte) 3;
                this.tlv = new HuaweiTLV().put(1);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public List<EventAlarm> eventAlarms;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.eventAlarms = new ArrayList();
                HuaweiTLV tlv = this.tlv.getObject(129);
                for (HuaweiTLV subTlv : tlv.getObjects(130)) {
                    this.eventAlarms.add(new EventAlarm(subTlv));
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class SmartAlarmList {

        /* renamed from: id, reason: collision with root package name */
        public static final int f36id = 4;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 8;
                this.commandId = (byte) 4;
                this.tlv = new HuaweiTLV().put(1);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public SmartAlarm smartAlarm;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                HuaweiTLV tlv = this.tlv.getObject(129);
                if (tlv.contains(130)) {
                    this.smartAlarm = new SmartAlarm(tlv.getObject(130));
                } else {
                    this.smartAlarm = null;
                }
            }
        }
    }
}

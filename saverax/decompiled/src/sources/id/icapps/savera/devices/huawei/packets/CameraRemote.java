package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class CameraRemote {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f44id = 1;

    /* loaded from: classes17.dex */
    public static class CameraRemoteSetup {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f45id = 42;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {

            /* loaded from: classes17.dex */
            public enum Event {
                ENABLE_CAMERA,
                CAMERA_STARTED,
                CAMERA_STOPPED
            }

            public Request(HuaweiPacket.ParamsProvider paramsProvider, Event event) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 42;
                this.tlv = new HuaweiTLV();
                switch (event) {
                    case ENABLE_CAMERA:
                        this.tlv.put(1, (byte) 0);
                        break;
                    case CAMERA_STARTED:
                        this.tlv.put(1, (byte) 1);
                        break;
                    case CAMERA_STOPPED:
                        this.tlv.put(1, (byte) 2);
                        break;
                }
                this.complete = true;
                this.isEncrypted = true;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class CameraRemoteStatus {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f46id = 41;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 41;
                this.tlv = new HuaweiTLV().put(127, 100000);
                this.complete = true;
                this.isEncrypted = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public Event event;

            /* loaded from: classes17.dex */
            public enum Event {
                OPEN_CAMERA,
                TAKE_PICTURE,
                CLOSE_CAMERA
            }

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 41;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                switch (this.tlv.getByte(1).byteValue()) {
                    case 1:
                        this.event = Event.OPEN_CAMERA;
                        return;
                    case 2:
                        this.event = Event.TAKE_PICTURE;
                        return;
                    case 3:
                        this.event = Event.CLOSE_CAMERA;
                        return;
                    default:
                        return;
                }
            }
        }
    }
}

package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;

/* loaded from: classes17.dex */
public class MusicControl {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f141id = 37;
    public static final int successValue = 100000;

    /* loaded from: classes17.dex */
    public static class MusicStatusRequest extends HuaweiPacket {
        public MusicStatusRequest(HuaweiPacket.ParamsProvider paramsProvider, byte commandId, int returnValue) {
            super(paramsProvider);
            this.serviceId = (byte) 37;
            this.commandId = commandId;
            this.tlv = new HuaweiTLV().put(127, returnValue);
            this.isEncrypted = true;
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class MusicStatusResponse extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f144id = 1;
        public int status;

        public MusicStatusResponse(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.status = -1;
            this.serviceId = (byte) 37;
            this.commandId = (byte) 1;
        }

        @Override // id.icapps.savera.devices.huawei.HuaweiPacket
        public void parseTlv() throws HuaweiPacket.ParseException {
            if (this.tlv.contains(127) && this.tlv.getBytes(127).length == 4) {
                this.status = this.tlv.getInteger(127).intValue();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class MusicInfo {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f143id = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, String artistName, String songName, byte playState, byte maxVolume, byte currentVolume) {
                super(paramsProvider);
                this.serviceId = (byte) 37;
                this.commandId = (byte) 2;
                this.tlv = new HuaweiTLV().put(1, artistName).put(2, songName).put(3, playState).put(4, maxVolume).put(5, currentVolume);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public String error;
            public boolean ok;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.ok = false;
                this.error = "No input has been parsed yet";
                this.serviceId = (byte) 37;
                this.commandId = (byte) 2;
                this.isEncrypted = true;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(127)) {
                    if (this.tlv.getInteger(127).intValue() == 100000) {
                        this.ok = true;
                        this.error = "";
                        return;
                    } else {
                        this.ok = false;
                        this.error = "Music information error code: " + Integer.toHexString(this.tlv.getInteger(127).intValue());
                        return;
                    }
                }
                this.ok = false;
                this.error = "Music information response no status tag";
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class Control {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f142id = 3;

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public Button button;
            public boolean buttonPresent;
            public byte rawButton;
            public byte volume;
            public boolean volumePresent;

            /* loaded from: classes17.dex */
            public enum Button {
                Unknown,
                Play,
                Pause,
                Previous,
                Next,
                Volume_up,
                Volume_down
            }

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.buttonPresent = false;
                this.rawButton = (byte) 0;
                this.volumePresent = false;
                this.volume = (byte) 0;
                this.button = null;
                this.serviceId = (byte) 37;
                this.commandId = (byte) 3;
                this.isEncrypted = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(1)) {
                    this.buttonPresent = true;
                    byte[] bytes = this.tlv.getBytes(1);
                    this.rawButton = bytes[bytes.length - 1];
                    switch (this.rawButton) {
                        case 1:
                            this.button = Button.Play;
                            break;
                        case 2:
                            this.button = Button.Pause;
                            break;
                        case 3:
                            this.button = Button.Previous;
                            break;
                        case 4:
                            this.button = Button.Next;
                            break;
                        case 5:
                            this.button = Button.Volume_up;
                            break;
                        case 6:
                            this.button = Button.Volume_down;
                            break;
                        case 64:
                        case 100:
                            this.buttonPresent = false;
                        default:
                            this.button = Button.Unknown;
                            break;
                    }
                }
                if (this.tlv.contains(2)) {
                    this.volumePresent = true;
                    byte[] bytes2 = this.tlv.getBytes(2);
                    this.volume = bytes2[bytes2.length - 1];
                }
            }
        }
    }
}

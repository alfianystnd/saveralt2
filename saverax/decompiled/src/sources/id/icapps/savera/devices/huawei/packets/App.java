package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes17.dex */
public class App {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f38id = 42;

    /* loaded from: classes17.dex */
    public static class AppDeviceParams {
        public byte unknown1 = 0;
        public int unknown2 = 0;
        public String osVersion = "";
        public String screenShape = "";
        public int width = 0;
        public int height = 0;
        public int unknown3 = 0;
        public String buildType = "";
    }

    /* loaded from: classes17.dex */
    public static class InstalledAppInfo {
        public String appName;
        public String packageName;
        public int unknown1;
        public int unknown2;
        public byte unknown4;
        public byte unknown6;
        public String version;
        public int versionCode;

        public InstalledAppInfo(HuaweiTLV tlv) throws HuaweiPacket.MissingTagException {
            this.packageName = tlv.getString(3);
            this.version = tlv.getString(4);
            this.unknown1 = tlv.getInteger(5).intValue();
            this.appName = tlv.getString(6);
            this.unknown2 = tlv.getInteger(7).intValue();
            this.versionCode = tlv.getInteger(9).intValue();
            this.unknown4 = tlv.getByte(10).byteValue();
            this.unknown6 = tlv.getByte(13).byteValue();
        }
    }

    /* loaded from: classes17.dex */
    public static class AppDelete {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f39id = 1;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, String packageName) {
                super(paramsProvider);
                this.serviceId = (byte) 42;
                this.commandId = (byte) 1;
                this.tlv = new HuaweiTLV().put(1, (byte) 1).put(2, packageName);
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class AppNames {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f41id = 3;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 42;
                this.commandId = (byte) 3;
                this.tlv = new HuaweiTLV().put(129);
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public List<InstalledAppInfo> appInfoList;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.appInfoList = new ArrayList();
                if (this.tlv.contains(129)) {
                    for (HuaweiTLV subTlv : this.tlv.getObject(129).getObjects(130)) {
                        this.appInfoList.add(new InstalledAppInfo(subTlv));
                    }
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class AppInfoParams {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f40id = 6;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 42;
                this.commandId = (byte) 6;
                this.tlv = new HuaweiTLV().put(129);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public AppDeviceParams params;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.params = new AppDeviceParams();
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(129)) {
                    HuaweiTLV subTlv = this.tlv.getObject(129).getObject(130);
                    this.params.unknown1 = subTlv.getByte(3).byteValue();
                    this.params.unknown2 = subTlv.getInteger(4).intValue();
                    this.params.osVersion = subTlv.getString(5);
                    if (subTlv.contains(6)) {
                        this.params.screenShape = subTlv.getString(6);
                    }
                    if (subTlv.contains(7)) {
                        this.params.width = subTlv.getShort(7).shortValue();
                    }
                    if (subTlv.contains(8)) {
                        this.params.height = subTlv.getShort(8).shortValue();
                    }
                    if (subTlv.contains(9)) {
                        this.params.unknown3 = subTlv.getInteger(9).intValue();
                    }
                    if (subTlv.contains(10)) {
                        this.params.buildType = subTlv.getString(10);
                    }
                }
            }
        }
    }
}

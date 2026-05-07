package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/* loaded from: classes17.dex */
public class Watchface {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f153id = 39;

    /* loaded from: classes17.dex */
    public static class WatchfaceDeviceParams {
        public String maxVersion = "";
        public int width = 0;
        public int height = 0;
        public byte supportFileType = 1;
        public byte sort = 1;
        public String otherWatchfaceVersions = "";
    }

    /* loaded from: classes17.dex */
    public static class InstalledWatchfaceInfo {
        public byte expandedtype;
        public String fileName;
        public byte type;
        public String version;

        public InstalledWatchfaceInfo(HuaweiTLV tlv) throws HuaweiPacket.MissingTagException {
            this.fileName = "";
            this.version = "";
            this.type = (byte) 0;
            this.expandedtype = (byte) 0;
            this.fileName = tlv.getString(3);
            this.version = tlv.getString(4);
            this.type = tlv.getByte(5).byteValue();
            if (tlv.contains(7)) {
                this.expandedtype = tlv.getByte(7).byteValue();
            }
        }

        public boolean isCurrent() {
            return (this.type & 1) == 1;
        }

        public boolean isFactory() {
            return ((this.type >> 1) & 1) == 1;
        }

        public boolean isEditable() {
            return ((this.type >> 3) & 1) == 1;
        }

        public boolean isVideo() {
            return ((this.type >> 4) & 1) == 1;
        }

        public boolean isPhoto() {
            return ((this.type >> 5) & 1) == 1;
        }

        public boolean isTryout() {
            return ((this.type >> 6) & 1) == 1;
        }

        public boolean isKaleidoskop() {
            return ((this.type >> 7) & 1) == 1;
        }
    }

    /* loaded from: classes17.dex */
    public static class WatchfaceParams {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f158id = 1;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 39;
                this.commandId = (byte) 1;
                this.tlv = new HuaweiTLV().put(1).put(2).put(3).put(4).put(5).put(14).put(15);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public WatchfaceDeviceParams params;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.params = new WatchfaceDeviceParams();
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.params.maxVersion = this.tlv.getString(1);
                if (this.tlv.getBytes(2).length == 4) {
                    this.params.width = this.tlv.getInteger(2).intValue();
                } else {
                    this.params.width = this.tlv.getShort(2).shortValue();
                }
                if (this.tlv.getBytes(3).length == 4) {
                    this.params.height = this.tlv.getInteger(3).intValue();
                } else {
                    this.params.height = this.tlv.getShort(3).shortValue();
                }
                this.params.supportFileType = this.tlv.getByte(4).byteValue();
                this.params.sort = this.tlv.getByte(5).byteValue();
                if (this.tlv.contains(6)) {
                    this.params.otherWatchfaceVersions = this.tlv.getString(6);
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class DeviceWatchInfo {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f154id = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 39;
                this.commandId = (byte) 2;
                this.tlv = new HuaweiTLV().put(1).put(6, (byte) 3);
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public List<InstalledWatchfaceInfo> watchfaceInfoList;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.watchfaceInfoList = new ArrayList();
                if (this.tlv.contains(129)) {
                    for (HuaweiTLV subTlv : this.tlv.getObject(129).getObjects(130)) {
                        this.watchfaceInfoList.add(new InstalledWatchfaceInfo(subTlv));
                    }
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class WatchfaceOperation {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f157id = 3;
        public static final byte operationActive = 1;
        public static final byte operationDelete = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, String fileName, byte operation) {
                super(paramsProvider);
                this.serviceId = (byte) 39;
                this.tlv = new HuaweiTLV().put(1, fileName.split("_")[0]).put(2, fileName.split("_")[1]).put(3, operation);
                this.commandId = (byte) 3;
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
    public static class WatchfaceConfirm {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f155id = 5;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, String fileName) {
                super(paramsProvider);
                this.serviceId = (byte) 39;
                this.commandId = (byte) 5;
                String file = fileName.split("_")[0];
                String version = "";
                try {
                    version = fileName.split("_")[1];
                } catch (ArrayIndexOutOfBoundsException e) {
                }
                this.tlv = new HuaweiTLV().put(1, file).put(2, version).put(127, 100000);
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public static String fileName;
            public static byte reportType = 0;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                String name = this.tlv.getString(1);
                String version = this.tlv.getString(2);
                if (this.tlv.contains(3)) {
                    reportType = this.tlv.getByte(3).byteValue();
                }
                fileName = name + "_" + version;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class WatchfaceNameInfo {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f156id = 6;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, List<InstalledWatchfaceInfo> watchfaceList) {
                super(paramsProvider);
                this.serviceId = (byte) 39;
                this.commandId = (byte) 6;
                HuaweiTLV tlvList = new HuaweiTLV();
                for (InstalledWatchfaceInfo watchface : watchfaceList) {
                    HuaweiTLV wfTlv = new HuaweiTLV().put(4, watchface.fileName);
                    tlvList.put(131, wfTlv);
                }
                this.tlv = new HuaweiTLV().put(1, (byte) 1).put(130, tlvList);
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public HashMap<String, String> watchFaceNames;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.watchFaceNames = new HashMap<>();
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(130)) {
                    for (HuaweiTLV subTlv : this.tlv.getObject(130).getObjects(131)) {
                        this.watchFaceNames.put(subTlv.getString(4), subTlv.getString(5));
                    }
                }
            }
        }
    }
}

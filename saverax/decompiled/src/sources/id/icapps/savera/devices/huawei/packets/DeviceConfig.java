package id.icapps.savera.devices.huawei.packets;

import ch.qos.logback.core.CoreConstants;
import de.cketti.library.changelog.ChangeLog;
import id.icapps.savera.capabilities.loyaltycards.CatimaContentProvider;
import id.icapps.savera.devices.colmi.ColmiR0xConstants;
import id.icapps.savera.devices.hplus.HPlusConstants;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.HuaweiCoordinatorSupplier;
import id.icapps.savera.devices.huawei.HuaweiCrypto;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import id.icapps.savera.devices.huawei.HuaweiUtil;
import id.icapps.savera.util.GB;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TreeMap;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes17.dex */
public class DeviceConfig {

    /* renamed from: id, reason: collision with root package name */
    public static final byte f50id = 1;

    /* loaded from: classes17.dex */
    public static class Date {
        public static final int dayFirst = 3;
        public static final int monthFirst = 2;
        public static final int yearFirst = 1;
    }

    /* loaded from: classes17.dex */
    public static class Time {
        public static final int hours12 = 1;
        public static final int hours24 = 2;
    }

    /* loaded from: classes17.dex */
    public static class LinkParams {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f67id = 1;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, HuaweiCoordinatorSupplier.HuaweiDeviceType deviceType) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 1;
                this.tlv = new HuaweiTLV().put(1).put(2).put(3).put(4);
                if (deviceType == HuaweiCoordinatorSupplier.HuaweiDeviceType.AW) {
                    this.tlv.put(6);
                }
                this.complete = true;
                this.isEncrypted = false;
                this.isSliced = false;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte authAlgo;
            public byte authVersion;
            public byte bondState;
            public byte deviceSupportType;
            public byte encryptMethod;
            public short interval;
            public short mtu;
            public byte protocolVersion;
            public byte[] serverNonce;
            public short sliceSize;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.protocolVersion = (byte) 0;
                this.mtu = (short) 20;
                this.sliceSize = (short) 244;
                this.authVersion = (byte) 0;
                this.serverNonce = new byte[16];
                this.deviceSupportType = (byte) 0;
                this.authAlgo = (byte) 0;
                this.bondState = (byte) 0;
                this.interval = (short) 0;
                this.encryptMethod = (byte) 0;
                this.serviceId = (byte) 1;
                this.commandId = (byte) 1;
                this.isEncrypted = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(1)) {
                    this.protocolVersion = this.tlv.getByte(1).byteValue();
                }
                if (this.tlv.contains(2)) {
                    this.sliceSize = this.tlv.getShort(2).shortValue();
                }
                if (this.tlv.contains(3)) {
                    this.mtu = this.tlv.getShort(3).shortValue();
                }
                if (this.tlv.contains(4)) {
                    this.interval = this.tlv.getShort(4).shortValue();
                }
                System.arraycopy(this.tlv.getBytes(5), 2, this.serverNonce, 0, 16);
                this.authVersion = this.tlv.getBytes(5)[1];
                if (this.tlv.contains(7)) {
                    this.deviceSupportType = this.tlv.getByte(7).byteValue();
                }
                if (this.tlv.contains(8)) {
                    this.authAlgo = this.tlv.getByte(8).byteValue();
                }
                if (this.tlv.contains(9)) {
                    this.bondState = this.tlv.getByte(9).byteValue();
                }
                if (this.tlv.contains(12)) {
                    this.encryptMethod = this.tlv.getByte(12).byteValue();
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class SupportedServices {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f76id = 2;
        public static final byte[] knownSupportedServices = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 29, 32, 34, 35, 36, 37, 38, 39, 42, 43, HPlusConstants.CMD_SET_GENDER, HPlusConstants.DATA_VERSION1, 48, 50, HPlusConstants.DATA_STATS, P2P.f151id, HPlusConstants.CMD_SET_ALLDAY_HRM};

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte[] allSupportedServices) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 2;
                this.tlv = new HuaweiTLV().put(1, allSupportedServices);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte[] supportedServices;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.supportedServices = this.tlv.getBytes(2);
            }
        }

        /* loaded from: classes17.dex */
        public static class OutgoingRequest extends HuaweiPacket {
            public byte[] allSupportedServices;

            public OutgoingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.allSupportedServices = null;
                this.complete = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public List<byte[]> serialize() throws HuaweiPacket.CryptoException {
                return null;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.allSupportedServices = this.tlv.getBytes(1);
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class SupportedCommands {
        public static final TreeMap<Integer, byte[]> commandsPerService = new TreeMap<Integer, byte[]>() { // from class: id.icapps.savera.devices.huawei.packets.DeviceConfig.SupportedCommands.1
            {
                put(1, new byte[]{4, 7, 8, 9, 10, 13, 14, 16, 17, 18, 19, 20, 27, 26, 29, 33, 34, 35, 36, 41, 42, 43, 50, HPlusConstants.DATA_VERSION1, 49, 48, HPlusConstants.CMD_SET_ALLDAY_HRM, 54, 55, ColmiR0xConstants.CMD_PACKET_SIZE});
                put(2, new byte[]{1, 4, 5, 6, 7, 8});
                put(3, new byte[]{1, 3, 4});
                put(4, new byte[]{1});
                put(5, new byte[]{1});
                put(6, new byte[]{1});
                put(7, new byte[]{1, 3, 5, 7, 8, 9, 10, 14, 16, 19, 22, 21, 23, 24, 27, 28, 29, 30, 33, 34, 35, 36, 37, 40, 41, 6, 31});
                put(8, new byte[]{1, 2, 3});
                put(9, new byte[]{1, 11, 12, 13, 14, 15});
                put(10, new byte[]{1, 9, 10});
                put(11, new byte[]{1, 3});
                put(12, new byte[]{1});
                put(13, new byte[]{1});
                put(15, new byte[]{1, 3, 5, 6, 7, 8, 10, 11, 12});
                put(16, new byte[]{1});
                put(17, new byte[]{1});
                put(18, new byte[]{1});
                put(19, new byte[]{1});
                put(20, new byte[]{1});
                put(21, new byte[]{1});
                put(22, new byte[]{1, 3, 7});
                put(23, new byte[]{1, 4, 6, 7, 11, 12, 16, 18, 21, 23});
                put(24, new byte[]{1, 2, 4, 5, 6, 9});
                put(25, new byte[]{1, 4});
                put(26, new byte[]{1, 3, 7, 5, 6});
                put(27, new byte[]{1, 15, 25, 26});
                put(29, new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
                put(32, new byte[]{1, 2, 3, 4, 9, 10});
                put(34, new byte[]{1});
                put(35, new byte[]{2, 11});
                put(36, new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12});
                put(37, new byte[]{2, 4, 14});
                put(38, new byte[]{2, 3});
                put(39, new byte[]{1, 14});
                put(42, new byte[]{1, 6});
                put(43, new byte[]{18});
                put(45, new byte[]{1});
                put(46, new byte[]{1, 2, 3});
                put(48, new byte[]{1});
                put(50, new byte[]{1});
                put(51, new byte[]{1, 2});
                put(52, new byte[]{1});
                put(53, new byte[]{3, 4});
            }
        };

        /* renamed from: id, reason: collision with root package name */
        public static final byte f75id = 3;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            private int maxSize;

            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 3;
                this.tlv = new HuaweiTLV();
                this.maxSize = this.paramsProvider.getSliceSize() - 32;
                this.maxSize = (this.maxSize - (this.maxSize % 16)) - 4;
            }

            public boolean addCommandsForService(byte service, byte[] commands) {
                if (this.tlv.length() + commands.length + 5 > this.maxSize) {
                    return false;
                }
                this.tlv.put(2, service).put(3, commands);
                return true;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public List<byte[]> serialize() throws HuaweiPacket.CryptoException {
                this.tlv = new HuaweiTLV().put(129, this.tlv);
                this.complete = true;
                return super.serialize();
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public List<CommandsList> commandsLists;

            /* loaded from: classes17.dex */
            public static class CommandsList {
                public byte[] commands;
                public int service;

                public String toString() {
                    StringBuilder sb = new StringBuilder();
                    sb.append("CommandsList{service=");
                    sb.append(Integer.toHexString(this.service));
                    sb.append(", commands=[");
                    for (byte b : this.commands) {
                        sb.append(Integer.toHexString(b));
                        if (b != this.commands[this.commands.length - 1]) {
                            sb.append(", ");
                        }
                    }
                    sb.append("]}");
                    return sb.toString();
                }
            }

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 3;
                this.isEncrypted = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.commandsLists = new ArrayList();
                CommandsList commandsList = null;
                HuaweiTLV containerTLV = this.tlv.getObject(129);
                for (HuaweiTLV.TLV tlv : containerTLV.get()) {
                    if (tlv.getTag() == 2) {
                        commandsList = new CommandsList();
                        commandsList.service = ByteBuffer.wrap(tlv.getValue()).get();
                    } else if (tlv.getTag() == 4) {
                        if (commandsList == null) {
                            throw new HuaweiPacket.SupportedCommandsListException("Commandslist is not yet set");
                        }
                        ByteBuffer buffer = ByteBuffer.allocate(tlv.getValue().length);
                        for (int i = 0; i < tlv.getValue().length; i++) {
                            if (tlv.getValue()[i] == 1) {
                                buffer.put(SupportedCommands.commandsPerService.get(Integer.valueOf(commandsList.service))[i]);
                            }
                        }
                        int i2 = buffer.position();
                        commandsList.commands = new byte[i2];
                        ((ByteBuffer) buffer.rewind()).get(commandsList.commands);
                        this.commandsLists.add(commandsList);
                    } else {
                        throw new HuaweiPacket.SupportedCommandsListException("Unknown tag encountered");
                    }
                }
                if (this.commandsLists.isEmpty()) {
                    throw new HuaweiPacket.SupportedCommandsListException("CommandLists is empty");
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class DateFormat {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f59id = 4;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte dateFormat, byte timeFormat) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 4;
                this.tlv = new HuaweiTLV().put(129, new HuaweiTLV().put(2, dateFormat).put(3, timeFormat));
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class OutgoingRequest extends HuaweiPacket {
            public byte dateFormat;
            public byte timeFormat;

            public OutgoingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.complete = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(2)) {
                    this.dateFormat = this.tlv.getByte(2).byteValue();
                }
                if (this.tlv.contains(3)) {
                    this.timeFormat = this.tlv.getByte(3).byteValue();
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class TimeRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f77id = 5;

        public TimeRequest(HuaweiPacket.ParamsProvider paramsProvider, Calendar now) {
            super(paramsProvider);
            this.serviceId = (byte) 1;
            this.commandId = (byte) 5;
            ByteBuffer timeAndZoneId = ByteBuffer.wrap(HuaweiUtil.getTimeAndZoneId(now));
            this.tlv = new HuaweiTLV().put(1, timeAndZoneId.getInt(0)).put(2, timeAndZoneId.getShort(4));
            this.complete = true;
        }

        public TimeRequest(HuaweiPacket.ParamsProvider paramsProvider) {
            this(paramsProvider, Calendar.getInstance());
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public int deviceTime;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.deviceTime = 0;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(1)) {
                    this.deviceTime = this.tlv.getInteger(1).intValue();
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class ProductInfo {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f71id = 7;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, HuaweiCoordinatorSupplier.HuaweiDeviceType deviceType) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 7;
                this.tlv = new HuaweiTLV();
                int i = 0;
                if (deviceType == HuaweiCoordinatorSupplier.HuaweiDeviceType.AW) {
                    int[] tags = {1, 2, 3, 7, 9, 10, 12, 17};
                    int length = tags.length;
                    while (i < length) {
                        int i2 = tags[i];
                        this.tlv.put(i2);
                        i++;
                    }
                } else {
                    int[] tags2 = {1, 2, 7, 9, 10, 17, 18, 22, 26, 29, 30, 31, 32, 33, 34, 35};
                    int length2 = tags2.length;
                    while (i < length2) {
                        int i3 = tags2[i];
                        this.tlv.put(i3);
                        i++;
                    }
                }
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public String hardwareVersion;
            public String productModel;
            public String softwareVersion;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 7;
                this.isEncrypted = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(3)) {
                    this.hardwareVersion = this.tlv.getString(3);
                }
                this.softwareVersion = this.tlv.getString(7);
                this.productModel = this.tlv.getString(10).trim();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class Bond {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f56id = 14;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte[] clientSerial, byte[] key, byte[] iv) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 14;
                this.tlv = new HuaweiTLV().put(1).put(3, (byte) 0).put(5, clientSerial).put(6, key).put(7, iv);
                this.isEncrypted = false;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class OutgoingRequest extends HuaweiPacket {
            public byte[] bondingKey;
            public byte[] clientSerial;
            public byte[] iv;

            public OutgoingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.complete = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.clientSerial = this.tlv.getBytes(5);
                this.bondingKey = this.tlv.getBytes(6);
                this.iv = this.tlv.getBytes(7);
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class BondParams {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f57id = 15;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte[] clientSerial, byte[] mac) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 15;
                this.tlv = new HuaweiTLV().put(1).put(3, clientSerial).put(4, (byte) 2).put(5).put(7, mac).put(9);
                this.isEncrypted = false;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public long encryptionCounter;
            public byte status;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 15;
                this.isEncrypted = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.status = this.tlv.getByte(1).byteValue();
                this.encryptionCounter = this.tlv.getInteger(9).intValue() & 4294967295L;
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class ActivityType {

        /* renamed from: id, reason: collision with root package name */
        public static final int f53id = 18;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 18;
                this.tlv = new HuaweiTLV().put(1);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 18;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class Auth {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f54id = 19;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte[] challenge, byte[] nonce) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 19;
                this.tlv = new HuaweiTLV().put(1, challenge).put(2, nonce);
                if (paramsProvider.getAuthMode() == 2) {
                    this.tlv.put(3, paramsProvider.getAuthAlgo());
                }
                this.isEncrypted = false;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class OutgoingRequest extends HuaweiPacket {
            public byte[] challenge;
            public byte[] nonce;

            public OutgoingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.complete = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.challenge = this.tlv.getBytes(1);
                this.nonce = this.tlv.getBytes(2);
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte[] challengeResponse;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 19;
                this.isEncrypted = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.challengeResponse = this.tlv.getBytes(1);
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class BatteryLevel {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f55id = 8;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 8;
                this.tlv = new HuaweiTLV().put(1);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte level;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.isEncrypted = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.level = this.tlv.getByte(1).byteValue();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class ActivateOnLiftRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f52id = 9;

        public ActivateOnLiftRequest(HuaweiPacket.ParamsProvider paramsProvider, boolean activate) {
            super(paramsProvider);
            this.serviceId = (byte) 1;
            this.commandId = (byte) 9;
            this.tlv = new HuaweiTLV().put(1, activate);
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class DndDeleteRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final int f62id = 11;

        public DndDeleteRequest(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.serviceId = (byte) 1;
            this.commandId = (byte) 11;
            this.tlv = new HuaweiTLV().put(129, new HuaweiTLV().put(2, (byte) 1));
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class DndAddRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final int f61id = 12;

        public DndAddRequest(HuaweiPacket.ParamsProvider paramsProvider, boolean dndEnable, byte[] start, byte[] end, int cycle, int dndLiftWristType, boolean allowDndLiftWrist) {
            super(paramsProvider);
            this.serviceId = (byte) 1;
            this.commandId = (byte) 12;
            HuaweiTLV dndPacket = new HuaweiTLV().put(2, (byte) 1).put(3, dndEnable).put(4, (byte) 0).put(5, start).put(6, end).put(7, (byte) cycle);
            if (allowDndLiftWrist) {
                dndPacket.put(8, (short) dndLiftWristType);
            }
            this.tlv = new HuaweiTLV().put(129, dndPacket);
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class FactoryResetRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f65id = 13;

        public FactoryResetRequest(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.serviceId = (byte) 1;
            this.commandId = (byte) 13;
            this.tlv = new HuaweiTLV().put(1, (byte) 1);
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class PhoneInfo {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f69id = 16;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte[] phoneInfo) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 16;
                this.tlv = new HuaweiTLV();
                for (byte b : phoneInfo) {
                    switch (b) {
                        case 0:
                        case 15:
                            break;
                        case 17:
                            this.tlv.put(b, 1400106310);
                            break;
                        case 21:
                            this.tlv.put(b);
                            break;
                        default:
                            this.tlv.put((int) b, (byte) 0);
                            break;
                    }
                }
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte[] info;
            public boolean isAck;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.isAck = false;
                this.serviceId = (byte) 1;
                this.commandId = (byte) 16;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.MissingTagException {
                if (this.tlv.get().size() == 1 && this.tlv.contains(127) && this.tlv.getInteger(127).intValue() == 100000) {
                    this.isAck = true;
                    return;
                }
                this.info = new byte[this.tlv.length()];
                int i = 0;
                for (HuaweiTLV.TLV tlv : this.tlv.get()) {
                    this.info[i] = tlv.getTag();
                    i++;
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class DeviceStatus {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f60id = 22;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, boolean askStatus) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 22;
                this.tlv = new HuaweiTLV();
                if (askStatus) {
                    this.tlv.put(1);
                } else {
                    this.tlv.put(2, (byte) 0);
                }
                this.isEncrypted = false;
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte status;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.status = (byte) -1;
                this.serviceId = (byte) 1;
                this.commandId = (byte) 22;
                this.isEncrypted = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(1)) {
                    this.status = this.tlv.getByte(1).byteValue();
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class NavigateOnRotateRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f68id = 27;

        public NavigateOnRotateRequest(HuaweiPacket.ParamsProvider paramsProvider, boolean navigate) {
            super(paramsProvider);
            this.serviceId = (byte) 1;
            this.commandId = (byte) 27;
            this.tlv = new HuaweiTLV().put(1, navigate);
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class WearLocationRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f79id = 26;

        public WearLocationRequest(HuaweiPacket.ParamsProvider paramsProvider, byte location) {
            super(paramsProvider);
            this.serviceId = (byte) 1;
            this.commandId = (byte) 26;
            this.tlv = new HuaweiTLV().put(1, location);
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class DndLiftWristType {

        /* renamed from: id, reason: collision with root package name */
        public static final int f63id = 29;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 29;
                this.tlv = new HuaweiTLV().put(1);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public int dndLiftWristType;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.dndLiftWristType = this.tlv.getShort(1).shortValue();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class HiChain {

        /* renamed from: id, reason: collision with root package name */
        public static final int f66id = 40;

        /* loaded from: classes17.dex */
        public static class Request {
            private final String groupId;
            private final int operationCode;
            private final long requestId;
            private final byte[] selfAuthId;
            private JSONObject version = null;
            private JSONObject jsonPayload = null;
            private JSONObject value = null;

            public Request(int operationCode, long requestId, byte[] selfAuthId, String groupId) {
                this.operationCode = operationCode;
                this.requestId = requestId;
                this.selfAuthId = selfAuthId;
                this.groupId = groupId;
            }

            /* loaded from: classes17.dex */
            public class BaseStep extends HuaweiPacket {
                public BaseStep(HuaweiPacket.ParamsProvider paramsProvider, int messageId) throws HuaweiPacket.SerializeException {
                    super(paramsProvider);
                    this.serviceId = (byte) 1;
                    this.commandId = (byte) 40;
                    this.isSliced = true;
                    this.isEncrypted = false;
                    this.complete = true;
                    Request.this.version = new JSONObject();
                    Request.this.jsonPayload = new JSONObject();
                    Request.this.value = new JSONObject();
                    Request.this.createJson(messageId);
                }
            }

            /* loaded from: classes17.dex */
            public class StepOne extends BaseStep {
                public StepOne(HuaweiPacket.ParamsProvider paramsProvider, int messageId, byte[] isoSalt, byte[] seed) throws HuaweiPacket.SerializeException {
                    super(paramsProvider, messageId);
                    try {
                        Request.this.jsonPayload.put("isoSalt", StringUtils.bytesToHex(isoSalt)).put("peerAuthId", StringUtils.bytesToHex(Request.this.selfAuthId)).put("operationCode", Request.this.operationCode).put("seed", StringUtils.bytesToHex(seed)).put("peerUserType", 0);
                        if (Request.this.operationCode == 2) {
                            Request.this.jsonPayload.put("pkgName", HuaweiConstants.PKG_NAME).put("serviceType", Request.this.groupId).put("keyLength", 32);
                            Request.this.value.put("isDeviceLevel", false);
                        }
                        this.tlv = new HuaweiTLV().put(1, Request.this.value.toString()).put(2, (byte) Request.this.operationCode).put(3, ByteBuffer.allocate(8).putLong(Request.this.requestId).array());
                    } catch (JSONException e) {
                        throw new HuaweiPacket.SerializeException("HiChain Step1 JSON exception", e);
                    }
                }
            }

            /* loaded from: classes17.dex */
            public class StepTwo extends BaseStep {
                public StepTwo(HuaweiPacket.ParamsProvider paramsProvider, int messageId, byte[] token) throws HuaweiPacket.SerializeException {
                    super(paramsProvider, messageId);
                    try {
                        Request.this.jsonPayload.put("peerAuthId", StringUtils.bytesToHex(Request.this.selfAuthId)).put("token", StringUtils.bytesToHex(token));
                        if (Request.this.operationCode == 2) {
                            Request.this.value.put("isDeviceLevel", false);
                        }
                        this.tlv = new HuaweiTLV().put(1, Request.this.value.toString()).put(2, (byte) Request.this.operationCode).put(3, ByteBuffer.allocate(8).putLong(Request.this.requestId).array());
                    } catch (JSONException e) {
                        throw new HuaweiPacket.SerializeException("HiChain Step 2 JSON exception", e);
                    }
                }
            }

            /* loaded from: classes17.dex */
            public class StepThree extends BaseStep {
                public StepThree(HuaweiPacket.ParamsProvider paramsProvider, int messageId, byte[] nonce, byte[] encData) throws HuaweiPacket.SerializeException {
                    super(paramsProvider, messageId);
                    try {
                        Request.this.jsonPayload.put("nonce", StringUtils.bytesToHex(nonce)).put("encData", StringUtils.bytesToHex(encData));
                        this.tlv = new HuaweiTLV().put(1, Request.this.value.toString()).put(2, (byte) Request.this.operationCode).put(3, ByteBuffer.allocate(8).putLong(Request.this.requestId).array());
                    } catch (JSONException e) {
                        throw new HuaweiPacket.SerializeException("HiChain Step 3 JSON exception", e);
                    }
                }
            }

            /* loaded from: classes17.dex */
            public class StepFour extends BaseStep {
                public StepFour(HuaweiPacket.ParamsProvider paramsProvider, int messageId, byte[] nonce, byte[] encResult) throws HuaweiPacket.SerializeException {
                    super(paramsProvider, messageId);
                    try {
                        Request.this.jsonPayload.put("nonce", StringUtils.bytesToHex(nonce)).put("encResult", StringUtils.bytesToHex(encResult)).put("operationCode", Request.this.operationCode);
                        this.tlv = new HuaweiTLV().put(1, Request.this.value.toString()).put(2, (byte) Request.this.operationCode).put(3, ByteBuffer.allocate(8).putLong(Request.this.requestId).array());
                    } catch (JSONException e) {
                        throw new HuaweiPacket.SerializeException("HiChain Step 4 JSON exception", e);
                    }
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void createJson(int messageId) throws HuaweiPacket.SerializeException {
                if (this.operationCode == 2) {
                    messageId |= 16;
                }
                try {
                    this.version.put("minVersion", "1.0.0").put("currentVersion", "2.0.16");
                    this.jsonPayload.put(ChangeLog.ReleaseTag.ATTRIBUTE_VERSION, this.version);
                    this.value.put("authForm", 0).put("payload", this.jsonPayload).put("groupAndModuleVersion", "2.0.1").put(GB.DISPLAY_MESSAGE_MESSAGE, messageId);
                    if (this.operationCode == 1) {
                        this.value.put("requestId", Long.toString(this.requestId)).put(CatimaContentProvider.LoyaltyCardDbIdsGroups.groupID, this.groupId).put("groupName", "health_group_name").put("groupOp", 2).put("groupType", 256).put("peerDeviceId", new String(this.selfAuthId, StandardCharsets.UTF_8)).put("connDeviceId", new String(this.selfAuthId, StandardCharsets.UTF_8)).put("appId", "com.huawei.health").put("ownerName", "");
                    }
                } catch (JSONException e) {
                    throw new HuaweiPacket.SerializeException("Create json Exception", e);
                }
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public int errorCode;
            public JSONObject jsonPayload;
            public byte step;
            public Step1Data step1Data;
            public Step2Data step2Data;
            public Step3Data step3Data;
            public Step4Data step4Data;
            public byte type;
            public JSONObject value;

            /* loaded from: classes17.dex */
            public static class Step1Data {
                public byte[] isoSalt;
                public byte[] peerAuthId;
                public int peerUserType;
                public byte[] token;

                public Step1Data(JSONObject payload) throws JSONException {
                    this.isoSalt = GB.hexStringToByteArray(payload.getString("isoSalt"));
                    this.peerAuthId = GB.hexStringToByteArray(payload.getString("peerAuthId"));
                    this.peerUserType = payload.getInt("peerUserType");
                    this.token = GB.hexStringToByteArray(payload.getString("token"));
                }

                public String toString() {
                    return "Step1Data{isoSalt=" + StringUtils.bytesToHex(this.isoSalt) + ", peerAuthId=" + StringUtils.bytesToHex(this.peerAuthId) + ", peerUserType=" + this.peerUserType + ", token=" + StringUtils.bytesToHex(this.token) + CoreConstants.CURLY_RIGHT;
                }
            }

            /* loaded from: classes17.dex */
            public static class Step2Data {
                public byte[] returnCodeMac;

                public Step2Data(JSONObject payload) throws JSONException {
                    this.returnCodeMac = GB.hexStringToByteArray(payload.getString("returnCodeMac"));
                }

                public String toString() {
                    return "Step2Data{returnCodeMac=" + StringUtils.bytesToHex(this.returnCodeMac) + CoreConstants.CURLY_RIGHT;
                }
            }

            /* loaded from: classes17.dex */
            public static class Step3Data {
                public byte[] encAuthToken;
                public byte[] nonce;

                public Step3Data(JSONObject payload) throws JSONException {
                    this.nonce = GB.hexStringToByteArray(payload.getString("nonce"));
                    this.encAuthToken = GB.hexStringToByteArray(payload.getString("encAuthToken"));
                }

                public String toString() {
                    return "Step3Data{nonce=" + StringUtils.bytesToHex(this.nonce) + ", encAuthToken=" + StringUtils.bytesToHex(this.encAuthToken) + CoreConstants.CURLY_RIGHT;
                }
            }

            /* loaded from: classes17.dex */
            public static class Step4Data {
                public String data;

                public Step4Data(HuaweiTLV tlv) throws HuaweiPacket.ParseException {
                    if (tlv.contains(1)) {
                        this.data = tlv.getString(1);
                    }
                }

                public String toString() {
                    return "Step4Data{data='" + this.data + CoreConstants.SINGLE_QUOTE_CHAR + CoreConstants.CURLY_RIGHT;
                }
            }

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.errorCode = 0;
                this.serviceId = (byte) 1;
                this.commandId = (byte) 40;
                this.isEncrypted = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.type = this.tlv.getByte(4).byteValue();
                if (this.type == 0) {
                    try {
                        this.value = new JSONObject(this.tlv.getString(1));
                        this.jsonPayload = this.value.getJSONObject("payload");
                        if (this.jsonPayload.has("isoSalt")) {
                            this.step = (byte) 1;
                            this.step1Data = new Step1Data(this.jsonPayload);
                        } else if (this.jsonPayload.has("returnCodeMac")) {
                            this.step = (byte) 2;
                            this.step2Data = new Step2Data(this.jsonPayload);
                        } else if (this.jsonPayload.has("encAuthToken")) {
                            this.step = (byte) 3;
                            this.step3Data = new Step3Data(this.jsonPayload);
                        }
                        if (this.jsonPayload.has("errorCode")) {
                            this.errorCode = this.jsonPayload.getInt("errorCode");
                            return;
                        }
                        return;
                    } catch (JSONException e) {
                        throw new HuaweiPacket.JsonException("", e);
                    }
                }
                this.step = (byte) 4;
                this.step4Data = new Step4Data(this.tlv);
            }
        }

        /* loaded from: classes17.dex */
        public static class OutgoingRequest extends HuaweiPacket {
            public String groupId;
            public JSONObject jsonPayload;
            public long requestId;
            public byte[] selfAuthId;
            public int step;
            public Step1Data step1Data;
            public Step2Data step2Data;
            public Step3Data step3Data;
            public Step4Data step4Data;
            public JSONObject value;

            /* loaded from: classes17.dex */
            public static class Step1Data {
                public byte[] isoSalt;
                public byte[] peerAuthId;
                public int peerUserType;
                public byte[] seed;
                String serviceType;

                public Step1Data(JSONObject payload) throws JSONException {
                    this.isoSalt = GB.hexStringToByteArray(payload.getString("isoSalt"));
                    this.peerAuthId = GB.hexStringToByteArray(payload.getString("peerAuthId"));
                    this.seed = GB.hexStringToByteArray(payload.getString("seed"));
                    this.peerUserType = payload.getInt("peerUserType");
                    if (payload.has("serviceType")) {
                        this.serviceType = payload.getString("serviceType");
                    }
                }

                public String toString() {
                    return "Step1Data{isoSalt=" + StringUtils.bytesToHex(this.isoSalt) + ", peerAuthId=" + StringUtils.bytesToHex(this.peerAuthId) + ", seed=" + StringUtils.bytesToHex(this.seed) + ", peerUserType=" + this.peerUserType + ", serviceType='" + this.serviceType + CoreConstants.SINGLE_QUOTE_CHAR + CoreConstants.CURLY_RIGHT;
                }
            }

            /* loaded from: classes17.dex */
            public static class Step2Data {
                public boolean isDeviceLevel;
                public byte[] peerAuthId;
                public byte[] token;

                public Step2Data(JSONObject payload) throws JSONException {
                    this.isDeviceLevel = false;
                    this.peerAuthId = GB.hexStringToByteArray(payload.getString("peerAuthId"));
                    this.token = GB.hexStringToByteArray(payload.getString("token"));
                    if (payload.has("isDeviceLevel")) {
                        this.isDeviceLevel = payload.getBoolean("isDeviceLevel");
                    }
                }

                public String toString() {
                    return "Step2Data{peerAuthId=" + StringUtils.bytesToHex(this.peerAuthId) + ", token=" + StringUtils.bytesToHex(this.token) + ", isDeviceLevel=" + this.isDeviceLevel + CoreConstants.CURLY_RIGHT;
                }
            }

            /* loaded from: classes17.dex */
            public static class Step3Data {
                public byte[] encData;
                public byte[] nonce;

                public Step3Data(JSONObject payload) throws JSONException {
                    this.nonce = GB.hexStringToByteArray(payload.getString("nonce"));
                    this.encData = GB.hexStringToByteArray(payload.getString("encData"));
                }

                public String toString() {
                    return "Step3Data{nonce=" + StringUtils.bytesToHex(this.nonce) + ", encData=" + StringUtils.bytesToHex(this.encData) + CoreConstants.CURLY_RIGHT;
                }
            }

            /* loaded from: classes17.dex */
            public static class Step4Data {
                public byte[] encResult;
                public byte[] nonce;

                public Step4Data(JSONObject payload) throws JSONException {
                    this.nonce = GB.hexStringToByteArray(payload.getString("nonce"));
                    this.encResult = GB.hexStringToByteArray(payload.getString("encResult"));
                }

                public String toString() {
                    return "Step4Data{nonce=" + StringUtils.bytesToHex(this.nonce) + ", encResult=" + StringUtils.bytesToHex(this.encResult) + CoreConstants.CURLY_RIGHT;
                }
            }

            public OutgoingRequest(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.jsonPayload = null;
                this.value = null;
                this.complete = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                try {
                    this.value = new JSONObject(this.tlv.getString(1));
                    this.jsonPayload = this.value.getJSONObject("payload");
                    if (this.jsonPayload.has("isoSalt")) {
                        this.step = 1;
                        this.step1Data = new Step1Data(this.jsonPayload);
                    } else if (this.jsonPayload.has("token")) {
                        this.step = 2;
                        this.step2Data = new Step2Data(this.jsonPayload);
                    } else if (this.jsonPayload.has("encData")) {
                        this.step = 3;
                        this.step3Data = new Step3Data(this.jsonPayload);
                    } else if (this.jsonPayload.has("encResult")) {
                        this.step = 4;
                        this.step4Data = new Step4Data(this.jsonPayload);
                    }
                    if (this.tlv.contains(3)) {
                        this.requestId = ByteBuffer.wrap(this.tlv.getBytes(3)).getLong();
                    }
                } catch (JSONException e) {
                    throw new HuaweiPacket.JsonException("Cannot parse JSON", e);
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class PinCode {

        /* renamed from: id, reason: collision with root package name */
        public static final int f70id = 44;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 44;
                this.tlv = new HuaweiTLV().put(1);
                this.complete = true;
                this.isEncrypted = false;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte[] pinCode;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 44;
                this.isEncrypted = false;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                byte[] message = this.tlv.getBytes(1);
                byte[] iv = this.tlv.getBytes(2);
                HuaweiCrypto huaweiCrypto = new HuaweiCrypto(this.paramsProvider.getAuthVersion(), this.paramsProvider.getAuthAlgo(), this.paramsProvider.getDeviceSupportType(), this.paramsProvider.getAuthMode());
                try {
                    this.pinCode = huaweiCrypto.decryptPinCode(this.paramsProvider.getEncryptMethod(), message, iv);
                } catch (HuaweiCrypto.CryptoException e) {
                    throw new HuaweiPacket.CryptoException("Could not decrypt pinCode", e);
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class AcceptAgreement {

        /* renamed from: id, reason: collision with root package name */
        public static final int f51id = 48;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 48;
                int timestamp = (int) (System.currentTimeMillis() / 1000);
                HuaweiTLV software = new HuaweiTLV().put(3, "software_update_service_statement").put(4, 1).put(5, "20230508-20230508-0-0").put(6, timestamp);
                HuaweiTLV device_information = new HuaweiTLV().put(3, "device_information_management").put(4, 1).put(5, "20230508-20230508-0-0").put(6, timestamp);
                HuaweiTLV user_license = new HuaweiTLV().put(3, "user_license_agreement").put(4, 1).put(5, "20230508-20230508-0-0").put(6, timestamp);
                HuaweiTLV tlvList = new HuaweiTLV().put(130, software).put(130, device_information).put(130, user_license);
                this.tlv = new HuaweiTLV().put(129, tlvList);
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class SettingRelated {

        /* renamed from: id, reason: collision with root package name */
        public static final int f74id = 49;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 49;
                this.tlv = new HuaweiTLV().put(1).put(2).put(3).put(4).put(5).put(6);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public boolean gpsNewSync;
            public boolean truSleepNewSync;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.truSleepNewSync = false;
                this.gpsNewSync = false;
                this.serviceId = (byte) 1;
                this.commandId = (byte) 49;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(2)) {
                    byte value = this.tlv.getByte(2).byteValue();
                    this.truSleepNewSync = (value & 2) != 0;
                    this.gpsNewSync = (value & 8) != 0;
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class TimeZoneIdRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f78id = 50;

        public TimeZoneIdRequest(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.serviceId = (byte) 1;
            this.commandId = (byte) 50;
            ByteBuffer timeAndZoneId = ByteBuffer.wrap(HuaweiUtil.getTimeAndZoneId(Calendar.getInstance()));
            this.tlv = new HuaweiTLV().put(1, timeAndZoneId.getInt()).put(2, timeAndZoneId.getShort());
            byte[] zoneId = new byte[timeAndZoneId.remaining()];
            timeAndZoneId.get(zoneId, 0, timeAndZoneId.remaining());
            this.tlv.put(3, zoneId);
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class SecurityNegotiation {

        /* renamed from: id, reason: collision with root package name */
        public static final int f72id = 51;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider, byte authMode, byte[] deviceUUID, String phoneModel) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = HPlusConstants.DATA_STATS;
                this.tlv = new HuaweiTLV().put(1, authMode);
                if (authMode == 2 || authMode == 4) {
                    this.tlv.put(2, (byte) 1);
                }
                this.tlv.put(5, deviceUUID).put(3, (byte) 1).put(4, (byte) 0);
                if (authMode == 4) {
                    this.tlv.put(6).put(7, phoneModel);
                }
                if (paramsProvider.getEncryptMethod() == 1) {
                    this.tlv.put(13, (byte) 1);
                }
                this.complete = true;
                this.isEncrypted = false;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public int authType;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = HPlusConstants.DATA_STATS;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.authType = -1;
                int pw = -1;
                if (this.tlv.contains(1)) {
                    if (this.tlv.getByte(1).byteValue() == 1) {
                        this.authType = 100000;
                    }
                    if (this.tlv.getByte(1).byteValue() == 4) {
                        pw = 4;
                    }
                }
                if (this.tlv.contains(2)) {
                    this.authType = this.tlv.getByte(2).byteValue();
                    if (pw != -1) {
                        this.authType ^= pw;
                    }
                }
                if (this.tlv.contains(127)) {
                    this.authType = this.tlv.getByte(127).byteValue();
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class ConnectStatusRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final int f58id = 53;

        public ConnectStatusRequest(HuaweiPacket.ParamsProvider paramsProvider) {
            super(paramsProvider);
            this.serviceId = (byte) 1;
            this.commandId = HPlusConstants.CMD_SET_ALLDAY_HRM;
            this.tlv = new HuaweiTLV().put(1, (byte) 1);
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class ExpandCapability {

        /* renamed from: id, reason: collision with root package name */
        public static final int f64id = 55;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 55;
                this.tlv = new HuaweiTLV().put(1);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte[] expandCapabilities;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 55;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.expandCapabilities = this.tlv.getBytes(1);
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class WearStatus {

        /* renamed from: id, reason: collision with root package name */
        public static final int f80id = 61;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 61;
                this.tlv = new HuaweiTLV().put(1);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 1;
                this.commandId = (byte) 61;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class SetUpDeviceStatusRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final int f73id = 62;

        public SetUpDeviceStatusRequest(HuaweiPacket.ParamsProvider paramsProvider, int relationShip, String deviceName) {
            super(paramsProvider);
            this.serviceId = (byte) 1;
            this.commandId = (byte) 62;
            this.tlv = new HuaweiTLV().put(1, (byte) relationShip).put(2, deviceName).put(3, (byte) 0);
            this.complete = true;
        }
    }
}

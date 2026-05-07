package id.icapps.savera.devices.huawei;

import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.huawei.HuaweiCrypto;
import id.icapps.savera.devices.huawei.packets.AccountRelated;
import id.icapps.savera.devices.huawei.packets.Alarms;
import id.icapps.savera.devices.huawei.packets.App;
import id.icapps.savera.devices.huawei.packets.Calls;
import id.icapps.savera.devices.huawei.packets.CameraRemote;
import id.icapps.savera.devices.huawei.packets.Contacts;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.devices.huawei.packets.Ephemeris;
import id.icapps.savera.devices.huawei.packets.EphemerisFileUpload;
import id.icapps.savera.devices.huawei.packets.FileDownloadService0A;
import id.icapps.savera.devices.huawei.packets.FileDownloadService2C;
import id.icapps.savera.devices.huawei.packets.FileUpload;
import id.icapps.savera.devices.huawei.packets.FindPhone;
import id.icapps.savera.devices.huawei.packets.FitnessData;
import id.icapps.savera.devices.huawei.packets.GpsAndTime;
import id.icapps.savera.devices.huawei.packets.MusicControl;
import id.icapps.savera.devices.huawei.packets.Notifications;
import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.devices.huawei.packets.Watchface;
import id.icapps.savera.devices.huawei.packets.Weather;
import id.icapps.savera.devices.huawei.packets.Workout;
import id.icapps.savera.util.CheckSums;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes15.dex */
public class HuaweiPacket {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiPacket.class);
    protected static final int PACKET_MINIMAL_SIZE = 3;
    protected ParamsProvider paramsProvider;
    public byte serviceId = 0;
    public byte commandId = 0;
    protected HuaweiTLV tlv = null;
    private byte[] partialPacket = null;
    protected byte[] payload = null;
    public boolean complete = false;
    protected boolean isEncrypted = true;
    protected boolean isSliced = true;
    private int left = 0;

    /* loaded from: classes15.dex */
    public static class ParamsProvider {
        protected byte authAlgo;
        protected byte authMode;
        protected byte authVersion;
        protected byte deviceSupportType;
        protected byte encryptMethod;
        protected byte[] firstKey;
        protected byte interval;
        protected byte[] secretKey;
        protected int slicesize = 244;
        protected boolean transactionsCrypted = true;
        protected int mtu = 65535;
        protected long encryptionCounter = 0;
        protected byte[] pinCode = null;

        public void setAuthVersion(byte authVersion) {
            this.authVersion = authVersion;
        }

        public byte getAuthVersion() {
            return this.authVersion;
        }

        public void setDeviceSupportType(byte deviceSupportType) {
            this.deviceSupportType = deviceSupportType;
        }

        public byte getDeviceSupportType() {
            return this.deviceSupportType;
        }

        public void setSecretKey(byte[] secretKey) {
            this.secretKey = secretKey;
        }

        public byte[] getSecretKey() {
            return this.secretKey;
        }

        public void setTransactionsCrypted(boolean transactionsCrypted) {
            this.transactionsCrypted = transactionsCrypted;
        }

        public boolean areTransactionsCrypted() {
            return this.transactionsCrypted;
        }

        public void setMtu(int mtu) {
            this.mtu = mtu;
        }

        public int getMtu() {
            return this.mtu;
        }

        public void setSliceSize(int sliceSize) {
            this.slicesize = sliceSize;
        }

        public int getSliceSize() {
            return this.slicesize;
        }

        public void setPinCode(byte[] pinCode) {
            this.pinCode = pinCode;
        }

        public byte[] getPinCode() {
            return this.pinCode;
        }

        public void setInterval(byte interval) {
            this.interval = interval;
        }

        public byte getInterval() {
            return this.interval;
        }

        public byte getAuthMode() {
            return this.authMode;
        }

        public void setAuthMode(byte authMode) {
            this.authMode = authMode;
        }

        public byte[] getIv() {
            if (this.deviceSupportType == 4) {
                byte[] iv = HuaweiCrypto.generateNonce();
                return iv;
            }
            ByteBuffer ivCounter = HuaweiCrypto.initializationVector(this.encryptionCounter);
            byte[] iv2 = ivCounter.array();
            this.encryptionCounter = ivCounter.getInt(12) & 4294967295L;
            return iv2;
        }

        public void setEncryptionCounter(long counter) {
            this.encryptionCounter = counter;
        }

        public void setAuthAlgo(byte authAlgo) {
            this.authAlgo = authAlgo;
        }

        public byte getAuthAlgo() {
            return this.authAlgo;
        }

        public void setEncryptMethod(byte encryptMethod) {
            this.encryptMethod = encryptMethod;
        }

        public byte getEncryptMethod() {
            return this.encryptMethod;
        }

        public void setFirstKey(byte[] firstKey) {
            this.firstKey = firstKey;
        }

        public byte[] getFirstKey() {
            return this.firstKey;
        }
    }

    /* loaded from: classes15.dex */
    public static abstract class ParseException extends Exception {
        ParseException(String message) {
            super(message);
        }

        ParseException(String message, Exception e) {
            super(message, e);
        }
    }

    /* loaded from: classes15.dex */
    public static class LengthMismatchException extends ParseException {
        public LengthMismatchException(String message) {
            super(message);
        }
    }

    /* loaded from: classes15.dex */
    public static class MagicMismatchException extends ParseException {
        MagicMismatchException(String message) {
            super(message);
        }
    }

    /* loaded from: classes15.dex */
    public static class ChecksumIncorrectException extends ParseException {
        ChecksumIncorrectException(String message) {
            super(message);
        }
    }

    /* loaded from: classes15.dex */
    public static class MissingTagException extends ParseException {
        public MissingTagException(int tag) {
            super("Missing tag: " + Integer.toHexString(tag));
        }
    }

    /* loaded from: classes15.dex */
    public static class CryptoException extends ParseException {
        public CryptoException(String message, Exception e) {
            super(message, e);
        }
    }

    /* loaded from: classes15.dex */
    public static class JsonException extends ParseException {
        public JsonException(String message, Exception e) {
            super(message, e);
        }
    }

    /* loaded from: classes15.dex */
    public static class SupportedCommandsListException extends ParseException {
        public SupportedCommandsListException(String message) {
            super(message);
        }
    }

    /* loaded from: classes15.dex */
    public static class SerializeException extends Exception {
        public SerializeException(String message) {
            super(message);
        }

        public SerializeException(String message, Exception e) {
            super(message, e);
        }
    }

    public HuaweiPacket(ParamsProvider paramsProvider) {
        this.paramsProvider = paramsProvider;
    }

    public boolean attemptDecrypt() throws ParseException {
        if (this.paramsProvider == null || this.paramsProvider.getSecretKey() == null || this.tlv == null) {
            return false;
        }
        if (this.tlv.contains(124) && this.tlv.getBoolean(124).booleanValue()) {
            try {
                this.tlv.decrypt(this.paramsProvider);
                return true;
            } catch (HuaweiCrypto.CryptoException e) {
                throw new CryptoException("Decrypt exception", e);
            }
        }
        if (this.isEncrypted) {
            this.paramsProvider.areTransactionsCrypted();
        }
        return false;
    }

    protected HuaweiPacket fromPacket(HuaweiPacket packet) throws ParseException {
        this.paramsProvider = packet.paramsProvider;
        this.serviceId = packet.serviceId;
        this.commandId = packet.commandId;
        this.tlv = packet.tlv;
        this.partialPacket = packet.partialPacket;
        this.payload = packet.payload;
        this.complete = packet.complete;
        this.left = packet.left;
        if (packet.isEncrypted) {
            this.isEncrypted = true;
        } else {
            this.isEncrypted = attemptDecrypt();
        }
        return this;
    }

    public void parseTlv() throws ParseException {
    }

    public int getLeft() {
        return this.left;
    }

    private void parseData(byte[] data) throws ParseException {
        byte[] data2 = data;
        this.left = 0;
        if (this.partialPacket != null) {
            int newCapacity = this.partialPacket.length + data2.length;
            data2 = ByteBuffer.allocate(newCapacity).put(this.partialPacket).put(data2).array();
        }
        ByteBuffer buffer = ByteBuffer.wrap(data2);
        if (buffer.capacity() < 1) {
            throw new LengthMismatchException("Packet length mismatch : " + buffer.capacity() + " < 1");
        }
        byte magic = buffer.get();
        if (magic != 90) {
            throw new MagicMismatchException("Magic mismatch : " + Integer.toHexString(magic) + " != 0x5A");
        }
        if (buffer.capacity() < 3) {
            this.partialPacket = data2;
            return;
        }
        short expectedSize = buffer.getShort();
        if (expectedSize < 0) {
            throw new LengthMismatchException("Expected length mismatch : " + ((int) expectedSize));
        }
        if (expectedSize + 2 <= buffer.remaining()) {
            this.partialPacket = null;
            int addLen = 1;
            int isSliced = buffer.get();
            if (isSliced == 1 || isSliced == 2 || isSliced == 3) {
                buffer.get();
                addLen = 1 + 1;
            }
            byte[] newPayload = new byte[expectedSize - addLen];
            buffer.get(newPayload, 0, expectedSize - addLen);
            short expectedChecksum = buffer.getShort();
            this.left = buffer.remaining();
            buffer.rewind();
            byte[] dataNoCRC = new byte[expectedSize + 3];
            buffer.get(dataNoCRC, 0, expectedSize + 3);
            short actualChecksum = (short) CheckSums.getCRC16(dataNoCRC, 0);
            if (actualChecksum != expectedChecksum) {
                throw new ChecksumIncorrectException("Checksum mismatch : " + String.valueOf((int) actualChecksum) + " != " + String.valueOf((int) expectedChecksum));
            }
            if (isSliced == 1 || isSliced == 2 || isSliced == 3) {
                if (this.payload != null) {
                    int newCapacity2 = this.payload.length + newPayload.length;
                    newPayload = ByteBuffer.allocate(newCapacity2).put(this.payload).put(newPayload).array();
                }
                if (isSliced != 3) {
                    this.payload = newPayload;
                    return;
                }
            }
            this.serviceId = newPayload[0];
            this.commandId = newPayload[1];
            this.complete = true;
            if ((this.serviceId != 10 || this.commandId != 5) && ((this.serviceId != 40 || this.commandId != 6) && ((this.serviceId != 44 || this.commandId != 5) && (this.serviceId != 28 || this.commandId != 5)))) {
                this.tlv = new HuaweiTLV();
                this.tlv.parse(newPayload, 2, newPayload.length - 2);
                return;
            } else {
                this.payload = newPayload;
                return;
            }
        }
        this.partialPacket = data2;
    }

    public HuaweiPacket parse(byte[] data) throws ParseException {
        this.isEncrypted = false;
        parseData(data);
        if (!this.complete) {
            return this;
        }
        switch (this.serviceId) {
            case 1:
                switch (this.commandId) {
                    case 1:
                        return new DeviceConfig.LinkParams.Response(this.paramsProvider).fromPacket(this);
                    case 2:
                        return new DeviceConfig.SupportedServices.Response(this.paramsProvider).fromPacket(this);
                    case 3:
                        return new DeviceConfig.SupportedCommands.Response(this.paramsProvider).fromPacket(this);
                    case 5:
                        return new DeviceConfig.TimeRequest.Response(this.paramsProvider).fromPacket(this);
                    case 7:
                        return new DeviceConfig.ProductInfo.Response(this.paramsProvider).fromPacket(this);
                    case 8:
                        return new DeviceConfig.BatteryLevel.Response(this.paramsProvider).fromPacket(this);
                    case 15:
                        return new DeviceConfig.BondParams.Response(this.paramsProvider).fromPacket(this);
                    case 16:
                        return new DeviceConfig.PhoneInfo.Response(this.paramsProvider).fromPacket(this);
                    case 18:
                        return new DeviceConfig.ActivityType.Response(this.paramsProvider).fromPacket(this);
                    case 19:
                        return new DeviceConfig.Auth.Response(this.paramsProvider).fromPacket(this);
                    case 22:
                        return new DeviceConfig.DeviceStatus.Response(this.paramsProvider).fromPacket(this);
                    case 29:
                        return new DeviceConfig.DndLiftWristType.Response(this.paramsProvider).fromPacket(this);
                    case 40:
                        return new DeviceConfig.HiChain.Response(this.paramsProvider).fromPacket(this);
                    case 41:
                        return new CameraRemote.CameraRemoteStatus.Response(this.paramsProvider).fromPacket(this);
                    case 44:
                        return new DeviceConfig.PinCode.Response(this.paramsProvider).fromPacket(this);
                    case 49:
                        return new DeviceConfig.SettingRelated.Response(this.paramsProvider).fromPacket(this);
                    case 51:
                        return new DeviceConfig.SecurityNegotiation.Response(this.paramsProvider).fromPacket(this);
                    case 55:
                        return new DeviceConfig.ExpandCapability.Response(this.paramsProvider).fromPacket(this);
                    case 61:
                        return new DeviceConfig.WearStatus.Response(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 2:
                switch (this.commandId) {
                    case 2:
                        return new Notifications.NotificationConstraints.Response(this.paramsProvider).fromPacket(this);
                    case 5:
                        return new Notifications.NotificationCapabilities.Response(this.paramsProvider).fromPacket(this);
                    default:
                        return this;
                }
            case 3:
                switch (this.commandId) {
                    case 1:
                        return new Contacts.ContactsSet.Response(this.paramsProvider).fromPacket(this);
                    case 2:
                        return new Contacts.ContactsCount.Response(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 4:
                if (this.commandId == 1) {
                    return new Calls.AnswerCallResponse(this.paramsProvider).fromPacket(this);
                }
                this.isEncrypted = attemptDecrypt();
                return this;
            case 7:
                switch (this.commandId) {
                    case 3:
                        return new FitnessData.FitnessTotals.Response(this.paramsProvider).fromPacket(this);
                    case 10:
                        return new FitnessData.MessageCount.Response(this.paramsProvider).fromPacket(this);
                    case 11:
                        return new FitnessData.MessageData.StepResponse(this.paramsProvider).fromPacket(this);
                    case 12:
                        return new FitnessData.MessageCount.Response(this.paramsProvider).fromPacket(this);
                    case 13:
                        return new FitnessData.MessageData.SleepResponse(this.paramsProvider).fromPacket(this);
                    case 40:
                        return new FitnessData.RunPaceConfig.Response(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 8:
                switch (this.commandId) {
                    case 3:
                        return new Alarms.EventAlarmsList.Response(this.paramsProvider).fromPacket(this);
                    case 4:
                        return new Alarms.SmartAlarmList.Response(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 10:
                switch (this.commandId) {
                    case 1:
                        return new FileDownloadService0A.FileDownloadInit.Response(this.paramsProvider).fromPacket(this);
                    case 2:
                        return new FileDownloadService0A.FileParameters.Response(this.paramsProvider).fromPacket(this);
                    case 3:
                        return new FileDownloadService0A.FileInfo.Response(this.paramsProvider).fromPacket(this);
                    case 4:
                        return new FileDownloadService0A.RequestBlock.Response(this.paramsProvider).fromPacket(this);
                    case 5:
                        return new FileDownloadService0A.BlockResponse(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 11:
                if (this.commandId == 1) {
                    return new FindPhone.Response(this.paramsProvider).fromPacket(this);
                }
                this.isEncrypted = attemptDecrypt();
                return this;
            case 15:
                switch (this.commandId) {
                    case 2:
                        return new Weather.WeatherSupport.Response(this.paramsProvider).fromPacket(this);
                    case 6:
                        return new Weather.WeatherExtendedSupport.Response(this.paramsProvider).fromPacket(this);
                    case 9:
                        return new Weather.WeatherStart.Response(this.paramsProvider).fromPacket(this);
                    case 10:
                        return new Weather.WeatherSunMoonSupport.Response(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 23:
                switch (this.commandId) {
                    case 7:
                        return new Workout.WorkoutCount.Response(this.paramsProvider).fromPacket(this);
                    case 8:
                        return new Workout.WorkoutTotals.Response(this.paramsProvider).fromPacket(this);
                    case 9:
                    case 11:
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                    case 10:
                        return new Workout.WorkoutData.Response(this.paramsProvider).fromPacket(this);
                    case 12:
                        return new Workout.WorkoutPace.Response(this.paramsProvider).fromPacket(this);
                }
            case 24:
                switch (this.commandId) {
                    case 1:
                        return new GpsAndTime.GpsParameters.Response(this.paramsProvider).fromPacket(this);
                    case 2:
                        return new GpsAndTime.GpsStatus.Response(this.paramsProvider).fromPacket(this);
                    case 3:
                        return new GpsAndTime.GpsData.Response(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 26:
                switch (this.commandId) {
                    case 1:
                        return new AccountRelated.SendAccountToDevice.Response(this.paramsProvider).fromPacket(this);
                    case 5:
                        return new AccountRelated.SendExtendedAccountToDevice.Response(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 28:
                switch (this.commandId) {
                    case 1:
                        return new EphemerisFileUpload.FileList.FileListIncomingRequest(this.paramsProvider).fromPacket(this);
                    case 2:
                        return new EphemerisFileUpload.FileConsult.FileConsultIncomingRequest(this.paramsProvider).fromPacket(this);
                    case 3:
                        return new EphemerisFileUpload.QuerySingleFileInfo.QuerySingleFileInfoIncomingRequest(this.paramsProvider).fromPacket(this);
                    case 4:
                        return new EphemerisFileUpload.DataRequest.DataRequestIncomingRequest(this.paramsProvider).fromPacket(this);
                    case 5:
                        return new EphemerisFileUpload.UploadData.UploadDataResponse(this.paramsProvider).fromPacket(this);
                    case 6:
                        return new EphemerisFileUpload.UploadDone.UploadDoneIncomingRequest(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 31:
                switch (this.commandId) {
                    case 1:
                        return new Ephemeris.OperatorData.OperatorIncomingRequest(this.paramsProvider).fromPacket(this);
                    case 2:
                        return new Ephemeris.ParameterConsult.Response(this.paramsProvider).fromPacket(this);
                    case 3:
                        return new Ephemeris.FileStatus.Response(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 37:
                switch (this.commandId) {
                    case 1:
                        return new MusicControl.MusicStatusResponse(this.paramsProvider).fromPacket(this);
                    case 2:
                        return new MusicControl.MusicInfo.Response(this.paramsProvider).fromPacket(this);
                    case 3:
                        return new MusicControl.Control.Response(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 39:
                switch (this.commandId) {
                    case 1:
                        return new Watchface.WatchfaceParams.Response(this.paramsProvider).fromPacket(this);
                    case 2:
                        return new Watchface.DeviceWatchInfo.Response(this.paramsProvider).fromPacket(this);
                    case 3:
                    case 4:
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                    case 5:
                        return new Watchface.WatchfaceConfirm.Response(this.paramsProvider).fromPacket(this);
                    case 6:
                        return new Watchface.WatchfaceNameInfo.Response(this.paramsProvider).fromPacket(this);
                }
            case 40:
                switch (this.commandId) {
                    case 2:
                        return new FileUpload.FileInfoSend.Response(this.paramsProvider).fromPacket(this);
                    case 3:
                        return new FileUpload.FileHashSend.Response(this.paramsProvider).fromPacket(this);
                    case 4:
                        return new FileUpload.FileUploadConsultAck.Response(this.paramsProvider).fromPacket(this);
                    case 5:
                        return new FileUpload.FileNextChunkParams(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 42:
                switch (this.commandId) {
                    case 3:
                        return new App.AppNames.Response(this.paramsProvider).fromPacket(this);
                    case 6:
                        return new App.AppInfoParams.Response(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            case 44:
                switch (this.commandId) {
                    case 1:
                        return new FileDownloadService2C.FileDownloadInit.Response(this.paramsProvider).fromPacket(this);
                    case 2:
                    case 4:
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                    case 3:
                        return new FileDownloadService2C.FileInfo.Response(this.paramsProvider).fromPacket(this);
                    case 5:
                        return new FileDownloadService2C.BlockResponse(this.paramsProvider).fromPacket(this);
                }
            case 52:
                switch (this.commandId) {
                    case 1:
                        return new P2P.P2PCommand.Response(this.paramsProvider).fromPacket(this);
                    default:
                        this.isEncrypted = attemptDecrypt();
                        return this;
                }
            default:
                this.isEncrypted = attemptDecrypt();
                return this;
        }
    }

    public HuaweiPacket parseOutgoing(byte[] data) throws ParseException {
        this.isEncrypted = false;
        parseData(data);
        if (!this.complete) {
            return this;
        }
        switch (this.serviceId) {
            case 1:
                switch (this.commandId) {
                    case 2:
                        return new DeviceConfig.SupportedServices.OutgoingRequest(this.paramsProvider).fromPacket(this);
                    case 4:
                        return new DeviceConfig.DateFormat.OutgoingRequest(this.paramsProvider).fromPacket(this);
                    case 14:
                        return new DeviceConfig.Bond.OutgoingRequest(this.paramsProvider).fromPacket(this);
                    case 19:
                        return new DeviceConfig.Auth.OutgoingRequest(this.paramsProvider).fromPacket(this);
                    case 40:
                        return new DeviceConfig.HiChain.OutgoingRequest(this.paramsProvider).fromPacket(this);
                    default:
                        return this;
                }
            case 15:
                switch (this.commandId) {
                    case 8:
                        return new Weather.WeatherForecastData.OutgoingRequest(this.paramsProvider).fromPacket(this);
                    default:
                        return this;
                }
            default:
                return this;
        }
    }

    private List<byte[]> serializeSliced(byte[] serializedTLV) {
        int headerLength;
        int maxBodySize;
        HuaweiPacket huaweiPacket = this;
        List<byte[]> retv = new ArrayList<>();
        int headerLength2 = 5;
        int bodyHeaderLength = 2;
        int footerLength = 2;
        int maxBodySize2 = (huaweiPacket.paramsProvider.getSliceSize() - 5) - 2;
        int packetCount = (int) Math.ceil((serializedTLV.length + 2) / maxBodySize2);
        if (packetCount == 1) {
            return serializeUnsliced(serializedTLV);
        }
        ByteBuffer buffer = ByteBuffer.wrap(serializedTLV);
        byte slice = 1;
        byte flag = 0;
        int i = 0;
        while (i < packetCount) {
            int packetSize = (short) Math.min(huaweiPacket.paramsProvider.getSliceSize(), buffer.remaining() + headerLength2 + footerLength);
            ByteBuffer packet = ByteBuffer.allocate(packetSize);
            int i2 = (short) ((packetSize - headerLength2) - footerLength);
            int start = packet.position();
            int bodyHeaderLength2 = bodyHeaderLength;
            packet.put((byte) 90);
            packet.putShort((short) (packetSize - headerLength2));
            if (i == packetCount - 1) {
                slice = 3;
            }
            packet.put(slice);
            packet.put(flag);
            flag = (byte) (flag + 1);
            if (slice == 1) {
                packet.put(huaweiPacket.serviceId);
                packet.put(huaweiPacket.commandId);
                i2 = (short) (i2 - 2);
                slice = 2;
            }
            byte[] packetContent = new byte[i2];
            buffer.get(packetContent);
            packet.put(packetContent);
            int length = packet.position() - start;
            int footerLength2 = footerLength;
            if (length == packetSize - footerLength) {
                headerLength = headerLength2;
                maxBodySize = maxBodySize2;
            } else {
                headerLength = headerLength2;
                maxBodySize = maxBodySize2;
                LOG.error(String.format(GBApplication.getLanguage(), "Packet lengths don't match! %d != %d", Integer.valueOf(length), Integer.valueOf(packetSize + headerLength2)));
            }
            byte[] complete = new byte[length];
            packet.position(start);
            packet.get(complete, 0, length);
            int crc16 = CheckSums.getCRC16(complete, 0);
            packet.putShort((short) crc16);
            retv.add(packet.array());
            i++;
            huaweiPacket = this;
            bodyHeaderLength = bodyHeaderLength2;
            footerLength = footerLength2;
            maxBodySize2 = maxBodySize;
            headerLength2 = headerLength;
        }
        return retv;
    }

    private List<byte[]> serializeUnsliced(byte[] serializedTLV) {
        List<byte[]> retv = new ArrayList<>();
        int bodyLength = serializedTLV.length + 2;
        ByteBuffer buffer = ByteBuffer.allocate(4 + bodyLength);
        buffer.put((byte) 90);
        buffer.putShort((short) (bodyLength + 1));
        buffer.put((byte) 0);
        buffer.put(this.serviceId);
        buffer.put(this.commandId);
        buffer.put(serializedTLV);
        int crc16 = CheckSums.getCRC16(buffer.array(), 0);
        ByteBuffer finalBuffer = ByteBuffer.allocate(buffer.capacity() + 2);
        finalBuffer.put(buffer.array());
        finalBuffer.putShort((short) crc16);
        retv.add(finalBuffer.array());
        return retv;
    }

    public List<byte[]> serializeFileChunk(byte[] fileChunk, int uploadPosition, short unitSize, byte fileId, boolean isEncrypted) throws SerializeException {
        byte[] new_payload;
        HuaweiPacket huaweiPacket = this;
        short s = unitSize;
        List<byte[]> retv = new ArrayList<>();
        int sliceHeaderLength = 6;
        int packetCount = (int) Math.ceil(fileChunk.length / s);
        ByteBuffer buffer = ByteBuffer.wrap(fileChunk);
        int i = 0;
        int sliceStart = uploadPosition;
        while (i < packetCount) {
            int min = (short) Math.min((int) s, buffer.remaining());
            ByteBuffer payload = ByteBuffer.allocate(min + sliceHeaderLength);
            payload.put(fileId);
            payload.put((byte) i);
            payload.putInt(sliceStart);
            byte[] packetContent = new byte[min];
            buffer.get(packetContent);
            payload.put(packetContent);
            if (isEncrypted) {
                try {
                    HuaweiTLV encryptedTlv = HuaweiTLV.encryptRaw(huaweiPacket.paramsProvider, payload.array());
                    new_payload = encryptedTlv.serialize();
                } catch (HuaweiCrypto.CryptoException e) {
                    throw new SerializeException("Error to encrypt TLV");
                }
            } else {
                new_payload = payload.array();
            }
            if (new_payload == null) {
                throw new SerializeException("new payload is null");
            }
            short packetSize = (short) (new_payload.length + sliceHeaderLength + 2);
            int sliceHeaderLength2 = sliceHeaderLength;
            ByteBuffer packet = ByteBuffer.allocate(packetSize);
            int start = packet.position();
            int packetCount2 = packetCount;
            packet.put((byte) 90);
            packet.putShort((short) (packetSize - 5));
            packet.put((byte) 0);
            packet.put(huaweiPacket.serviceId);
            packet.put(huaweiPacket.commandId);
            packet.put(new_payload);
            int length = packet.position() - start;
            if (length != packetSize - 2) {
                throw new SerializeException(String.format(GBApplication.getLanguage(), "Packet lengths don't match! %d != %d", Integer.valueOf(length), Integer.valueOf(packetSize + 5)));
            }
            byte[] complete = new byte[length];
            packet.position(start);
            packet.get(complete, 0, length);
            int crc16 = CheckSums.getCRC16(complete, 0);
            packet.putShort((short) crc16);
            sliceStart += min;
            retv.add(packet.array());
            i++;
            huaweiPacket = this;
            s = unitSize;
            sliceHeaderLength = sliceHeaderLength2;
            packetCount = packetCount2;
        }
        return retv;
    }

    public List<byte[]> serializeFileChunk1c(byte[] fileChunk, short transferSize, int packetCount) throws SerializeException {
        HuaweiPacket huaweiPacket = this;
        List<byte[]> retv = new ArrayList<>();
        int bodyHeaderLength = 2;
        int footerLength = 2;
        int subHeaderLength = 1;
        ByteBuffer buffer = ByteBuffer.wrap(fileChunk);
        int i = 0;
        while (i < packetCount) {
            int min = (short) Math.min((int) transferSize, buffer.remaining());
            ByteBuffer payload = ByteBuffer.allocate(min + subHeaderLength);
            payload.put((byte) i);
            byte[] packetContent = new byte[min];
            buffer.get(packetContent);
            payload.put(packetContent);
            byte[] new_payload = payload.array();
            int bodyLength = new_payload.length + bodyHeaderLength;
            int packetSize = (short) (4 + bodyLength + footerLength);
            int bodyHeaderLength2 = bodyHeaderLength;
            ByteBuffer packet = ByteBuffer.allocate(packetSize);
            int subHeaderLength2 = subHeaderLength;
            int start = packet.position();
            ByteBuffer buffer2 = buffer;
            packet.put((byte) 90);
            packet.putShort((short) (bodyLength + 1));
            packet.put((byte) 0);
            packet.put(huaweiPacket.serviceId);
            packet.put(huaweiPacket.commandId);
            packet.put(new_payload);
            int length = packet.position() - start;
            if (length != packetSize - footerLength) {
                throw new SerializeException(String.format(GBApplication.getLanguage(), "Packet lengths don't match! %d != %d", Integer.valueOf(length), Integer.valueOf(packetSize + 4)));
            }
            byte[] complete = new byte[length];
            packet.position(start);
            int footerLength2 = footerLength;
            packet.get(complete, 0, length);
            int crc16 = CheckSums.getCRC16(complete, 0);
            packet.putShort((short) crc16);
            retv.add(packet.array());
            i++;
            huaweiPacket = this;
            bodyHeaderLength = bodyHeaderLength2;
            subHeaderLength = subHeaderLength2;
            buffer = buffer2;
            footerLength = footerLength2;
        }
        return retv;
    }

    public List<byte[]> serialize() throws CryptoException {
        HuaweiTLV serializableTlv;
        if (this.isEncrypted && this.paramsProvider.areTransactionsCrypted()) {
            try {
                serializableTlv = this.tlv.encrypt(this.paramsProvider);
            } catch (HuaweiCrypto.CryptoException e) {
                throw new CryptoException("Encrypt exception", e);
            }
        } else {
            serializableTlv = this.tlv;
        }
        byte[] serializedTLV = serializableTlv.serialize();
        if (this.isSliced) {
            List<byte[]> retv = serializeSliced(serializedTLV);
            return retv;
        }
        List<byte[]> retv2 = serializeUnsliced(serializedTLV);
        return retv2;
    }

    public HuaweiTLV getTlv() {
        return this.tlv;
    }

    public void setTlv(HuaweiTLV tlv) {
        this.tlv = tlv;
    }

    public void setEncryption(boolean b) {
        this.isEncrypted = b;
    }

    public void setSliced(boolean b) {
        this.isSliced = b;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        HuaweiPacket that = (HuaweiPacket) o;
        if (this.serviceId != that.serviceId || this.commandId != that.commandId || this.complete != that.complete || this.isEncrypted != that.isEncrypted) {
            return false;
        }
        return Objects.equals(this.tlv, that.tlv);
    }

    public String toString() {
        return "HuaweiPacket{paramsProvider=" + this.paramsProvider + ", serviceId=" + ((int) this.serviceId) + ", commandId=" + ((int) this.commandId) + ", tlv=" + this.tlv + ", partialPacket=" + Arrays.toString(this.partialPacket) + ", payload=" + Arrays.toString(this.payload) + ", complete=" + this.complete + ", isEncrypted=" + this.isEncrypted + ", isSliced=" + this.isSliced + CoreConstants.CURLY_RIGHT;
    }
}

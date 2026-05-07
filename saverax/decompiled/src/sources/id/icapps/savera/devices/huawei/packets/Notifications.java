package id.icapps.savera.devices.huawei.packets;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.HuaweiTLV;
import java.nio.ByteBuffer;

/* loaded from: classes17.dex */
public class Notifications {
    public static final byte[] defaultConstraints = {2, 15, 0, 2, 30, 0, 2, 30, 0, 2, 30};

    /* renamed from: id, reason: collision with root package name */
    public static final byte f145id = 2;

    /* loaded from: classes17.dex */
    public static class NotificationConstraintsType {
        public static final byte contentFormat = 0;
        public static final byte contentLength = 2;
        public static final byte contentSignFormat = 12;
        public static final byte contentSignLength = 14;
        public static final byte contentSignSupport = 10;
        public static final byte incomingNumberFormat = 18;
        public static final byte incomingNumberLength = 20;
        public static final byte incomingNumberSupport = 16;
        public static final byte yellowPagesFormat = 6;
        public static final byte yellowPagesLength = 8;
        public static final byte yellowPagesSupport = 4;
    }

    /* loaded from: classes17.dex */
    public static class NotificationType {
        public static final byte call = 1;
        public static final byte email = 15;
        public static final byte generic = Byte.MAX_VALUE;
        public static final byte missedCall = 14;
        public static final byte qq = 11;
        public static final byte sms = 2;
        public static final byte stopNotification = 12;
        public static final byte weChat = 3;
    }

    /* loaded from: classes17.dex */
    public static class TextType {
        public static final int contentSign = 6;
        public static final int flight = 7;
        public static final int sender = 2;
        public static final int text = 1;
        public static final int title = 3;
        public static final int train = 8;
        public static final int warmRemind = 9;
        public static final int weather = 10;
        public static final int yellowPage = 5;
    }

    /* loaded from: classes17.dex */
    public static class NotificationActionRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f146id = 1;

        public NotificationActionRequest(HuaweiPacket.ParamsProvider paramsProvider, short notificationId, byte notificationType, int encoding, String titleContent, String senderContent, String bodyContent, String sourceAppId) {
            super(paramsProvider);
            this.serviceId = (byte) 2;
            this.commandId = (byte) 1;
            this.tlv = new HuaweiTLV().put(1, notificationId).put(2, notificationType).put(3, true);
            HuaweiTLV subTlv = new HuaweiTLV();
            if (titleContent != null) {
                subTlv.put(141, new HuaweiTLV().put(14, (byte) 3).put(15, (byte) encoding).put(16, titleContent));
            }
            if (senderContent != null) {
                subTlv.put(141, new HuaweiTLV().put(14, (byte) 2).put(15, (byte) encoding).put(16, senderContent));
            }
            if (bodyContent != null) {
                subTlv.put(141, new HuaweiTLV().put(14, (byte) 1).put(15, (byte) encoding).put(16, bodyContent));
            }
            if (subTlv.length() != 0) {
                this.tlv.put(132, new HuaweiTLV().put(140, subTlv));
            } else {
                this.tlv.put(4);
            }
            if (sourceAppId != null) {
                this.tlv.put(17, sourceAppId);
            }
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class NotificationConstraints {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f148id = 2;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 2;
                this.commandId = (byte) 2;
                this.tlv = new HuaweiTLV().put(1);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public ByteBuffer constraints;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 2;
                this.commandId = (byte) 2;
                this.complete = true;
            }

            private void putByteBuffer(ByteBuffer bBuffer, byte position, byte[] value) {
                ByteBuffer bValue = ByteBuffer.wrap(value);
                if (bValue.capacity() == 4) {
                    short highbytes = bValue.getShort();
                    if (highbytes != 0) {
                        throw new RuntimeException("This should not happen until very large messages allowed");
                    }
                    bBuffer.putShort(position, bValue.getShort());
                    return;
                }
                if (bValue.capacity() == 2) {
                    bBuffer.putShort(position, bValue.getShort());
                } else {
                    bBuffer.put(position, (byte) 0);
                    bBuffer.put(position + 1, bValue.get());
                }
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                this.constraints = ByteBuffer.allocate(22);
                HuaweiTLV container = this.tlv.getObject(129).getObject(130).getObject(144);
                for (HuaweiTLV subContainer : container.getObjects(145)) {
                    if (subContainer.getByte(18).byteValue() == 1) {
                        putByteBuffer(this.constraints, (byte) 0, new byte[]{2});
                        putByteBuffer(this.constraints, (byte) 2, subContainer.getBytes(20));
                    }
                    if (subContainer.getByte(18).byteValue() == 5) {
                        this.constraints.putShort(4, (short) 1);
                        putByteBuffer(this.constraints, (byte) 6, subContainer.getBytes(19));
                        putByteBuffer(this.constraints, (byte) 8, subContainer.getBytes(20));
                    }
                    if (subContainer.getByte(18).byteValue() == 6) {
                        this.constraints.putShort(10, (short) 1);
                        putByteBuffer(this.constraints, (byte) 12, subContainer.getBytes(19));
                        putByteBuffer(this.constraints, (byte) 14, subContainer.getBytes(20));
                    }
                    if (subContainer.getByte(18).byteValue() == 7) {
                        this.constraints.putShort(16, (short) 1);
                        putByteBuffer(this.constraints, (byte) 18, subContainer.getBytes(19));
                        putByteBuffer(this.constraints, (byte) 20, subContainer.getBytes(20));
                    }
                }
                this.constraints.rewind();
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class NotificationStateRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f149id = 4;

        public NotificationStateRequest(HuaweiPacket.ParamsProvider paramsProvider, boolean status) {
            super(paramsProvider);
            this.serviceId = (byte) 2;
            this.commandId = (byte) 4;
            this.tlv = new HuaweiTLV().put(129, new HuaweiTLV().put(2, status).put(3, status));
            this.complete = true;
        }
    }

    /* loaded from: classes17.dex */
    public static class NotificationCapabilities {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f147id = 5;

        /* loaded from: classes17.dex */
        public static class Request extends HuaweiPacket {
            public Request(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.serviceId = (byte) 2;
                this.commandId = (byte) 5;
                this.tlv = new HuaweiTLV().put(1);
                this.complete = true;
            }
        }

        /* loaded from: classes17.dex */
        public static class Response extends HuaweiPacket {
            public byte capabilities;

            public Response(HuaweiPacket.ParamsProvider paramsProvider) {
                super(paramsProvider);
                this.capabilities = (byte) 0;
                this.serviceId = (byte) 1;
                this.commandId = (byte) 5;
            }

            @Override // id.icapps.savera.devices.huawei.HuaweiPacket
            public void parseTlv() throws HuaweiPacket.ParseException {
                if (this.tlv.contains(1)) {
                    this.capabilities = this.tlv.getByte(1).byteValue();
                }
            }
        }
    }

    /* loaded from: classes17.dex */
    public static class WearMessagePushRequest extends HuaweiPacket {

        /* renamed from: id, reason: collision with root package name */
        public static final byte f150id = 8;

        public WearMessagePushRequest(HuaweiPacket.ParamsProvider paramsProvider, boolean status) {
            super(paramsProvider);
            this.serviceId = (byte) 2;
            this.commandId = (byte) 8;
            this.tlv = new HuaweiTLV().put(1, !status);
            this.complete = true;
        }
    }
}

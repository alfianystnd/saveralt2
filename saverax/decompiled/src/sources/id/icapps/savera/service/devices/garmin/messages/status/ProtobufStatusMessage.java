package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.MessageWriter;

/* loaded from: classes15.dex */
public class ProtobufStatusMessage extends GFDIStatusMessage {
    private final int dataOffset;
    private final ProtobufChunkStatus protobufChunkStatus;
    private final ProtobufStatusCode protobufStatusCode;
    private final int requestId;
    private final boolean sendOutgoing;
    private final GFDIMessage.Status status;

    public ProtobufStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, int requestId, int dataOffset, ProtobufChunkStatus protobufChunkStatus, ProtobufStatusCode protobufStatusCode) {
        this(garminMessage, status, requestId, dataOffset, protobufChunkStatus, protobufStatusCode, true);
    }

    public ProtobufStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, int requestId, int dataOffset, ProtobufChunkStatus protobufChunkStatus, ProtobufStatusCode protobufStatusCode, boolean sendOutgoing) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.requestId = requestId;
        this.dataOffset = dataOffset;
        this.protobufChunkStatus = protobufChunkStatus;
        this.protobufStatusCode = protobufStatusCode;
        this.sendOutgoing = sendOutgoing;
    }

    public static ProtobufStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        int requestID = reader.readShort();
        int dataOffset = reader.readInt();
        ProtobufChunkStatus protobufStatus = ProtobufChunkStatus.fromCode(reader.readByte());
        ProtobufStatusCode error = ProtobufStatusCode.fromCode(reader.readByte());
        ProtobufStatusMessage statusMessage = new ProtobufStatusMessage(garminMessage, status, requestID, dataOffset, protobufStatus, error, false);
        if (statusMessage.isOK()) {
            LOG.info("Processing protobuf status message #{}@{}:  status={}, error={}", Integer.valueOf(statusMessage.getRequestId()), Integer.valueOf(statusMessage.getDataOffset()), statusMessage.getProtobufChunkStatus(), statusMessage.getProtobufStatusCode());
        } else {
            LOG.warn("Processing protobuf status message #{}@{}:  status={}, error={}", Integer.valueOf(statusMessage.getRequestId()), Integer.valueOf(statusMessage.getDataOffset()), statusMessage.getProtobufChunkStatus(), statusMessage.getProtobufStatusCode());
        }
        return statusMessage;
    }

    public int getDataOffset() {
        return this.dataOffset;
    }

    public ProtobufChunkStatus getProtobufChunkStatus() {
        return this.protobufChunkStatus;
    }

    public ProtobufStatusCode getProtobufStatusCode() {
        return this.protobufStatusCode;
    }

    public GFDIMessage.GarminMessage getMessageType() {
        return this.garminMessage;
    }

    public int getRequestId() {
        return this.requestId;
    }

    public boolean isOK() {
        return this.status.equals(GFDIMessage.Status.ACK) && this.protobufChunkStatus.equals(ProtobufChunkStatus.KEPT) && this.protobufStatusCode.equals(ProtobufStatusCode.NO_ERROR);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.status.GFDIStatusMessage, id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        MessageWriter writer = new MessageWriter(this.response);
        writer.writeShort(0);
        writer.writeShort(GFDIMessage.GarminMessage.RESPONSE.getId());
        writer.writeShort(this.garminMessage.getId());
        writer.writeByte(this.status.ordinal());
        writer.writeShort(this.requestId);
        writer.writeInt(this.dataOffset);
        writer.writeByte(this.protobufChunkStatus.ordinal());
        writer.writeByte(this.protobufStatusCode.code);
        return this.sendOutgoing;
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.status.GFDIStatusMessage
    protected GFDIMessage.Status getStatus() {
        return this.status;
    }

    /* loaded from: classes15.dex */
    public enum ProtobufChunkStatus {
        KEPT,
        DISCARDED;

        public static ProtobufChunkStatus fromCode(int code) {
            for (ProtobufChunkStatus status : values()) {
                if (status.ordinal() == code) {
                    return status;
                }
            }
            return null;
        }
    }

    /* loaded from: classes15.dex */
    public enum ProtobufStatusCode {
        NO_ERROR(0),
        UNKNOWN_REQUEST_ID(100),
        DUPLICATE_PACKET(101),
        MISSING_PACKET(102),
        EXCEEDED_TOTAL_PROTOBUF_LENGTH(103),
        PROTOBUF_PARSE_ERROR(200),
        UNKNOWN(201);

        private final int code;

        ProtobufStatusCode(int code) {
            this.code = code;
        }

        public static ProtobufStatusCode fromCode(int code) {
            for (ProtobufStatusCode protobufStatusCode : values()) {
                if (protobufStatusCode.getCode() == code) {
                    return protobufStatusCode;
                }
            }
            return null;
        }

        public int getCode() {
            return this.code;
        }
    }
}

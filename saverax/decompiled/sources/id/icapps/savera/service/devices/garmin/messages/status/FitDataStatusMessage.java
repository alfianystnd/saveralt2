package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes15.dex */
public class FitDataStatusMessage extends GFDIStatusMessage {
    private final FitDataStatusCode fitDataStatusCode;
    private final GFDIMessage.Status status;

    public FitDataStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, FitDataStatusCode fitDataStatusCode) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.fitDataStatusCode = fitDataStatusCode;
        switch (fitDataStatusCode) {
            case APPLIED:
                LOG.info("FIT DATA RETURNED STATUS: {}", fitDataStatusCode.name());
                return;
            default:
                LOG.warn("FIT DATA RETURNED STATUS: {}", fitDataStatusCode.name());
                return;
        }
    }

    public static FitDataStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        int fitDataStatusCodeByte = reader.readByte();
        FitDataStatusCode fitDataStatusCode = FitDataStatusCode.fromCode(fitDataStatusCodeByte);
        if (fitDataStatusCode == null) {
            LOG.warn("Unknown fit data status code {}", Integer.valueOf(fitDataStatusCodeByte));
            return null;
        }
        return new FitDataStatusMessage(garminMessage, status, fitDataStatusCode);
    }

    /* loaded from: classes15.dex */
    public enum FitDataStatusCode {
        APPLIED,
        NO_DEFINITION,
        MISMATCH,
        NOT_READY;

        public static FitDataStatusCode fromCode(int code) {
            for (FitDataStatusCode fitDataStatusCode : values()) {
                if (fitDataStatusCode.ordinal() == code) {
                    return fitDataStatusCode;
                }
            }
            return null;
        }
    }
}

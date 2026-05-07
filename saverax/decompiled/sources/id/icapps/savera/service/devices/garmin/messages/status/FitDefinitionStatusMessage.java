package id.icapps.savera.service.devices.garmin.messages.status;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;

/* loaded from: classes15.dex */
public class FitDefinitionStatusMessage extends GFDIStatusMessage {
    private final FitDefinitionStatusCode fitDefinitionStatusCode;
    private final GFDIMessage.Status status;

    public FitDefinitionStatusMessage(GFDIMessage.GarminMessage garminMessage, GFDIMessage.Status status, FitDefinitionStatusCode fitDefinitionStatusCode) {
        this.garminMessage = garminMessage;
        this.status = status;
        this.fitDefinitionStatusCode = fitDefinitionStatusCode;
        switch (fitDefinitionStatusCode) {
            case APPLIED:
                LOG.info("FIT DEFINITION RETURNED STATUS: {}", fitDefinitionStatusCode.name());
                return;
            default:
                LOG.warn("FIT DEFINITION RETURNED STATUS: {}", fitDefinitionStatusCode.name());
                return;
        }
    }

    public static FitDefinitionStatusMessage parseIncoming(GFDIMessage.MessageReader reader, GFDIMessage.GarminMessage garminMessage) {
        GFDIMessage.Status status = GFDIMessage.Status.fromCode(reader.readByte());
        int fitDefinitionStatusCodeByte = reader.readByte();
        FitDefinitionStatusCode fitDefinitionStatusCode = FitDefinitionStatusCode.fromCode(fitDefinitionStatusCodeByte);
        if (fitDefinitionStatusCode == null) {
            LOG.warn("Unknown fit definition status code {}", Integer.valueOf(fitDefinitionStatusCodeByte));
            return null;
        }
        return new FitDefinitionStatusMessage(garminMessage, status, fitDefinitionStatusCode);
    }

    /* loaded from: classes15.dex */
    public enum FitDefinitionStatusCode {
        APPLIED,
        NOT_UNIQUE,
        OUT_OF_RANGE,
        NOT_READY;

        public static FitDefinitionStatusCode fromCode(int code) {
            for (FitDefinitionStatusCode fitDefinitionStatusCode : values()) {
                if (fitDefinitionStatusCode.ordinal() == code) {
                    return fitDefinitionStatusCode;
                }
            }
            return null;
        }
    }
}

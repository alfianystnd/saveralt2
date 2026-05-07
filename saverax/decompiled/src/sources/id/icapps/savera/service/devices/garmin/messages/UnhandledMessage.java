package id.icapps.savera.service.devices.garmin.messages;

import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.status.GenericStatusMessage;

/* loaded from: classes8.dex */
public class UnhandledMessage extends GFDIMessage {
    private final int messageType;

    public UnhandledMessage(int messageType) {
        this.messageType = messageType;
        this.statusMessage = new GenericStatusMessage(messageType, GFDIMessage.Status.UNSUPPORTED);
    }

    @Override // id.icapps.savera.service.devices.garmin.messages.GFDIMessage
    protected boolean generateOutgoing() {
        return false;
    }
}

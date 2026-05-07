package id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming;

import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.WithingsMessage;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.WithingsMessageType;

/* loaded from: classes9.dex */
public class SyncRequestHandler implements IncomingMessageHandler {
    private final WithingsSteelHRDeviceSupport support;

    public SyncRequestHandler(WithingsSteelHRDeviceSupport support) {
        this.support = support;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming.IncomingMessageHandler
    public void handleMessage(Message message) {
        this.support.sendToDevice(new WithingsMessage(WithingsMessageType.SYNC_RESPONSE));
        this.support.doSync();
    }
}

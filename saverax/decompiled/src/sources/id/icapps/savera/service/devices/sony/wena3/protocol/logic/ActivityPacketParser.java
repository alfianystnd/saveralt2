package id.icapps.savera.service.devices.sony.wena3.protocol.logic;

import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.ActivitySyncDataPacket;

/* loaded from: classes13.dex */
public interface ActivityPacketParser {
    void finishReceiving(GBDevice gBDevice);

    boolean parseHeader(ActivitySyncDataPacket activitySyncDataPacket, GBDevice gBDevice);

    void parsePacket(ActivitySyncDataPacket activitySyncDataPacket, GBDevice gBDevice);

    void reset();
}

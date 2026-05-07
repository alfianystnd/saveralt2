package id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity;

import java.util.Date;

/* loaded from: classes3.dex */
public class ActivitySyncTimePacketTypeA extends ActivitySyncTimePacketTemplate {
    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.packets.activity.ActivitySyncTimePacketTemplate, id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public /* bridge */ /* synthetic */ byte[] toByteArray() {
        return super.toByteArray();
    }

    public ActivitySyncTimePacketTypeA(Date stepCountLastSyncTime, Date heartRateLastSyncTime, Date behaviorLastSyncTime, Date vo2MaxLastSyncTime) {
        super((byte) 1, stepCountLastSyncTime, heartRateLastSyncTime, behaviorLastSyncTime, vo2MaxLastSyncTime);
    }
}

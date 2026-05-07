package id.icapps.savera.service.devices.sony.wena3.protocol.packets.settings;

import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes9.dex */
public class GoalStepsSetting implements Wena3Packetable {
    public final boolean goalNotificationEnabled;
    public final int goalSteps;

    public GoalStepsSetting(boolean goalNotificationEnabled, int goalSteps) {
        this.goalNotificationEnabled = goalNotificationEnabled;
        this.goalSteps = goalSteps;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        return ByteBuffer.allocate(6).order(ByteOrder.LITTLE_ENDIAN).put((byte) 23).put(this.goalNotificationEnabled ? (byte) 1 : (byte) 0).putInt(this.goalSteps).array();
    }
}

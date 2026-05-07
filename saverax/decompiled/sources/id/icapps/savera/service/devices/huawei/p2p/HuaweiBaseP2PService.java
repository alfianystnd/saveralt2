package id.icapps.savera.service.devices.huawei.p2p;

import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.service.devices.huawei.HuaweiP2PManager;
import id.icapps.savera.service.devices.huawei.requests.SendP2PCommand;
import java.io.IOException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.concurrent.ConcurrentHashMap;

/* loaded from: classes7.dex */
public abstract class HuaweiBaseP2PService {
    protected final HuaweiP2PManager manager;
    private final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiBaseP2PService.class);
    private final Map<Short, HuaweiP2PCallback> waitPackets = new ConcurrentHashMap();

    public abstract String getFingerprint();

    public abstract String getModule();

    public abstract String getPackage();

    public abstract void handleData(byte[] bArr);

    public abstract void registered();

    public abstract void unregister();

    /* JADX INFO: Access modifiers changed from: protected */
    public HuaweiBaseP2PService(HuaweiP2PManager manager) {
        this.manager = manager;
    }

    public void register() {
        this.manager.registerService(this);
    }

    public String getLocalFingerprint() {
        return "UniteDeviceManagement";
    }

    public String getPingPackage() {
        return "com.huawei.health";
    }

    private Short getNextSequence() {
        return this.manager.getNextSequence();
    }

    public void sendCommand(byte[] sendData, HuaweiP2PCallback callback) {
        try {
            short seq = getNextSequence().shortValue();
            SendP2PCommand test = new SendP2PCommand(this.manager.getSupportProvider(), (byte) 2, seq, getModule(), getPackage(), getLocalFingerprint(), getFingerprint(), sendData, 0);
            if (callback != null) {
                this.waitPackets.put(Short.valueOf(seq), callback);
            }
            test.doPerform();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendPing(HuaweiP2PCallback callback) {
        try {
            short seq = getNextSequence().shortValue();
            SendP2PCommand test = new SendP2PCommand(this.manager.getSupportProvider(), (byte) 1, seq, getPingPackage(), getPackage(), null, null, null, 0);
            if (callback != null) {
                this.waitPackets.put(Short.valueOf(seq), callback);
            }
            test.doPerform();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendAck(short sequence, String srcPackage, String dstPackage, int code) {
        try {
            SendP2PCommand test = new SendP2PCommand(this.manager.getSupportProvider(), (byte) 3, sequence, srcPackage, dstPackage, null, null, null, code);
            test.doPerform();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void handlePacket(P2P.P2PCommand.Response packet) {
        this.LOG.info("HuaweiP2PCalendarService handlePacket: {} Code: {}", Byte.valueOf(packet.cmdId), Integer.valueOf(packet.respCode));
        if (this.waitPackets.containsKey(Short.valueOf(packet.sequenceId))) {
            this.LOG.info("HuaweiP2PCalendarService handlePacket find handler");
            HuaweiP2PCallback handle = this.waitPackets.remove(Short.valueOf(packet.sequenceId));
            handle.onResponse(packet.respCode, packet.respData);
        } else if (packet.cmdId == 1) {
            sendAck(packet.sequenceId, packet.dstPackage, packet.srcPackage, 202);
        } else if (packet.cmdId == 2) {
            handleData(packet.respData);
            sendAck(packet.sequenceId, packet.dstPackage, packet.srcPackage, 202);
        }
    }
}

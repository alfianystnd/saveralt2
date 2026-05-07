package id.icapps.savera.service.devices.huawei;

import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.service.devices.huawei.p2p.HuaweiBaseP2PService;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class HuaweiP2PManager {
    private final HuaweiSupportProvider support;
    private final Logger LOG = LoggerFactory.getLogger((Class<?>) HuaweiP2PManager.class);
    private Short sequence = 1;
    private final List<HuaweiBaseP2PService> registeredServices = new ArrayList();

    public synchronized Short getNextSequence() {
        Short sh;
        sh = this.sequence;
        this.sequence = Short.valueOf((short) (this.sequence.shortValue() + 1));
        return sh;
    }

    public HuaweiP2PManager(HuaweiSupportProvider support) {
        this.support = support;
    }

    public HuaweiSupportProvider getSupportProvider() {
        return this.support;
    }

    public void registerService(HuaweiBaseP2PService service) {
        for (HuaweiBaseP2PService svr : this.registeredServices) {
            if (svr.getModule().equals(service.getModule())) {
                this.LOG.error("P2P Service already registered, unregister: {}", service.getModule());
                svr.unregister();
                this.registeredServices.remove(svr);
            }
        }
        this.registeredServices.add(service);
        service.registered();
    }

    public HuaweiBaseP2PService getRegisteredService(String module) {
        for (HuaweiBaseP2PService svr : this.registeredServices) {
            if (svr.getModule().equals(module)) {
                return svr;
            }
        }
        return null;
    }

    public void unregisterAllService() {
        for (HuaweiBaseP2PService svr : this.registeredServices) {
            svr.unregister();
        }
        this.registeredServices.clear();
    }

    public void handlePacket(P2P.P2PCommand.Response packet) {
        this.LOG.info("P2P Service message: Src: {} Dst: {} Seq: {}", packet.srcPackage, packet.dstPackage, Short.valueOf(packet.sequenceId));
        for (HuaweiBaseP2PService service : this.registeredServices) {
            if (service.getPackage().equals(packet.srcPackage)) {
                service.handlePacket(packet);
            }
        }
    }
}

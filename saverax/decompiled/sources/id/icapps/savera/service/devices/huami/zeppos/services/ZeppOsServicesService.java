package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsServicesService extends AbstractZeppOsService {
    public static final byte CMD_GET_LIST = 3;
    public static final byte CMD_RET_LIST = 4;
    private static final short ENDPOINT = 0;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsServicesService.class);

    public ZeppOsServicesService(ZeppOsSupport support) {
        super(support, false);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 0;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 4:
                handleSupportedServices(payload);
                return;
            default:
                LOG.warn("Unexpected services payload byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    public void requestServices(TransactionBuilder builder) {
        write(builder, (byte) 3);
    }

    private void handleSupportedServices(byte[] payload) {
        ByteBuffer buf = ByteBuffer.wrap(payload).order(ByteOrder.LITTLE_ENDIAN);
        buf.get();
        short numServices = buf.getShort();
        LOG.info("Number of services: {}", Short.valueOf(numServices));
        for (int i = 0; i < numServices; i++) {
            short endpoint = buf.getShort();
            byte encryptedByte = buf.get();
            Boolean encrypted = booleanFromByte(encryptedByte);
            AbstractZeppOsService service = getSupport().getService(endpoint);
            boolean z = true;
            LOG.debug("Zepp OS Service: endpoint={} encrypted={} name={}", String.format("%04x", Short.valueOf(endpoint)), encrypted, service != null ? service.getClass().getSimpleName() : "unknown");
            if (service != null && encrypted != null) {
                service.setEncrypted(encrypted.booleanValue());
            }
            ZeppOsSupport support = getSupport();
            if (encrypted == null || !encrypted.booleanValue()) {
                z = false;
            }
            support.addSupportedService(endpoint, z);
        }
        getSupport().initializeServices();
        int remainingBytes = buf.limit() - buf.position();
        if (remainingBytes != 0) {
            LOG.warn("There are {} bytes remaining in the buffer", Integer.valueOf(remainingBytes));
        }
    }
}

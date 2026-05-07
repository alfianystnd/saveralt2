package id.icapps.savera.service.devices.huawei.requests;

import androidx.constraintlayout.core.motion.utils.TypedValues;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FitnessData;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendRunPaceConfigRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendRunPaceConfigRequest.class);

    public SendRunPaceConfigRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 7;
        this.commandId = (byte) 40;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsRunPaceConfig();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new FitnessData.RunPaceConfig.Request(this.paramsProvider, 450, TypedValues.CycleType.TYPE_EASING, 390, 360, 330, 300).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        if (this.receivedPacket instanceof FitnessData.RunPaceConfig.Response) {
            if (((FitnessData.RunPaceConfig.Response) this.receivedPacket).isOk) {
                LOG.debug("RunPace set");
                return;
            } else {
                LOG.warn("Error set RunPace");
                return;
            }
        }
        LOG.error("Set RunPace response is not of type RunPaceConfig response");
    }
}

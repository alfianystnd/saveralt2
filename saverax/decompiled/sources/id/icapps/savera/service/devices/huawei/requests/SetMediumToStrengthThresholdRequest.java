package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FitnessData;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetMediumToStrengthThresholdRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetMediumToStrengthThresholdRequest.class);

    public SetMediumToStrengthThresholdRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 7;
        this.commandId = (byte) 41;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected boolean requestSupported() {
        return this.supportProvider.getHuaweiCoordinator().supportsFitnessThresholdValue();
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            if (this.supportProvider.getHuaweiCoordinator().supportsFitnessThresholdValueV2()) {
                return new FitnessData.MediumToStrengthThreshold.Request(this.paramsProvider, (byte) 110, Message.MESSAGE_TRAILER, (byte) 25, (byte) 88, (byte) 1, (byte) 1, 40, 40).serialize();
            }
            return new FitnessData.MediumToStrengthThreshold.Request(this.paramsProvider, (byte) 110, Message.MESSAGE_TRAILER, (byte) 5, (byte) 64, (byte) 80, (byte) 3, -1, -1).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Set Activate On Rotate");
    }
}

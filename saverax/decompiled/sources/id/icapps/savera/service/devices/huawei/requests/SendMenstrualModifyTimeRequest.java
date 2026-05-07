package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Menstrual;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendMenstrualModifyTimeRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendMenstrualModifyTimeRequest.class);

    public SendMenstrualModifyTimeRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 50;
        this.commandId = (byte) 2;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Menstrual.ModifyTime.Request(this.paramsProvider, -1, 0L).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Send Menstrual Capability");
    }
}

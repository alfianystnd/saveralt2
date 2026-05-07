package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetProductInformationRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetProductInformationRequest.class);

    public GetProductInformationRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 7;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.ProductInfo.Request(this.paramsProvider, this.supportProvider.getHuaweiType()).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle Product Information");
        if (!(this.receivedPacket instanceof DeviceConfig.ProductInfo.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.ProductInfo.Response.class);
        }
        getDevice().setFirmwareVersion(((DeviceConfig.ProductInfo.Response) this.receivedPacket).softwareVersion);
        getDevice().setFirmwareVersion2(((DeviceConfig.ProductInfo.Response) this.receivedPacket).hardwareVersion);
        getDevice().setModel(((DeviceConfig.ProductInfo.Response) this.receivedPacket).productModel);
    }
}

package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.btbr.TransactionBuilder;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetLinkParamsRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetLinkParamsRequest.class);
    public byte bondState;
    public byte[] serverNonce;

    public GetLinkParamsRequest(HuaweiSupportProvider support, TransactionBuilder builder) {
        super(support, builder);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 1;
        this.serverNonce = new byte[18];
        this.isSelfQueue = false;
    }

    public GetLinkParamsRequest(HuaweiSupportProvider support, id.icapps.savera.service.btle.TransactionBuilder builder) {
        super(support, builder);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 1;
        this.serverNonce = new byte[18];
        this.isSelfQueue = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new DeviceConfig.LinkParams.Request(this.paramsProvider, this.supportProvider.getHuaweiType()).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle LinkParams");
        if (!(this.receivedPacket instanceof DeviceConfig.LinkParams.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.LinkParams.Response.class);
        }
        this.supportProvider.setProtocolVersion(((DeviceConfig.LinkParams.Response) this.receivedPacket).protocolVersion);
        this.paramsProvider.setDeviceSupportType(((DeviceConfig.LinkParams.Response) this.receivedPacket).deviceSupportType);
        this.paramsProvider.setSliceSize(((DeviceConfig.LinkParams.Response) this.receivedPacket).sliceSize);
        this.paramsProvider.setMtu(((DeviceConfig.LinkParams.Response) this.receivedPacket).mtu);
        this.serverNonce = ((DeviceConfig.LinkParams.Response) this.receivedPacket).serverNonce;
        this.paramsProvider.setAuthVersion(((DeviceConfig.LinkParams.Response) this.receivedPacket).authVersion);
        this.bondState = ((DeviceConfig.LinkParams.Response) this.receivedPacket).bondState;
        this.paramsProvider.setAuthAlgo(((DeviceConfig.LinkParams.Response) this.receivedPacket).authAlgo);
        this.paramsProvider.setEncryptMethod(((DeviceConfig.LinkParams.Response) this.receivedPacket).encryptMethod);
    }
}

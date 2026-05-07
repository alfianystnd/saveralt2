package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SendP2PCommand extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SendAccountRequest.class);
    private byte cmdId;
    private String dstFingerprint;
    private String dstPackage;
    private int sendCode;
    private byte[] sendData;
    private short sequenceId;
    private String srcFingerprint;
    private String srcPackage;

    public SendP2PCommand(HuaweiSupportProvider support, byte cmdId, short sequenceId, String srcPackage, String dstPackage, String srcFingerprint, String dstFingerprint, byte[] sendData, int sendCode) {
        super(support);
        this.srcFingerprint = null;
        this.dstFingerprint = null;
        this.sendData = null;
        this.sendCode = 0;
        this.serviceId = P2P.f151id;
        this.commandId = (byte) 1;
        this.cmdId = cmdId;
        this.sequenceId = sequenceId;
        this.srcPackage = srcPackage;
        this.dstPackage = dstPackage;
        this.srcFingerprint = srcFingerprint;
        this.dstFingerprint = dstFingerprint;
        this.sendData = sendData;
        this.sendCode = sendCode;
        this.addToResponse = false;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new P2P.P2PCommand.Request(this.paramsProvider, this.cmdId, this.sequenceId, this.srcPackage, this.dstPackage, this.srcFingerprint, this.dstFingerprint, this.sendData, this.sendCode).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }
}

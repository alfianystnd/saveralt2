package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiCrypto;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.util.C2505GB;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetBondRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetBondRequest.class);
    protected String macAddress;

    public GetBondRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 1;
        this.commandId = (byte) 14;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        byte[] encryptionKey;
        try {
            byte[] iv = this.paramsProvider.getIv();
            this.huaweiCrypto = new HuaweiCrypto(this.paramsProvider.getAuthVersion(), this.paramsProvider.getAuthAlgo(), this.paramsProvider.getDeviceSupportType(), this.paramsProvider.getAuthMode());
            if (this.paramsProvider.getAuthMode() == 2) {
                encryptionKey = this.paramsProvider.getFirstKey();
            } else {
                encryptionKey = this.huaweiCrypto.createSecretKey(this.supportProvider.getDeviceMac());
            }
            byte[] key = this.huaweiCrypto.encryptBondingKey(this.paramsProvider.getEncryptMethod(), this.paramsProvider.getSecretKey(), encryptionKey, iv);
            LOG.debug("key: " + C2505GB.hexdump(key));
            return new DeviceConfig.Bond.Request(this.paramsProvider, this.supportProvider.getSerial(), key, iv).serialize();
        } catch (HuaweiPacket.CryptoException | InvalidAlgorithmParameterException | InvalidKeyException | NoSuchAlgorithmException | BadPaddingException | IllegalBlockSizeException | NoSuchPaddingException e) {
            throw new Request.RequestCreationException(e.toString());
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        LOG.debug("handle Bond");
    }
}

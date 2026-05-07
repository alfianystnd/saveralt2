package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiCrypto;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.StringUtils;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetAuthRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetAuthRequest.class);
    protected byte authAlgo;
    protected byte authMode;
    protected short authVersion;
    protected final byte[] clientNonce;
    protected byte deviceSupportType;
    protected byte[] doubleNonce;
    protected byte[] key;

    public GetAuthRequest(HuaweiSupportProvider support, Request linkParamsReq) {
        super(support);
        this.key = null;
        this.serviceId = (byte) 1;
        this.commandId = (byte) 19;
        this.clientNonce = HuaweiCrypto.generateNonce();
        this.doubleNonce = ByteBuffer.allocate(32).put(((GetLinkParamsRequest) linkParamsReq).serverNonce).put(this.clientNonce).array();
        this.authVersion = this.paramsProvider.getAuthVersion();
        this.authAlgo = this.paramsProvider.getAuthAlgo();
        this.deviceSupportType = this.paramsProvider.getDeviceSupportType();
        this.authMode = this.paramsProvider.getAuthMode();
        this.huaweiCrypto = new HuaweiCrypto(this.authVersion, this.authAlgo, this.deviceSupportType, this.authMode);
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            if (this.authMode == 2) {
                this.key = this.paramsProvider.getPinCode();
                if (this.authVersion == 2) {
                    this.key = this.paramsProvider.getSecretKey();
                }
            }
            byte[] nonce = ByteBuffer.allocate(18).putShort(this.authVersion).put(this.clientNonce).array();
            ByteBuffer digestedChallenge = ByteBuffer.wrap(this.huaweiCrypto.digestChallenge(this.key, this.doubleNonce));
            byte[] challenge = new byte[32];
            digestedChallenge.get(challenge, 0, 32);
            LOG.debug("challenge: " + C2505GB.hexdump(challenge));
            byte[] firstKey = new byte[16];
            digestedChallenge.get(firstKey, 0, 16);
            this.paramsProvider.setFirstKey(firstKey);
            return new DeviceConfig.Auth.Request(this.paramsProvider, challenge, nonce).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        } catch (UnsupportedEncodingException e2) {
            e = e2;
            throw new Request.RequestCreationException("Digest exception", e);
        } catch (InvalidKeyException e3) {
            e = e3;
            throw new Request.RequestCreationException("Digest exception", e);
        } catch (NoSuchAlgorithmException e4) {
            e = e4;
            throw new Request.RequestCreationException("Digest exception", e);
        } catch (InvalidKeySpecException e5) {
            e = e5;
            throw new Request.RequestCreationException("Digest exception", e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        LOG.debug("handle Auth");
        if (!(this.receivedPacket instanceof DeviceConfig.Auth.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.Auth.Response.class);
        }
        try {
            ByteBuffer digestedChallenge = ByteBuffer.wrap(this.huaweiCrypto.digestResponse(this.key, this.doubleNonce));
            byte[] expectedAnswer = new byte[32];
            digestedChallenge.get(expectedAnswer, 0, 32);
            LOG.debug("challenge: " + C2505GB.hexdump(expectedAnswer));
            byte[] actualAnswer = ((DeviceConfig.Auth.Response) this.receivedPacket).challengeResponse;
            if (!Arrays.equals(expectedAnswer, actualAnswer)) {
                throw new Request.ResponseParseException("Challenge answer mismatch : " + StringUtils.bytesToHex(actualAnswer) + " != " + StringUtils.bytesToHex(expectedAnswer));
            }
        } catch (UnsupportedEncodingException | InvalidKeyException | NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new Request.ResponseParseException("Challenge response digest exception");
        }
    }
}

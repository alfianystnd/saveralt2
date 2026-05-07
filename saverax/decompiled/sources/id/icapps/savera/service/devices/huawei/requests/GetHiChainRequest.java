package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.CryptoUtils;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes10.dex */
public class GetHiChainRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetHiChainRequest.class);
    private byte[] authIdPeer;
    private byte[] authIdSelf;
    private final int authenticateTimeout;
    private byte[] challenge;
    private final int firstAuthenticateTimeout;
    private JSONObject json;
    private byte operationCode;
    private byte[] psk;
    private byte[] randPeer;
    private byte[] randSelf;
    private DeviceConfig.HiChain.Request req;
    private long requestId;
    private byte[] seed;
    private byte[] sessionKey;
    private byte step;

    public GetHiChainRequest(HuaweiSupportProvider support, boolean firstConnection) {
        super(support);
        this.req = null;
        this.operationCode = (byte) 2;
        this.authIdSelf = null;
        this.authIdPeer = null;
        this.randSelf = null;
        this.randPeer = null;
        this.requestId = 0L;
        this.json = null;
        this.sessionKey = null;
        this.seed = null;
        this.challenge = null;
        this.psk = null;
        this.firstAuthenticateTimeout = 30000;
        this.authenticateTimeout = 5000;
        this.serviceId = (byte) 1;
        this.commandId = (byte) 40;
        if (firstConnection) {
            setupTimeoutUntilNext(30000);
            this.operationCode = (byte) 1;
        } else {
            setupTimeoutUntilNext(5000);
        }
        this.step = (byte) 1;
    }

    public GetHiChainRequest(Request prevReq) {
        super(prevReq.supportProvider);
        this.req = null;
        this.operationCode = (byte) 2;
        this.authIdSelf = null;
        this.authIdPeer = null;
        this.randSelf = null;
        this.randPeer = null;
        this.requestId = 0L;
        this.json = null;
        this.sessionKey = null;
        this.seed = null;
        this.challenge = null;
        this.psk = null;
        this.firstAuthenticateTimeout = 30000;
        this.authenticateTimeout = 5000;
        this.serviceId = (byte) 1;
        this.commandId = (byte) 40;
        GetHiChainRequest hcReq = (GetHiChainRequest) prevReq;
        this.req = hcReq.req;
        this.requestId = Long.valueOf(hcReq.requestId).longValue();
        this.operationCode = hcReq.operationCode;
        this.step = hcReq.step;
        this.authIdSelf = hcReq.authIdSelf;
        this.authIdPeer = hcReq.authIdPeer;
        this.randSelf = hcReq.randSelf;
        this.randPeer = hcReq.randPeer;
        this.psk = hcReq.psk;
        this.json = hcReq.json;
        this.sessionKey = hcReq.sessionKey;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        if (this.requestId == 0) {
            this.requestId = System.currentTimeMillis();
        }
        LOG.debug("Request operationCode: " + ((int) this.operationCode) + " - step: " + ((int) this.step));
        if (this.req == null) {
            this.req = new DeviceConfig.HiChain.Request(this.operationCode, this.requestId, this.supportProvider.getAndroidId(), HuaweiConstants.GROUP_ID);
        }
        HuaweiPacket packet = null;
        int messageId = this.step;
        try {
            if (this.step == 1) {
                this.seed = new byte[32];
                new Random().nextBytes(this.seed);
                this.randSelf = new byte[16];
                new Random().nextBytes(this.randSelf);
                DeviceConfig.HiChain.Request request = this.req;
                Objects.requireNonNull(request);
                DeviceConfig.HiChain.Request.StepOne stepOne = new DeviceConfig.HiChain.Request.StepOne(this.paramsProvider, messageId, this.randSelf, this.seed);
                packet = stepOne;
            } else if (this.step == 2) {
                byte[] message = ByteBuffer.allocate(this.randPeer.length + this.randSelf.length + this.authIdSelf.length + this.authIdPeer.length).put(this.randSelf).put(this.randPeer).put(this.authIdPeer).put(this.authIdSelf).array();
                byte[] selfToken = CryptoUtils.calcHmacSha256(this.psk, message);
                DeviceConfig.HiChain.Request request2 = this.req;
                Objects.requireNonNull(request2);
                DeviceConfig.HiChain.Request.StepTwo stepTwo = new DeviceConfig.HiChain.Request.StepTwo(this.paramsProvider, messageId, selfToken);
                packet = stepTwo;
            } else if (this.step == 3) {
                byte[] salt = ByteBuffer.allocate(this.randSelf.length + this.randPeer.length).put(this.randSelf).put(this.randPeer).array();
                byte[] info = "hichain_iso_session_key".getBytes(StandardCharsets.UTF_8);
                this.sessionKey = CryptoUtils.hkdfSha256(this.psk, salt, info, 32);
                LOG.debug("sessionKey: " + C2505GB.hexdump(this.sessionKey));
                if (this.operationCode == 1) {
                    byte[] nonce = new byte[12];
                    new Random().nextBytes(nonce);
                    this.challenge = new byte[16];
                    new Random().nextBytes(this.challenge);
                    byte[] aad = "hichain_iso_exchange".getBytes(StandardCharsets.UTF_8);
                    byte[] encData = CryptoUtils.encryptAES_GCM_NoPad(this.challenge, this.sessionKey, nonce, aad);
                    DeviceConfig.HiChain.Request request3 = this.req;
                    Objects.requireNonNull(request3);
                    DeviceConfig.HiChain.Request.StepThree stepThree = new DeviceConfig.HiChain.Request.StepThree(this.paramsProvider, messageId, nonce, encData);
                    packet = stepThree;
                } else {
                    this.step = (byte) (this.step + 1);
                }
            }
            if (this.step == 4) {
                LOG.debug("Step " + ((int) this.step));
                byte[] nonce2 = new byte[12];
                new Random().nextBytes(nonce2);
                byte[] input = {0, 0, 0, 0};
                byte[] aad2 = "hichain_iso_result".getBytes(StandardCharsets.UTF_8);
                byte[] encResult = CryptoUtils.encryptAES_GCM_NoPad(input, this.sessionKey, nonce2, aad2);
                DeviceConfig.HiChain.Request request4 = this.req;
                Objects.requireNonNull(request4);
                DeviceConfig.HiChain.Request.StepFour stepFour = new DeviceConfig.HiChain.Request.StepFour(this.paramsProvider, messageId, nonce2, encResult);
                packet = stepFour;
            }
            LOG.debug("JSONObject on creation:" + new JSONObject(packet.getTlv().getString(1)).getJSONObject("payload").toString());
            return packet.serialize();
        } catch (Exception e) {
            throw new Request.RequestCreationException("HiChain exception", e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        byte[] key;
        if (!(this.receivedPacket instanceof DeviceConfig.HiChain.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, DeviceConfig.HiChain.Response.class);
        }
        DeviceConfig.HiChain.Response response = (DeviceConfig.HiChain.Response) this.receivedPacket;
        if (response.errorCode != 0) {
            throw new Request.ResponseParseException("Got errorCode " + response.errorCode);
        }
        this.step = response.step;
        LOG.debug("Response operationCode: " + ((int) this.operationCode) + " - step: " + ((int) this.step));
        try {
            if (this.step == 4) {
                if (this.operationCode == 1) {
                    LOG.debug("Finished auth operation, go to bind");
                    GetHiChainRequest nextRequest = new GetHiChainRequest(this.supportProvider, false);
                    nextRequest.setFinalizeReq(this.finalizeReq);
                    nextRequest(nextRequest);
                    return;
                }
                LOG.debug("Finished bind operation");
                byte[] salt = ByteBuffer.allocate(this.randSelf.length + this.randPeer.length).put(this.randSelf).put(this.randPeer).array();
                byte[] info = "hichain_return_key".getBytes(StandardCharsets.UTF_8);
                byte[] key2 = CryptoUtils.hkdfSha256(this.sessionKey, salt, info, 32);
                LOG.debug("Final sessionKey:" + C2505GB.hexdump(key2));
                this.paramsProvider.setSecretKey(key2);
                return;
            }
            if (this.step == 1) {
                this.authIdSelf = this.supportProvider.getAndroidId();
                this.authIdPeer = response.step1Data.peerAuthId;
                this.randPeer = response.step1Data.isoSalt;
                byte[] peerToken = response.step1Data.token;
                if (this.operationCode == 1) {
                    String pinCodeHexStr = StringUtils.bytesToHex(this.paramsProvider.getPinCode());
                    byte[] pinCode = pinCodeHexStr.getBytes(StandardCharsets.UTF_8);
                    key = CryptoUtils.digest(pinCode);
                } else {
                    key = this.supportProvider.getSecretKey();
                }
                this.psk = CryptoUtils.calcHmacSha256(key, this.seed);
                byte[] message = ByteBuffer.allocate(this.randPeer.length + this.randSelf.length + this.authIdSelf.length + this.authIdPeer.length).put(this.randPeer).put(this.randSelf).put(this.authIdSelf).put(this.authIdPeer).array();
                byte[] tokenCheck = CryptoUtils.calcHmacSha256(this.psk, message);
                if (!Arrays.equals(peerToken, tokenCheck)) {
                    LOG.debug("tokenCheck: " + C2505GB.hexdump(tokenCheck) + " is different than " + C2505GB.hexdump(peerToken));
                    throw new Request.RequestCreationException("tokenCheck: " + C2505GB.hexdump(tokenCheck) + " is different than " + C2505GB.hexdump(peerToken));
                }
                LOG.debug("Token check passes");
            } else if (this.step == 2) {
                byte[] returnCodeMac = response.step2Data.returnCodeMac;
                byte[] returnCodeMacCheck = CryptoUtils.calcHmacSha256(this.psk, new byte[]{0, 0, 0, 0});
                if (!Arrays.equals(returnCodeMacCheck, returnCodeMac)) {
                    LOG.debug("returnCodeMacCheck: " + C2505GB.hexdump(returnCodeMacCheck) + " is different than " + C2505GB.hexdump(returnCodeMac));
                    throw new Request.RequestCreationException("returnCodeMacCheck: " + C2505GB.hexdump(returnCodeMacCheck) + " is different than " + C2505GB.hexdump(returnCodeMac));
                }
                LOG.debug("returnCodeMac check passes");
            } else if (this.step == 3 && this.operationCode == 1) {
                byte[] nonce = response.step3Data.nonce;
                byte[] encAuthToken = response.step3Data.encAuthToken;
                byte[] authToken = CryptoUtils.decryptAES_GCM_NoPad(encAuthToken, this.sessionKey, nonce, this.challenge);
                this.supportProvider.setSecretKey(authToken);
                LOG.debug("Set secret key");
            }
            this.step = (byte) (this.step + 1);
            GetHiChainRequest nextRequest2 = new GetHiChainRequest(this);
            nextRequest2.setFinalizeReq(this.finalizeReq);
            nextRequest(nextRequest2);
        } catch (Exception e) {
            throw new Request.ResponseParseException(e);
        }
    }
}

package id.icapps.savera.service.devices.withingssteelhr;

import id.icapps.savera.service.devices.withingssteelhr.communication.conversation.AbstractResponseHandler;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.Challenge;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ChallengeResponse;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ProbeReply;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.WithingsMessage;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.WithingsMessageType;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class AuthenticationHandler extends AbstractResponseHandler {
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) AuthenticationHandler.class);
    private Challenge challengeToSend;
    private final String secret;
    private WithingsSteelHRDeviceSupport support;

    public AuthenticationHandler(WithingsSteelHRDeviceSupport support) {
        super(support);
        this.secret = "2EM5zNP37QzM00hmP6BFTD92nG15XwNd";
        this.support = support;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.ResponseHandler
    public void handleResponse(Message response) {
        short messageType = response.getType();
        if (messageType == 257) {
            handleProbeReply(response);
        } else if (messageType == 296) {
            handleChallenge(response);
        } else {
            logger.warn("Received unkown message: " + ((int) messageType) + ", will ignore this.");
        }
    }

    private void handleChallenge(Message challengeMessage) {
        try {
            Challenge challenge = (Challenge) getTypeFromReply(Challenge.class, challengeMessage);
            ChallengeResponse challengeResponse = new ChallengeResponse();
            challengeResponse.setResponse(createResponse(challenge));
            Message message = new WithingsMessage(WithingsMessageType.CHALLENGE);
            message.addDataStructure(challengeResponse);
            this.challengeToSend = new Challenge();
            this.challengeToSend.setMacAddress(challenge.getMacAddress());
            byte[] bArr = new byte[16];
            new Random().nextBytes(bArr);
            this.challengeToSend.setChallenge(bArr);
            message.addDataStructure(this.challengeToSend);
            this.support.sendToDevice(message);
        } catch (Exception e) {
            logger.error("Failed to create response to challenge: " + e.getMessage());
        }
    }

    private void handleProbeReply(Message message) {
        ProbeReply probeReply = (ProbeReply) getTypeFromReply(ProbeReply.class, message);
        if (probeReply == null) {
            throw new IllegalArgumentException("Message does not contain the required datastructure ProbeReply");
        }
        ChallengeResponse response = (ChallengeResponse) getTypeFromReply(ChallengeResponse.class, message);
        if (response == null || Arrays.equals(response.getResponse(), createResponse(this.challengeToSend))) {
            this.support.getDevice().setFirmwareVersion(String.valueOf(probeReply.getFirmwareVersion()));
            this.support.onAuthenticationFinished();
            return;
        }
        throw new SecurityException("Response is not the one expected!");
    }

    private byte[] createResponse(Challenge challenge) {
        try {
            ByteBuffer allocate = ByteBuffer.allocate(challenge.getChallenge().length + challenge.getMacAddress().getBytes().length + "2EM5zNP37QzM00hmP6BFTD92nG15XwNd".getBytes().length);
            allocate.put(challenge.getChallenge());
            allocate.put(challenge.getMacAddress().getBytes());
            allocate.put("2EM5zNP37QzM00hmP6BFTD92nG15XwNd".getBytes());
            return MessageDigest.getInstance("SHA1").digest(allocate.array());
        } catch (NoSuchAlgorithmException e) {
            logger.error("Failed to create response to challenge: " + e.getMessage());
            return new byte[0];
        }
    }

    private <T extends WithingsStructure> T getTypeFromReply(Class<T> type, Message message) {
        Iterator<WithingsStructure> it = message.getDataStructures().iterator();
        while (it.hasNext()) {
            T t = (T) it.next();
            if (type.isInstance(t)) {
                return t;
            }
        }
        return null;
    }
}

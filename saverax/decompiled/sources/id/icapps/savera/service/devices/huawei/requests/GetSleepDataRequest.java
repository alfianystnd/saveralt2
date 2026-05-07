package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FitnessData;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetSleepDataRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetSleepDataRequest.class);
    private final short count;
    private final short maxCount;

    public GetSleepDataRequest(HuaweiSupportProvider support, short maxCount, short count) {
        super(support);
        this.serviceId = (byte) 7;
        this.commandId = (byte) 13;
        this.maxCount = maxCount;
        this.count = count;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new FitnessData.MessageData.Request(this.paramsProvider, this.commandId, this.count).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof FitnessData.MessageData.SleepResponse)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, FitnessData.MessageData.SleepResponse.class);
        }
        FitnessData.MessageData.SleepResponse response = (FitnessData.MessageData.SleepResponse) this.receivedPacket;
        short receivedCount = response.number;
        if (receivedCount != this.count) {
            LOG.warn("Counts do not match");
        }
        for (FitnessData.MessageData.SleepResponse.SubContainer subContainer : response.containers) {
            int[] timestampInts = new int[6];
            for (int i = 0; i < 6; i++) {
                if (subContainer.timestamp[i] >= 0) {
                    timestampInts[i] = subContainer.timestamp[i];
                } else {
                    timestampInts[i] = subContainer.timestamp[i] & 255;
                }
            }
            int timestamp = (timestampInts[0] << 24) + (timestampInts[1] << 16) + (timestampInts[2] << 8) + timestampInts[3];
            int durationInt = (timestampInts[4] << 8) + timestampInts[5];
            short duration = (short) (durationInt * 60);
            this.supportProvider.addSleepActivity(timestamp, timestamp + duration, subContainer.type, (byte) 13);
        }
        if (this.count + 1 < this.maxCount) {
            GetSleepDataRequest nextRequest = new GetSleepDataRequest(this.supportProvider, this.maxCount, (short) (this.count + 1));
            nextRequest.setFinalizeReq(this.finalizeReq);
            nextRequest(nextRequest);
        }
    }
}

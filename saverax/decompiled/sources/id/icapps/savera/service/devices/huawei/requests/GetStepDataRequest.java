package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FitnessData;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetStepDataRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetStepDataRequest.class);
    short count;
    short maxCount;

    public GetStepDataRequest(HuaweiSupportProvider support, short maxCount, short count) {
        super(support);
        this.serviceId = (byte) 7;
        this.commandId = (byte) 11;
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
        short steps;
        short calories;
        short distance;
        if (!(this.receivedPacket instanceof FitnessData.MessageData.StepResponse)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, FitnessData.MessageData.StepResponse.class);
        }
        FitnessData.MessageData.StepResponse response = (FitnessData.MessageData.StepResponse) this.receivedPacket;
        if (response.number != this.count) {
            LOG.warn("Counts do not match! Received: " + ((int) response.number) + ", expected: " + ((int) this.count));
            this.count = response.number;
        }
        for (FitnessData.MessageData.StepResponse.SubContainer subContainer : response.containers) {
            int dataTimestamp = subContainer.timestamp;
            if (subContainer.parsedData != null) {
                short steps2 = (short) subContainer.steps;
                short calories2 = (short) subContainer.calories;
                short distance2 = (short) subContainer.distance;
                byte heartrate = (byte) subContainer.heartrate;
                byte spo = (byte) subContainer.spo;
                if (steps2 != -1) {
                    steps = steps2;
                } else {
                    steps = 0;
                }
                if (calories2 != -1) {
                    calories = calories2;
                } else {
                    calories = 0;
                }
                if (distance2 != -1) {
                    distance = distance2;
                } else {
                    distance = 0;
                }
                for (FitnessData.MessageData.StepResponse.SubContainer.C2066TV tv : subContainer.unknownTVs) {
                    LOG.warn("Unknown tag in step data: " + tv);
                }
                this.supportProvider.addStepData(dataTimestamp, steps, calories, distance, spo, heartrate);
            } else {
                LOG.error(subContainer.parsedDataError);
            }
        }
        if (this.count + 1 < this.maxCount) {
            GetStepDataRequest nextRequest = new GetStepDataRequest(this.supportProvider, this.maxCount, (short) (this.count + 1));
            nextRequest.setFinalizeReq(this.finalizeReq);
            nextRequest(nextRequest);
        }
    }
}

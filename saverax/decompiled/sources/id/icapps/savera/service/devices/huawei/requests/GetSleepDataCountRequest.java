package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FitnessData;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetSleepDataCountRequest extends Request {
    private final int end;
    private final int start;

    public GetSleepDataCountRequest(HuaweiSupportProvider support, TransactionBuilder builder, int start, int end) {
        super(support, builder);
        this.serviceId = (byte) 7;
        this.commandId = (byte) 12;
        this.start = start;
        this.end = end;
    }

    public GetSleepDataCountRequest(HuaweiSupportProvider support, id.icapps.savera.service.btbr.TransactionBuilder builder, int start, int end) {
        super(support, builder);
        this.serviceId = (byte) 7;
        this.commandId = (byte) 12;
        this.start = start;
        this.end = end;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new FitnessData.MessageCount.Request(this.paramsProvider, this.commandId, this.start, this.end).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof FitnessData.MessageCount.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, FitnessData.MessageCount.Response.class);
        }
        short count = ((FitnessData.MessageCount.Response) this.receivedPacket).count;
        if (count > 0) {
            GetSleepDataRequest nextRequest = new GetSleepDataRequest(this.supportProvider, count, (short) 0);
            nextRequest.setFinalizeReq(this.finalizeReq);
            nextRequest(nextRequest);
        }
    }
}

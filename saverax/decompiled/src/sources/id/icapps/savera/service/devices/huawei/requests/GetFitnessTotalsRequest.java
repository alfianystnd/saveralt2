package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.FitnessData;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetFitnessTotalsRequest extends Request {
    public GetFitnessTotalsRequest(HuaweiSupportProvider support) {
        super(support);
        this.serviceId = (byte) 7;
        this.commandId = (byte) 3;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new FitnessData.FitnessTotals.Request(this.paramsProvider).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof FitnessData.FitnessTotals.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, FitnessData.FitnessTotals.Response.class);
        }
        int totalSteps = ((FitnessData.FitnessTotals.Response) this.receivedPacket).totalSteps;
        int totalCalories = ((FitnessData.FitnessTotals.Response) this.receivedPacket).totalCalories;
        int totalDistance = ((FitnessData.FitnessTotals.Response) this.receivedPacket).totalDistance;
        this.supportProvider.addTotalFitnessData(totalSteps, totalCalories, totalDistance);
    }
}

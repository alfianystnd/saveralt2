package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Workout;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;

/* loaded from: classes10.dex */
public class GetWorkoutCountRequest extends Request {
    private final int end;
    private final int start;

    public GetWorkoutCountRequest(HuaweiSupportProvider support, TransactionBuilder builder, int start, int end) {
        super(support, builder);
        this.serviceId = (byte) 23;
        this.commandId = (byte) 7;
        this.start = start;
        this.end = end;
    }

    public GetWorkoutCountRequest(HuaweiSupportProvider support, id.icapps.savera.service.btbr.TransactionBuilder builder, int start, int end) {
        super(support, builder);
        this.serviceId = (byte) 23;
        this.commandId = (byte) 7;
        this.start = start;
        this.end = end;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Workout.WorkoutCount.Request(this.paramsProvider, this.start, this.end).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof Workout.WorkoutCount.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Workout.WorkoutCount.Response.class);
        }
        Workout.WorkoutCount.Response packet = (Workout.WorkoutCount.Response) this.receivedPacket;
        if (packet.count != packet.workoutNumbers.size()) {
            throw new Request.WorkoutParseException("Packet count and workout numbers size do not match.");
        }
        if (packet.count > 0) {
            GetWorkoutTotalsRequest nextRequest = new GetWorkoutTotalsRequest(this.supportProvider, packet.workoutNumbers.remove(0), packet.workoutNumbers);
            nextRequest.setFinalizeReq(this.finalizeReq);
            nextRequest(nextRequest);
        }
    }
}

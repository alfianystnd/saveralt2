package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Workout;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.HuaweiWorkoutGbParser;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetWorkoutPaceRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetWorkoutPaceRequest.class);
    Long databaseId;
    short number;
    List<Workout.WorkoutCount.Response.WorkoutNumbers> remainder;
    Workout.WorkoutCount.Response.WorkoutNumbers workoutNumbers;

    public GetWorkoutPaceRequest(HuaweiSupportProvider support, Workout.WorkoutCount.Response.WorkoutNumbers workoutNumbers, List<Workout.WorkoutCount.Response.WorkoutNumbers> remainder, short number, Long databaseId) {
        super(support);
        this.serviceId = (byte) 23;
        this.commandId = (byte) 12;
        this.workoutNumbers = workoutNumbers;
        this.remainder = remainder;
        this.number = number;
        this.databaseId = databaseId;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Workout.WorkoutPace.Request(this.paramsProvider, this.workoutNumbers.workoutNumber, this.number).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof Workout.WorkoutPace.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Workout.WorkoutPace.Response.class);
        }
        Workout.WorkoutPace.Response packet = (Workout.WorkoutPace.Response) this.receivedPacket;
        if (packet.workoutNumber != this.workoutNumbers.workoutNumber) {
            throw new Request.WorkoutParseException("Incorrect workout number!");
        }
        if (packet.paceNumber != this.number) {
            throw new Request.WorkoutParseException("Incorrect pace number!");
        }
        LOG.info("Workout {} pace {}:", Short.valueOf(this.workoutNumbers.workoutNumber), Short.valueOf(this.number));
        LOG.info("Workout  : " + ((int) packet.workoutNumber));
        LOG.info("Pace     : " + ((int) packet.paceNumber));
        LOG.info("Block num: " + packet.blocks.size());
        LOG.info("Blocks   : " + Arrays.toString(packet.blocks.toArray()));
        this.supportProvider.addWorkoutPaceData(this.databaseId, packet.blocks, packet.paceNumber);
        if (this.workoutNumbers.paceCount > this.number + 1) {
            GetWorkoutPaceRequest nextRequest = new GetWorkoutPaceRequest(this.supportProvider, this.workoutNumbers, this.remainder, (short) (this.number + 1), this.databaseId);
            nextRequest.setFinalizeReq(this.finalizeReq);
            nextRequest(nextRequest);
        } else {
            new HuaweiWorkoutGbParser(getDevice()).parseWorkout(this.databaseId);
            this.supportProvider.downloadWorkoutGpsFiles(this.workoutNumbers.workoutNumber, this.databaseId, new Runnable() { // from class: id.icapps.savera.service.devices.huawei.requests.GetWorkoutPaceRequest.1
                @Override // java.lang.Runnable
                public void run() {
                    if (!GetWorkoutPaceRequest.this.remainder.isEmpty()) {
                        GetWorkoutTotalsRequest nextRequest2 = new GetWorkoutTotalsRequest(GetWorkoutPaceRequest.this.supportProvider, GetWorkoutPaceRequest.this.remainder.remove(0), GetWorkoutPaceRequest.this.remainder);
                        nextRequest2.setFinalizeReq(GetWorkoutPaceRequest.this.finalizeReq);
                        try {
                            nextRequest2.doPerform();
                            return;
                        } catch (IOException e) {
                            GetWorkoutPaceRequest.this.finalizeReq.handleException(new Request.ResponseParseException("Cannot send next request", e));
                            return;
                        }
                    }
                    GetWorkoutPaceRequest.this.supportProvider.endOfWorkoutSync();
                }
            });
        }
    }
}

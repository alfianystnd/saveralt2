package id.icapps.savera.service.devices.huawei.requests;

import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Workout;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.HuaweiWorkoutGbParser;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.io.IOException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class GetWorkoutTotalsRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetWorkoutTotalsRequest.class);
    List<Workout.WorkoutCount.Response.WorkoutNumbers> remainder;
    Workout.WorkoutCount.Response.WorkoutNumbers workoutNumbers;

    public GetWorkoutTotalsRequest(HuaweiSupportProvider support, Workout.WorkoutCount.Response.WorkoutNumbers workoutNumbers, List<Workout.WorkoutCount.Response.WorkoutNumbers> remainder) {
        super(support);
        this.serviceId = (byte) 23;
        this.commandId = (byte) 8;
        this.workoutNumbers = workoutNumbers;
        this.remainder = remainder;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Workout.WorkoutTotals.Request(this.paramsProvider, this.workoutNumbers.workoutNumber).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof Workout.WorkoutTotals.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Workout.WorkoutTotals.Response.class);
        }
        Workout.WorkoutTotals.Response packet = (Workout.WorkoutTotals.Response) this.receivedPacket;
        if (packet.number != this.workoutNumbers.workoutNumber) {
            throw new Request.WorkoutParseException("Incorrect workout number!");
        }
        LOG.info("Workout {} totals:", Short.valueOf(this.workoutNumbers.workoutNumber));
        LOG.info("Number  : " + ((int) packet.number));
        LOG.info("Status  : " + ((int) packet.status));
        LOG.info("Start   : " + packet.startTime);
        LOG.info("End     : " + packet.endTime);
        LOG.info("Calories: " + packet.calories);
        LOG.info("Distance: " + packet.distance);
        LOG.info("Steps   : " + packet.stepCount);
        LOG.info("Time    : " + packet.totalTime);
        LOG.info("Duration: " + packet.duration);
        LOG.info("Type    : " + ((int) packet.type));
        Long databaseId = this.supportProvider.addWorkoutTotalsData(packet);
        if (this.workoutNumbers.dataCount > 0) {
            GetWorkoutDataRequest nextRequest = new GetWorkoutDataRequest(this.supportProvider, this.workoutNumbers, this.remainder, (short) 0, databaseId);
            nextRequest.setFinalizeReq(this.finalizeReq);
            nextRequest(nextRequest);
        } else if (this.workoutNumbers.paceCount > 0) {
            GetWorkoutPaceRequest nextRequest2 = new GetWorkoutPaceRequest(this.supportProvider, this.workoutNumbers, this.remainder, (short) 0, databaseId);
            nextRequest2.setFinalizeReq(this.finalizeReq);
            nextRequest(nextRequest2);
        } else {
            new HuaweiWorkoutGbParser(getDevice()).parseWorkout(databaseId);
            this.supportProvider.downloadWorkoutGpsFiles(this.workoutNumbers.workoutNumber, databaseId, new Runnable() { // from class: id.icapps.savera.service.devices.huawei.requests.GetWorkoutTotalsRequest.1
                @Override // java.lang.Runnable
                public void run() {
                    if (!GetWorkoutTotalsRequest.this.remainder.isEmpty()) {
                        GetWorkoutTotalsRequest nextRequest3 = new GetWorkoutTotalsRequest(GetWorkoutTotalsRequest.this.supportProvider, GetWorkoutTotalsRequest.this.remainder.remove(0), GetWorkoutTotalsRequest.this.remainder);
                        nextRequest3.setFinalizeReq(GetWorkoutTotalsRequest.this.finalizeReq);
                        try {
                            nextRequest3.doPerform();
                            return;
                        } catch (IOException e) {
                            GetWorkoutTotalsRequest.this.finalizeReq.handleException(new Request.ResponseParseException("Cannot send next request", e));
                            return;
                        }
                    }
                    GetWorkoutTotalsRequest.this.supportProvider.endOfWorkoutSync();
                }
            });
        }
    }
}

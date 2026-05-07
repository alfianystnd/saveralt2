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
public class GetWorkoutDataRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GetWorkoutDataRequest.class);
    Long databaseId;
    short number;
    List<Workout.WorkoutCount.Response.WorkoutNumbers> remainder;
    Workout.WorkoutCount.Response.WorkoutNumbers workoutNumbers;

    public GetWorkoutDataRequest(HuaweiSupportProvider support, Workout.WorkoutCount.Response.WorkoutNumbers workoutNumbers, List<Workout.WorkoutCount.Response.WorkoutNumbers> remainder, short number, Long databaseId) {
        super(support);
        this.serviceId = (byte) 23;
        this.commandId = (byte) 10;
        this.workoutNumbers = workoutNumbers;
        this.remainder = remainder;
        this.number = number;
        this.databaseId = databaseId;
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        try {
            return new Workout.WorkoutData.Request(this.paramsProvider, this.workoutNumbers.workoutNumber, this.number).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() throws Request.ResponseParseException {
        if (!(this.receivedPacket instanceof Workout.WorkoutData.Response)) {
            throw new Request.ResponseTypeMismatchException(this.receivedPacket, Workout.WorkoutData.Response.class);
        }
        Workout.WorkoutData.Response packet = (Workout.WorkoutData.Response) this.receivedPacket;
        if (packet.workoutNumber != this.workoutNumbers.workoutNumber) {
            throw new Request.WorkoutParseException("Incorrect workout number!");
        }
        if (packet.dataNumber != this.number) {
            throw new Request.WorkoutParseException("Incorrect data number!");
        }
        LOG.info("Workout {} data {}:", Short.valueOf(this.workoutNumbers.workoutNumber), Short.valueOf(this.number));
        LOG.info("Workout : " + ((int) packet.workoutNumber));
        LOG.info("Data num: " + ((int) packet.dataNumber));
        LOG.info("Header  : " + Arrays.toString(packet.rawHeader));
        LOG.info("Header  : " + packet.header);
        LOG.info("Data    : " + Arrays.toString(packet.rawData));
        LOG.info("Data    : " + Arrays.toString(packet.dataList.toArray()));
        LOG.info("Bitmap  : " + ((int) packet.innerBitmap));
        this.supportProvider.addWorkoutSampleData(this.databaseId, packet.dataList);
        if (this.workoutNumbers.dataCount > this.number + 1) {
            GetWorkoutDataRequest nextRequest = new GetWorkoutDataRequest(this.supportProvider, this.workoutNumbers, this.remainder, (short) (this.number + 1), this.databaseId);
            nextRequest.setFinalizeReq(this.finalizeReq);
            nextRequest(nextRequest);
        } else if (this.workoutNumbers.paceCount > 0) {
            GetWorkoutPaceRequest nextRequest2 = new GetWorkoutPaceRequest(this.supportProvider, this.workoutNumbers, this.remainder, (short) 0, this.databaseId);
            nextRequest2.setFinalizeReq(this.finalizeReq);
            nextRequest(nextRequest2);
        } else {
            new HuaweiWorkoutGbParser(getDevice()).parseWorkout(this.databaseId);
            this.supportProvider.downloadWorkoutGpsFiles(this.workoutNumbers.workoutNumber, this.databaseId, new Runnable() { // from class: id.icapps.savera.service.devices.huawei.requests.GetWorkoutDataRequest.1
                @Override // java.lang.Runnable
                public void run() {
                    if (!GetWorkoutDataRequest.this.remainder.isEmpty()) {
                        GetWorkoutTotalsRequest nextRequest3 = new GetWorkoutTotalsRequest(GetWorkoutDataRequest.this.supportProvider, GetWorkoutDataRequest.this.remainder.remove(0), GetWorkoutDataRequest.this.remainder);
                        nextRequest3.setFinalizeReq(GetWorkoutDataRequest.this.finalizeReq);
                        try {
                            nextRequest3.doPerform();
                            return;
                        } catch (IOException e) {
                            GetWorkoutDataRequest.this.finalizeReq.handleException(new Request.ResponseParseException("Cannot send next request", e));
                            return;
                        }
                    }
                    GetWorkoutDataRequest.this.supportProvider.endOfWorkoutSync();
                }
            });
        }
    }
}

package id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming;

import android.content.Context;
import android.location.LocationManager;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.Device;
import id.icapps.savera.entities.User;
import id.icapps.savera.externalevents.opentracks.OpenTracksController;
import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.service.devices.withingssteelhr.activity.WithingsActivityType;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.LiveWorkoutEnd;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.LiveWorkoutPauseState;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.LiveWorkoutStart;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WorkoutGpsState;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WorkoutType;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.WithingsMessage;
import id.icapps.savera.util.C2505GB;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class LiveWorkoutHandler implements IncomingMessageHandler {
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) LiveWorkoutHandler.class);
    private BaseActivitySummary baseActivitySummary;
    private final WithingsSteelHRDeviceSupport support;

    public LiveWorkoutHandler(WithingsSteelHRDeviceSupport support) {
        this.support = support;
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming.IncomingMessageHandler
    public void handleMessage(Message message) {
        List<WithingsStructure> data = message.getDataStructures();
        if (data != null) {
            handleLiveData(data);
        }
    }

    private void handleLiveData(List<WithingsStructure> dataList) {
        for (WithingsStructure data : dataList) {
            switch (data.getType()) {
                case 2409:
                    handleType((WorkoutType) data);
                    break;
                case 2418:
                    handleStart((LiveWorkoutStart) data);
                    break;
                case 2419:
                    handleEnd((LiveWorkoutEnd) data);
                    break;
                case 2439:
                    handlePause((LiveWorkoutPauseState) data);
                    break;
                default:
                    logger.info("Received yet unhandled live workout data of type '" + ((int) data.getType()) + "' with data '" + C2505GB.hexdump(data.getRawData()) + "'.");
                    break;
            }
        }
    }

    private void handleStart(LiveWorkoutStart workoutStart) {
        sendGpsState();
        if (this.baseActivitySummary == null) {
            this.baseActivitySummary = new BaseActivitySummary();
        }
        this.baseActivitySummary.setStartTime(workoutStart.getStarttime());
    }

    private void handlePause(LiveWorkoutPauseState workoutPause) {
        if (workoutPause.getStarttime() == null) {
            if (workoutPause.getLengthInSeconds() > 0) {
                logger.info("Got workout pause end with duration: " + workoutPause.getLengthInSeconds());
                return;
            } else {
                logger.info("Currently no pause happened");
                return;
            }
        }
        logger.info("Got workout pause started at: " + workoutPause.getStarttime());
    }

    private void handleEnd(LiveWorkoutEnd workoutEnd) {
        OpenTracksController.stopRecording(this.support.getContext());
        this.baseActivitySummary.setEndTime(workoutEnd.getEndtime());
        saveBaseActivitySummary();
        this.baseActivitySummary = null;
    }

    private void handleType(WorkoutType workoutType) {
        WithingsActivityType withingsWorkoutType = WithingsActivityType.fromCode(workoutType.getActivityType());
        OpenTracksController.startRecording(this.support.getContext(), withingsWorkoutType.toActivityKind());
        if (this.baseActivitySummary == null) {
            this.baseActivitySummary = new BaseActivitySummary();
        }
        this.baseActivitySummary.setActivityKind(withingsWorkoutType.toActivityKind().getCode());
    }

    private void sendGpsState() {
        Message message = new WithingsMessage((short) 16701, (WithingsStructure) new WorkoutGpsState(isGpsEnabled()));
        this.support.sendToDevice(message);
    }

    private boolean isGpsEnabled() {
        Context context = this.support.getContext();
        this.support.getContext();
        LocationManager manager = (LocationManager) context.getSystemService("location");
        return manager.isProviderEnabled(C2505GB.NOTIFICATION_CHANNEL_ID_GPS);
    }

    private void saveBaseActivitySummary() {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DaoSession session = dbHandler.getDaoSession();
                Device device = DBHelper.getDevice(this.support.getDevice(), session);
                User user = DBHelper.getUser(session);
                this.baseActivitySummary.setDevice(device);
                this.baseActivitySummary.setUser(user);
                session.getBaseActivitySummaryDao().insertOrReplace(this.baseActivitySummary);
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            C2505GB.toast(this.support.getContext(), "Error saving activity summary", 1, 3, ex);
        }
    }
}

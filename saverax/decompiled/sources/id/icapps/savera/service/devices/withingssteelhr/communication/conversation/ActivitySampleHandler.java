package id.icapps.savera.service.devices.withingssteelhr.communication.conversation;

import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.withingssteelhr.WithingsSteelHRSampleProvider;
import id.icapps.savera.entities.WithingsSteelHRActivitySample;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport;
import id.icapps.savera.service.devices.withingssteelhr.activity.ActivityEntry;
import id.icapps.savera.service.devices.withingssteelhr.activity.WithingsActivityType;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ActivityHeartrate;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ActivitySampleCalories;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ActivitySampleCalories2;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ActivitySampleDuration;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ActivitySampleMovement;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ActivitySampleSleep;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ActivitySampleTime;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WorkoutType;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import id.icapps.savera.util.C2505GB;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes12.dex */
public class ActivitySampleHandler extends AbstractResponseHandler {
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) ActivitySampleHandler.class);
    private List<ActivityEntry> activityEntries;
    private ActivityEntry activityEntry;
    private List<ActivityEntry> heartrateEntries;

    public ActivitySampleHandler(WithingsSteelHRDeviceSupport support) {
        super(support);
        this.activityEntries = new ArrayList();
        this.heartrateEntries = new ArrayList();
    }

    @Override // id.icapps.savera.service.devices.withingssteelhr.communication.conversation.ResponseHandler
    public void handleResponse(Message response) {
        List<WithingsStructure> data = response.getDataStructures();
        if (data != null) {
            handleActivityData(data, response.getType());
        }
    }

    public void onSyncFinished() {
        mergeHeartrateSamplesIntoActivitySammples();
        saveData();
    }

    private void handleActivityData(List<WithingsStructure> dataList, short activityType) {
        for (WithingsStructure data : dataList) {
            switch (data.getType()) {
                case 1537:
                    handleTimestamp(data, activityType);
                    break;
                case 1538:
                    handleDuration(data);
                    break;
                case 1539:
                    handleMovement(data);
                    break;
                case 1540:
                    handleWalk(data);
                    break;
                case 1541:
                    handleRun(data);
                    break;
                case 1543:
                    handleSleep(data);
                    break;
                case 1544:
                    handleCalories1(data);
                    break;
                case 1546:
                    handleCalories2(data);
                    break;
                case 1549:
                    handleSwim(data);
                    break;
                case 2345:
                    handleHeartrate(data);
                    break;
                case 2409:
                    handleWorkoutType(data);
                    break;
                default:
                    logger.info("Received yet unhandled activity data of type '{}' with data '{}'.", Short.valueOf(data.getType()), C2505GB.hexdump(data.getRawData()));
                    break;
            }
        }
        if (this.activityEntry != null) {
            addToList(this.activityEntry);
        }
    }

    private void handleTimestamp(WithingsStructure data, short activityType) {
        if (this.activityEntry != null) {
            addToList(this.activityEntry);
        }
        this.activityEntry = new ActivityEntry();
        this.activityEntry.setIsHeartrate(activityType == 2344);
        this.activityEntry.setTimestamp((int) (((ActivitySampleTime) data).getDate().getTime() / 1000));
    }

    private void handleWorkoutType(WithingsStructure data) {
        WithingsActivityType activityType = WithingsActivityType.fromCode(((WorkoutType) data).getActivityType());
        this.activityEntry.setRawKind(activityType.toActivityKind().getCode());
    }

    private void handleDuration(WithingsStructure data) {
        this.activityEntry.setDuration(((ActivitySampleDuration) data).getDuration());
    }

    private void handleHeartrate(WithingsStructure data) {
        this.activityEntry.setIsHeartrate(((ActivityHeartrate) data).getHeartrate());
    }

    private void handleMovement(WithingsStructure data) {
        this.activityEntry.setRawKind(ActivityKind.UNKNOWN.getCode());
        this.activityEntry.setSteps(((ActivitySampleMovement) data).getSteps());
        this.activityEntry.setDistance(((ActivitySampleMovement) data).getDistance());
    }

    private void handleWalk(WithingsStructure data) {
        this.activityEntry.setRawKind(ActivityKind.WALKING.getCode());
    }

    private void handleRun(WithingsStructure data) {
        this.activityEntry.setRawKind(ActivityKind.RUNNING.getCode());
    }

    private void handleSwim(WithingsStructure data) {
        this.activityEntry.setRawKind(ActivityKind.SWIMMING.getCode());
    }

    private void handleSleep(WithingsStructure data) {
        ActivityKind sleepType;
        switch (((ActivitySampleSleep) data).getSleepType()) {
            case 0:
                sleepType = ActivityKind.LIGHT_SLEEP;
                this.activityEntry.setRawIntensity(10);
                break;
            case 1:
            default:
                sleepType = ActivityKind.LIGHT_SLEEP;
                this.activityEntry.setRawIntensity(50);
                break;
            case 2:
                sleepType = ActivityKind.DEEP_SLEEP;
                this.activityEntry.setRawIntensity(70);
                break;
            case 3:
                sleepType = ActivityKind.REM_SLEEP;
                this.activityEntry.setRawIntensity(80);
                break;
        }
        this.activityEntry.setRawKind(sleepType.getCode());
    }

    private void handleCalories1(WithingsStructure data) {
        this.activityEntry.setRawIntensity(((ActivitySampleCalories) data).getMet());
        this.activityEntry.setCalories(((ActivitySampleCalories) data).getCalories());
    }

    private void handleCalories2(WithingsStructure data) {
        this.activityEntry.setRawIntensity(((ActivitySampleCalories2) data).getMet());
        this.activityEntry.setCalories(((ActivitySampleCalories2) data).getCalories());
    }

    private void addToList(ActivityEntry activityEntry) {
        if (activityEntry.isHeartrate()) {
            this.heartrateEntries.add(activityEntry);
        } else {
            this.activityEntries.add(activityEntry);
        }
    }

    private void saveData() {
        List<WithingsSteelHRActivitySample> activitySamples = new ArrayList<>();
        for (ActivityEntry activityEntry : this.activityEntries) {
            convertToSampleAndAddToList(activitySamples, activityEntry);
        }
        for (ActivityEntry activityEntry2 : this.heartrateEntries) {
            convertToSampleAndAddToList(activitySamples, activityEntry2);
        }
        writeToDB(activitySamples);
    }

    private void writeToDB(List<WithingsSteelHRActivitySample> activitySamples) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                Long userId = DBHelper.getUser(dbHandler.getDaoSession()).getId();
                Long deviceId = DBHelper.getDevice(this.device, dbHandler.getDaoSession()).getId();
                WithingsSteelHRSampleProvider provider = new WithingsSteelHRSampleProvider(this.device, dbHandler.getDaoSession());
                for (WithingsSteelHRActivitySample sample : activitySamples) {
                    sample.setDeviceId(deviceId.longValue());
                    sample.setUserId(userId.longValue());
                }
                provider.addGBActivitySamples((WithingsSteelHRActivitySample[]) activitySamples.toArray(new WithingsSteelHRActivitySample[0]));
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception ex) {
            logger.warn("Error saving activity data: " + ex.getLocalizedMessage());
        }
    }

    private void mergeHeartrateSamplesIntoActivitySammples() {
        for (ActivityEntry heartrateEntry : this.heartrateEntries) {
            for (ActivityEntry activityEntry : this.activityEntries) {
                if (doActivitiesOverlap(heartrateEntry, activityEntry)) {
                    updateHeartrateEntry(heartrateEntry, activityEntry);
                }
            }
        }
    }

    private boolean doActivitiesOverlap(ActivityEntry heartrateEntry, ActivityEntry activityEntry) {
        return activityEntry.getTimestamp() <= heartrateEntry.getTimestamp() && activityEntry.getTimestamp() + activityEntry.getDuration() >= heartrateEntry.getTimestamp();
    }

    private void updateHeartrateEntry(ActivityEntry heartRateEntry, ActivityEntry activityEntry) {
        heartRateEntry.setRawKind(activityEntry.getRawKind());
        heartRateEntry.setRawIntensity(activityEntry.getRawIntensity());
        heartRateEntry.setDuration(activityEntry.getDuration() - (heartRateEntry.getTimestamp() - activityEntry.getTimestamp()));
        if (heartRateEntry.getTimestamp() == activityEntry.getTimestamp()) {
            heartRateEntry.setSteps(activityEntry.getSteps());
            heartRateEntry.setDistance(activityEntry.getDistance());
            heartRateEntry.setCalories(activityEntry.getCalories());
        }
    }

    private void convertToSampleAndAddToList(List<WithingsSteelHRActivitySample> activitySamples, ActivityEntry activityEntry) {
        WithingsSteelHRActivitySample sample = new WithingsSteelHRActivitySample();
        sample.setTimestamp(activityEntry.getTimestamp());
        sample.setDuration(activityEntry.getDuration());
        sample.setHeartRate(activityEntry.getHeartrate());
        sample.setSteps(activityEntry.getSteps());
        sample.setRawKind(activityEntry.getRawKind());
        sample.setCalories(activityEntry.getCalories());
        sample.setDistance(activityEntry.getDistance());
        sample.setRawIntensity(activityEntry.getRawIntensity());
        activitySamples.add(sample);
    }
}

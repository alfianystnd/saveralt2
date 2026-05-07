package id.icapps.savera.devices.lenovo.watchxplus;

import de.greenrobot.dao.AbstractDao;
import de.greenrobot.dao.Property;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.AbstractSampleProvider;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.WatchXPlusActivitySample;
import id.icapps.savera.entities.WatchXPlusActivitySampleDao;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class WatchXPlusSampleProvider extends AbstractSampleProvider<WatchXPlusActivitySample> {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) WatchXPlusSampleProvider.class);
    private GBDevice mDevice;
    private DaoSession mSession;
    private final float movementDivisor;

    public WatchXPlusSampleProvider(GBDevice device, DaoSession session) {
        super(device, session);
        this.movementDivisor = 950.0f;
        this.mSession = session;
        this.mDevice = device;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public ActivityKind normalizeType(int rawType) {
        return ActivityKind.fromCode(rawType);
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public int toRawActivityKind(ActivityKind activityKind) {
        LOG.debug("toRawActivityKind: {}", activityKind);
        return activityKind.getCode();
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public float normalizeIntensity(int rawIntensity) {
        if (rawIntensity <= 0) {
            float newIntensity = rawIntensity;
            return newIntensity;
        }
        float newIntensity2 = rawIntensity / 950.0f;
        return newIntensity2;
    }

    @Override // id.icapps.savera.devices.SampleProvider
    public WatchXPlusActivitySample createActivitySample() {
        return new WatchXPlusActivitySample();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    public AbstractDao<WatchXPlusActivitySample, ?> getSampleDao() {
        return getSession().getWatchXPlusActivitySampleDao();
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getRawKindSampleProperty() {
        return WatchXPlusActivitySampleDao.Properties.RawKind;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getTimestampSampleProperty() {
        return WatchXPlusActivitySampleDao.Properties.Timestamp;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider
    protected Property getDeviceIdentifierSampleProperty() {
        return WatchXPlusActivitySampleDao.Properties.DeviceId;
    }

    private List<WatchXPlusActivitySample> checkActivityData(List<WatchXPlusActivitySample> samples, int notMeasuredTS, int notWornTS) {
        int oldTS = samples.get(0).getTimestamp();
        for (int i = 0; i < samples.size(); i++) {
            int newTS = samples.get(i).getTimestamp();
            if (newTS - oldTS < notMeasuredTS) {
                oldTS = samples.get(i).getTimestamp();
            } else if (newTS - oldTS > notMeasuredTS && newTS - oldTS < notWornTS) {
                samples.get(i - 1).setRawKind(ActivityKind.NOT_MEASURED.getCode());
                samples.get(i).setRawKind(ActivityKind.NOT_MEASURED.getCode());
                oldTS = samples.get(i).getTimestamp();
            } else if (newTS - oldTS > notWornTS) {
                samples.get(i - 1).setRawKind(ActivityKind.NOT_WORN.getCode());
                samples.get(i).setRawKind(ActivityKind.NOT_WORN.getCode());
                oldTS = samples.get(i).getTimestamp();
            }
        }
        return samples;
    }

    @Override // id.icapps.savera.devices.AbstractSampleProvider, id.icapps.savera.devices.SampleProvider
    public List<WatchXPlusActivitySample> getAllActivitySamples(int timestamp_from, int timestamp_to) {
        boolean secondBlock;
        int next_block;
        int newSleepStartIndex_1;
        int newSleepStopIndex_1;
        int next_block2;
        int newIntensity;
        int newSleepStartIndex_2;
        int newSleepStopIndex_2;
        int countNextSleepStop_2;
        int newSleepStopIndex_12;
        int newSleepStartIndex_12;
        boolean showRawData = GBApplication.getDeviceSpecificSharedPrefs(this.mDevice.getAddress()).getBoolean(WatchXPlusConstants.PREF_SHOW_RAW_GRAPH, false);
        if (showRawData) {
            return getGBActivitySamples(timestamp_from, timestamp_to);
        }
        List<WatchXPlusActivitySample> samples = getGBActivitySamples(timestamp_from, timestamp_to);
        int numEntries = samples.size();
        if (numEntries < 3) {
            return samples;
        }
        List<WatchXPlusActivitySample> resultList = new ArrayList<>(numEntries);
        int seekAhead = 10;
        boolean secondBlock2 = false;
        int sleepStartIndex_1 = 0;
        int sleepStopIndex_1 = numEntries;
        int countNextSleepStart_1 = 0;
        int countNextSleepStop_1 = 0;
        for (int i = 0; i < numEntries; i++) {
            if (samples.get(i).getRawKind() == ActivityKind.DEEP_SLEEP.getCode()) {
                samples.get(i).setRawIntensity(1000);
                if (sleepStartIndex_1 == 0) {
                    sleepStartIndex_1 = i;
                    sleepStopIndex_1 = sleepStartIndex_1;
                } else if (countNextSleepStart_1 == 0) {
                    countNextSleepStart_1 = i;
                    if (countNextSleepStart_1 - sleepStartIndex_1 > 10 * 3) {
                        sleepStartIndex_1 = countNextSleepStart_1;
                        sleepStopIndex_1 = sleepStartIndex_1;
                    }
                }
                if (i - sleepStopIndex_1 < 10 * 4) {
                    sleepStopIndex_1 = i;
                }
                countNextSleepStop_1 = i;
            }
        }
        int sleepStartIndex_2 = 0;
        int sleepStopIndex_2 = numEntries;
        int countNextSleepStart_2 = 0;
        int countNextSleepStop_22 = 0;
        int i2 = sleepStopIndex_1 + 1;
        while (i2 < numEntries) {
            boolean showRawData2 = showRawData;
            boolean secondBlock3 = secondBlock2;
            if (samples.get(i2).getRawKind() == ActivityKind.DEEP_SLEEP.getCode()) {
                if (sleepStartIndex_2 == 0) {
                    sleepStartIndex_2 = i2;
                    sleepStopIndex_2 = sleepStartIndex_2;
                } else if (countNextSleepStart_2 == 0) {
                    countNextSleepStart_2 = i2;
                    if (countNextSleepStart_2 - sleepStartIndex_2 > 10 * 3) {
                        sleepStartIndex_2 = countNextSleepStart_2;
                        sleepStopIndex_2 = sleepStartIndex_2;
                    }
                }
                if (i2 - sleepStopIndex_2 < 10 * 4) {
                    sleepStopIndex_2 = i2;
                }
                countNextSleepStop_22 = i2;
            }
            i2++;
            showRawData = showRawData2;
            secondBlock2 = secondBlock3;
        }
        boolean secondBlock4 = secondBlock2;
        if (sleepStartIndex_2 == 0) {
            secondBlock = secondBlock4;
        } else {
            secondBlock = true;
            LOG.info(" Found second block ");
        }
        LOG.info(" sleep_1 begin index:" + sleepStartIndex_1 + " next index: " + countNextSleepStart_1 + " sleep end index: " + sleepStopIndex_1 + " sleep end: " + countNextSleepStop_1);
        if (secondBlock) {
            LOG.info(" sleep_2 begin index:" + sleepStartIndex_2 + " next index: " + countNextSleepStart_2 + " sleep end index: " + sleepStopIndex_2 + " sleep end: " + countNextSleepStop_22);
        }
        if (!secondBlock) {
            next_block = numEntries;
        } else {
            int next_block3 = sleepStartIndex_2;
            next_block = next_block3;
        }
        if (sleepStartIndex_1 >= 10) {
            newSleepStartIndex_1 = sleepStartIndex_1 - 10;
        } else {
            newSleepStartIndex_1 = 0;
        }
        for (int i3 = 0; i3 < newSleepStartIndex_1; i3++) {
            if (samples.get(i3).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode()) {
                if (samples.get(i3).getRawIntensity() <= 300) {
                    samples.get(i3).setRawIntensity(200);
                } else if (samples.get(i3).getRawIntensity() <= 1000 && samples.get(i3).getRawIntensity() > 100) {
                    samples.get(i3).setRawIntensity(400);
                }
                if (samples.get(i3).getRawIntensity() > 1000) {
                    samples.get(i3).setRawIntensity(600);
                }
                samples.get(i3).setRawKind(1);
                resultList.add(samples.get(i3));
            } else {
                if (samples.get(i3).getRawKind() == ActivityKind.ACTIVITY.getCode()) {
                    if (i3 < newSleepStartIndex_1 - 3) {
                        if (samples.get(i3 + 1).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode() || samples.get(i3 + 2).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode() || samples.get(i3 + 3).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode()) {
                            samples.get(i3).setRawKind(1);
                        } else {
                            samples.get(i3).setRawIntensity(1000);
                        }
                    }
                } else {
                    samples.get(i3).setRawIntensity(1000);
                }
                resultList.add(samples.get(i3));
            }
        }
        int i4 = 10 * 2;
        if (i4 + sleepStopIndex_1 < next_block) {
            newSleepStopIndex_1 = (10 * 2) + sleepStopIndex_1;
        } else {
            newSleepStopIndex_1 = next_block;
        }
        boolean replaceActivity_1 = false;
        int i5 = newSleepStartIndex_1;
        while (i5 < newSleepStopIndex_1) {
            samples.get(i5);
            if (i5 >= sleepStartIndex_1) {
                newSleepStartIndex_12 = newSleepStartIndex_1;
            } else {
                int rawKind = samples.get(i5).getRawKind();
                newSleepStartIndex_12 = newSleepStartIndex_1;
                int newSleepStartIndex_13 = ActivityKind.LIGHT_SLEEP.getCode();
                if (rawKind == newSleepStartIndex_13) {
                    samples.get(i5).setRawIntensity(600);
                    resultList.add(samples.get(i5));
                    replaceActivity_1 = true;
                } else if (replaceActivity_1) {
                    samples.get(i5).setRawKind(2);
                    samples.get(i5).setRawIntensity(600);
                    resultList.add(samples.get(i5));
                } else {
                    samples.get(i5).setRawIntensity(600);
                    resultList.add(samples.get(i5));
                }
            }
            if (samples.get(i5).getRawKind() == ActivityKind.DEEP_SLEEP.getCode() || samples.get(i5).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode()) {
                if (samples.get(i5).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode()) {
                    if (i5 > 0) {
                        if (samples.get(i5 - 1).getHeartRate() > 0) {
                            samples.get(i5).setHeartRate(samples.get(i5 - 1).getHeartRate());
                        }
                    } else if (samples.get(i5 + 1).getHeartRate() > 0) {
                        samples.get(i5).setHeartRate(samples.get(i5 + 1).getHeartRate());
                    }
                    samples.get(i5).setRawIntensity(600);
                    resultList.add(samples.get(i5));
                } else {
                    samples.get(i5).setRawIntensity(1000);
                    resultList.add(samples.get(i5));
                }
            }
            if (samples.get(i5).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode() && i5 > sleepStopIndex_1) {
                samples.get(i5).setRawIntensity(600);
                resultList.add(samples.get(i5));
            }
            i5++;
            newSleepStartIndex_1 = newSleepStartIndex_12;
        }
        if (newSleepStopIndex_1 < next_block) {
            for (int i6 = newSleepStopIndex_1; i6 < next_block - 1; i6++) {
                if (samples.get(i6).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode()) {
                    if (samples.get(i6).getRawIntensity() <= 300) {
                        samples.get(i6).setRawIntensity(200);
                    } else if (samples.get(i6).getRawIntensity() <= 1000 && samples.get(i6).getRawIntensity() > 100) {
                        samples.get(i6).setRawIntensity(400);
                    }
                    if (samples.get(i6).getRawIntensity() > 1000) {
                        samples.get(i6).setRawIntensity(600);
                    }
                    samples.get(i6).setRawKind(1);
                    resultList.add(samples.get(i6));
                } else {
                    if (samples.get(i6).getRawKind() == ActivityKind.ACTIVITY.getCode()) {
                        if (i6 < next_block - 3) {
                            if (samples.get(i6 + 1).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode() || samples.get(i6 + 2).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode() || samples.get(i6 + 3).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode()) {
                                samples.get(i6).setRawKind(1);
                            } else {
                                samples.get(i6).setRawIntensity(1000);
                            }
                        }
                    } else {
                        samples.get(i6).setRawIntensity(1000);
                    }
                    resultList.add(samples.get(i6));
                }
            }
        }
        if (secondBlock) {
            boolean replaceActivity_2 = false;
            if (sleepStartIndex_2 >= next_block + 10) {
                newSleepStartIndex_2 = sleepStartIndex_2 - 10;
            } else {
                newSleepStartIndex_2 = next_block;
            }
            next_block2 = numEntries;
            if ((10 * 2) + sleepStopIndex_2 < next_block2) {
                newSleepStopIndex_2 = (10 * 2) + sleepStopIndex_2;
            } else {
                newSleepStopIndex_2 = next_block2;
            }
            int newSleepStartIndex_22 = newSleepStartIndex_2;
            while (newSleepStartIndex_22 < newSleepStopIndex_2) {
                samples.get(newSleepStartIndex_22);
                if (newSleepStartIndex_22 >= sleepStartIndex_2) {
                    countNextSleepStop_2 = countNextSleepStop_22;
                    newSleepStopIndex_12 = newSleepStopIndex_1;
                } else {
                    countNextSleepStop_2 = countNextSleepStop_22;
                    int countNextSleepStop_23 = samples.get(newSleepStartIndex_22).getRawKind();
                    newSleepStopIndex_12 = newSleepStopIndex_1;
                    int newSleepStopIndex_13 = ActivityKind.LIGHT_SLEEP.getCode();
                    if (countNextSleepStop_23 == newSleepStopIndex_13) {
                        samples.get(newSleepStartIndex_22).setRawIntensity(600);
                        resultList.add(samples.get(newSleepStartIndex_22));
                        replaceActivity_2 = true;
                    } else if (replaceActivity_2) {
                        samples.get(newSleepStartIndex_22).setRawKind(2);
                        samples.get(newSleepStartIndex_22).setRawIntensity(600);
                        resultList.add(samples.get(newSleepStartIndex_22));
                    } else {
                        samples.get(newSleepStartIndex_22).setRawIntensity(600);
                        resultList.add(samples.get(newSleepStartIndex_22));
                    }
                }
                if (samples.get(newSleepStartIndex_22).getRawKind() == ActivityKind.DEEP_SLEEP.getCode() || samples.get(newSleepStartIndex_22).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode()) {
                    if (samples.get(newSleepStartIndex_22).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode()) {
                        if (newSleepStartIndex_22 > 0) {
                            if (samples.get(newSleepStartIndex_22 - 1).getHeartRate() > 0) {
                                samples.get(newSleepStartIndex_22).setHeartRate(samples.get(newSleepStartIndex_22 - 1).getHeartRate());
                            }
                        } else if (samples.get(newSleepStartIndex_22 + 1).getHeartRate() > 0) {
                            samples.get(newSleepStartIndex_22).setHeartRate(samples.get(newSleepStartIndex_22 + 1).getHeartRate());
                        }
                        samples.get(newSleepStartIndex_22).setRawIntensity(600);
                        resultList.add(samples.get(newSleepStartIndex_22));
                    } else {
                        samples.get(newSleepStartIndex_22).setRawIntensity(1000);
                        resultList.add(samples.get(newSleepStartIndex_22));
                    }
                }
                if (samples.get(newSleepStartIndex_22).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode() && newSleepStartIndex_22 > sleepStopIndex_2) {
                    samples.get(newSleepStartIndex_22).setRawIntensity(600);
                    resultList.add(samples.get(newSleepStartIndex_22));
                }
                newSleepStartIndex_22++;
                countNextSleepStop_22 = countNextSleepStop_2;
                newSleepStopIndex_1 = newSleepStopIndex_12;
            }
            if (newSleepStopIndex_2 < next_block2) {
                for (int i7 = newSleepStopIndex_2; i7 < next_block2 - 1; i7++) {
                    if (samples.get(i7).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode()) {
                        if (samples.get(i7).getRawIntensity() <= 300) {
                            samples.get(i7).setRawIntensity(200);
                        } else if (samples.get(i7).getRawIntensity() <= 1000 && samples.get(i7).getRawIntensity() > 100) {
                            samples.get(i7).setRawIntensity(400);
                        }
                        if (samples.get(i7).getRawIntensity() > 1000) {
                            samples.get(i7).setRawIntensity(600);
                        }
                        samples.get(i7).setRawKind(1);
                        resultList.add(samples.get(i7));
                    } else {
                        if (samples.get(i7).getRawKind() == ActivityKind.ACTIVITY.getCode()) {
                            if (i7 < next_block2 - 3) {
                                if (samples.get(i7 + 1).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode() || samples.get(i7 + 2).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode() || samples.get(i7 + 3).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode()) {
                                    samples.get(i7).setRawKind(1);
                                } else {
                                    samples.get(i7).setRawIntensity(1000);
                                }
                            }
                        } else {
                            samples.get(i7).setRawIntensity(1000);
                        }
                        resultList.add(samples.get(i7));
                    }
                }
            }
        } else {
            next_block2 = numEntries;
        }
        int newSleepStopIndex_14 = next_block2 - 1;
        samples.get(newSleepStopIndex_14).setRawIntensity(0);
        samples.get(next_block2 - 1).setRawKind(ActivityKind.NOT_MEASURED.getCode());
        samples.get(next_block2 - 1).setHeartRate(0);
        resultList.add(samples.get(next_block2 - 1));
        int totalSteps = 0;
        int maxHeartRate = 10;
        int numEntries2 = resultList.size();
        for (int i8 = 0; i8 < numEntries2 - 1; i8++) {
            if (resultList.get(i8).getRawKind() == ActivityKind.ACTIVITY.getCode() && resultList.get(i8).getSteps() > 0) {
                totalSteps += resultList.get(i8).getSteps();
            }
            if (resultList.get(i8).getHeartRate() > maxHeartRate) {
                maxHeartRate = resultList.get(i8).getHeartRate();
            }
        }
        int totalIntensity = 0;
        int i9 = 0;
        while (i9 < numEntries2 - 1) {
            List<WatchXPlusActivitySample> samples2 = samples;
            if (resultList.get(i9).getRawKind() == ActivityKind.ACTIVITY.getCode() || resultList.get(i9).getRawKind() == ActivityKind.LIGHT_SLEEP.getCode()) {
                if (resultList.get(i9).getRawIntensity() <= 600) {
                    newIntensity = resultList.get(i9).getHeartRate() < 10 ? resultList.get(i9).getRawIntensity() + ((maxHeartRate - resultList.get(i9 + 1).getHeartRate()) * 2) : resultList.get(i9).getRawIntensity() + ((maxHeartRate - resultList.get(i9).getHeartRate()) * 2);
                } else {
                    newIntensity = resultList.get(i9).getRawIntensity() - ((maxHeartRate - resultList.get(i9).getHeartRate()) * 2);
                }
                resultList.get(i9).setRawIntensity(newIntensity);
                if (resultList.get(i9).getRawIntensity() > 0) {
                    totalIntensity += newIntensity;
                }
            } else {
                Random r = new Random();
                int newIntensity2 = resultList.get(i9).getRawIntensity() - ((maxHeartRate - ((int) (maxHeartRate * r.nextFloat()))) * 2);
                resultList.get(i9).setRawIntensity(newIntensity2);
                if (resultList.get(i9).getRawIntensity() > 0) {
                    totalIntensity += newIntensity2;
                }
            }
            i9++;
            samples = samples2;
        }
        float stepsPerActivity = 0.0f;
        int newTotalSteps = 0;
        int activityCount = 0;
        if (totalSteps > 0) {
            stepsPerActivity = totalIntensity / totalSteps;
            int maxHeartRate2 = 0;
            while (true) {
                int totalIntensity2 = totalIntensity;
                int totalIntensity3 = numEntries2 - 1;
                if (maxHeartRate2 >= totalIntensity3) {
                    break;
                }
                int rawKind2 = resultList.get(maxHeartRate2).getRawKind();
                int seekAhead2 = seekAhead;
                int seekAhead3 = ActivityKind.ACTIVITY.getCode();
                if (rawKind2 == seekAhead3 && stepsPerActivity > 0.0f) {
                    int correctedSteps = (int) (resultList.get(maxHeartRate2).getRawIntensity() / stepsPerActivity);
                    resultList.get(maxHeartRate2).setSteps(correctedSteps);
                    newTotalSteps += correctedSteps;
                    activityCount++;
                }
                maxHeartRate2++;
                totalIntensity = totalIntensity2;
                seekAhead = seekAhead2;
            }
        }
        if (newTotalSteps < totalSteps) {
            int stepsDiff = newTotalSteps - totalSteps;
            int increaseStepsWith = stepsDiff / activityCount;
            if (increaseStepsWith <= 1) {
                increaseStepsWith = 2;
            }
            int newTotalSteps2 = 0;
            int i10 = 0;
            while (true) {
                float stepsPerActivity2 = stepsPerActivity;
                if (i10 >= numEntries2 - 1) {
                    break;
                }
                int numEntries3 = numEntries2;
                if (resultList.get(i10).getRawKind() == ActivityKind.ACTIVITY.getCode()) {
                    int correctedSteps2 = resultList.get(i10).getSteps() + increaseStepsWith;
                    int newTotalSteps3 = newTotalSteps2 + correctedSteps2;
                    if (newTotalSteps3 > totalSteps) {
                        break;
                    }
                    resultList.get(i10).setSteps(correctedSteps2);
                    newTotalSteps2 = newTotalSteps3;
                }
                i10++;
                stepsPerActivity = stepsPerActivity2;
                numEntries2 = numEntries3;
            }
        }
        return checkActivityData(resultList, 900, 3600);
    }
}

package id.icapps.savera.service.devices.huami.amazfitneo;

import android.content.Context;
import android.net.Uri;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.devices.huami.HuamiCoordinator;
import id.icapps.savera.devices.huami.HuamiFWHelper;
import id.icapps.savera.devices.huami.HuamiService;
import id.icapps.savera.devices.huami.amazfitneo.AmazfitNeoFWHelper;
import id.icapps.savera.devices.miband.MiBandCoordinator;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.service.btle.BLETypeConversions;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.devices.huami.miband5.MiBand5Support;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation;
import id.icapps.savera.service.devices.huami.operations.update.UpdateFirmwareOperation2020;
import id.icapps.savera.service.devices.sony.headphones.protocol.Message;
import java.io.IOException;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class AmazfitNeoSupport extends MiBand5Support {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AmazfitNeoSupport.class);
    private boolean heartRateRealtimeStarted = false;
    private boolean heartRateTestStarted = false;
    private byte heartRateRealtimeCount = 0;

    @Override // id.icapps.savera.service.devices.huami.miband4.MiBand4Support, id.icapps.savera.service.devices.huami.HuamiSupport
    protected boolean notificationHasExtraHeader() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.miband5.MiBand5Support, id.icapps.savera.service.devices.huami.miband3.MiBand3Support, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public AmazfitNeoSupport setDisplayItems(TransactionBuilder builder) {
        setDisplayItemsNew(builder, false, false, C1661R.array.pref_neo_display_items_default);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public AmazfitNeoSupport setFitnessGoal(TransactionBuilder builder) {
        LOG.info("Attempting to set Fitness Goal...");
        setNeoFitnessGoal(builder);
        return this;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public AmazfitNeoSupport setGoalNotification(TransactionBuilder builder) {
        LOG.info("Attempting to set goal notification...");
        setNeoFitnessGoal(builder);
        return this;
    }

    private void setNeoFitnessGoal(TransactionBuilder transactionBuilder) {
        int i = GBApplication.getPrefs().getInt("fitness_goal", ActivityUser.defaultUserStepsGoal);
        boolean goalNotification = HuamiCoordinator.getGoalNotification(this.gbDevice.getAddress());
        LOG.info("Setting Amazfit Neo fitness goal to: " + i + ", notification: " + goalNotification);
        writeToChunked(transactionBuilder, 2, ArrayUtils.addAll(ArrayUtils.addAll(new byte[]{58, 1, 0, 0, 0, goalNotification ? (byte) 1 : (byte) 0}, BLETypeConversions.fromUint16(i)), HuamiService.COMMAND_SET_FITNESS_GOAL_END));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public AmazfitNeoSupport requestAlarms(TransactionBuilder builder) {
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public boolean supportsHourlyChime() {
        return true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public AmazfitNeoSupport setHeartrateSleepSupport(TransactionBuilder transactionBuilder) {
        boolean heartrateSleepSupport = MiBandCoordinator.getHeartrateSleepSupport(this.gbDevice.getAddress());
        LOG.info("Setting Amazfit Neo heartrate sleep support to " + heartrateSleepSupport);
        writeToConfiguration(transactionBuilder, new byte[]{6, Message.MESSAGE_TRAILER, 0, heartrateSleepSupport ? (byte) 1 : (byte) 0});
        return this;
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        if (this.characteristicHRControlPoint == null) {
            return;
        }
        try {
            TransactionBuilder builder = performInitialized("HeartRateTest");
            enableNotifyHeartRateMeasurements(true, builder);
            builder.write(this.characteristicHRControlPoint, new byte[]{21, 1, 1});
            builder.queue(getQueue());
            this.heartRateTestStarted = true;
        } catch (IOException ex) {
            LOG.error("Unable to read heart rate from Huami device", (Throwable) ex);
        }
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        this.heartRateTestStarted = false;
        if (this.characteristicHRControlPoint == null) {
            return;
        }
        try {
            TransactionBuilder builder = performInitialized("Enable realtime heart rate measurement");
            enableNotifyHeartRateMeasurements(enable, builder);
            if (!enable) {
                builder.write(this.characteristicHRControlPoint, new byte[]{21, 1, 0});
                this.heartRateRealtimeStarted = false;
            } else {
                if (!this.heartRateRealtimeStarted) {
                    builder.write(this.characteristicHRControlPoint, new byte[]{21, 1, 1});
                    this.heartRateRealtimeCount = (byte) 10;
                } else {
                    if (this.heartRateRealtimeCount >= 10) {
                        builder.write(this.characteristicHRControlPoint, new byte[]{22});
                        this.heartRateRealtimeCount = (byte) 0;
                    }
                    this.heartRateRealtimeCount = (byte) (this.heartRateRealtimeCount + 1);
                }
                this.heartRateRealtimeStarted = true;
            }
            builder.queue(getQueue());
            enableRealtimeSamplesTimer(enable);
        } catch (IOException ex) {
            LOG.error("Unable to enable realtime heart rate measurement", (Throwable) ex);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    public void handleHeartrate(byte[] value) {
        super.handleHeartrate(value);
        if (this.heartRateTestStarted) {
            onEnableRealtimeHeartRateMeasurement(false);
        }
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        if (callSpec.name != null && callSpec.name.length() > 7 && ((!Character.isDigit(callSpec.name.charAt(0)) && callSpec.name.charAt(0) != '+' && callSpec.name.charAt(0) != '(' && callSpec.name.charAt(0) != ')') || !Character.isDigit(callSpec.name.charAt(1)))) {
            callSpec.name = callSpec.name.substring(0, 7);
        }
        super.onSetCallState(callSpec);
    }

    @Override // id.icapps.savera.service.devices.huami.HuamiSupport
    protected int getFindDeviceInterval() {
        return 10000;
    }

    @Override // id.icapps.savera.service.devices.huami.miband5.MiBand5Support, id.icapps.savera.service.devices.huami.miband4.MiBand4Support, id.icapps.savera.service.devices.huami.miband3.MiBand3Support, id.icapps.savera.service.devices.huami.amazfitbip.AmazfitBipSupport, id.icapps.savera.service.devices.huami.HuamiSupport
    public HuamiFWHelper createFWHelper(Uri uri, Context context) throws IOException {
        return new AmazfitNeoFWHelper(uri, context);
    }

    @Override // id.icapps.savera.service.devices.huami.miband4.MiBand4Support, id.icapps.savera.service.devices.huami.HuamiSupport
    public UpdateFirmwareOperation createUpdateFirmwareOperation(Uri uri) {
        return new UpdateFirmwareOperation2020(uri, this);
    }
}

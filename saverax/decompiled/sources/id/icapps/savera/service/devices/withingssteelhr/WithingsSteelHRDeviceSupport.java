package id.icapps.savera.service.devices.withingssteelhr;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Build;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.huami.HuamiConst;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.GattService;
import id.icapps.savera.service.btle.ServerTransactionBuilder;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.sony.wena3.protocol.logic.parsers.OneBytePerSamplePacketParser;
import id.icapps.savera.service.devices.withingssteelhr.activity.WithingsActivityType;
import id.icapps.savera.service.devices.withingssteelhr.communication.WithingsServerAction;
import id.icapps.savera.service.devices.withingssteelhr.communication.WithingsUUID;
import id.icapps.savera.service.devices.withingssteelhr.communication.conversation.ActivitySampleHandler;
import id.icapps.savera.service.devices.withingssteelhr.communication.conversation.BatteryStateHandler;
import id.icapps.savera.service.devices.withingssteelhr.communication.conversation.Conversation;
import id.icapps.savera.service.devices.withingssteelhr.communication.conversation.ConversationQueue;
import id.icapps.savera.service.devices.withingssteelhr.communication.conversation.HeartRateHandler;
import id.icapps.savera.service.devices.withingssteelhr.communication.conversation.ResponseHandler;
import id.icapps.savera.service.devices.withingssteelhr.communication.conversation.SetupFinishedHandler;
import id.icapps.savera.service.devices.withingssteelhr.communication.conversation.SimpleConversation;
import id.icapps.savera.service.devices.withingssteelhr.communication.conversation.SyncFinishedHandler;
import id.icapps.savera.service.devices.withingssteelhr.communication.conversation.WorkoutScreenListHandler;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ActivityTarget;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.AlarmName;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.AlarmSettings;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.AlarmStatus;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.AncsStatus;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.DataStructureFactory;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.EndOfTransmission;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.GetActivitySamples;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ImageData;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ImageMetaData;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.Locale;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.MoveHand;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.Probe;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ProbeOsVersion;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.ScreenSettings;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.Time;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.TypeVersion;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.User;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.UserUnit;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WithingsStructure;
import id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.WorkoutScreen;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.ExpectedResponse;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.Message;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.MessageBuilder;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.MessageFactory;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.SimpleHexToByteMessage;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.WithingsMessage;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.WithingsMessageType;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming.IncomingMessageHandler;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming.IncomingMessageHandlerFactory;
import id.icapps.savera.service.devices.withingssteelhr.communication.message.incoming.LiveWorkoutHandler;
import id.icapps.savera.service.devices.withingssteelhr.communication.notification.GetNotificationAttributes;
import id.icapps.savera.service.devices.withingssteelhr.communication.notification.GetNotificationAttributesResponse;
import id.icapps.savera.service.devices.withingssteelhr.communication.notification.NotificationProvider;
import id.icapps.savera.service.devices.withingssteelhr.communication.notification.NotificationSource;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class WithingsSteelHRDeviceSupport extends AbstractBTLEDeviceSupport {
    public static final String HANDS_CALIBRATION_CMD = "withings_hands_calibration";
    public static final String LAST_ACTIVITY_SYNC = "lastActivitySync";
    public static final String START_HANDS_CALIBRATION_CMD = "start_withings_hands_calibration";
    public static final String STOP_HANDS_CALIBRATION_CMD = "stop_withings_hands_calibration";
    private static final Logger logger = LoggerFactory.getLogger((Class<?>) WithingsSteelHRDeviceSupport.class);
    private static Prefs prefs = GBApplication.getPrefs();
    private ActivitySampleHandler activitySampleHandler;
    private ActivityUser activityUser;
    private final BroadcastReceiver commandReceiver;
    private ConversationQueue conversationQueue;
    private BluetoothGattCharacteristic dataSourceCharacteristic;
    private BluetoothDevice device;
    private boolean firstTimeConnect;
    private IncomingMessageHandlerFactory incomingMessageHandlerFactory;
    private LiveWorkoutHandler liveWorkoutHandler;
    private MessageBuilder messageBuilder;
    private int mtuSize;
    private NotificationProvider notificationProvider;
    private BluetoothGattCharacteristic notificationSourceCharacteristic;
    private boolean syncInProgress;

    public WithingsSteelHRDeviceSupport() {
        super(logger);
        this.mtuSize = 115;
        this.notificationProvider = NotificationProvider.getInstance(this);
        this.messageBuilder = new MessageBuilder(this, new MessageFactory(new DataStructureFactory()));
        this.liveWorkoutHandler = new LiveWorkoutHandler(this);
        this.incomingMessageHandlerFactory = IncomingMessageHandlerFactory.getInstance(this);
        addSupportedService(WithingsUUID.WITHINGS_SERVICE_UUID);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ACCESS);
        addSupportedService(GattService.UUID_SERVICE_GENERIC_ATTRIBUTE);
        addANCSService();
        this.activityUser = new ActivityUser();
        IntentFilter commandFilter = new IntentFilter(HANDS_CALIBRATION_CMD);
        commandFilter.addAction(START_HANDS_CALIBRATION_CMD);
        commandFilter.addAction(STOP_HANDS_CALIBRATION_CMD);
        this.commandReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport.1
            /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                char c;
                if (intent.getAction() == null) {
                    return;
                }
                String action = intent.getAction();
                switch (action.hashCode()) {
                    case -1582060956:
                        if (action.equals(WithingsSteelHRDeviceSupport.START_HANDS_CALIBRATION_CMD)) {
                            c = 1;
                            break;
                        }
                        c = 65535;
                        break;
                    case -272702361:
                        if (action.equals(WithingsSteelHRDeviceSupport.HANDS_CALIBRATION_CMD)) {
                            c = 0;
                            break;
                        }
                        c = 65535;
                        break;
                    case 750461636:
                        if (action.equals(WithingsSteelHRDeviceSupport.STOP_HANDS_CALIBRATION_CMD)) {
                            c = 2;
                            break;
                        }
                        c = 65535;
                        break;
                    default:
                        c = 65535;
                        break;
                }
                switch (c) {
                    case 0:
                        MoveHand moveHand = new MoveHand();
                        moveHand.setHand(intent.getShortExtra("hand", (short) 1));
                        moveHand.setMovement(intent.getShortExtra("movementAmount", (short) 1));
                        WithingsSteelHRDeviceSupport.this.sendToDevice(new WithingsMessage(WithingsMessageType.MOVE_HAND, moveHand));
                        return;
                    case 1:
                        WithingsSteelHRDeviceSupport.this.sendToDevice(new WithingsMessage(WithingsMessageType.START_HANDS_CALIBRATION));
                        return;
                    case 2:
                        WithingsSteelHRDeviceSupport.this.sendToDevice(new WithingsMessage(WithingsMessageType.STOP_HANDS_CALIBRATION));
                        return;
                    default:
                        return;
                }
            }
        };
        LocalBroadcastManager.getInstance(GBApplication.getContext()).registerReceiver(this.commandReceiver, commandFilter);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        logger.debug("Starting initialization...");
        this.conversationQueue = new ConversationQueue(this);
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        getDevice().setFirmwareVersion("N/A");
        getDevice().setFirmwareVersion2("N/A");
        BluetoothGattCharacteristic characteristic = getCharacteristic(WithingsUUID.WITHINGS_WRITE_CHARACTERISTIC_UUID);
        builder.notify(characteristic, true);
        logger.debug("Requesting change of MTU...");
        builder.requestMtu(119);
        return builder;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public boolean connectFirstTime() {
        this.firstTimeConnect = true;
        return connect();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
        logger.debug("MTU has changed to " + mtu);
        this.mtuSize = mtu;
        if (this.firstTimeConnect) {
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.INITIAL_CONNECT));
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SET_LOCALE, getLocale()));
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.START_HANDS_CALIBRATION));
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.STOP_HANDS_CALIBRATION));
            addSimpleConversationToQueue(new WithingsMessage((short) 1281, (WithingsStructure) new Time()));
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SET_USER_UNIT, new UserUnit((short) 2, getUnit())));
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SET_USER_UNIT, new UserUnit((short) 4, getTimeMode())));
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SET_ACTIVITY_TARGET, new ActivityTarget(this.activityUser.getStepsGoal())));
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.GET_ANCS_STATUS));
            addSimpleConversationToQueue(new WithingsMessage((short) 2345, (WithingsStructure) new AncsStatus(true)));
            addSimpleConversationToQueue(new WithingsMessage((short) 1284), new BatteryStateHandler(this));
            addScreenListCommands();
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SETUP_FINISHED), new SetupFinishedHandler(this));
        } else {
            Message message = new WithingsMessage((short) 257);
            message.addDataStructure(new Probe((short) 1, (short) 1, 5100401L));
            message.addDataStructure(new ProbeOsVersion((short) Build.VERSION.SDK_INT));
            this.conversationQueue.clear();
            addSimpleConversationToQueue(message, new AuthenticationHandler(this));
        }
        if (!this.firstTimeConnect) {
            finishInitialization();
        }
        this.conversationQueue.send();
    }

    public void doSync() {
        WithingsMessage withingsMessage;
        SyncFinishedHandler syncFinishedHandler;
        this.activitySampleHandler = new ActivitySampleHandler(this);
        this.conversationQueue.clear();
        try {
            try {
            } catch (Exception e) {
                logger.error("Could not synchronize! ", (Throwable) e);
                this.conversationQueue.clear();
                withingsMessage = new WithingsMessage(WithingsMessageType.SYNC_OK);
                syncFinishedHandler = new SyncFinishedHandler(this);
            }
            if (!this.syncInProgress && shoudSync()) {
                getDevice().setBusyTask("Syncing");
                this.syncInProgress = true;
                addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.INITIAL_CONNECT));
                addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.GET_ANCS_STATUS));
                addSimpleConversationToQueue(new WithingsMessage((short) 1284), new BatteryStateHandler(this));
                addSimpleConversationToQueue(new WithingsMessage((short) 1281, (WithingsStructure) new Time()));
                WithingsMessage message = new WithingsMessage(WithingsMessageType.SET_USER);
                message.addDataStructure(getUser());
                addSimpleConversationToQueue(message);
                addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SET_ACTIVITY_TARGET, new ActivityTarget(this.activityUser.getStepsGoal())));
                addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SET_USER_UNIT, new UserUnit((short) 2, getUnit())));
                addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SET_USER_UNIT, new UserUnit((short) 4, getTimeMode())));
                addSimpleConversationToQueue(new WithingsMessage((short) 298));
                addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.GET_SCREEN_SETTINGS));
                addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.GET_ALARM));
                addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.GET_ALARM_ENABLED));
                addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.GET_WORKOUT_SCREEN_LIST), new WorkoutScreenListHandler(this));
                Calendar c = Calendar.getInstance();
                c.setTimeInMillis(getLastSyncTimestamp());
                WithingsMessage message2 = new WithingsMessage(WithingsMessageType.GET_ACTIVITY_SAMPLES, ExpectedResponse.EOT);
                message2.addDataStructure(new GetActivitySamples(c.getTimeInMillis() / 1000, (short) 0));
                addSimpleConversationToQueue(message2, this.activitySampleHandler);
                WithingsMessage message3 = new WithingsMessage((short) 1286, ExpectedResponse.EOT);
                message3.addDataStructure(new GetActivitySamples(c.getTimeInMillis() / 1000, (short) 0));
                message3.addDataStructure(new TypeVersion());
                addSimpleConversationToQueue(message3, this.activitySampleHandler);
                WithingsMessage message4 = new WithingsMessage((short) 2344, ExpectedResponse.EOT);
                message4.addDataStructure(new GetActivitySamples(c.getTimeInMillis() / 1000, (short) 0));
                message4.addDataStructure(new TypeVersion());
                addSimpleConversationToQueue(message4, this.activitySampleHandler);
                withingsMessage = new WithingsMessage(WithingsMessageType.SYNC_OK);
                syncFinishedHandler = new SyncFinishedHandler(this);
                addSimpleConversationToQueue(withingsMessage, syncFinishedHandler);
                this.conversationQueue.send();
            }
        } finally {
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SYNC_OK), new SyncFinishedHandler(this));
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            return true;
        }
        byte[] data = characteristic.getValue();
        boolean complete = this.messageBuilder.buildMessage(data);
        if (complete) {
            Message message = this.messageBuilder.getMessage();
            if (message.isIncomingMessage()) {
                logger.debug("received incoming message: " + ((int) message.getType()));
                IncomingMessageHandler handler = this.incomingMessageHandlerFactory.getHandler(message);
                handler.handleMessage(message);
            } else {
                this.conversationQueue.processResponse(message);
            }
        }
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        if (callSpec.command == 2) {
            NotificationSpec notificationSpec = new NotificationSpec();
            notificationSpec.sourceAppId = "incoming.call";
            notificationSpec.title = callSpec.number;
            notificationSpec.sender = callSpec.name;
            notificationSpec.type = NotificationType.GENERIC_PHONE;
            this.notificationProvider.notifyClient(notificationSpec);
            return;
        }
        logger.info("Received yet unhandled call command: " + callSpec.command);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        this.notificationProvider.notifyClient(notificationSpec);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetAlarms(ArrayList<? extends Alarm> alarms) {
        if (alarms.size() > 3) {
            throw new IllegalArgumentException("Steel HR does only have three alarmslots!");
        }
        if (alarms.size() == 0) {
            return;
        }
        boolean noAlarmsEnabled = true;
        this.conversationQueue.clear();
        addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.GET_ALARM));
        Iterator<? extends Alarm> it = alarms.iterator();
        while (it.hasNext()) {
            Alarm alarm = it.next();
            if (alarm.getEnabled() && !alarm.getUnused()) {
                noAlarmsEnabled = false;
                addAlarm(alarm);
            }
        }
        if (noAlarmsEnabled) {
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SET_ALARM_ENABLED, new AlarmStatus(false)));
        }
        this.conversationQueue.send();
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattServerCallback
    public boolean onDescriptorWriteRequest(BluetoothDevice device, int requestId, BluetoothGattDescriptor descriptor, boolean preparedWrite, boolean responseNeeded, int offset, byte[] value) {
        this.device = device;
        return true;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattServerCallback
    public boolean onCharacteristicWriteRequest(BluetoothDevice device, int requestId, BluetoothGattCharacteristic characteristic, boolean preparedWrite, boolean responseNeeded, int offset, byte[] value) {
        if (characteristic.getUuid().equals(WithingsUUID.CONTROL_POINT_CHARACTERISTIC_UUID)) {
            logger.debug("Got GetNotificationAttributesRequest: " + C2505GB.hexdump(value));
            GetNotificationAttributes request = new GetNotificationAttributes();
            request.deserialize(value);
            this.notificationProvider.handleNotificationAttributeRequest(request);
            return true;
        }
        return true;
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        doSync();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        this.conversationQueue.clear();
        addSimpleConversationToQueue(new WithingsMessage((short) 2343), new HeartRateHandler(this));
        this.conversationQueue.send();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        try {
            switch (config.hashCode()) {
                case -1613589672:
                    if (config.equals(DeviceSettingsPreferenceConst.PREF_LANGUAGE)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 1270118540:
                    if (config.equals(HuamiConst.PREF_WORKOUT_ACTIVITY_TYPES_SORTABLE)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    setWorkoutActivityTypes();
                    return;
                case 1:
                    setLanguage();
                    return;
                default:
                    logger.debug("unknown configuration setting received: " + config);
                    return;
            }
        } catch (Exception e) {
            C2505GB.toast("Error setting configuration", 1, 3, e);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        this.conversationQueue.clear();
        addSimpleConversationToQueue(new SimpleHexToByteMessage("0105080015050900111006040102030507000000000000000000"));
        this.conversationQueue.send();
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    public void sendToDevice(Message message) {
        if (message == null) {
            return;
        }
        try {
            TransactionBuilder builder = createTransactionBuilder("conversation");
            builder.setCallback(this);
            BluetoothGattCharacteristic characteristic = getCharacteristic(WithingsUUID.WITHINGS_WRITE_CHARACTERISTIC_UUID);
            if (characteristic == null) {
                logger.info("Characteristic with UUID " + WithingsUUID.WITHINGS_WRITE_CHARACTERISTIC_UUID + " not found.");
                return;
            }
            byte[] rawData = message.getRawData();
            builder.writeChunkedData(characteristic, rawData, this.mtuSize - 4);
            builder.queue(getQueue());
        } catch (Exception e) {
            logger.warn("Could not send message because of " + e.getMessage());
        }
    }

    public void sendAncsNotificationSourceNotification(NotificationSource notificationSource) {
        try {
            ServerTransactionBuilder builder = performServer("notificationSourceNotification");
            this.notificationSourceCharacteristic.setValue(notificationSource.serialize());
            builder.add(new WithingsServerAction(this.device, this.notificationSourceCharacteristic));
            builder.queue(getQueue());
        } catch (IOException e) {
            logger.error("Could not send notification.", (Throwable) e);
            C2505GB.toast("Could not send notification.", 1, 3, e);
        }
    }

    public void sendAncsDataSourceNotification(GetNotificationAttributesResponse response) {
        try {
            ServerTransactionBuilder builder = performServer("dataSourceNotification");
            response.serialize();
            this.dataSourceCharacteristic.setValue(response.serialize());
            builder.add(new WithingsServerAction(this.device, this.dataSourceCharacteristic));
            builder.queue(getQueue());
        } catch (IOException e) {
            logger.error("Could not send notification.", (Throwable) e);
            C2505GB.toast("Could not send notification.", 1, 3, e);
        }
    }

    public void finishInitialization() {
        TransactionBuilder builder = createTransactionBuilder("setupFinished");
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZED, getContext()));
        builder.queue(getQueue());
        logger.debug("Finished initialization.");
    }

    public void finishSync() {
        this.syncInProgress = false;
        if (getDevice().isBusy()) {
            getDevice().unsetBusyTask();
            getDevice().sendDeviceUpdateIntent(getContext());
        }
        this.activitySampleHandler.onSyncFinished();
        saveLastSyncTimestamp(new Date().getTime());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void onAuthenticationFinished() {
        if (!this.firstTimeConnect) {
            addScreenListCommands();
            doSync();
        } else {
            addSimpleConversationToQueue(new WithingsMessage((short) 2345, (WithingsStructure) new AncsStatus(true)));
            addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.GET_ANCS_STATUS));
            addSimpleConversationToQueue(new WithingsMessage((short) 1284), new BatteryStateHandler(this));
            this.conversationQueue.send();
        }
    }

    private void addAlarm(Alarm alarm) {
        AlarmSettings alarmSettings = new AlarmSettings();
        alarmSettings.setHour((short) alarm.getHour());
        alarmSettings.setMinute((short) alarm.getMinute());
        alarmSettings.setDayOfWeek(mapRepetitionToWithingsValue(alarm));
        if (alarm.getSmartWakeup()) {
            alarmSettings.setSmartWakeupMinutes((short) 15);
        }
        Message alarmMessage = new WithingsMessage(WithingsMessageType.SET_ALARM, alarmSettings);
        if (!StringUtils.isEmpty(alarm.getTitle())) {
            AlarmName alarmName = new AlarmName(alarm.getTitle());
            alarmMessage.addDataStructure(alarmName);
        }
        addSimpleConversationToQueue(alarmMessage);
        addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SET_ALARM_ENABLED, new AlarmStatus(true)));
    }

    private short mapRepetitionToWithingsValue(Alarm alarm) {
        int repetition = 0;
        if (alarm.getRepetition(1)) {
            repetition = 0 + 2;
        }
        if (alarm.getRepetition(2)) {
            repetition += 4;
        }
        if (alarm.getRepetition(4)) {
            repetition += 8;
        }
        if (alarm.getRepetition(8)) {
            repetition += 16;
        }
        if (alarm.getRepetition(16)) {
            repetition += 32;
        }
        if (alarm.getRepetition(32)) {
            repetition += 64;
        }
        if (alarm.getRepetition(64)) {
            repetition++;
        }
        return (short) (repetition + 128);
    }

    private void addANCSService() {
        BluetoothGattService withingsGATTService = new BluetoothGattService(WithingsUUID.WITHINGS_ANCS_SERVICE_UUID, 0);
        this.notificationSourceCharacteristic = new BluetoothGattCharacteristic(WithingsUUID.NOTIFICATION_SOURCE_CHARACTERISTIC_UUID, 16, 1);
        this.notificationSourceCharacteristic.addDescriptor(new BluetoothGattDescriptor(WithingsUUID.CCC_DESCRIPTOR_UUID, 16));
        withingsGATTService.addCharacteristic(this.notificationSourceCharacteristic);
        withingsGATTService.addCharacteristic(new BluetoothGattCharacteristic(WithingsUUID.CONTROL_POINT_CHARACTERISTIC_UUID, 8, 16));
        this.dataSourceCharacteristic = new BluetoothGattCharacteristic(WithingsUUID.DATA_SOURCE_CHARACTERISTIC_UUID, 16, 1);
        this.dataSourceCharacteristic.addDescriptor(new BluetoothGattDescriptor(WithingsUUID.CCC_DESCRIPTOR_UUID, 16));
        withingsGATTService.addCharacteristic(this.dataSourceCharacteristic);
        addSupportedServerService(withingsGATTService);
    }

    private void addSimpleConversationToQueue(Message message) {
        addSimpleConversationToQueue(message, null);
    }

    private void addSimpleConversationToQueue(Message message, ResponseHandler handler) {
        Conversation conversation = new SimpleConversation(handler);
        conversation.setRequest(message);
        this.conversationQueue.addConversation(conversation);
    }

    private void saveLastSyncTimestamp(long timestamp) {
        SharedPreferences.Editor editor = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress()).edit();
        editor.putLong(LAST_ACTIVITY_SYNC, timestamp);
        editor.apply();
    }

    private long getLastSyncTimestamp() {
        SharedPreferences settings = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        long lastSyncTime = settings.getLong(LAST_ACTIVITY_SYNC, 0L);
        if (lastSyncTime > 0) {
            return lastSyncTime;
        }
        Date currentDate = new Date();
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(currentDate.getTime());
        c.add(10, -10);
        return c.getTimeInMillis();
    }

    private boolean shoudSync() {
        long lastSynced = getLastSyncTimestamp();
        return new Date().getTime() - lastSynced > ((long) OneBytePerSamplePacketParser.ONE_MINUTE_IN_MS);
    }

    private User getUser() {
        User user = new User();
        ActivityUser activityUser = new ActivityUser();
        user.setName(activityUser.getName());
        user.setGender((byte) activityUser.getGender());
        user.setHeight(activityUser.getHeightCm());
        user.setWeight(activityUser.getWeightKg());
        user.setBirthdate(activityUser.getUserBirthday());
        return user;
    }

    private void addScreenListCommands() {
        Message message = new WithingsMessage((short) 1292);
        ScreenSettings settings = new ScreenSettings();
        settings.setId(255);
        settings.setIdOnDevice((byte) 6);
        message.addDataStructure(settings);
        ScreenSettings settings2 = new ScreenSettings();
        settings2.setId(61);
        settings2.setIdOnDevice((byte) 1);
        message.addDataStructure(settings2);
        ScreenSettings settings3 = new ScreenSettings();
        settings3.setId(51);
        settings3.setIdOnDevice((byte) 4);
        message.addDataStructure(settings3);
        ScreenSettings settings4 = new ScreenSettings();
        settings4.setId(45);
        settings4.setIdOnDevice((byte) 2);
        message.addDataStructure(settings4);
        ScreenSettings settings5 = new ScreenSettings();
        settings5.setId(42);
        settings5.setIdOnDevice((byte) 3);
        message.addDataStructure(settings5);
        ScreenSettings settings6 = new ScreenSettings();
        settings6.setId(38);
        settings6.setIdOnDevice((byte) 7);
        message.addDataStructure(settings6);
        ScreenSettings settings7 = new ScreenSettings();
        settings7.setId(57);
        settings7.setIdOnDevice((byte) 9);
        message.addDataStructure(settings7);
        message.addDataStructure(new EndOfTransmission());
        addSimpleConversationToQueue(message);
    }

    private void setWorkoutActivityTypes() {
        List<String> enabledActivityTypes;
        SharedPreferences prefs2 = GBApplication.getDeviceSpecificSharedPrefs(this.gbDevice.getAddress());
        Arrays.asList(getContext().getResources().getStringArray(C1661R.array.pref_withings_steel_activity_types_values));
        List<String> defaultActivityTypes = Arrays.asList(getContext().getResources().getStringArray(C1661R.array.pref_withings_steel_activity_types_default));
        String activityTypesPref = prefs2.getString(HuamiConst.PREF_WORKOUT_ACTIVITY_TYPES_SORTABLE, null);
        if (activityTypesPref == null || activityTypesPref.equals("")) {
            enabledActivityTypes = defaultActivityTypes;
        } else {
            enabledActivityTypes = Arrays.asList(activityTypesPref.split(","));
        }
        this.conversationQueue.clear();
        for (int i = 0; i < enabledActivityTypes.size(); i++) {
            String workoutType = enabledActivityTypes.get(i);
            try {
                Message message = createWorkoutScreenMessage(workoutType);
                if (i == enabledActivityTypes.size() - 1) {
                    message.addDataStructure(new EndOfTransmission());
                }
                addSimpleConversationToQueue(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        this.conversationQueue.send();
    }

    private Message createWorkoutScreenMessage(String workoutType) {
        WithingsActivityType withingsActivityType = WithingsActivityType.fromPrefValue(workoutType);
        int code = withingsActivityType.getCode();
        Message message = new WithingsMessage((short) 316, ExpectedResponse.NONE);
        WorkoutScreen workoutScreen = new WorkoutScreen();
        workoutScreen.setId(code);
        int stringId = getContext().getResources().getIdentifier("activity_type_" + workoutType, "string", getContext().getPackageName());
        workoutScreen.setName(getContext().getString(stringId));
        message.addDataStructure(workoutScreen);
        ImageMetaData imageMetaData = new ImageMetaData();
        imageMetaData.setHeight((byte) 24);
        imageMetaData.setWidth((byte) 22);
        message.addDataStructure(imageMetaData);
        ImageData imageData = new ImageData();
        int drawableId = withingsActivityType.toActivityKind().getIcon();
        Drawable drawable = getContext().getDrawable(drawableId);
        imageData.setImageData(IconHelper.getIconBytesFromDrawable(drawable));
        message.addDataStructure(imageData);
        return message;
    }

    protected void setLanguage() {
        Locale locale = getLocale();
        this.conversationQueue.clear();
        addSimpleConversationToQueue(new WithingsMessage(WithingsMessageType.SET_LOCALE, locale));
        this.conversationQueue.send();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code restructure failed: missing block: B:25:0x005c, code lost:
    
        if (r3.equals("de") != false) goto L24;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.Locale getLocale() {
        /*
            r6 = this;
            id.icapps.savera.impl.GBDevice r0 = r6.gbDevice
            java.lang.String r0 = r0.getAddress()
            android.content.SharedPreferences r0 = id.icapps.savera.GBApplication.getDeviceSpecificSharedPrefs(r0)
            java.lang.String r1 = "language"
            java.lang.String r2 = "auto"
            java.lang.String r0 = r0.getString(r1, r2)
            boolean r1 = r0.equals(r2)
            if (r1 == 0) goto L20
            java.util.Locale r1 = java.util.Locale.getDefault()
            java.lang.String r0 = r1.getLanguage()
        L20:
            r1 = 0
            r2 = 2
            java.lang.String r3 = r0.substring(r1, r2)
            int r4 = r3.hashCode()
            java.lang.String r5 = "en"
            switch(r4) {
                case 3201: goto L56;
                case 3241: goto L4e;
                case 3246: goto L44;
                case 3276: goto L3a;
                case 3371: goto L30;
                default: goto L2f;
            }
        L2f:
            goto L5f
        L30:
            java.lang.String r1 = "it"
            boolean r1 = r3.equals(r1)
            if (r1 == 0) goto L2f
            r1 = 4
            goto L60
        L3a:
            java.lang.String r1 = "fr"
            boolean r1 = r3.equals(r1)
            if (r1 == 0) goto L2f
            r1 = 3
            goto L60
        L44:
            java.lang.String r1 = "es"
            boolean r1 = r3.equals(r1)
            if (r1 == 0) goto L2f
            r1 = 2
            goto L60
        L4e:
            boolean r1 = r3.equals(r5)
            if (r1 == 0) goto L2f
            r1 = 1
            goto L60
        L56:
            java.lang.String r2 = "de"
            boolean r2 = r3.equals(r2)
            if (r2 == 0) goto L2f
            goto L60
        L5f:
            r1 = -1
        L60:
            switch(r1) {
                case 0: goto L69;
                case 1: goto L69;
                case 2: goto L69;
                case 3: goto L69;
                case 4: goto L69;
                default: goto L63;
            }
        L63:
            id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.Locale r1 = new id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.Locale
            r1.<init>(r5)
            return r1
        L69:
            id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.Locale r1 = new id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.Locale
            r1.<init>(r3)
            return r1
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.service.devices.withingssteelhr.WithingsSteelHRDeviceSupport.getLocale():id.icapps.savera.service.devices.withingssteelhr.communication.datastructures.Locale");
    }

    private short getTimeMode() {
        if (DeviceSettingsPreferenceConst.PREF_TIMEFORMAT_24H.equals(getDevicePrefs().getTimeFormat())) {
            return (short) 26;
        }
        return (short) 27;
    }

    private short getUnit() {
        String units = prefs.getString(SettingsActivity.PREF_MEASUREMENT_SYSTEM, GBApplication.getContext().getString(C1661R.string.p_unit_metric));
        if (units.equals(GBApplication.getContext().getString(C1661R.string.p_unit_metric))) {
            return (short) 24;
        }
        return (short) 25;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    public boolean getImplicitCallbackModify() {
        return true;
    }
}

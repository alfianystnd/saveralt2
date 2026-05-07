package id.icapps.savera.service.devices.garmin;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.Context;
import android.location.Location;
import android.net.Uri;
import androidx.documentfile.provider.DocumentFile;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.deviceevents.GBDeviceEvent;
import id.icapps.savera.devices.PendingFileProvider;
import id.icapps.savera.devices.garmin.GarminCoordinator;
import id.icapps.savera.devices.garmin.GarminGpxRouteInstallHandler;
import id.icapps.savera.devices.garmin.GarminPreferences;
import id.icapps.savera.devices.hplus.HPlusWeatherCode;
import id.icapps.savera.devices.vivomovehr.GarminCapability;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.entities.PendingFile;
import id.icapps.savera.externalevents.gps.GBLocationService;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Weather;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.proto.garmin.GdiCore;
import id.icapps.savera.proto.garmin.GdiDeviceStatus;
import id.icapps.savera.proto.garmin.GdiFindMyWatch;
import id.icapps.savera.proto.garmin.GdiSettingsService;
import id.icapps.savera.proto.garmin.GdiSmartProto;
import id.icapps.savera.service.btle.AbstractBTLEDeviceSupport;
import id.icapps.savera.service.btle.TransactionBuilder;
import id.icapps.savera.service.btle.actions.SetDeviceStateAction;
import id.icapps.savera.service.devices.garmin.FileTransferHandler;
import id.icapps.savera.service.devices.garmin.FileType;
import id.icapps.savera.service.devices.garmin.communicator.ICommunicator;
import id.icapps.savera.service.devices.garmin.communicator.p005v1.CommunicatorV1;
import id.icapps.savera.service.devices.garmin.communicator.p006v2.CommunicatorV2;
import id.icapps.savera.service.devices.garmin.deviceevents.CapabilitiesDeviceEvent;
import id.icapps.savera.service.devices.garmin.deviceevents.FileDownloadedDeviceEvent;
import id.icapps.savera.service.devices.garmin.deviceevents.NotificationSubscriptionDeviceEvent;
import id.icapps.savera.service.devices.garmin.deviceevents.SupportedFileTypesDeviceEvent;
import id.icapps.savera.service.devices.garmin.deviceevents.WeatherRequestDeviceEvent;
import id.icapps.savera.service.devices.garmin.fit.FitAsyncProcessor;
import id.icapps.savera.service.devices.garmin.fit.PredefinedLocalMessage;
import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import id.icapps.savera.service.devices.garmin.messages.ConfigurationMessage;
import id.icapps.savera.service.devices.garmin.messages.DownloadRequestMessage;
import id.icapps.savera.service.devices.garmin.messages.FitDataMessage;
import id.icapps.savera.service.devices.garmin.messages.FitDefinitionMessage;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.MusicControlEntityUpdateMessage;
import id.icapps.savera.service.devices.garmin.messages.ProtobufMessage;
import id.icapps.savera.service.devices.garmin.messages.SetDeviceSettingsMessage;
import id.icapps.savera.service.devices.garmin.messages.SetFileFlagsMessage;
import id.icapps.savera.service.devices.garmin.messages.SupportedFileTypesMessage;
import id.icapps.savera.service.devices.garmin.messages.SystemEventMessage;
import id.icapps.savera.service.devices.garmin.messages.status.NotificationSubscriptionStatusMessage;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.MediaManager;
import id.icapps.savera.util.Prefs;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;
import p010j$.util.Optional;
import p010j$.util.function.Function$CC;
import p010j$.util.stream.Collectors;

/* loaded from: classes13.dex */
public class GarminSupport extends AbstractBTLEDeviceSupport implements ICommunicator.Callback {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GarminSupport.class);
    private ICommunicator communicator;
    private final FileTransferHandler fileTransferHandler;
    private final Queue<FileTransferHandler.DirectoryEntry> filesToDownload;
    private boolean isBusyFetching;
    private boolean mFirstConnect;
    private MediaManager mediaManager;
    private final List<MessageHandler> messageHandlers;
    private final NotificationsHandler notificationsHandler;
    boolean parsingFitFilesFromStorage;
    private final ProtocolBufferHandler protocolBufferHandler;
    private final List<FileType> supportedFileTypeList;

    public GarminSupport() {
        super(LOG);
        this.supportedFileTypeList = new ArrayList();
        this.mFirstConnect = false;
        this.parsingFitFilesFromStorage = false;
        addSupportedService(CommunicatorV1.UUID_SERVICE_GARMIN_GFDI);
        addSupportedService(CommunicatorV2.UUID_SERVICE_GARMIN_ML_GFDI);
        this.protocolBufferHandler = new ProtocolBufferHandler(this);
        this.fileTransferHandler = new FileTransferHandler(this);
        this.filesToDownload = new LinkedList();
        this.messageHandlers = new ArrayList();
        this.notificationsHandler = new NotificationsHandler();
        this.messageHandlers.add(this.fileTransferHandler);
        this.messageHandlers.add(this.protocolBufferHandler);
        this.messageHandlers.add(this.notificationsHandler);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void setContext(GBDevice gbDevice, BluetoothAdapter btAdapter, Context context) {
        super.setContext(gbDevice, btAdapter, context);
        this.mediaManager = new MediaManager(context);
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        LOG.info("Garmin dispose()");
        GBLocationService.stop(getContext(), getDevice());
        super.dispose();
    }

    public void addFileToDownloadList(FileTransferHandler.DirectoryEntry directoryEntry) {
        this.filesToDownload.add(directoryEntry);
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean useAutoConnect() {
        return false;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport
    protected TransactionBuilder initializeDevice(TransactionBuilder builder) {
        builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.INITIALIZING, getContext()));
        if (getSupportedServices().contains(CommunicatorV2.UUID_SERVICE_GARMIN_ML_GFDI)) {
            this.communicator = new CommunicatorV2(this);
        } else if (getSupportedServices().contains(CommunicatorV1.UUID_SERVICE_GARMIN_GFDI)) {
            this.communicator = new CommunicatorV1(this);
        } else {
            LOG.warn("Failed to find a known Garmin service");
            builder.add(new SetDeviceStateAction(getDevice(), GBDevice.State.NOT_CONNECTED, getContext()));
            return builder;
        }
        if (getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_ALLOW_HIGH_MTU, true)) {
            builder.requestMtu(HPlusWeatherCode.EXTRA_HEAVY_FOG);
        }
        this.communicator.initializeDevice(builder);
        return builder;
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public void onMtuChanged(BluetoothGatt gatt, int mtu, int status) {
        if (mtu < 23) {
            LOG.warn("Ignoring mtu of {}, too low", Integer.valueOf(mtu));
        } else if (!getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_ALLOW_HIGH_MTU, true)) {
            LOG.warn("Ignoring mtu change to {} - high mtu is disabled", Integer.valueOf(mtu));
        } else {
            this.communicator.onMtuChanged(mtu);
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.btle.GattCallback
    public boolean onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUUID = characteristic.getUuid();
        if (super.onCharacteristicChanged(gatt, characteristic)) {
            LOG.debug("Change of characteristic {} handled by parent", characteristicUUID);
            return true;
        }
        return this.communicator.onCharacteristicChanged(gatt, characteristic);
    }

    @Override // id.icapps.savera.service.devices.garmin.communicator.ICommunicator.Callback
    public void onMessage(byte[] message) {
        GFDIMessage parsedMessage;
        if (message == null || (parsedMessage = GFDIMessage.parseIncoming(message)) == null) {
            return;
        }
        GFDIMessage followup = null;
        for (MessageHandler han : this.messageHandlers) {
            followup = han.handle(parsedMessage);
            if (followup != null) {
                break;
            }
        }
        List<GBDeviceEvent> events = parsedMessage.getGBDeviceEvent();
        for (GBDeviceEvent event : events) {
            evaluateGBDeviceEvent(event);
        }
        this.communicator.sendMessage("send status", parsedMessage.getAckBytestream());
        sendOutgoingMessage("send reply", parsedMessage);
        sendOutgoingMessage("send followup", followup);
        if (parsedMessage instanceof ConfigurationMessage) {
            completeInitialization();
        }
        processDownloadQueue();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        LOG.info("INCOMING CALLSPEC: {}", Integer.valueOf(callSpec.command));
        sendOutgoingMessage("send call", this.notificationsHandler.onSetCallState(callSpec));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport
    public void evaluateGBDeviceEvent(GBDeviceEvent deviceEvent) {
        NotificationSubscriptionStatusMessage.NotificationStatus finalStatus;
        if (deviceEvent instanceof WeatherRequestDeviceEvent) {
            WeatherSpec weather = Weather.getInstance().getWeatherSpec();
            if (weather != null) {
                sendWeatherConditions(weather);
            }
        } else if (deviceEvent instanceof CapabilitiesDeviceEvent) {
            Set<GarminCapability> capabilities = ((CapabilitiesDeviceEvent) deviceEvent).capabilities;
            if (capabilities.contains(GarminCapability.REALTIME_SETTINGS)) {
                String language = Locale.getDefault().getLanguage();
                String country = Locale.getDefault().getCountry();
                String localeString = language + "_" + country.toUpperCase();
                ProtobufMessage realtimeSettingsInit = this.protocolBufferHandler.prepareProtobufRequest(GdiSmartProto.Smart.newBuilder().setSettingsService(GdiSettingsService.SettingsService.newBuilder().setInitRequest(GdiSettingsService.InitRequest.newBuilder().setLanguage(localeString.length() == 5 ? localeString : "en_US").setRegion("us"))).build());
                sendOutgoingMessage("init realtime settings", realtimeSettingsInit);
            }
        } else if (deviceEvent instanceof NotificationSubscriptionDeviceEvent) {
            boolean enable = ((NotificationSubscriptionDeviceEvent) deviceEvent).enable;
            this.notificationsHandler.setEnabled(enable);
            if (getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_SEND_APP_NOTIFICATIONS, true)) {
                finalStatus = NotificationSubscriptionStatusMessage.NotificationStatus.ENABLED;
            } else {
                finalStatus = NotificationSubscriptionStatusMessage.NotificationStatus.DISABLED;
            }
            LOG.info("NOTIFICATIONS ARE NOW enabled={}, status={}", Boolean.valueOf(enable), finalStatus);
            sendOutgoingMessage("toggle notification subscription", new NotificationSubscriptionStatusMessage(GFDIMessage.Status.ACK, finalStatus, enable, 0));
        } else if (deviceEvent instanceof SupportedFileTypesDeviceEvent) {
            this.supportedFileTypeList.clear();
            this.supportedFileTypeList.addAll(((SupportedFileTypesDeviceEvent) deviceEvent).getSupportedFileTypes());
        } else if (deviceEvent instanceof FileDownloadedDeviceEvent) {
            FileTransferHandler.DirectoryEntry entry = ((FileDownloadedDeviceEvent) deviceEvent).directoryEntry;
            String filename = entry.getFileName();
            LOG.debug("FILE DOWNLOAD COMPLETE {}", filename);
            if (entry.getFiletype().isFitFile()) {
                try {
                    DBHandler handler = GBApplication.acquireDB();
                    try {
                        DaoSession session = handler.getDaoSession();
                        PendingFileProvider pendingFileProvider = new PendingFileProvider(this.gbDevice, session);
                        pendingFileProvider.addPendingFile(((FileDownloadedDeviceEvent) deviceEvent).localPath);
                        if (handler != null) {
                            handler.close();
                        }
                    } finally {
                    }
                } catch (Exception e) {
                    C2505GB.toast(getContext(), "Error saving pending file", 1, 3, e);
                }
            }
            if (!getKeepActivityDataOnDevice()) {
                sendOutgoingMessage("archive file " + entry.getFileIndex(), new SetFileFlagsMessage(entry.getFileIndex(), SetFileFlagsMessage.FileFlags.ARCHIVE));
            }
        }
        super.evaluateGBDeviceEvent(deviceEvent);
    }

    private boolean getKeepActivityDataOnDevice() {
        return getDevicePrefs().getBoolean("keep_activity_data_on_device", false);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFetchRecordedData(int dataTypes) {
        if (this.supportedFileTypeList.isEmpty()) {
            LOG.warn("No known supported file types");
        } else {
            sendOutgoingMessage("fetch recorded data", this.fileTransferHandler.initiateDownload());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        sendOutgoingMessage("send notification " + notificationSpec.getId(), this.notificationsHandler.onNotification(notificationSpec));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onDeleteNotification(int id2) {
        sendOutgoingMessage("delete notification " + id2, this.notificationsHandler.onDeleteNotification(id2));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendWeather(ArrayList<WeatherSpec> weatherSpecs) {
        sendWeatherConditions(weatherSpecs.get(0));
    }

    private void sendOutgoingMessage(String taskName, GFDIMessage message) {
        if (message == null) {
            return;
        }
        this.communicator.sendMessage(taskName, message.getOutgoingMessage());
    }

    private void sendWeatherConditions(WeatherSpec weather) {
        String str;
        RecordData todayDailyForecast;
        RecordDefinition recordDefinitionDaily;
        RecordDefinition recordDefinitionHourly;
        RecordData today;
        String str2;
        String str3;
        String str4;
        String str5;
        WeatherSpec weatherSpec = weather;
        if (!getCoordinator().supports(getDevice(), GarminCapability.WEATHER_CONDITIONS)) {
            return;
        }
        List<RecordData> weatherData = new ArrayList<>();
        RecordDefinition recordDefinitionToday = PredefinedLocalMessage.TODAY_WEATHER_CONDITIONS.getRecordDefinition();
        RecordDefinition recordDefinitionHourly2 = PredefinedLocalMessage.HOURLY_WEATHER_FORECAST.getRecordDefinition();
        RecordDefinition recordDefinitionDaily2 = PredefinedLocalMessage.DAILY_WEATHER_FORECAST.getRecordDefinition();
        List<RecordDefinition> weatherDefinitions = new ArrayList<>(3);
        weatherDefinitions.add(recordDefinitionToday);
        weatherDefinitions.add(recordDefinitionHourly2);
        weatherDefinitions.add(recordDefinitionDaily2);
        sendOutgoingMessage("send weather definitions", new FitDefinitionMessage(weatherDefinitions));
        RecordData today2 = new RecordData(recordDefinitionToday, recordDefinitionToday.getRecordHeader());
        today2.setFieldByName("weather_report", 0);
        today2.setFieldByName("timestamp", Integer.valueOf(weatherSpec.timestamp));
        today2.setFieldByName("observed_at_time", Integer.valueOf(weatherSpec.timestamp));
        today2.setFieldByName("temperature", Integer.valueOf(weatherSpec.currentTemp));
        today2.setFieldByName("low_temperature", Integer.valueOf(weatherSpec.todayMinTemp));
        today2.setFieldByName("high_temperature", Integer.valueOf(weatherSpec.todayMaxTemp));
        today2.setFieldByName("condition", Integer.valueOf(weatherSpec.currentConditionCode));
        String str6 = "wind_direction";
        today2.setFieldByName("wind_direction", Integer.valueOf(weatherSpec.windDirection));
        today2.setFieldByName("precipitation_probability", Integer.valueOf(weatherSpec.precipProbability));
        String str7 = "wind_speed";
        today2.setFieldByName("wind_speed", Integer.valueOf(Math.round(weatherSpec.windSpeed)));
        today2.setFieldByName("temperature_feels_like", Integer.valueOf(weatherSpec.feelsLikeTemp));
        today2.setFieldByName("relative_humidity", Integer.valueOf(weatherSpec.currentHumidity));
        String str8 = "relative_humidity";
        today2.setFieldByName("observed_location_lat", Float.valueOf(weatherSpec.latitude));
        today2.setFieldByName("observed_location_long", Float.valueOf(weatherSpec.longitude));
        today2.setFieldByName("dew_point", Integer.valueOf(weatherSpec.dewPoint));
        if (weatherSpec.airQuality != null) {
            str = "precipitation_probability";
            today2.setFieldByName("air_quality", Integer.valueOf(weatherSpec.airQuality.aqi));
        } else {
            str = "precipitation_probability";
        }
        today2.setFieldByName("location", weatherSpec.location);
        weatherData.add(today2);
        int hour = 0;
        while (hour <= 11) {
            if (hour >= weatherSpec.hourly.size()) {
                recordDefinitionHourly = recordDefinitionHourly2;
                today = today2;
                str2 = str8;
                str3 = str;
                str4 = str7;
                str5 = str6;
            } else {
                WeatherSpec.Hourly hourly = weatherSpec.hourly.get(hour);
                RecordData weatherHourlyForecast = new RecordData(recordDefinitionHourly2, recordDefinitionHourly2.getRecordHeader());
                recordDefinitionHourly = recordDefinitionHourly2;
                weatherHourlyForecast.setFieldByName("weather_report", 1);
                today = today2;
                weatherHourlyForecast.setFieldByName("timestamp", Integer.valueOf(hourly.timestamp));
                weatherHourlyForecast.setFieldByName("temperature", Integer.valueOf(hourly.temp));
                weatherHourlyForecast.setFieldByName("condition", Integer.valueOf(hourly.conditionCode));
                weatherHourlyForecast.setFieldByName("temperature_feels_like", Integer.valueOf(hourly.temp));
                weatherHourlyForecast.setFieldByName(str6, Integer.valueOf(hourly.windDirection));
                weatherHourlyForecast.setFieldByName(str7, Integer.valueOf(Math.round(hourly.windSpeed)));
                str3 = str;
                weatherHourlyForecast.setFieldByName(str3, Integer.valueOf(hourly.precipProbability));
                str4 = str7;
                str2 = str8;
                weatherHourlyForecast.setFieldByName(str2, Integer.valueOf(hourly.humidity));
                str5 = str6;
                weatherHourlyForecast.setFieldByName("uv_index", Float.valueOf(hourly.uvIndex));
                weatherData.add(weatherHourlyForecast);
            }
            hour++;
            str6 = str5;
            str7 = str4;
            str = str3;
            str8 = str2;
            recordDefinitionHourly2 = recordDefinitionHourly;
            today2 = today;
        }
        String str9 = str;
        RecordHeader recordHeader = recordDefinitionDaily2.getRecordHeader();
        RecordDefinition recordDefinitionDaily3 = recordDefinitionDaily2;
        RecordData todayDailyForecast2 = new RecordData(recordDefinitionDaily3, recordHeader);
        todayDailyForecast2.setFieldByName("weather_report", 2);
        todayDailyForecast2.setFieldByName("timestamp", Integer.valueOf(weatherSpec.timestamp));
        todayDailyForecast2.setFieldByName("low_temperature", Integer.valueOf(weatherSpec.todayMinTemp));
        todayDailyForecast2.setFieldByName("high_temperature", Integer.valueOf(weatherSpec.todayMaxTemp));
        todayDailyForecast2.setFieldByName("condition", Integer.valueOf(weatherSpec.currentConditionCode));
        todayDailyForecast2.setFieldByName(str9, Integer.valueOf(weatherSpec.precipProbability));
        todayDailyForecast2.setFieldByName("day_of_week", Integer.valueOf(weatherSpec.timestamp));
        if (weatherSpec.airQuality != null) {
            todayDailyForecast2.setFieldByName("air_quality", Integer.valueOf(weatherSpec.airQuality.aqi));
        }
        weatherData.add(todayDailyForecast2);
        int day = 0;
        while (day < 4) {
            if (day >= weatherSpec.forecasts.size()) {
                todayDailyForecast = todayDailyForecast2;
                recordDefinitionDaily = recordDefinitionDaily3;
            } else {
                WeatherSpec.Daily daily = weatherSpec.forecasts.get(day);
                int ts = weatherSpec.timestamp + ((day + 1) * 24 * 60 * 60);
                todayDailyForecast = todayDailyForecast2;
                RecordData weatherDailyForecast = new RecordData(recordDefinitionDaily3, recordDefinitionDaily3.getRecordHeader());
                recordDefinitionDaily = recordDefinitionDaily3;
                weatherDailyForecast.setFieldByName("weather_report", 2);
                weatherDailyForecast.setFieldByName("timestamp", Integer.valueOf(weatherSpec.timestamp));
                weatherDailyForecast.setFieldByName("low_temperature", Integer.valueOf(daily.minTemp));
                weatherDailyForecast.setFieldByName("high_temperature", Integer.valueOf(daily.maxTemp));
                weatherDailyForecast.setFieldByName("condition", Integer.valueOf(daily.conditionCode));
                weatherDailyForecast.setFieldByName(str9, Integer.valueOf(daily.precipProbability));
                if (daily.airQuality != null) {
                    weatherDailyForecast.setFieldByName("air_quality", Integer.valueOf(daily.airQuality.aqi));
                }
                weatherDailyForecast.setFieldByName("day_of_week", Integer.valueOf(ts));
                weatherData.add(weatherDailyForecast);
            }
            day++;
            weatherSpec = weather;
            todayDailyForecast2 = todayDailyForecast;
            recordDefinitionDaily3 = recordDefinitionDaily;
        }
        sendOutgoingMessage("send weather data", new FitDataMessage(weatherData));
    }

    private void completeInitialization() {
        onSetTime();
        enableWeather();
        sendOutgoingMessage("set sync ready", new SystemEventMessage(SystemEventMessage.GarminSystemEventType.SYNC_READY, 0));
        enableBatteryLevelUpdate();
        this.gbDevice.setState(GBDevice.State.INITIALIZED);
        this.gbDevice.sendDeviceUpdateIntent(getContext());
        sendOutgoingMessage("request supported file types", new SupportedFileTypesMessage());
        if (this.mFirstConnect) {
            sendOutgoingMessage("set sync complete", new SystemEventMessage(SystemEventMessage.GarminSystemEventType.SYNC_COMPLETE, 0));
            this.mFirstConnect = false;
        }
    }

    @Override // id.icapps.savera.service.btle.AbstractBTLEDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        char c;
        if (config.startsWith("protobuf:")) {
            try {
                GdiSmartProto.Smart smart = GdiSmartProto.Smart.parseFrom(C2505GB.hexStringToByteArray(config.replaceFirst("protobuf:", "")));
                sendOutgoingMessage("send config", this.protocolBufferHandler.prepareProtobufRequest(smart));
                return;
            } catch (Exception e) {
                LOG.error("Failed to send {} as protobuf", config, e);
                return;
            }
        }
        switch (config.hashCode()) {
            case -470287789:
                if (config.equals(DeviceSettingsPreferenceConst.PREF_SEND_APP_NOTIFICATIONS)) {
                    c = 0;
                    break;
                }
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                NotificationSubscriptionDeviceEvent notificationSubscriptionDeviceEvent = new NotificationSubscriptionDeviceEvent();
                notificationSubscriptionDeviceEvent.enable = true;
                evaluateGBDeviceEvent(notificationSubscriptionDeviceEvent);
                return;
            default:
                return;
        }
    }

    private void processDownloadQueue() {
        if (!this.filesToDownload.isEmpty() && !this.fileTransferHandler.isDownloading()) {
            if (!this.gbDevice.isBusy()) {
                this.isBusyFetching = true;
                C2505GB.updateTransferNotification(getContext().getString(C1661R.string.busy_task_fetch_activity_data), "", true, 0, getContext());
                getDevice().setBusyTask(getContext().getString(C1661R.string.busy_task_fetch_activity_data));
                getDevice().sendDeviceUpdateIntent(getContext());
            }
            while (!this.filesToDownload.isEmpty()) {
                FileTransferHandler.DirectoryEntry directoryEntry = this.filesToDownload.remove();
                if (alreadyDownloaded(directoryEntry)) {
                    LOG.debug("File: {} already downloaded, not downloading again.", directoryEntry.getFileName());
                    if (!getKeepActivityDataOnDevice()) {
                        sendOutgoingMessage("archive file " + directoryEntry.getFileIndex(), new SetFileFlagsMessage(directoryEntry.getFileIndex(), SetFileFlagsMessage.FileFlags.ARCHIVE));
                    }
                } else {
                    DownloadRequestMessage downloadRequestMessage = this.fileTransferHandler.downloadDirectoryEntry(directoryEntry);
                    LOG.debug("Will download file: {}", directoryEntry.getFileName());
                    sendOutgoingMessage("download file " + directoryEntry.getFileIndex(), downloadRequestMessage);
                    return;
                }
            }
        }
        if (this.filesToDownload.isEmpty() && !this.fileTransferHandler.isDownloading() && this.isBusyFetching) {
            try {
                DBHandler handler = GBApplication.acquireDB();
                try {
                    DaoSession session = handler.getDaoSession();
                    PendingFileProvider pendingFileProvider = new PendingFileProvider(this.gbDevice, session);
                    final List<File> filesToProcess = (List) Collection.EL.stream(pendingFileProvider.getAllPendingFiles()).map(new Function() { // from class: id.icapps.savera.service.devices.garmin.GarminSupport$$ExternalSyntheticLambda1
                        @Override // java.util.function.Function
                        public /* synthetic */ Function andThen(Function function) {
                            return Function$CC.$default$andThen(this, function);
                        }

                        @Override // java.util.function.Function
                        public final Object apply(Object obj) {
                            return GarminSupport.lambda$processDownloadQueue$0((PendingFile) obj);
                        }

                        @Override // java.util.function.Function
                        public /* synthetic */ Function compose(Function function) {
                            return Function$CC.$default$compose(this, function);
                        }
                    }).collect(Collectors.toList());
                    if (handler != null) {
                        handler.close();
                    }
                    if (filesToProcess.isEmpty()) {
                        LOG.debug("No pending files to process");
                        if (this.gbDevice.isBusy() && this.isBusyFetching) {
                            getDevice().unsetBusyTask();
                            C2505GB.signalActivityDataFinish(getDevice());
                            C2505GB.updateTransferNotification(null, "", false, 100, getContext());
                            getDevice().sendDeviceUpdateIntent(getContext());
                        }
                        this.isBusyFetching = false;
                        return;
                    }
                    this.isBusyFetching = false;
                    FitAsyncProcessor fitAsyncProcessor = new FitAsyncProcessor(getContext(), getDevice());
                    final long[] lastNotificationUpdateTs = {System.currentTimeMillis()};
                    fitAsyncProcessor.process(filesToProcess, new FitAsyncProcessor.Callback() { // from class: id.icapps.savera.service.devices.garmin.GarminSupport.1
                        @Override // id.icapps.savera.service.devices.garmin.fit.FitAsyncProcessor.Callback
                        public void onProgress(int i) {
                            long now = System.currentTimeMillis();
                            if (now - lastNotificationUpdateTs[0] > 1500) {
                                lastNotificationUpdateTs[0] = now;
                                C2505GB.updateTransferNotification("Parsing fit files", "File " + i + " of " + filesToProcess.size(), true, (i * 100) / filesToProcess.size(), GarminSupport.this.getContext());
                            }
                        }

                        @Override // id.icapps.savera.service.devices.garmin.fit.FitAsyncProcessor.Callback
                        public void onFinish() {
                            GarminSupport.this.getDevice().unsetBusyTask();
                            C2505GB.signalActivityDataFinish(GarminSupport.this.getDevice());
                            C2505GB.updateTransferNotification(null, "", false, 100, GarminSupport.this.getContext());
                            GarminSupport.this.getDevice().sendDeviceUpdateIntent(GarminSupport.this.getContext());
                        }
                    });
                } finally {
                }
            } catch (Exception e) {
                LOG.error("Failed to get pending files", (Throwable) e);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ File lambda$processDownloadQueue$0(PendingFile pf) {
        return new File(pf.getPath());
    }

    private void enableBatteryLevelUpdate() {
        ProtobufMessage batteryLevelProtobufRequest = this.protocolBufferHandler.prepareProtobufRequest(GdiSmartProto.Smart.newBuilder().setDeviceStatusService(GdiDeviceStatus.DeviceStatusService.newBuilder().setRemoteDeviceBatteryStatusRequest(GdiDeviceStatus.DeviceStatusService.RemoteDeviceBatteryStatusRequest.newBuilder())).build());
        sendOutgoingMessage("enable battery updates", batteryLevelProtobufRequest);
    }

    private void enableWeather() {
        Map<SetDeviceSettingsMessage.GarminDeviceSetting, Object> settings = new LinkedHashMap<>(3);
        settings.put(SetDeviceSettingsMessage.GarminDeviceSetting.AUTO_UPLOAD_ENABLED, false);
        settings.put(SetDeviceSettingsMessage.GarminDeviceSetting.WEATHER_CONDITIONS_ENABLED, true);
        settings.put(SetDeviceSettingsMessage.GarminDeviceSetting.WEATHER_ALERTS_ENABLED, false);
        sendOutgoingMessage("enable weather", new SetDeviceSettingsMessage(settings));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetTime() {
        sendOutgoingMessage("set time", new SystemEventMessage(SystemEventMessage.GarminSystemEventType.TIME_UPDATED, 0));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onFindDevice(boolean start) {
        GdiFindMyWatch.FindMyWatchService.Builder a = GdiFindMyWatch.FindMyWatchService.newBuilder();
        if (start) {
            a.setFindRequest(GdiFindMyWatch.FindMyWatchService.FindMyWatchRequest.newBuilder().setTimeout(60));
        } else {
            a.setCancelRequest(GdiFindMyWatch.FindMyWatchService.FindMyWatchCancelRequest.newBuilder());
        }
        ProtobufMessage findMyWatch = this.protocolBufferHandler.prepareProtobufRequest(GdiSmartProto.Smart.newBuilder().setFindMyWatchService(a).build());
        sendOutgoingMessage("find device", findMyWatch);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        sendOutgoingMessage("set canned messages", this.protocolBufferHandler.setCannedMessages(cannedMessagesSpec));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicInfo(MusicSpec musicSpec) {
        if (!this.mediaManager.onSetMusicInfo(musicSpec)) {
            return;
        }
        LOG.debug("onSetMusicInfo: {}", musicSpec.toString());
        Map<MusicControlEntityUpdateMessage.MusicEntity, String> attributes = new HashMap<>();
        attributes.put(MusicControlEntityUpdateMessage.TRACK.ARTIST, musicSpec.artist);
        attributes.put(MusicControlEntityUpdateMessage.TRACK.ALBUM, musicSpec.album);
        attributes.put(MusicControlEntityUpdateMessage.TRACK.TITLE, musicSpec.track);
        attributes.put(MusicControlEntityUpdateMessage.TRACK.DURATION, String.valueOf(musicSpec.duration));
        sendOutgoingMessage("set music info", new MusicControlEntityUpdateMessage(attributes));
        MusicStateSpec bufferMusicStateSpec = this.mediaManager.getBufferMusicStateSpec();
        if (bufferMusicStateSpec != null) {
            sendMusicState(bufferMusicStateSpec, bufferMusicStateSpec.position);
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetMusicState(MusicStateSpec stateSpec) {
        if (!this.mediaManager.onSetMusicState(stateSpec)) {
            return;
        }
        LOG.debug("onSetMusicState: {}", stateSpec.toString());
        sendMusicState(stateSpec, stateSpec.position);
    }

    private void sendMusicState(MusicStateSpec stateSpec, int progress) {
        int playing;
        float playRate;
        if (stateSpec.state == 0) {
            playing = 1;
            playRate = stateSpec.playRate > 0 ? stateSpec.playRate / 100.0f : 1.0f;
        } else {
            playing = 0;
            playRate = 0.0f;
        }
        Map<MusicControlEntityUpdateMessage.MusicEntity, String> attributes = new HashMap<>();
        attributes.put(MusicControlEntityUpdateMessage.PLAYER.PLAYBACK_INFO, String.format(Locale.ROOT, "%d,%.1f,%.3f", Integer.valueOf(playing), Float.valueOf(playRate), Float.valueOf(progress)));
        sendOutgoingMessage("set music state", new MusicControlEntityUpdateMessage(attributes));
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetPhoneVolume(float volume) {
        Map<MusicControlEntityUpdateMessage.MusicEntity, String> attributes = new HashMap<>();
        attributes.put(MusicControlEntityUpdateMessage.PLAYER.VOLUME, String.format(Locale.ROOT, "%.2f", Float.valueOf(volume / 100.0f)));
        sendOutgoingMessage("set phone volume", new MusicControlEntityUpdateMessage(attributes));
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.Optional != java.util.Optional<java.io.File> */
    private boolean alreadyDownloaded(FileTransferHandler.DirectoryEntry entry) {
        Optional<File> file = getFile(entry.getFileName());
        if (file.isPresent()) {
            if (file.get().length() != 0) {
                return true;
            }
            LOG.warn("File {} is empty", entry.getFileName());
            return false;
        }
        Optional<File> file2 = getFile(entry.getLegacyFileName());
        if (!file2.isPresent()) {
            return false;
        }
        if (file2.get().length() != 0) {
            return true;
        }
        LOG.warn("Legacy file {} is empty", entry.getFileName());
        return false;
    }

    private Optional<File> getFile(String fileName) {
        try {
            File dir = getWritableExportDirectory();
            File outputFile = new File(dir, fileName);
            if (outputFile.exists()) {
                return Optional.m816of(outputFile);
            }
        } catch (IOException e) {
            LOG.error("Failed to get file", (Throwable) e);
        }
        return Optional.empty();
    }

    public File getWritableExportDirectory() throws IOException {
        return getDevice().getDeviceCoordinator().getWritableExportDirectory(getDevice());
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetGpsLocation(Location location) {
        GdiCore.CoreService.LocationUpdatedNotification.Builder locationUpdatedNotification = GdiCore.CoreService.LocationUpdatedNotification.newBuilder().addLocationData(GarminUtils.toLocationData(location, GdiCore.CoreService.DataType.REALTIME_TRACKING));
        ProtobufMessage locationUpdatedNotificationRequest = this.protocolBufferHandler.prepareProtobufRequest(GdiSmartProto.Smart.newBuilder().setCoreService(GdiCore.CoreService.newBuilder().setLocationUpdatedNotification(locationUpdatedNotification)).build());
        sendOutgoingMessage("set gps location", locationUpdatedNotificationRequest);
    }

    public DocumentFile getAgpsFile(String url) {
        Prefs prefs = getDevicePrefs();
        String filename = prefs.getString(GarminPreferences.agpsFilename(url), "");
        if (filename.isEmpty()) {
            LOG.debug("agps file not configured for {}", url);
            return null;
        }
        String folderUri = prefs.getString(GarminPreferences.PREF_GARMIN_AGPS_FOLDER, "");
        if (folderUri.isEmpty()) {
            LOG.debug("agps folder not set");
            return null;
        }
        DocumentFile folder = DocumentFile.fromTreeUri(getContext(), Uri.parse(folderUri));
        if (folder == null) {
            LOG.warn("Failed to find agps folder on {}", folderUri);
            return null;
        }
        DocumentFile localFile = folder.findFile(filename);
        if (localFile == null) {
            LOG.warn("Failed to find agps file '{}' for '{}' on '{}'", filename, url, folderUri);
            return null;
        }
        if (!localFile.isFile()) {
            LOG.warn("Local agps file {} for {} can't be read: isFile={} canRead={}", folderUri, url, Boolean.valueOf(localFile.isFile()), Boolean.valueOf(localFile.canRead()));
            return null;
        }
        return localFile;
    }

    public GarminCoordinator getCoordinator() {
        return (GarminCoordinator) getDevice().getDeviceCoordinator();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.service.DeviceSupport
    public boolean connectFirstTime() {
        this.mFirstConnect = true;
        return super.connect();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onReadConfiguration(String config) {
        if (config.startsWith("screenId:")) {
            int screenId = Integer.parseInt(config.replaceFirst("screenId:", ""));
            LOG.debug("Requesting screen {}", Integer.valueOf(screenId));
            String language = Locale.getDefault().getLanguage();
            String country = Locale.getDefault().getCountry();
            String localeString = language + "_" + country.toUpperCase();
            sendOutgoingMessage("get settings screen " + screenId, this.protocolBufferHandler.prepareProtobufRequest(GdiSmartProto.Smart.newBuilder().setSettingsService(GdiSettingsService.SettingsService.newBuilder().setDefinitionRequest(GdiSettingsService.ScreenDefinitionRequest.newBuilder().setScreenId(screenId).setUnk2(0).setLanguage(localeString.length() == 5 ? localeString : "en_US"))).build()));
            sendOutgoingMessage("get settings state " + screenId, this.protocolBufferHandler.prepareProtobufRequest(GdiSmartProto.Smart.newBuilder().setSettingsService(GdiSettingsService.SettingsService.newBuilder().setStateRequest(GdiSettingsService.ScreenStateRequest.newBuilder().setScreenId(screenId))).build()));
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onInstallApp(Uri uri) {
        GarminGpxRouteInstallHandler garminGpxRouteInstallHandler = new GarminGpxRouteInstallHandler(uri, getContext());
        if (garminGpxRouteInstallHandler.isValid()) {
            this.communicator.sendMessage("upload course file", this.fileTransferHandler.initiateUpload(garminGpxRouteInstallHandler.getGpxRouteFileConverter().getConvertedFile().getOutgoingMessage(), FileType.FILETYPE.DOWNLOAD_COURSE).getOutgoingMessage());
        }
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onHeartRateTest() {
        this.communicator.onHeartRateTest();
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeHeartRateMeasurement(boolean enable) {
        this.communicator.onEnableRealtimeHeartRateMeasurement(enable);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onEnableRealtimeSteps(boolean enable) {
        this.communicator.onEnableRealtimeSteps(enable);
    }

    @Override // id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onTestNewFunction() {
        parseAllFitFilesFromStorage();
    }

    private void parseAllFitFilesFromStorage() {
        if (this.parsingFitFilesFromStorage) {
            C2505GB.toast(getContext(), "Already parsing!", 1, 3);
            return;
        }
        this.parsingFitFilesFromStorage = true;
        LOG.info("Parsing all fit files from storage");
        try {
            File exportDir = getWritableExportDirectory();
            if (exportDir.exists() && exportDir.isDirectory()) {
                final File[] fitFiles = exportDir.listFiles(new FilenameFilter() { // from class: id.icapps.savera.service.devices.garmin.GarminSupport$$ExternalSyntheticLambda0
                    @Override // java.io.FilenameFilter
                    public final boolean accept(File file, String str) {
                        boolean endsWith;
                        endsWith = str.endsWith(".fit");
                        return endsWith;
                    }
                });
                if (fitFiles == null) {
                    LOG.error("fitFiles is null for {}", exportDir);
                    C2505GB.toast(getContext(), "fitFiles is null for " + exportDir, 1, 3);
                    return;
                } else {
                    if (fitFiles.length == 0) {
                        LOG.error("No fit files found in {}", exportDir);
                        C2505GB.toast(getContext(), "No fit files found in " + exportDir, 1, 3);
                        return;
                    }
                    C2505GB.toast(getContext(), "Check notification for progress", 1, 1);
                    C2505GB.updateTransferNotification("Parsing fit files", "...", true, 0, getContext());
                    final long[] lastNotificationUpdateTs = {System.currentTimeMillis()};
                    FitAsyncProcessor fitAsyncProcessor = new FitAsyncProcessor(getContext(), getDevice());
                    fitAsyncProcessor.process(Arrays.asList(fitFiles), new FitAsyncProcessor.Callback() { // from class: id.icapps.savera.service.devices.garmin.GarminSupport.2
                        @Override // id.icapps.savera.service.devices.garmin.fit.FitAsyncProcessor.Callback
                        public void onProgress(int i) {
                            long now = System.currentTimeMillis();
                            if (now - lastNotificationUpdateTs[0] > 1500) {
                                lastNotificationUpdateTs[0] = now;
                                C2505GB.updateTransferNotification("Parsing fit files", "File " + i + " of " + fitFiles.length, true, (i * 100) / fitFiles.length, GarminSupport.this.getContext());
                            }
                        }

                        @Override // id.icapps.savera.service.devices.garmin.fit.FitAsyncProcessor.Callback
                        public void onFinish() {
                            GarminSupport.this.parsingFitFilesFromStorage = false;
                            C2505GB.updateTransferNotification("", "", false, 100, GarminSupport.this.getContext());
                            C2505GB.signalActivityDataFinish(GarminSupport.this.getDevice());
                        }
                    });
                    return;
                }
            }
            LOG.error("export directory {} not found", exportDir);
            C2505GB.toast(getContext(), "export directory " + exportDir + " not found", 1, 3);
        } catch (Exception e) {
            LOG.error("Failed to parse from storage", (Throwable) e);
            C2505GB.toast(getContext(), "Failed to parse from storage", 1, 3, e);
        }
    }
}

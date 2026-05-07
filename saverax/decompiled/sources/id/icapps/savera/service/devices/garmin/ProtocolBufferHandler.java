package id.icapps.savera.service.devices.garmin;

import android.content.Intent;
import android.location.Location;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import com.google.protobuf.InvalidProtocolBufferException;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventBatteryInfo;
import id.icapps.savera.deviceevents.GBDeviceEventUpdatePreferences;
import id.icapps.savera.devices.garmin.GarminPreferences;
import id.icapps.savera.devices.garmin.GarminRealtimeSettingsFragment;
import id.icapps.savera.externalevents.gps.GBLocationProviderType;
import id.icapps.savera.externalevents.gps.GBLocationService;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.proto.garmin.GdiCalendarService;
import id.icapps.savera.proto.garmin.GdiCore;
import id.icapps.savera.proto.garmin.GdiDataTransferService;
import id.icapps.savera.proto.garmin.GdiDeviceStatus;
import id.icapps.savera.proto.garmin.GdiFindMyWatch;
import id.icapps.savera.proto.garmin.GdiHttpService;
import id.icapps.savera.proto.garmin.GdiSettingsService;
import id.icapps.savera.proto.garmin.GdiSmartProto;
import id.icapps.savera.proto.garmin.GdiSmsNotification;
import id.icapps.savera.service.devices.garmin.http.DataTransferHandler;
import id.icapps.savera.service.devices.garmin.http.HttpHandler;
import id.icapps.savera.service.devices.garmin.messages.GFDIMessage;
import id.icapps.savera.service.devices.garmin.messages.ProtobufMessage;
import id.icapps.savera.service.devices.garmin.messages.status.ProtobufStatusMessage;
import id.icapps.savera.service.devices.pebble.webview.CurrentPosition;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.calendar.CalendarEvent;
import id.icapps.savera.util.calendar.CalendarManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes13.dex */
public class ProtocolBufferHandler implements MessageHandler {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ProtocolBufferHandler.class);
    private final GarminSupport deviceSupport;
    private final HttpHandler httpHandler;
    private int lastProtobufRequestId;
    private final int maxChunkSize = 375;
    private final Map<GdiSmsNotification.SmsNotificationService.CannedListType, String[]> cannedListTypeMap = new HashMap();
    private final Map<Integer, ProtobufFragment> chunkedFragmentsMap = new HashMap();
    private final DataTransferHandler dataTransferHandler = new DataTransferHandler();

    public ProtocolBufferHandler(GarminSupport deviceSupport) {
        this.deviceSupport = deviceSupport;
        this.httpHandler = new HttpHandler(deviceSupport);
    }

    private int getNextProtobufRequestId() {
        this.lastProtobufRequestId = (this.lastProtobufRequestId + 1) % 65536;
        return this.lastProtobufRequestId;
    }

    @Override // id.icapps.savera.service.devices.garmin.MessageHandler
    public ProtobufMessage handle(GFDIMessage protobufMessage) {
        if (protobufMessage instanceof ProtobufMessage) {
            return processIncoming((ProtobufMessage) protobufMessage);
        }
        if (protobufMessage instanceof ProtobufStatusMessage) {
            return processIncoming((ProtobufStatusMessage) protobufMessage);
        }
        return null;
    }

    private ProtobufMessage processIncoming(ProtobufMessage message) {
        ProtobufFragment protobufFragment = processChunkedMessage(message);
        if (protobufFragment.isComplete()) {
            LOG.info("Received protobuf message #{}, {}B: {}", Integer.valueOf(message.getRequestId()), Integer.valueOf(protobufFragment.totalLength), C2505GB.hexdump(protobufFragment.fragmentBytes, 0, protobufFragment.totalLength));
            this.chunkedFragmentsMap.remove(Integer.valueOf(message.getRequestId()));
            try {
                GdiSmartProto.Smart smart = GdiSmartProto.Smart.parseFrom(protobufFragment.fragmentBytes);
                boolean processed = false;
                if (smart.hasCoreService()) {
                    return prepareProtobufResponse(processProtobufCoreRequest(smart.getCoreService()), message.getRequestId());
                }
                if (smart.hasCalendarService()) {
                    return prepareProtobufResponse(processProtobufCalendarRequest(smart.getCalendarService()), message.getRequestId());
                }
                if (smart.hasSmsNotificationService()) {
                    return prepareProtobufResponse(processProtobufSmsNotificationMessage(smart.getSmsNotificationService()), message.getRequestId());
                }
                if (smart.hasHttpService()) {
                    GdiHttpService.HttpService response = this.httpHandler.handle(smart.getHttpService());
                    if (response == null) {
                        return null;
                    }
                    return prepareProtobufResponse(GdiSmartProto.Smart.newBuilder().setHttpService(response).build(), message.getRequestId());
                }
                if (smart.hasDataTransferService()) {
                    GdiDataTransferService.DataTransferService response2 = this.dataTransferHandler.handle(smart.getDataTransferService(), message.getRequestId());
                    if (response2 == null) {
                        return null;
                    }
                    return prepareProtobufResponse(GdiSmartProto.Smart.newBuilder().setDataTransferService(response2).build(), message.getRequestId());
                }
                if (smart.hasDeviceStatusService()) {
                    processed = true;
                    processProtobufDeviceStatusResponse(smart.getDeviceStatusService());
                }
                if (smart.hasFindMyWatchService()) {
                    processed = true;
                    processProtobufFindMyWatchResponse(smart.getFindMyWatchService());
                }
                if (smart.hasSettingsService()) {
                    processed = true;
                    processProtobufSettingsService(smart.getSettingsService());
                }
                if (processed) {
                    message.setStatusMessage(new ProtobufStatusMessage(message.getMessageType(), GFDIMessage.Status.ACK, message.getRequestId(), message.getDataOffset(), ProtobufStatusMessage.ProtobufChunkStatus.KEPT, ProtobufStatusMessage.ProtobufStatusCode.NO_ERROR));
                } else {
                    LOG.warn("Unknown protobuf request: {}", smart);
                    message.setStatusMessage(new ProtobufStatusMessage(message.getMessageType(), GFDIMessage.Status.ACK, message.getRequestId(), message.getDataOffset(), ProtobufStatusMessage.ProtobufChunkStatus.DISCARDED, ProtobufStatusMessage.ProtobufStatusCode.UNKNOWN_REQUEST_ID));
                }
            } catch (InvalidProtocolBufferException e) {
                LOG.error("Failed to parse protobuf message ({}): {}", e.getLocalizedMessage(), C2505GB.hexdump(protobufFragment.fragmentBytes));
                return null;
            }
        }
        return null;
    }

    private ProtobufMessage processIncoming(ProtobufStatusMessage statusMessage) {
        if (statusMessage.isOK()) {
            DataTransferHandler.onDataChunkSuccessfullyReceived(statusMessage.getRequestId());
            if (this.chunkedFragmentsMap.containsKey(Integer.valueOf(statusMessage.getRequestId()))) {
                ProtobufFragment protobufFragment = this.chunkedFragmentsMap.get(Integer.valueOf(statusMessage.getRequestId()));
                LOG.debug("Protobuf message #{} found in queue: {}", Integer.valueOf(statusMessage.getRequestId()), C2505GB.hexdump(protobufFragment.fragmentBytes));
                if (protobufFragment.totalLength <= statusMessage.getDataOffset() + 375) {
                    this.chunkedFragmentsMap.remove(Integer.valueOf(statusMessage.getRequestId()));
                    return null;
                }
                return protobufFragment.getNextChunk(statusMessage);
            }
        }
        return null;
    }

    private ProtobufFragment processChunkedMessage(ProtobufMessage message) {
        if (message.isComplete()) {
            return new ProtobufFragment(message.getMessageBytes());
        }
        if (message.getDataOffset() == 0) {
            this.chunkedFragmentsMap.put(Integer.valueOf(message.getRequestId()), new ProtobufFragment(message));
            LOG.info("Protobuf request put in queue: #{} , {}", Integer.valueOf(message.getRequestId()), C2505GB.hexdump(message.getMessageBytes()));
        } else if (this.chunkedFragmentsMap.containsKey(Integer.valueOf(message.getRequestId()))) {
            ProtobufFragment oldFragment = this.chunkedFragmentsMap.get(Integer.valueOf(message.getRequestId()));
            this.chunkedFragmentsMap.put(Integer.valueOf(message.getRequestId()), new ProtobufFragment(oldFragment, message));
        }
        return this.chunkedFragmentsMap.get(Integer.valueOf(message.getRequestId()));
    }

    private GdiSmartProto.Smart processProtobufCalendarRequest(GdiCalendarService.CalendarService calendarService) {
        if (calendarService.hasCalendarRequest()) {
            GdiCalendarService.CalendarService.CalendarServiceRequest calendarServiceRequest = calendarService.getCalendarRequest();
            CalendarManager upcomingEvents = new CalendarManager(this.deviceSupport.getContext(), this.deviceSupport.getDevice().getAddress());
            List<CalendarEvent> mEvents = upcomingEvents.getCalendarEventList();
            List<GdiCalendarService.CalendarService.CalendarEvent> watchEvents = new ArrayList<>();
            Iterator<CalendarEvent> it = mEvents.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                CalendarEvent mEvt = it.next();
                if (mEvt.getEndSeconds() < calendarServiceRequest.getBegin() || mEvt.getBeginSeconds() > calendarServiceRequest.getEnd()) {
                    LOG.debug("CalendarService Skipping event {} that is out of requested time range", mEvt.getTitle());
                } else if (!calendarServiceRequest.getIncludeAllDay() && mEvt.isAllDay()) {
                    LOG.debug("CalendarService Skipping event {} that is AllDay", mEvt.getTitle());
                } else {
                    if (watchEvents.size() >= calendarServiceRequest.getMaxEvents() * 2) {
                        LOG.debug("Reached the maximum number of events supported by the watch");
                        break;
                    }
                    GdiCalendarService.CalendarService.CalendarEvent.Builder event = GdiCalendarService.CalendarService.CalendarEvent.newBuilder().setTitle(mEvt.getTitle().substring(0, Math.min(mEvt.getTitle().length(), calendarServiceRequest.getMaxTitleLength()))).setAllDay(mEvt.isAllDay()).setStartDate(mEvt.getBeginSeconds()).setEndDate(mEvt.getEndSeconds());
                    if (calendarServiceRequest.getIncludeLocation() && mEvt.getLocation() != null) {
                        event.setLocation(mEvt.getLocation().substring(0, Math.min(mEvt.getLocation().length(), calendarServiceRequest.getMaxLocationLength())));
                    }
                    if (calendarServiceRequest.getIncludeDescription() && mEvt.getDescription() != null) {
                        event.setDescription(mEvt.getDescription().substring(0, Math.min(mEvt.getDescription().length(), calendarServiceRequest.getMaxDescriptionLength())));
                    }
                    if (calendarServiceRequest.getIncludeOrganizer() && mEvt.getOrganizer() != null) {
                        event.setDescription(mEvt.getOrganizer().substring(0, Math.min(mEvt.getOrganizer().length(), calendarServiceRequest.getMaxOrganizerLength())));
                    }
                    watchEvents.add(event.build());
                }
            }
            LOG.debug("CalendarService Sending {} events to watch", Integer.valueOf(watchEvents.size()));
            return GdiSmartProto.Smart.newBuilder().setCalendarService(GdiCalendarService.CalendarService.newBuilder().setCalendarResponse(GdiCalendarService.CalendarService.CalendarServiceResponse.newBuilder().addAllCalendarEvent(watchEvents).setStatus(GdiCalendarService.CalendarService.CalendarServiceResponse.ResponseStatus.OK))).build();
        }
        LOG.warn("Unknown CalendarService request: {}", calendarService);
        return GdiSmartProto.Smart.newBuilder().setCalendarService(GdiCalendarService.CalendarService.newBuilder().setCalendarResponse(GdiCalendarService.CalendarService.CalendarServiceResponse.newBuilder().setStatus(GdiCalendarService.CalendarService.CalendarServiceResponse.ResponseStatus.UNKNOWN_RESPONSE_STATUS))).build();
    }

    private void processProtobufDeviceStatusResponse(GdiDeviceStatus.DeviceStatusService deviceStatusService) {
        if (deviceStatusService.hasRemoteDeviceBatteryStatusResponse()) {
            GdiDeviceStatus.DeviceStatusService.RemoteDeviceBatteryStatusResponse batteryStatusResponse = deviceStatusService.getRemoteDeviceBatteryStatusResponse();
            int batteryLevel = batteryStatusResponse.getCurrentBatteryLevel();
            LOG.info("Received remote battery status {}: level={}", batteryStatusResponse.getStatus(), Integer.valueOf(batteryLevel));
            GBDeviceEventBatteryInfo batteryEvent = new GBDeviceEventBatteryInfo();
            batteryEvent.level = (short) batteryLevel;
            this.deviceSupport.evaluateGBDeviceEvent(batteryEvent);
            return;
        }
        if (deviceStatusService.hasActivityStatusResponse()) {
            GdiDeviceStatus.DeviceStatusService.ActivityStatusResponse activityStatusResponse = deviceStatusService.getActivityStatusResponse();
            LOG.info("Received activity status: {}", activityStatusResponse.getStatus());
        } else {
            LOG.warn("Unknown DeviceStatusService response: {}", deviceStatusService);
        }
    }

    private GdiSmartProto.Smart processProtobufCoreRequest(GdiCore.CoreService coreService) {
        GdiCore.CoreService.LocationUpdatedSetEnabledResponse.Requested.RequestedStatus requestedStatus;
        if (coreService.hasSyncResponse()) {
            GdiCore.CoreService.SyncResponse syncResponse = coreService.getSyncResponse();
            LOG.info("Received sync status: {}", syncResponse.getStatus());
            return null;
        }
        if (coreService.hasGetLocationRequest()) {
            LOG.info("Got location request");
            Location location = new CurrentPosition().getLastKnownLocation();
            GdiCore.CoreService.GetLocationResponse.Builder response = GdiCore.CoreService.GetLocationResponse.newBuilder();
            if (location.getLatitude() == 0.0d && location.getLongitude() == 0.0d) {
                response.setStatus(GdiCore.CoreService.GetLocationResponse.Status.NO_VALID_LOCATION);
            } else {
                response.setStatus(GdiCore.CoreService.GetLocationResponse.Status.OK).setLocationData(GarminUtils.toLocationData(location, GdiCore.CoreService.DataType.GENERAL_LOCATION));
            }
            return GdiSmartProto.Smart.newBuilder().setCoreService(GdiCore.CoreService.newBuilder().setGetLocationResponse(response)).build();
        }
        if (coreService.hasLocationUpdatedSetEnabledRequest()) {
            GdiCore.CoreService.LocationUpdatedSetEnabledRequest locationUpdatedSetEnabledRequest = coreService.getLocationUpdatedSetEnabledRequest();
            LOG.info("Received locationUpdatedSetEnabledRequest status: {}", Boolean.valueOf(locationUpdatedSetEnabledRequest.getEnabled()));
            GdiCore.CoreService.LocationUpdatedSetEnabledResponse.Builder response2 = GdiCore.CoreService.LocationUpdatedSetEnabledResponse.newBuilder().setStatus(GdiCore.CoreService.LocationUpdatedSetEnabledResponse.Status.OK);
            boolean sendGpsPref = this.deviceSupport.getDevicePrefs().getBoolean(DeviceSettingsPreferenceConst.PREF_WORKOUT_SEND_GPS_TO_BAND, false);
            GdiCore.CoreService.Request realtimeRequest = null;
            if (locationUpdatedSetEnabledRequest.getEnabled()) {
                for (GdiCore.CoreService.Request request : locationUpdatedSetEnabledRequest.getRequestsList()) {
                    if (GdiCore.CoreService.DataType.REALTIME_TRACKING.equals(request.getRequested())) {
                        realtimeRequest = request;
                        if (sendGpsPref) {
                            requestedStatus = GdiCore.CoreService.LocationUpdatedSetEnabledResponse.Requested.RequestedStatus.OK;
                        } else {
                            requestedStatus = GdiCore.CoreService.LocationUpdatedSetEnabledResponse.Requested.RequestedStatus.KO;
                        }
                    } else {
                        requestedStatus = GdiCore.CoreService.LocationUpdatedSetEnabledResponse.Requested.RequestedStatus.KO;
                    }
                    response2.addRequests(GdiCore.CoreService.LocationUpdatedSetEnabledResponse.Requested.newBuilder().setRequested(request.getRequested()).setStatus(requestedStatus));
                }
            }
            if (sendGpsPref) {
                if (realtimeRequest != null) {
                    GBLocationService.start(this.deviceSupport.getContext(), this.deviceSupport.getDevice(), GBLocationProviderType.GPS, 1000);
                } else {
                    GBLocationService.stop(this.deviceSupport.getContext(), this.deviceSupport.getDevice());
                }
            }
            return GdiSmartProto.Smart.newBuilder().setCoreService(GdiCore.CoreService.newBuilder().setLocationUpdatedSetEnabledResponse(response2)).build();
        }
        LOG.warn("Unknown CoreService request: {}", coreService);
        return null;
    }

    private GdiSmartProto.Smart processProtobufSmsNotificationMessage(GdiSmsNotification.SmsNotificationService smsNotificationService) {
        if (smsNotificationService.hasSmsCannedListRequest()) {
            LOG.debug("Got request for sms canned list");
            this.deviceSupport.evaluateGBDeviceEvent(new GBDeviceEventUpdatePreferences(GarminPreferences.PREF_FEAT_CANNED_MESSAGES, true));
            List<GdiSmsNotification.SmsNotificationService.CannedListType> requestedTypes = smsNotificationService.getSmsCannedListRequest().getRequestedTypesList();
            populateCannedListTypeMap(requestedTypes);
            GdiSmsNotification.SmsNotificationService.SmsCannedListResponse.Builder builder = GdiSmsNotification.SmsNotificationService.SmsCannedListResponse.newBuilder().setStatus(GdiSmsNotification.SmsNotificationService.ResponseStatus.SUCCESS);
            boolean found = false;
            for (GdiSmsNotification.SmsNotificationService.CannedListType requestedType : requestedTypes) {
                if (this.cannedListTypeMap.containsKey(requestedType)) {
                    found = true;
                    builder.addLists(GdiSmsNotification.SmsNotificationService.SmsCannedList.newBuilder().addAllResponse(Arrays.asList((String[]) Objects.requireNonNull(this.cannedListTypeMap.get(requestedType)))).setType(requestedType));
                } else {
                    LOG.warn("Missing canned messages data for type {}", requestedType);
                }
            }
            if (!found) {
                builder.setStatus(GdiSmsNotification.SmsNotificationService.ResponseStatus.GENERIC_ERROR);
            }
            return GdiSmartProto.Smart.newBuilder().setSmsNotificationService(GdiSmsNotification.SmsNotificationService.newBuilder().setSmsCannedListResponse(builder)).build();
        }
        LOG.warn("Protobuf smsNotificationService request not implemented: {}", smsNotificationService);
        return null;
    }

    private void populateCannedListTypeMap(List<GdiSmsNotification.SmsNotificationService.CannedListType> requestedTypes) {
        String preferencesPrefix;
        if (this.cannedListTypeMap.isEmpty()) {
            for (GdiSmsNotification.SmsNotificationService.CannedListType type : requestedTypes) {
                if (GdiSmsNotification.SmsNotificationService.CannedListType.SMS_MESSAGE_RESPONSE.equals(type)) {
                    preferencesPrefix = "canned_reply_";
                } else if (GdiSmsNotification.SmsNotificationService.CannedListType.PHONE_CALL_RESPONSE.equals(type)) {
                    preferencesPrefix = "canned_message_dismisscall_";
                }
                ArrayList<String> messages = new ArrayList<>();
                for (int i = 1; i <= 16; i++) {
                    String message = this.deviceSupport.getDevicePrefs().getString(preferencesPrefix + i, null);
                    if (message != null && !message.isEmpty()) {
                        messages.add(message);
                    }
                }
                if (!messages.isEmpty()) {
                    this.cannedListTypeMap.put(type, (String[]) messages.toArray(new String[0]));
                }
            }
        }
    }

    private void processProtobufFindMyWatchResponse(GdiFindMyWatch.FindMyWatchService findMyWatchService) {
        if (findMyWatchService.hasCancelRequest()) {
            LOG.info("Watch found");
        }
        if (findMyWatchService.hasCancelResponse() || findMyWatchService.hasFindResponse()) {
            LOG.debug("Received findMyWatch response");
        }
        LOG.warn("Unknown FindMyWatchService response: {}", findMyWatchService);
    }

    private boolean processProtobufSettingsService(GdiSettingsService.SettingsService settingsService) {
        boolean processed = false;
        if (settingsService.hasDefinitionResponse()) {
            processed = true;
            Intent intent = new Intent(GarminRealtimeSettingsFragment.ACTION_SCREEN_DEFINITION);
            intent.putExtra(GarminRealtimeSettingsFragment.EXTRA_PROTOBUF, settingsService.getDefinitionResponse().getDefinition().toByteArray());
            LocalBroadcastManager.getInstance(this.deviceSupport.getContext()).sendBroadcast(intent);
        }
        if (settingsService.hasStateResponse()) {
            processed = true;
            Intent intent2 = new Intent(GarminRealtimeSettingsFragment.ACTION_SCREEN_STATE);
            intent2.putExtra(GarminRealtimeSettingsFragment.EXTRA_PROTOBUF, settingsService.getStateResponse().getState().toByteArray());
            LocalBroadcastManager.getInstance(this.deviceSupport.getContext()).sendBroadcast(intent2);
        }
        if (settingsService.hasChangeResponse()) {
            Intent intent3 = new Intent(GarminRealtimeSettingsFragment.ACTION_CHANGE);
            intent3.putExtra(GarminRealtimeSettingsFragment.EXTRA_PROTOBUF, settingsService.getChangeResponse().toByteArray());
            LocalBroadcastManager.getInstance(this.deviceSupport.getContext()).sendBroadcast(intent3);
            return true;
        }
        return processed;
    }

    public ProtobufMessage prepareProtobufRequest(GdiSmartProto.Smart protobufPayload) {
        if (protobufPayload == null) {
            return null;
        }
        int requestId = getNextProtobufRequestId();
        return prepareProtobufMessage(protobufPayload.toByteArray(), GFDIMessage.GarminMessage.PROTOBUF_REQUEST, requestId);
    }

    private ProtobufMessage prepareProtobufResponse(GdiSmartProto.Smart protobufPayload, int requestId) {
        if (protobufPayload == null) {
            return null;
        }
        return prepareProtobufMessage(protobufPayload.toByteArray(), GFDIMessage.GarminMessage.PROTOBUF_RESPONSE, requestId);
    }

    private ProtobufMessage prepareProtobufMessage(byte[] bytes, GFDIMessage.GarminMessage garminMessage, int requestId) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        LOG.info("Preparing protobuf message. Type {}, #{}, {}B: {}", garminMessage, Integer.valueOf(requestId), Integer.valueOf(bytes.length), C2505GB.hexdump(bytes, 0, bytes.length));
        if (bytes.length > 375) {
            this.chunkedFragmentsMap.put(Integer.valueOf(requestId), new ProtobufFragment(bytes));
            return new ProtobufMessage(garminMessage, requestId, 0, bytes.length, 375, ArrayUtils.subarray(bytes, 0, 375));
        }
        return new ProtobufMessage(garminMessage, requestId, 0, bytes.length, bytes.length, bytes);
    }

    public ProtobufMessage setCannedMessages(CannedMessagesSpec cannedMessagesSpec) {
        GdiSmsNotification.SmsNotificationService.CannedListType cannedListType;
        switch (cannedMessagesSpec.type) {
            case 0:
            case 2:
                cannedListType = GdiSmsNotification.SmsNotificationService.CannedListType.SMS_MESSAGE_RESPONSE;
                break;
            case 1:
                cannedListType = GdiSmsNotification.SmsNotificationService.CannedListType.PHONE_CALL_RESPONSE;
                break;
            default:
                LOG.warn("Unknown canned messages type, ignoring.");
                return null;
        }
        this.cannedListTypeMap.put(cannedListType, cannedMessagesSpec.cannedMessages);
        GdiSmartProto.Smart smart = GdiSmartProto.Smart.newBuilder().setSmsNotificationService(GdiSmsNotification.SmsNotificationService.newBuilder().setSmsCannedListChangedNotification(GdiSmsNotification.SmsNotificationService.SmsCannedListChangedNotification.newBuilder().addChangedType(cannedListType))).build();
        return prepareProtobufRequest(smart);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes13.dex */
    public class ProtobufFragment {
        private final byte[] fragmentBytes;
        private final int totalLength;

        public ProtobufFragment(byte[] fragmentBytes) {
            this.fragmentBytes = fragmentBytes;
            this.totalLength = fragmentBytes.length;
        }

        public ProtobufFragment(ProtobufMessage message) {
            if (message.getDataOffset() != 0) {
                throw new IllegalArgumentException("Cannot create fragment if message is not the first of the sequence");
            }
            this.fragmentBytes = message.getMessageBytes();
            this.totalLength = message.getTotalProtobufLength();
        }

        public ProtobufFragment(ProtobufFragment existing, ProtobufMessage toMerge) {
            if (toMerge.getDataOffset() != existing.fragmentBytes.length) {
                throw new IllegalArgumentException("Cannot merge fragment: incoming message has different offset than needed");
            }
            this.fragmentBytes = ArrayUtils.addAll(existing.fragmentBytes, toMerge.getMessageBytes());
            this.totalLength = existing.totalLength;
        }

        public ProtobufMessage getNextChunk(ProtobufStatusMessage protobufStatusMessage) {
            int start = protobufStatusMessage.getDataOffset() + 375;
            int length = Math.min(375, this.fragmentBytes.length - start);
            return new ProtobufMessage(protobufStatusMessage.getMessageType(), protobufStatusMessage.getRequestId(), start, this.totalLength, length, ArrayUtils.subarray(this.fragmentBytes, start, start + length));
        }

        public boolean isComplete() {
            return this.totalLength == this.fragmentBytes.length;
        }
    }
}

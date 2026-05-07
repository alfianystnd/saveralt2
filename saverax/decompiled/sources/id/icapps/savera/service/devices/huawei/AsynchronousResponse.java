package id.icapps.savera.service.devices.huawei;

import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.CameraActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.deviceevents.GBDeviceEventCameraRemote;
import id.icapps.savera.deviceevents.GBDeviceEventFindPhone;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.Calls;
import id.icapps.savera.devices.huawei.packets.CameraRemote;
import id.icapps.savera.devices.huawei.packets.DeviceConfig;
import id.icapps.savera.devices.huawei.packets.Ephemeris;
import id.icapps.savera.devices.huawei.packets.EphemerisFileUpload;
import id.icapps.savera.devices.huawei.packets.FileUpload;
import id.icapps.savera.devices.huawei.packets.FindPhone;
import id.icapps.savera.devices.huawei.packets.GpsAndTime;
import id.icapps.savera.devices.huawei.packets.Menstrual;
import id.icapps.savera.devices.huawei.packets.MusicControl;
import id.icapps.savera.devices.huawei.packets.P2P;
import id.icapps.savera.devices.huawei.packets.Watchface;
import id.icapps.savera.service.devices.huawei.requests.GetPhoneInfoRequest;
import id.icapps.savera.service.devices.huawei.requests.Request;
import id.icapps.savera.service.devices.huawei.requests.SendFileUploadAck;
import id.icapps.savera.service.devices.huawei.requests.SendFileUploadChunk;
import id.icapps.savera.service.devices.huawei.requests.SendFileUploadComplete;
import id.icapps.savera.service.devices.huawei.requests.SendFileUploadHash;
import id.icapps.savera.service.devices.huawei.requests.SendGpsStatusRequest;
import id.icapps.savera.service.devices.huawei.requests.SendMenstrualModifyTimeRequest;
import id.icapps.savera.service.devices.huawei.requests.SendWatchfaceConfirm;
import id.icapps.savera.service.devices.huawei.requests.SendWatchfaceOperation;
import id.icapps.savera.service.devices.huawei.requests.SetMusicStatusRequest;
import id.icapps.savera.util.C2505GB;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.LocalTime;

/* loaded from: classes3.dex */
public class AsynchronousResponse {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AsynchronousResponse.class);
    private static final HashMap<Integer, String> dayOfWeekMap = new HashMap<>();
    private final Handler mFindPhoneHandler = new Handler();
    private final HuaweiSupportProvider support;

    static {
        dayOfWeekMap.put(2, DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_MO);
        dayOfWeekMap.put(3, DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_TU);
        dayOfWeekMap.put(4, DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_WE);
        dayOfWeekMap.put(5, DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_TH);
        dayOfWeekMap.put(6, DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_FR);
        dayOfWeekMap.put(7, DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_SA);
        dayOfWeekMap.put(1, DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_SU);
    }

    public AsynchronousResponse(HuaweiSupportProvider support) {
        this.support = support;
    }

    public void handleResponse(HuaweiPacket response) {
        if (this.support.getParamsProvider().getSecretKey() == null) {
            return;
        }
        try {
            response.parseTlv();
            try {
                handleFindPhone(response);
                handleMusicControls(response);
                handleCallControls(response);
                handlePhoneInfo(response);
                handleMenstrualModifyTime(response);
                handleWeatherCheck(response);
                handleGpsRequest(response);
                handleFileUpload(response);
                handleWatchface(response);
                handleCameraRemote(response);
                handleApp(response);
                handleP2p(response);
                handleEphemeris(response);
                handleEphemerisUploadService(response);
            } catch (Request.ResponseParseException e) {
                LOG.error("Response parse exception", (Throwable) e);
            }
        } catch (HuaweiPacket.ParseException e2) {
            LOG.error("Parse TLV exception", (Throwable) e2);
        }
    }

    private void handleFindPhone(HuaweiPacket response) throws Request.ResponseParseException {
        if (response.serviceId == 11 && response.commandId == 1) {
            if (!(response instanceof FindPhone.Response)) {
                throw new Request.ResponseTypeMismatchException(response, FindPhone.Response.class);
            }
            SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(this.support.getDeviceMac());
            String findPhone = sharedPreferences.getString(DeviceSettingsPreferenceConst.PREF_FIND_PHONE, this.support.getContext().getString(C1661R.string.p_off));
            if (findPhone.equals(this.support.getContext().getString(C1661R.string.p_off))) {
                LOG.debug("Find phone command received, but it is disabled");
                return;
            }
            if (sharedPreferences.getBoolean("disable_find_phone_with_dnd", false) && dndActive()) {
                LOG.debug("Find phone command received, ringing prevented because of DND");
                return;
            }
            if (!findPhone.equals(this.support.getContext().getString(C1661R.string.p_on))) {
                String strDuration = sharedPreferences.getString(DeviceSettingsPreferenceConst.PREF_FIND_PHONE_DURATION, "0");
                int duration = Integer.parseInt(strDuration);
                if (duration > 0) {
                    this.mFindPhoneHandler.postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.huawei.AsynchronousResponse.1
                        @Override // java.lang.Runnable
                        public void run() {
                            GBDeviceEventFindPhone findPhoneEvent = new GBDeviceEventFindPhone();
                            findPhoneEvent.event = GBDeviceEventFindPhone.Event.STOP;
                            AsynchronousResponse.this.support.evaluateGBDeviceEvent(findPhoneEvent);
                        }
                    }, duration * 1000);
                }
            }
            GBDeviceEventFindPhone findPhoneEvent = new GBDeviceEventFindPhone();
            if (((FindPhone.Response) response).start) {
                findPhoneEvent.event = GBDeviceEventFindPhone.Event.START;
            } else {
                findPhoneEvent.event = GBDeviceEventFindPhone.Event.STOP;
            }
            this.support.evaluateGBDeviceEvent(findPhoneEvent);
        }
    }

    private boolean dndActive() {
        SharedPreferences sharedPreferences = GBApplication.getDeviceSpecificSharedPrefs(this.support.getDeviceMac());
        String dndSwitch = sharedPreferences.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB, "off");
        if (dndSwitch.equals("off")) {
            return false;
        }
        String startStr = sharedPreferences.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_START, "00:00");
        if (dndSwitch.equals("automatic")) {
            startStr = "00:00";
        }
        String endStr = sharedPreferences.getString(DeviceSettingsPreferenceConst.PREF_DO_NOT_DISTURB_END, "23:59");
        if (dndSwitch.equals("automatic")) {
            endStr = "23:59";
        }
        if (Build.VERSION.SDK_INT >= 26) {
            LocalTime currentTime = LocalTime.now();
            LocalTime start = LocalTime.parse(startStr);
            LocalTime end = LocalTime.parse(endStr);
            if (start.isAfter(currentTime) || end.isBefore(currentTime)) {
                return false;
            }
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm");
            try {
                Date currentTime2 = dateFormat.parse(String.format(GBApplication.getLanguage(), "%d:%d", Integer.valueOf(Calendar.getInstance().get(11)), Integer.valueOf(Calendar.getInstance().get(12))));
                Date start2 = dateFormat.parse(startStr);
                Date end2 = dateFormat.parse(endStr);
                if (start2 == null) {
                    throw new AssertionError();
                }
                if (start2.after(currentTime2)) {
                    return false;
                }
                if (end2 == null) {
                    throw new AssertionError();
                }
                if (end2.before(currentTime2)) {
                    return false;
                }
            } catch (ParseException e) {
                LOG.error("Parse exception for DnD", (Throwable) e);
            }
        }
        Calendar date = Calendar.getInstance();
        String preferenceString = dayOfWeekMap.get(Integer.valueOf(date.get(7)));
        return sharedPreferences.getBoolean(preferenceString, true);
    }

    private void handleMusicControls(HuaweiPacket response) throws Request.ResponseParseException {
        if (response.serviceId == 37) {
            AudioManager audioManager = (AudioManager) this.support.getContext().getSystemService("audio");
            if (response.commandId == 1) {
                if (!(response instanceof MusicControl.MusicStatusResponse)) {
                    throw new Request.ResponseTypeMismatchException(response, MusicControl.MusicStatusResponse.class);
                }
                MusicControl.MusicStatusResponse resp = (MusicControl.MusicStatusResponse) response;
                if (resp.status != -1 && resp.status != 100000) {
                    LOG.warn("Music information error, will stop here: " + Integer.toHexString(resp.status));
                    return;
                }
                LOG.debug("Music information requested, sending acknowledgement and music info.");
                SetMusicStatusRequest setMusicStatusRequest = new SetMusicStatusRequest(this.support, (byte) 1, 100000);
                try {
                    setMusicStatusRequest.doPerform();
                } catch (IOException e) {
                    C2505GB.toast("Failed to send music status request", 0, 3, e);
                    LOG.error("Failed to send music status request (1)", (Throwable) e);
                }
                this.support.refreshMediaManager();
                this.support.sendSetMusic();
                return;
            }
            if (response.commandId == 3) {
                if (!(response instanceof MusicControl.Control.Response)) {
                    throw new Request.ResponseTypeMismatchException(response, MusicControl.Control.Response.class);
                }
                MusicControl.Control.Response resp2 = (MusicControl.Control.Response) response;
                if (resp2.buttonPresent && resp2.button != MusicControl.Control.Response.Button.Unknown) {
                    GBDeviceEventMusicControl musicControl = new GBDeviceEventMusicControl();
                    switch (resp2.button) {
                        case Play:
                            LOG.debug("Music - Play button event received");
                            musicControl.event = GBDeviceEventMusicControl.Event.PLAY;
                            break;
                        case Pause:
                            LOG.debug("Music - Pause button event received");
                            musicControl.event = GBDeviceEventMusicControl.Event.PAUSE;
                            break;
                        case Previous:
                            LOG.debug("Music - Previous button event received");
                            musicControl.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                            break;
                        case Next:
                            LOG.debug("Music - Next button event received");
                            musicControl.event = GBDeviceEventMusicControl.Event.NEXT;
                            break;
                        case Volume_up:
                            LOG.debug("Music - Volume up button event received");
                            musicControl.event = GBDeviceEventMusicControl.Event.VOLUMEUP;
                            break;
                        case Volume_down:
                            LOG.debug("Music - Volume down button event received");
                            musicControl.event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                            break;
                    }
                    this.support.evaluateGBDeviceEvent(musicControl);
                }
                if (resp2.volumePresent) {
                    byte volume = resp2.volume;
                    if (volume > audioManager.getStreamMaxVolume(3)) {
                        LOG.warn("Music - Received volume is too high: 0x" + Integer.toHexString(volume) + " > 0x" + Integer.toHexString(audioManager.getStreamMaxVolume(3)));
                        return;
                    } else if (Build.VERSION.SDK_INT > 28 && volume < audioManager.getStreamMinVolume(3)) {
                        LOG.warn("Music - Received volume is too low: 0x" + Integer.toHexString(volume) + " < 0x" + audioManager.getStreamMinVolume(3));
                        return;
                    } else {
                        LOG.debug("Music - Setting volume to: 0x" + Integer.toHexString(volume));
                        audioManager.setStreamVolume(3, volume, 0);
                    }
                }
                if (resp2.buttonPresent || resp2.volumePresent) {
                    SetMusicStatusRequest setMusicStatusRequest2 = new SetMusicStatusRequest(this.support, (byte) 3, 100000);
                    try {
                        setMusicStatusRequest2.doPerform();
                    } catch (IOException e2) {
                        C2505GB.toast("Failed to send music status request", 0, 3, e2);
                        LOG.error("Failed to send music status request (2)", (Throwable) e2);
                    }
                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: id.icapps.savera.service.devices.huawei.AsynchronousResponse$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            AsynchronousResponse.this.m621x967913b7();
                        }
                    }, 100L);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$handleMusicControls$0$id-icapps-savera-service-devices-huawei-AsynchronousResponse */
    public /* synthetic */ void m621x967913b7() {
        this.support.refreshMediaManager();
        this.support.sendSetMusic();
    }

    private void handleCallControls(HuaweiPacket response) throws Request.ResponseParseException {
        if (response.serviceId == 4 && response.commandId == 1) {
            if (!(response instanceof Calls.AnswerCallResponse)) {
                throw new Request.ResponseTypeMismatchException(response, Calls.AnswerCallResponse.class);
            }
            SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(this.support.getDevice().getAddress());
            GBDeviceEventCallControl callControlEvent = new GBDeviceEventCallControl();
            switch (((Calls.AnswerCallResponse) response).action) {
                case UNKNOWN:
                    LOG.info("Unknown action for call");
                    return;
                case CALL_ACCEPT:
                    callControlEvent.event = GBDeviceEventCallControl.Event.ACCEPT;
                    LOG.info("Accepted call");
                    if (!prefs.getBoolean("enable_call_accept", true)) {
                        LOG.info("Disabled accepting calls, ignoring");
                        return;
                    }
                    break;
                case CALL_REJECT:
                    callControlEvent.event = GBDeviceEventCallControl.Event.REJECT;
                    LOG.info("Rejected call");
                    if (!prefs.getBoolean("enable_call_reject", true)) {
                        LOG.info("Disabled rejecting calls, ignoring");
                        return;
                    }
                    break;
            }
            this.support.evaluateGBDeviceEvent(callControlEvent);
        }
    }

    private void handlePhoneInfo(HuaweiPacket response) {
        if (response.serviceId != 1 || response.commandId != 16 || !(response instanceof DeviceConfig.PhoneInfo.Response)) {
            return;
        }
        DeviceConfig.PhoneInfo.Response phoneInfoResp = (DeviceConfig.PhoneInfo.Response) response;
        if (phoneInfoResp.isAck) {
            LOG.info("Not responding to ack for PhoneInfo");
            return;
        }
        GetPhoneInfoRequest getPhoneInfoReq = new GetPhoneInfoRequest(this.support, phoneInfoResp.info);
        try {
            getPhoneInfoReq.doPerform();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleMenstrualModifyTime(HuaweiPacket response) {
        if (response.serviceId != 50 || response.commandId != 2 || !(response instanceof Menstrual.ModifyTime.Response)) {
            return;
        }
        SendMenstrualModifyTimeRequest sendMenstrualModifyTimeReq = new SendMenstrualModifyTimeRequest(this.support);
        try {
            sendMenstrualModifyTimeReq.doPerform();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleFileUpload(HuaweiPacket response) throws Request.ResponseParseException {
        if (response.serviceId == 40) {
            if (response.commandId == 2) {
                if (!(response instanceof FileUpload.FileInfoSend.Response)) {
                    throw new Request.ResponseTypeMismatchException(response, FileUpload.FileInfoSend.Response.class);
                }
                if (this.support.huaweiUploadManager.getFileUploadInfo() == null) {
                    LOG.error("Upload file info received but no file to upload");
                    return;
                }
                FileUpload.FileInfoSend.Response resp = (FileUpload.FileInfoSend.Response) response;
                if (resp.result != 100000) {
                    if (this.support.huaweiUploadManager.getFileUploadInfo().getFileUploadCallback() != null) {
                        this.support.huaweiUploadManager.getFileUploadInfo().getFileUploadCallback().onError(resp.result);
                    } else {
                        LOG.error("Upload file info error without callback: {}", Integer.valueOf(resp.result));
                    }
                    this.support.huaweiUploadManager.setFileUploadInfo(null);
                    return;
                }
                return;
            }
            if (response.commandId == 3) {
                if (!(response instanceof FileUpload.FileHashSend.Response)) {
                    throw new Request.ResponseTypeMismatchException(response, FileUpload.FileHashSend.Response.class);
                }
                if (this.support.huaweiUploadManager.getFileUploadInfo() == null) {
                    LOG.error("Upload file hash requested but no file to upload");
                    return;
                }
                this.support.huaweiUploadManager.getFileUploadInfo().setFileId(((FileUpload.FileHashSend.Response) response).fileId);
                try {
                    SendFileUploadHash sendFileUploadHash = new SendFileUploadHash(this.support, this.support.huaweiUploadManager);
                    sendFileUploadHash.doPerform();
                    return;
                } catch (IOException e) {
                    LOG.error("Could not send file upload hash request", (Throwable) e);
                    return;
                }
            }
            if (response.commandId == 4) {
                if (!(response instanceof FileUpload.FileUploadConsultAck.Response)) {
                    throw new Request.ResponseTypeMismatchException(response, FileUpload.FileUploadConsultAck.Response.class);
                }
                if (this.support.huaweiUploadManager.getFileUploadInfo() == null) {
                    LOG.error("Upload file ask requested but no file to upload");
                    return;
                }
                FileUpload.FileUploadConsultAck.Response resp2 = (FileUpload.FileUploadConsultAck.Response) response;
                this.support.huaweiUploadManager.getFileUploadInfo().setFileUploadParams(resp2.fileUploadParams);
                try {
                    if (this.support.huaweiUploadManager.getFileUploadInfo().getFileUploadCallback() != null) {
                        this.support.huaweiUploadManager.getFileUploadInfo().getFileUploadCallback().onUploadStart();
                    }
                    SendFileUploadAck sendFileUploadAck = new SendFileUploadAck(this.support, resp2.fileUploadParams.no_encrypt, this.support.huaweiUploadManager.getFileUploadInfo().getFileId());
                    sendFileUploadAck.doPerform();
                    return;
                } catch (IOException e2) {
                    LOG.error("Could not send file upload ack request", (Throwable) e2);
                    return;
                }
            }
            if (response.commandId == 5) {
                if (!(response instanceof FileUpload.FileNextChunkParams)) {
                    throw new Request.ResponseTypeMismatchException(response, FileUpload.FileNextChunkParams.class);
                }
                if (this.support.huaweiUploadManager.getFileUploadInfo() == null) {
                    LOG.error("Upload file next chunk requested but no file to upload");
                    return;
                }
                FileUpload.FileNextChunkParams resp3 = (FileUpload.FileNextChunkParams) response;
                this.support.huaweiUploadManager.getFileUploadInfo().setUploadChunkSize(resp3.nextchunkSize);
                this.support.huaweiUploadManager.getFileUploadInfo().setCurrentUploadPosition(resp3.bytesUploaded);
                int progress = Math.round((resp3.bytesUploaded / this.support.huaweiUploadManager.getFileUploadInfo().getFileSize()) * 100.0f);
                try {
                    if (this.support.huaweiUploadManager.getFileUploadInfo().getFileUploadCallback() != null) {
                        this.support.huaweiUploadManager.getFileUploadInfo().getFileUploadCallback().onUploadProgress(progress);
                    }
                    SendFileUploadChunk sendFileUploadChunk = new SendFileUploadChunk(this.support, this.support.huaweiUploadManager);
                    sendFileUploadChunk.doPerform();
                    return;
                } catch (IOException e3) {
                    LOG.error("Could not send fileupload next chunk request", (Throwable) e3);
                    return;
                }
            }
            if (response.commandId == 7) {
                if (this.support.huaweiUploadManager.getFileUploadInfo() == null) {
                    LOG.error("Upload file result requested but no file to upload");
                    return;
                }
                try {
                    byte fileId = this.support.huaweiUploadManager.getFileUploadInfo().getFileId();
                    if (this.support.huaweiUploadManager.getFileUploadInfo().getFileUploadCallback() != null) {
                        this.support.huaweiUploadManager.getFileUploadInfo().getFileUploadCallback().onUploadComplete();
                    }
                    this.support.huaweiUploadManager.setFileUploadInfo(null);
                    SendFileUploadComplete sendFileUploadComplete = new SendFileUploadComplete(this.support, fileId);
                    sendFileUploadComplete.doPerform();
                } catch (IOException e4) {
                    LOG.error("Could not send file upload result request", (Throwable) e4);
                }
            }
        }
    }

    private void handleWatchface(HuaweiPacket response) throws Request.ResponseParseException {
        if (response.serviceId == 39 && response.commandId == 5) {
            try {
                if (!(response instanceof Watchface.WatchfaceConfirm.Response)) {
                    throw new Request.ResponseTypeMismatchException(response, Watchface.WatchfaceConfirm.class);
                }
                SendWatchfaceConfirm sendWatchfaceConfirm = new SendWatchfaceConfirm(this.support, Watchface.WatchfaceConfirm.Response.fileName);
                sendWatchfaceConfirm.doPerform();
                if (Watchface.WatchfaceConfirm.Response.reportType == 2) {
                    SendWatchfaceOperation sendWatchfaceOperation = new SendWatchfaceOperation(this.support, Watchface.WatchfaceConfirm.Response.fileName, (byte) 1);
                    sendWatchfaceOperation.doPerform();
                }
            } catch (IOException e) {
                LOG.error("Could not send watchface confirm request", (Throwable) e);
            }
        }
    }

    private void handleApp(HuaweiPacket response) throws Request.ResponseParseException {
        if (response.serviceId == 42 && response.commandId == 2) {
            try {
                byte status = response.getTlv().getByte(1).byteValue();
                if (status == 102 || status == 105) {
                    this.support.getHuaweiAppManager().requestAppList();
                }
            } catch (HuaweiPacket.MissingTagException e) {
                LOG.error("Could not send watchface confirm request", (Throwable) e);
            }
        }
    }

    private void handleP2p(HuaweiPacket response) throws Request.ResponseParseException {
        if (response.serviceId == 52 && response.commandId == 1) {
            if (!(response instanceof P2P.P2PCommand.Response)) {
                throw new Request.ResponseTypeMismatchException(response, P2P.P2PCommand.class);
            }
            try {
                this.support.getHuaweiP2PManager().handlePacket((P2P.P2PCommand.Response) response);
            } catch (Exception e) {
                LOG.error("Error in P2P service", (Throwable) e);
            }
        }
    }

    private void handleWeatherCheck(HuaweiPacket response) {
        if (response.serviceId == 15 && response.commandId == 4) {
            this.support.huaweiWeatherManager.handleAsyncMessage(response);
        }
    }

    private void handleGpsRequest(HuaweiPacket response) {
        if (response.serviceId != 24 || response.commandId != 2 || !(response instanceof GpsAndTime.GpsStatus.Response)) {
            return;
        }
        try {
            SendGpsStatusRequest sendGpsStatusRequest = new SendGpsStatusRequest(this.support);
            sendGpsStatusRequest.doPerform();
        } catch (IOException e) {
            LOG.error("Could not send back OK");
        }
        this.support.setGps(((GpsAndTime.GpsStatus.Response) response).enableGps);
    }

    private void handleEphemeris(HuaweiPacket response) {
        if (response.serviceId != 31 || response.commandId != 1 || !(response instanceof Ephemeris.OperatorData.OperatorIncomingRequest)) {
            return;
        }
        byte operationInfo = ((Ephemeris.OperatorData.OperatorIncomingRequest) response).operationInfo;
        int operationTime = ((Ephemeris.OperatorData.OperatorIncomingRequest) response).operationTime;
        LOG.info("Ephemeris: operation: {} time: {}", Byte.valueOf(operationInfo), Integer.valueOf(operationTime));
        this.support.getHuaweiEphemerisManager().handleOperatorRequest(operationInfo, operationTime);
    }

    private void handleEphemerisUploadService(HuaweiPacket response) {
        if (response.serviceId == 28) {
            if (response.commandId == 1) {
                if (!(response instanceof EphemerisFileUpload.FileList.FileListIncomingRequest)) {
                    return;
                }
                this.support.getHuaweiEphemerisManager().handleFileSendRequest(((EphemerisFileUpload.FileList.FileListIncomingRequest) response).fileType, ((EphemerisFileUpload.FileList.FileListIncomingRequest) response).productId);
                return;
            }
            if (response.commandId == 2) {
                if (!(response instanceof EphemerisFileUpload.FileConsult.FileConsultIncomingRequest)) {
                    return;
                }
                EphemerisFileUpload.FileConsult.FileConsultIncomingRequest res = (EphemerisFileUpload.FileConsult.FileConsultIncomingRequest) response;
                this.support.getHuaweiEphemerisManager().handleFileConsultIncomingRequest(res.responseCode, res.protocolVersion, res.bitmapEnable, res.transferSize, res.maxDataSize, res.timeOut, res.fileType);
                return;
            }
            if (response.commandId == 3) {
                if (!(response instanceof EphemerisFileUpload.QuerySingleFileInfo.QuerySingleFileInfoIncomingRequest)) {
                    return;
                }
                this.support.getHuaweiEphemerisManager().handleSingleFileIncomingRequest(((EphemerisFileUpload.QuerySingleFileInfo.QuerySingleFileInfoIncomingRequest) response).fileName);
                return;
            }
            if (response.commandId == 4) {
                if (!(response instanceof EphemerisFileUpload.DataRequest.DataRequestIncomingRequest)) {
                    return;
                }
                EphemerisFileUpload.DataRequest.DataRequestIncomingRequest res2 = (EphemerisFileUpload.DataRequest.DataRequestIncomingRequest) response;
                this.support.getHuaweiEphemerisManager().handleDataRequestIncomingRequest(res2.responseCode, res2.fileName, res2.offset, res2.len, res2.bitmap);
                return;
            }
            if (response.commandId == 5) {
                if (!(response instanceof EphemerisFileUpload.UploadData.UploadDataResponse)) {
                    return;
                }
                this.support.getHuaweiEphemerisManager().handleFileUploadResponse(((EphemerisFileUpload.UploadData.UploadDataResponse) response).responseCode);
            } else {
                if (response.commandId != 6 || !(response instanceof EphemerisFileUpload.UploadDone.UploadDoneIncomingRequest)) {
                    return;
                }
                this.support.getHuaweiEphemerisManager().handleFileDoneRequest(((EphemerisFileUpload.UploadDone.UploadDoneIncomingRequest) response).uploadResult);
            }
        }
    }

    private void handleCameraRemote(HuaweiPacket response) {
        if (response.serviceId != 1 || response.commandId != 41 || !(response instanceof CameraRemote.CameraRemoteStatus.Response)) {
            return;
        }
        if (!CameraActivity.supportsCamera()) {
            LOG.error("No camera present");
            return;
        }
        switch (((CameraRemote.CameraRemoteStatus.Response) response).event) {
            case OPEN_CAMERA:
                GBDeviceEventCameraRemote openCameraEvent = new GBDeviceEventCameraRemote();
                openCameraEvent.event = GBDeviceEventCameraRemote.Event.OPEN_CAMERA;
                this.support.evaluateGBDeviceEvent(openCameraEvent);
                return;
            case TAKE_PICTURE:
                GBDeviceEventCameraRemote takePictureEvent = new GBDeviceEventCameraRemote();
                takePictureEvent.event = GBDeviceEventCameraRemote.Event.TAKE_PICTURE;
                this.support.evaluateGBDeviceEvent(takePictureEvent);
                return;
            case CLOSE_CAMERA:
                GBDeviceEventCameraRemote closeCameraEvent = new GBDeviceEventCameraRemote();
                closeCameraEvent.event = GBDeviceEventCameraRemote.Event.CLOSE_CAMERA;
                this.support.evaluateGBDeviceEvent(closeCameraEvent);
                return;
            default:
                return;
        }
    }
}

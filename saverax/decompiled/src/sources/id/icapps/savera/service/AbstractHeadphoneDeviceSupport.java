package id.icapps.savera.service;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import androidx.core.app.NotificationCompat;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.deviceevents.GBDeviceEventCallControl;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.service.AbstractHeadphoneDeviceSupport;
import id.icapps.savera.service.serial.AbstractSerialDeviceSupport;
import id.icapps.savera.util.GBTextToSpeech;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public abstract class AbstractHeadphoneDeviceSupport extends AbstractSerialDeviceSupport {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractHeadphoneDeviceSupport.class);
    private GBTextToSpeech gbTextToSpeech;

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSetCallState(CallSpec callSpec) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        if (!prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_AUTO_REPLY_INCOMING_CALL, false)) {
            return;
        }
        int delayMillis = Integer.parseInt(prefs.getString(DeviceSettingsPreferenceConst.PREF_AUTO_REPLY_INCOMING_CALL_DELAY, "15")) * 1000;
        if (2 != callSpec.command) {
            return;
        }
        if (!this.gbTextToSpeech.isConnected()) {
            Looper mainLooper = Looper.getMainLooper();
            LOG.debug("Incoming call, scheduling auto answer in {} seconds.", Integer.valueOf(delayMillis / 1000));
            new Handler(mainLooper).postDelayed(new Runnable() { // from class: id.icapps.savera.service.AbstractHeadphoneDeviceSupport$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AbstractHeadphoneDeviceSupport.this.m674x630d434c();
                }
            }, delayMillis);
            return;
        }
        String speechText = callSpec.name;
        if (callSpec.name.equals(callSpec.number)) {
            StringBuilder numberSpeller = new StringBuilder();
            for (char c : callSpec.number.toCharArray()) {
                numberSpeller.append(c).append(StringUtils.SPACE);
            }
            speechText = numberSpeller.toString();
        }
        this.gbTextToSpeech.speak(speechText);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onSetCallState$0$id-icapps-savera-service-AbstractHeadphoneDeviceSupport, reason: not valid java name */
    public /* synthetic */ void m674x630d434c() {
        GBDeviceEventCallControl callCmd = new GBDeviceEventCallControl();
        callCmd.event = GBDeviceEventCallControl.Event.ACCEPT;
        evaluateGBDeviceEvent(callCmd);
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onNotification(NotificationSpec notificationSpec) {
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        if (prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SPEAK_NOTIFICATIONS_ALOUD, false) && this.gbTextToSpeech.isConnected()) {
            String notificationSpeller = (notificationSpec.sourceName == null ? "" : notificationSpec.sourceName) + ". " + (notificationSpec.title == null ? "" : notificationSpec.title) + ": " + (notificationSpec.body != null ? notificationSpec.body : "");
            this.gbTextToSpeech.speakNotification(notificationSpeller);
        }
    }

    @Override // id.icapps.savera.service.DeviceSupport
    public boolean connect() {
        int i;
        getDeviceIOThread().start();
        SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
        Context context = getContext();
        UtteranceProgressListener utteranceProgressListener = new UtteranceProgressListener();
        if (prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SPEAK_NOTIFICATIONS_FOCUS_EXCLUSIVE, false)) {
            i = 4;
        } else {
            i = 3;
        }
        this.gbTextToSpeech = new GBTextToSpeech(context, utteranceProgressListener, i);
        return true;
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.AbstractDeviceSupport, id.icapps.savera.devices.EventHandler
    public void onSendConfiguration(String config) {
        int i;
        LOG.warn("ONSENDCONFIGURATION");
        if (DeviceSettingsPreferenceConst.PREF_SPEAK_NOTIFICATIONS_FOCUS_EXCLUSIVE.equals(config)) {
            SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(getDevice().getAddress());
            GBTextToSpeech gBTextToSpeech = this.gbTextToSpeech;
            if (prefs.getBoolean(DeviceSettingsPreferenceConst.PREF_SPEAK_NOTIFICATIONS_FOCUS_EXCLUSIVE, false)) {
                i = 4;
            } else {
                i = 3;
            }
            gBTextToSpeech.setAudioFocus(i);
            return;
        }
        super.onSendConfiguration(config);
    }

    @Override // id.icapps.savera.service.serial.AbstractSerialDeviceSupport, id.icapps.savera.service.DeviceSupport
    public void dispose() {
        this.gbTextToSpeech.shutdown();
        super.dispose();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes14.dex */
    public class UtteranceProgressListener extends android.speech.tts.UtteranceProgressListener {
        private UtteranceProgressListener() {
        }

        @Override // android.speech.tts.UtteranceProgressListener
        public void onStart(String utteranceId) {
        }

        @Override // android.speech.tts.UtteranceProgressListener
        public void onDone(String utteranceId) {
            AbstractHeadphoneDeviceSupport.this.gbTextToSpeech.abandonFocus();
            if (utteranceId.equals(NotificationCompat.CATEGORY_CALL)) {
                SharedPreferences prefs = GBApplication.getDeviceSpecificSharedPrefs(AbstractHeadphoneDeviceSupport.this.getDevice().getAddress());
                int delayMillis = Integer.parseInt(prefs.getString(DeviceSettingsPreferenceConst.PREF_AUTO_REPLY_INCOMING_CALL_DELAY, "15")) * 1000;
                Looper mainLooper = Looper.getMainLooper();
                new Handler(mainLooper).postDelayed(new Runnable() { // from class: id.icapps.savera.service.AbstractHeadphoneDeviceSupport$UtteranceProgressListener$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        AbstractHeadphoneDeviceSupport.UtteranceProgressListener.this.m675x3e54748b();
                    }
                }, delayMillis);
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onDone$0$id-icapps-savera-service-AbstractHeadphoneDeviceSupport$UtteranceProgressListener, reason: not valid java name */
        public /* synthetic */ void m675x3e54748b() {
            GBDeviceEventCallControl callCmd = new GBDeviceEventCallControl();
            callCmd.event = GBDeviceEventCallControl.Event.ACCEPT;
            AbstractHeadphoneDeviceSupport.this.evaluateGBDeviceEvent(callCmd);
        }

        @Override // android.speech.tts.UtteranceProgressListener
        public void onError(String utteranceId) {
            AbstractHeadphoneDeviceSupport.LOG.error("UtteranceProgressListener returned error.");
        }
    }
}

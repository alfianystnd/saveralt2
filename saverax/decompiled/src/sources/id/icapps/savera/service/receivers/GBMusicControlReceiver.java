package id.icapps.savera.service.receivers;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.SystemClock;
import android.view.KeyEvent;
import id.icapps.savera.GBApplication;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.externalevents.NotificationListener;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.Prefs;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes8.dex */
public class GBMusicControlReceiver extends BroadcastReceiver {
    public static final String ACTION_MUSICCONTROL = "id.icapps.savera.musiccontrol";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBMusicControlReceiver.class);

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        int keyCode;
        int event = intent.getIntExtra("event", 0);
        GBDeviceEventMusicControl.Event musicCmd = GBDeviceEventMusicControl.Event.values()[event];
        AudioManager audioManager = (AudioManager) context.getSystemService("audio");
        switch (musicCmd) {
            case NEXT:
                keyCode = 87;
                break;
            case PREVIOUS:
                keyCode = 88;
                break;
            case PLAY:
                keyCode = 126;
                break;
            case PAUSE:
                keyCode = 127;
                break;
            case PLAYPAUSE:
                keyCode = 85;
                break;
            case REWIND:
                keyCode = 89;
                break;
            case FORWARD:
                keyCode = 90;
                break;
            case VOLUMEUP:
                audioManager.adjustStreamVolume(3, 1, 0);
                sendPhoneVolume(audioManager);
                return;
            case VOLUMEDOWN:
                audioManager.adjustStreamVolume(3, -1, 0);
                sendPhoneVolume(audioManager);
                return;
            default:
                LOG.error("Unknown event {}", Integer.valueOf(event));
                return;
        }
        GBPrefs prefs = GBApplication.getPrefs();
        if (!prefs.getBoolean("pref_deprecated_media_control", false)) {
            try {
                MediaSessionManager mediaSessionManager = (MediaSessionManager) context.getSystemService("media_session");
                List<MediaController> controllers = mediaSessionManager.getActiveSessions(new ComponentName(context, (Class<?>) NotificationListener.class));
                if (controllers.isEmpty()) {
                    LOG.warn("No media controller found to handle {}", musicCmd);
                    return;
                }
                MediaController controller = controllers.get(0);
                switch (musicCmd) {
                    case NEXT:
                        controller.getTransportControls().skipToNext();
                        return;
                    case PREVIOUS:
                        controller.getTransportControls().skipToPrevious();
                        return;
                    case PLAY:
                        controller.getTransportControls().play();
                        return;
                    case PAUSE:
                        controller.getTransportControls().pause();
                        return;
                    case PLAYPAUSE:
                        PlaybackState playbackState = controller.getPlaybackState();
                        if (playbackState != null) {
                            switch (playbackState.getState()) {
                                case 0:
                                case 1:
                                case 2:
                                case 4:
                                case 5:
                                    controller.getTransportControls().play();
                                    return;
                                case 3:
                                    controller.getTransportControls().pause();
                                    return;
                                default:
                                    return;
                            }
                        }
                        LOG.warn("Failed to determine playback state, attempting to play");
                        controller.getTransportControls().play();
                        return;
                    case REWIND:
                        controller.getTransportControls().rewind();
                        return;
                    case FORWARD:
                        controller.getTransportControls().fastForward();
                        return;
                    default:
                        return;
                }
            } catch (SecurityException e) {
                LOG.warn("Failed to get media controller - did not grant notification access?", (Throwable) e);
                return;
            } catch (Exception e2) {
                LOG.error("Failed to get media controller", (Throwable) e2);
                return;
            }
        }
        long eventTime = SystemClock.uptimeMillis();
        if (prefs.getBoolean("mb_intents", false)) {
            String audioPlayer = getAudioPlayer(context);
            LOG.debug("Sending key press {} to {}", musicCmd, audioPlayer);
            Intent downIntent = new Intent("android.intent.action.MEDIA_BUTTON", (Uri) null);
            KeyEvent downEvent = new KeyEvent(eventTime, eventTime, 0, keyCode, 0);
            downIntent.putExtra("android.intent.extra.KEY_EVENT", downEvent);
            if (!"default".equals(audioPlayer)) {
                downIntent.setPackage(audioPlayer);
            }
            context.sendOrderedBroadcast(downIntent, null);
            Intent upIntent = new Intent("android.intent.action.MEDIA_BUTTON", (Uri) null);
            KeyEvent upEvent = new KeyEvent(eventTime, eventTime, 1, keyCode, 0);
            upIntent.putExtra("android.intent.extra.KEY_EVENT", upEvent);
            if (!"default".equals(audioPlayer)) {
                upIntent.setPackage(audioPlayer);
            }
            context.sendOrderedBroadcast(upIntent, null);
            return;
        }
        LOG.debug("Sending key press {} generally", musicCmd);
        int i = keyCode;
        KeyEvent downEvent2 = new KeyEvent(eventTime, eventTime, 0, i, 0);
        audioManager.dispatchMediaKeyEvent(downEvent2);
        KeyEvent upEvent2 = new KeyEvent(eventTime, eventTime, 1, i, 0);
        audioManager.dispatchMediaKeyEvent(upEvent2);
    }

    private static void sendPhoneVolume(AudioManager audioManager) {
        int volumeLevel = audioManager.getStreamVolume(3);
        int volumeMax = audioManager.getStreamMaxVolume(3);
        int volumePercentage = (byte) Math.round((volumeLevel / volumeMax) * 100.0f);
        GBApplication.deviceService().onSetPhoneVolume(volumePercentage);
    }

    @Deprecated
    private static String getAudioPlayer(Context context) {
        Prefs prefs = GBApplication.getPrefs();
        String audioPlayer = prefs.getString("audio_player", "default");
        MediaSessionManager mediaSessionManager = (MediaSessionManager) context.getSystemService("media_session");
        try {
            List<MediaController> controllers = mediaSessionManager.getActiveSessions(new ComponentName(context, (Class<?>) NotificationListener.class));
            if (controllers.isEmpty()) {
                LOG.warn("No media controller available");
                return audioPlayer;
            }
            return controllers.get(0).getPackageName();
        } catch (SecurityException e) {
            LOG.warn("No permission to get media sessions - did not grant notification access?", (Throwable) e);
            return audioPlayer;
        } catch (Exception e2) {
            LOG.error("Failed to get media controller", (Throwable) e2);
            return audioPlayer;
        }
    }
}

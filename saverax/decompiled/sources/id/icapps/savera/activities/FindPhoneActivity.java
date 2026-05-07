package id.icapps.savera.activities;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.AssetFileDescriptor;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.widget.Button;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.GBPrefs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class FindPhoneActivity extends AbstractGBActivity {
    public static final String ACTION_FOUND = "id.icapps.savera.findphone.action.reply";
    public static final String ACTION_RING = "id.icapps.savera.findphone.action.ring";
    public static final String ACTION_VIBRATE = "id.icapps.savera.findphone.action.vibrate";
    public static final String EXTRA_RING = "extra_ring";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) FindPhoneActivity.class);
    AudioManager mAudioManager;
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.FindPhoneActivity.1
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            if (action != null) {
                FindPhoneActivity.LOG.info("Got action: {}", action);
                switch (action.hashCode()) {
                    case -791745892:
                        if (action.equals(FindPhoneActivity.ACTION_RING)) {
                            c = 2;
                            break;
                        }
                        c = 65535;
                        break;
                    case 302910851:
                        if (action.equals(FindPhoneActivity.ACTION_VIBRATE)) {
                            c = 1;
                            break;
                        }
                        c = 65535;
                        break;
                    case 1225564158:
                        if (action.equals(FindPhoneActivity.ACTION_FOUND)) {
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
                        FindPhoneActivity.this.finish();
                        return;
                    case 1:
                        FindPhoneActivity.this.stopSound();
                        return;
                    case 2:
                        FindPhoneActivity.this.playRingtone();
                        return;
                    default:
                        return;
                }
            }
        }
    };
    Vibrator mVibrator;

    /* renamed from: mp */
    MediaPlayer f389mp;
    int userVolume;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_find_phone);
        boolean ring = getIntent().getBooleanExtra(EXTRA_RING, true);
        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_FOUND);
        filter.addAction(ACTION_VIBRATE);
        filter.addAction(ACTION_RING);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.mReceiver, filter);
        ContextCompat.registerReceiver(this, this.mReceiver, filter, 4);
        Button foundButton = (Button) findViewById(C1661R.id.foundbutton);
        foundButton.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.FindPhoneActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                FindPhoneActivity.this.finish();
            }
        });
        C2505GB.removeNotification(6, this);
        vibrate();
        if (ring) {
            playRingtone();
        }
        GBApplication.deviceService().onFindPhone(true);
    }

    private void vibrate() {
        this.mVibrator = (Vibrator) getSystemService("vibrator");
        long[] vibrationPattern = {1000, 1000};
        if (Build.VERSION.SDK_INT >= 26) {
            VibrationEffect vibrationEffect = VibrationEffect.createWaveform(vibrationPattern, 0);
            this.mVibrator.vibrate(vibrationEffect);
        } else {
            this.mVibrator.vibrate(vibrationPattern, 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void playRingtone() {
        this.mAudioManager = (AudioManager) getSystemService("audio");
        if (this.mAudioManager != null) {
            this.userVolume = this.mAudioManager.getStreamVolume(4);
        }
        if (this.f389mp != null && this.f389mp.isPlaying()) {
            LOG.warn("Already playing");
            return;
        }
        if (this.f389mp == null) {
            this.f389mp = new MediaPlayer();
        }
        if (!playConfiguredRingtone()) {
            playFallbackRingtone();
        }
        if (this.mAudioManager != null) {
            this.userVolume = this.mAudioManager.getStreamVolume(4);
            this.mAudioManager.setStreamVolume(4, this.mAudioManager.getStreamMaxVolume(4), 4);
        }
    }

    private void stopVibration() {
        this.mVibrator.cancel();
    }

    private boolean playConfiguredRingtone() {
        try {
            Uri ringtoneUri = Uri.parse(GBApplication.getPrefs().getString(GBPrefs.PING_TONE, RingtoneManager.getDefaultUri(1).toString()));
            this.f389mp.setDataSource(this, ringtoneUri);
            this.f389mp.setAudioStreamType(4);
            this.f389mp.setLooping(true);
            this.f389mp.prepare();
            this.f389mp.start();
            return true;
        } catch (Exception e) {
            LOG.warn("Failed to play configured ringtone", (Throwable) e);
            return false;
        }
    }

    private void playFallbackRingtone() {
        try {
            AssetFileDescriptor afd = getBaseContext().getResources().openRawResourceFd(C1661R.raw.ping_tone);
            if (afd == null) {
                LOG.error("Failed to load fallback ringtone");
                return;
            }
            this.f389mp.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            this.f389mp.setAudioStreamType(4);
            this.f389mp.setLooping(true);
            this.f389mp.prepare();
            this.f389mp.start();
        } catch (Exception e) {
            LOG.warn("Failed to play fallback ringtone", (Throwable) e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopSound() {
        if (this.mAudioManager != null) {
            this.mAudioManager.setStreamVolume(4, this.userVolume, 4);
        }
        if (this.f389mp != null) {
            this.f389mp.stop();
            this.f389mp.reset();
            this.f389mp.release();
            this.f389mp = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        stopVibration();
        stopSound();
        GBApplication.deviceService().onFindPhone(false);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mReceiver);
        unregisterReceiver(this.mReceiver);
    }
}

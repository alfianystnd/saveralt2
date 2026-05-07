package id.icapps.savera.util;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import androidx.core.app.NotificationCompat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class GBTextToSpeech {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GBTextToSpeech.class);
    private int audioFocus;
    private final AudioManager audioManager;
    private final Context context;
    private boolean isConnected = false;
    private TextToSpeech textToSpeech;

    public GBTextToSpeech(Context context, UtteranceProgressListener callback, int audioFocus) {
        this.context = context;
        initializeTTS(callback);
        this.audioManager = (AudioManager) context.getSystemService("audio");
        this.audioFocus = audioFocus;
    }

    public void setAudioFocus(int audioFocus) {
        this.audioFocus = audioFocus;
    }

    public boolean isConnected() {
        return this.isConnected;
    }

    private void initializeTTS(final UtteranceProgressListener callback) {
        this.textToSpeech = new TextToSpeech(this.context, new TextToSpeech.OnInitListener() { // from class: id.icapps.savera.util.GBTextToSpeech$$ExternalSyntheticLambda0
            @Override // android.speech.tts.TextToSpeech.OnInitListener
            public final void onInit(int i) {
                GBTextToSpeech.this.m1176lambda$initializeTTS$0$idicappssaverautilGBTextToSpeech(callback, i);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$initializeTTS$0$id-icapps-savera-util-GBTextToSpeech, reason: not valid java name */
    public /* synthetic */ void m1176lambda$initializeTTS$0$idicappssaverautilGBTextToSpeech(UtteranceProgressListener callback, int status) {
        if (status == 0) {
            if (this.textToSpeech.getVoice() == null) {
                LOG.error("TTS returned error: No voice available.");
                return;
            } else {
                this.isConnected = true;
                this.textToSpeech.setOnUtteranceProgressListener(callback);
                return;
            }
        }
        LOG.error("TTS returned error: Initialization failed.");
    }

    public void speak(String text) {
        Bundle params = new Bundle();
        params.putInt("streamType", 2);
        this.textToSpeech.speak(text, 0, params, NotificationCompat.CATEGORY_CALL);
    }

    public void speakNotification(String text) {
        int result = this.audioManager.requestAudioFocus(null, 3, this.audioFocus);
        if (1 != result) {
            LOG.warn("AudioManager did not grant us the requested focus");
        }
        Bundle params = new Bundle();
        params.putInt("streamType", 3);
        this.textToSpeech.speak(text, 0, params, "notification");
    }

    public void shutdown() {
        if (this.textToSpeech != null) {
            this.textToSpeech.stop();
            this.textToSpeech.shutdown();
        }
    }

    public void abandonFocus() {
        this.audioManager.abandonAudioFocus(null);
    }
}

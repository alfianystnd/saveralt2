package id.icapps.savera.util;

import android.content.ComponentName;
import android.content.Context;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.support.v4.media.MediaMetadataCompat;
import id.icapps.savera.externalevents.NotificationListener;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes3.dex */
public class MediaManager {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MediaManager.class);
    private MusicSpec bufferMusicSpec = null;
    private MusicStateSpec bufferMusicStateSpec = null;
    private final Context context;

    public MediaManager(Context context) {
        this.context = context;
    }

    public MusicSpec getBufferMusicSpec() {
        return this.bufferMusicSpec;
    }

    public MusicStateSpec getBufferMusicStateSpec() {
        return this.bufferMusicStateSpec;
    }

    public boolean onSetMusicState(MusicStateSpec stateSpec) {
        if (stateSpec != null && !stateSpec.equals(this.bufferMusicStateSpec)) {
            this.bufferMusicStateSpec = stateSpec;
            return true;
        }
        return false;
    }

    public boolean onSetMusicInfo(MusicSpec musicSpec) {
        if (musicSpec == null || musicSpec.equals(this.bufferMusicSpec)) {
            return false;
        }
        this.bufferMusicSpec = musicSpec;
        if (this.bufferMusicStateSpec != null) {
            this.bufferMusicStateSpec.state = (byte) 0;
            this.bufferMusicStateSpec.position = 0;
            return true;
        }
        return true;
    }

    public void refresh() {
        LOG.info("Refreshing media state");
        MediaSessionManager mediaSessionManager = (MediaSessionManager) this.context.getSystemService("media_session");
        try {
            List<MediaController> controllers = mediaSessionManager.getActiveSessions(new ComponentName(this.context, (Class<?>) NotificationListener.class));
            if (controllers.isEmpty()) {
                LOG.debug("No media controller available");
                return;
            }
            MediaController controller = controllers.get(0);
            this.bufferMusicSpec = extractMusicSpec(controller.getMetadata());
            this.bufferMusicStateSpec = extractMusicStateSpec(controller.getPlaybackState());
        } catch (SecurityException e) {
            LOG.warn("No permission to get media sessions - did not grant notification access?", (Throwable) e);
        } catch (Exception e2) {
            LOG.error("Failed to get media info", (Throwable) e2);
        }
    }

    public static MusicSpec extractMusicSpec(MediaMetadata d) {
        if (d == null) {
            return null;
        }
        MusicSpec musicSpec = new MusicSpec();
        try {
            if (d.containsKey(MediaMetadataCompat.METADATA_KEY_ARTIST)) {
                musicSpec.artist = d.getString(MediaMetadataCompat.METADATA_KEY_ARTIST);
            }
            if (d.containsKey(MediaMetadataCompat.METADATA_KEY_ALBUM)) {
                musicSpec.album = d.getString(MediaMetadataCompat.METADATA_KEY_ALBUM);
            }
            if (d.containsKey(MediaMetadataCompat.METADATA_KEY_TITLE)) {
                musicSpec.track = d.getString(MediaMetadataCompat.METADATA_KEY_TITLE);
            }
            if (d.containsKey(MediaMetadataCompat.METADATA_KEY_DURATION)) {
                musicSpec.duration = ((int) d.getLong(MediaMetadataCompat.METADATA_KEY_DURATION)) / 1000;
            }
            if (d.containsKey(MediaMetadataCompat.METADATA_KEY_NUM_TRACKS)) {
                musicSpec.trackCount = (int) d.getLong(MediaMetadataCompat.METADATA_KEY_NUM_TRACKS);
            }
            if (d.containsKey(MediaMetadataCompat.METADATA_KEY_TRACK_NUMBER)) {
                musicSpec.trackNr = (int) d.getLong(MediaMetadataCompat.METADATA_KEY_TRACK_NUMBER);
            }
        } catch (Exception e) {
            LOG.error("Failed to extract music spec", (Throwable) e);
        }
        return musicSpec;
    }

    public static MusicStateSpec extractMusicStateSpec(PlaybackState s) {
        if (s == null) {
            return null;
        }
        MusicStateSpec stateSpec = new MusicStateSpec();
        try {
            stateSpec.position = (int) (s.getPosition() / 1000);
            stateSpec.playRate = Math.round(s.getPlaybackSpeed() * 100.0f);
            stateSpec.repeat = (byte) -1;
            stateSpec.shuffle = (byte) -1;
            switch (s.getState()) {
                case 1:
                    stateSpec.state = (byte) 2;
                    break;
                case 2:
                    stateSpec.state = (byte) 1;
                    break;
                case 3:
                    stateSpec.state = (byte) 0;
                    break;
                default:
                    stateSpec.state = (byte) -1;
                    break;
            }
        } catch (Exception e) {
            LOG.error("Failed to extract music state spec", (Throwable) e);
        }
        return stateSpec;
    }

    public int getPhoneVolume() {
        return getPhoneVolume(this.context);
    }

    public static int getPhoneVolume(Context context) {
        AudioManager audioManager = (AudioManager) context.getSystemService("audio");
        int volumeLevel = audioManager.getStreamVolume(3);
        int volumeMax = audioManager.getStreamMaxVolume(3);
        return Math.round((volumeLevel / volumeMax) * 100.0f);
    }
}

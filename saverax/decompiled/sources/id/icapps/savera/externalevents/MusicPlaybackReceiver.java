package id.icapps.savera.externalevents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import cyanogenmod.providers.ThemesContract;
import id.icapps.savera.GBApplication;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class MusicPlaybackReceiver extends BroadcastReceiver {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) MusicPlaybackReceiver.class);
    private static MusicSpec lastMusicSpec = new MusicSpec();
    private static MusicStateSpec lastStateSpec = new MusicStateSpec();

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        MusicSpec musicSpec = new MusicSpec(lastMusicSpec);
        MusicStateSpec musicStateSpec = new MusicStateSpec(lastStateSpec);
        Bundle extras = intent.getExtras();
        if (extras == null) {
            LOG.warn("Not processing incoming null bundle.");
            return;
        }
        for (String str : extras.keySet()) {
            Object obj = extras.get(str);
            if ((obj instanceof String) && "artist".equals(str)) {
                musicSpec.artist = (String) obj;
            } else if ((obj instanceof String) && "album".equals(str)) {
                musicSpec.album = (String) obj;
            } else if ((obj instanceof String) && "track".equals(str)) {
                musicSpec.track = (String) obj;
            } else if ((obj instanceof String) && ThemesContract.ThemesColumns.TITLE.equals(str) && musicSpec.track == null) {
                musicSpec.track = (String) obj;
            } else if ((obj instanceof Integer) && "duration".equals(str)) {
                musicSpec.duration = ((Integer) obj).intValue() / 1000;
            } else if ((obj instanceof Long) && "duration".equals(str)) {
                musicSpec.duration = ((Long) obj).intValue() / 1000;
            } else if ((obj instanceof Integer) && "position".equals(str)) {
                musicStateSpec.position = ((Integer) obj).intValue() / 1000;
            } else if ((obj instanceof Long) && "position".equals(str)) {
                musicStateSpec.position = ((Long) obj).intValue() / 1000;
            } else if ((obj instanceof Boolean) && "playing".equals(str)) {
                musicStateSpec.state = (byte) (!((Boolean) obj).booleanValue() ? 1 : 0);
                musicStateSpec.playRate = (byte) (((Boolean) obj).booleanValue() ? 100 : 0);
            } else if ((obj instanceof String) && "duration".equals(str)) {
                musicSpec.duration = Integer.parseInt((String) obj) / 1000;
            } else if ((obj instanceof String) && "trackno".equals(str)) {
                musicSpec.trackNr = Integer.parseInt((String) obj);
            } else if ((obj instanceof String) && "totaltrack".equals(str)) {
                musicSpec.trackCount = Integer.parseInt((String) obj);
            } else if ((obj instanceof Integer) && "pos".equals(str)) {
                musicStateSpec.position = ((Integer) obj).intValue();
            } else if ((obj instanceof Integer) && "repeat".equals(str)) {
                if (((Integer) obj).intValue() > 0) {
                    musicStateSpec.repeat = (byte) 1;
                } else {
                    musicStateSpec.repeat = (byte) 0;
                }
            } else if ((obj instanceof Integer) && "shuffle".equals(str)) {
                if (((Integer) obj).intValue() > 0) {
                    musicStateSpec.shuffle = (byte) 1;
                } else {
                    musicStateSpec.shuffle = (byte) 0;
                }
            }
        }
        if (!lastMusicSpec.equals(musicSpec)) {
            lastMusicSpec = musicSpec;
            LOG.info("Update Music Info: " + musicSpec.artist + " / " + musicSpec.album + " / " + musicSpec.track);
            GBApplication.deviceService().onSetMusicInfo(musicSpec);
        } else {
            LOG.info("Got metadata changed intent, but nothing changed, ignoring.");
        }
        if (!lastStateSpec.equals(musicStateSpec)) {
            lastStateSpec = musicStateSpec;
            LOG.info("Update Music State: state=" + ((int) musicStateSpec.state) + ", position= " + musicStateSpec.position);
            GBApplication.deviceService().onSetMusicState(musicStateSpec);
            return;
        }
        LOG.info("Got state changed intent, but not enough has changed, ignoring.");
    }
}

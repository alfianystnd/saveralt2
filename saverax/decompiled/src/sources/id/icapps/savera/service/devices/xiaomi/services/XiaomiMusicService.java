package id.icapps.savera.service.devices.xiaomi.services;

import android.content.Context;
import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.proto.xiaomi.XiaomiProto;
import id.icapps.savera.service.devices.xiaomi.XiaomiSupport;
import id.icapps.savera.util.MediaManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class XiaomiMusicService extends AbstractXiaomiService {
    private static final byte BUTTON_NEXT = 4;
    private static final byte BUTTON_PAUSE = 1;
    private static final byte BUTTON_PLAY = 0;
    private static final byte BUTTON_PREVIOUS = 3;
    private static final byte BUTTON_VOLUME = 5;
    private static final int CMD_MUSIC_BUTTON = 2;
    private static final int CMD_MUSIC_GET = 0;
    private static final int CMD_MUSIC_SEND = 1;
    public static final int COMMAND_TYPE = 18;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) XiaomiMusicService.class);
    private static final byte STATE_NOTHING = 0;
    private static final byte STATE_PAUSED = 2;
    private static final byte STATE_PLAYING = 1;
    protected MediaManager mediaManager;

    public XiaomiMusicService(XiaomiSupport support) {
        super(support);
        this.mediaManager = null;
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void setContext(Context context) {
        super.setContext(context);
        this.mediaManager = new MediaManager(context);
    }

    @Override // id.icapps.savera.service.devices.xiaomi.services.AbstractXiaomiService
    public void handleCommand(XiaomiProto.Command cmd) {
        XiaomiProto.Music music = cmd.getMusic();
        switch (cmd.getSubtype()) {
            case 0:
                LOG.debug("Got music request from watch");
                this.mediaManager.refresh();
                sendMusicStateToDevice();
                return;
            case 1:
            default:
                LOG.warn("Unknown music command {}", Integer.valueOf(cmd.getSubtype()));
                return;
            case 2:
                LOG.debug("Got music button from watch: {}", Integer.valueOf(music.getMediaKey().getKey()));
                GBDeviceEventMusicControl deviceEventMusicControl = new GBDeviceEventMusicControl();
                switch (music.getMediaKey().getKey()) {
                    case 0:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PLAY;
                        break;
                    case 1:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PAUSE;
                        break;
                    case 2:
                    default:
                        LOG.warn("Unexpected media button key {}", Integer.valueOf(music.getMediaKey().getKey()));
                        return;
                    case 3:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                        break;
                    case 4:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.NEXT;
                        break;
                    case 5:
                        int requestedVolume = music.getMediaKey().getVolume();
                        int currentVolume = MediaManager.getPhoneVolume(getSupport().getContext());
                        if (requestedVolume > currentVolume) {
                            deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEUP;
                            break;
                        } else {
                            deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                            break;
                        }
                }
                getSupport().evaluateGBDeviceEvent(deviceEventMusicControl);
                return;
        }
    }

    public void onSetMusicState(MusicStateSpec stateSpec) {
        if (this.mediaManager.onSetMusicState(stateSpec)) {
            sendMusicStateToDevice();
        }
    }

    public void onSetPhoneVolume(float ignoredVolume) {
        sendMusicStateToDevice();
    }

    public void onSetMusicInfo(MusicSpec musicSpec) {
        if (this.mediaManager.onSetMusicInfo(musicSpec)) {
            sendMusicStateToDevice();
        }
    }

    private void sendMusicStateToDevice() {
        MusicSpec musicSpec = this.mediaManager.getBufferMusicSpec();
        MusicStateSpec musicStateSpec = this.mediaManager.getBufferMusicStateSpec();
        XiaomiProto.MusicInfo.Builder musicInfo = XiaomiProto.MusicInfo.newBuilder().setVolume(this.mediaManager.getPhoneVolume());
        if (musicSpec == null || musicStateSpec == null) {
            musicInfo.setState(0);
        } else {
            if (musicStateSpec.state == 0) {
                musicInfo.setState(1);
            } else {
                musicInfo.setState(2);
            }
            musicInfo.setVolume(this.mediaManager.getPhoneVolume()).setTrack(musicSpec.track != null ? musicSpec.track : "").setArtist(musicSpec.artist != null ? musicSpec.artist : "").setPosition(musicStateSpec.position).setDuration(musicSpec.duration);
        }
        XiaomiProto.Music music = XiaomiProto.Music.newBuilder().setMusicInfo(musicInfo.build()).build();
        getSupport().sendCommand("send music", XiaomiProto.Command.newBuilder().setType(18).setSubtype(1).setMusic(music).build());
    }
}

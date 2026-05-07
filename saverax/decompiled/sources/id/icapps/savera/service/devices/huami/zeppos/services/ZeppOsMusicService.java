package id.icapps.savera.service.devices.huami.zeppos.services;

import id.icapps.savera.deviceevents.GBDeviceEventMusicControl;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.service.devices.huami.HuamiSupport;
import id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService;
import id.icapps.savera.service.devices.huami.zeppos.ZeppOsSupport;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes9.dex */
public class ZeppOsMusicService extends AbstractZeppOsService {
    private static final byte BUTTON_NEXT = 3;
    private static final byte BUTTON_PAUSE = 1;
    private static final byte BUTTON_PLAY = 0;
    private static final byte BUTTON_PREVIOUS = 4;
    private static final byte BUTTON_VOLUME_DOWN = 6;
    private static final byte BUTTON_VOLUME_UP = 5;
    private static final byte CMD_APP_STATE = 4;
    private static final byte CMD_BUTTON_PRESS = 5;
    private static final byte CMD_MEDIA_INFO = 3;
    private static final short ENDPOINT = 27;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ZeppOsMusicService.class);
    private static final byte MUSIC_APP_CLOSE = 2;
    private static final byte MUSIC_APP_OPEN = 1;

    public ZeppOsMusicService(ZeppOsSupport support) {
        super(support, false);
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public short getEndpoint() {
        return (short) 27;
    }

    @Override // id.icapps.savera.service.devices.huami.zeppos.AbstractZeppOsService
    public void handlePayload(byte[] payload) {
        switch (payload[0]) {
            case 4:
                switch (payload[1]) {
                    case 1:
                        onMusicAppOpen();
                        return;
                    case 2:
                        onMusicAppClosed();
                        return;
                    default:
                        LOG.warn("Unexpected music app state {}", String.format("0x%02x", Byte.valueOf(payload[1])));
                        return;
                }
            case 5:
                LOG.info("Got music button press");
                GBDeviceEventMusicControl deviceEventMusicControl = new GBDeviceEventMusicControl();
                switch (payload[1]) {
                    case 0:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PLAY;
                        break;
                    case 1:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PAUSE;
                        break;
                    case 2:
                    default:
                        LOG.warn("Unexpected music button {}", String.format("0x%02x", Byte.valueOf(payload[1])));
                        return;
                    case 3:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.NEXT;
                        break;
                    case 4:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.PREVIOUS;
                        break;
                    case 5:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEUP;
                        break;
                    case 6:
                        deviceEventMusicControl.event = GBDeviceEventMusicControl.Event.VOLUMEDOWN;
                        break;
                }
                evaluateGBDeviceEvent(deviceEventMusicControl);
                return;
            default:
                LOG.warn("Unexpected music byte {}", String.format("0x%02x", Byte.valueOf(payload[0])));
                return;
        }
    }

    private void onMusicAppOpen() {
        getSupport().onMusicAppOpen();
    }

    private void onMusicAppClosed() {
        getSupport().onMusicAppClosed();
    }

    public void sendMusicState(MusicSpec musicSpec, MusicStateSpec musicStateSpec) {
        LOG.info("Sending music: {}, {}", musicSpec, musicStateSpec);
        byte[] cmd = ArrayUtils.addAll(new byte[]{3}, HuamiSupport.encodeMusicState(getContext(), musicSpec, musicStateSpec, false));
        write("send music state", cmd);
    }

    public void sendVolume(float volume) {
        LOG.info("Sending volume: {}", Float.valueOf(volume));
        byte[] cmd = ArrayUtils.addAll(new byte[]{3}, HuamiSupport.encodeMusicState(getContext(), null, null, true));
        write("send volume", cmd);
    }
}

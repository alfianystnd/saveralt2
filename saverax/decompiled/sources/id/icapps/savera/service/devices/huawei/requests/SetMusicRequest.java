package id.icapps.savera.service.devices.huawei.requests;

import android.media.AudioManager;
import id.icapps.savera.devices.huawei.HuaweiPacket;
import id.icapps.savera.devices.huawei.packets.MusicControl;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.service.devices.huawei.HuaweiSupportProvider;
import id.icapps.savera.service.devices.huawei.requests.Request;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class SetMusicRequest extends Request {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SetMusicRequest.class);
    private final MusicSpec musicSpec;
    private final MusicStateSpec musicStateSpec;

    public SetMusicRequest(HuaweiSupportProvider support, MusicStateSpec musicStateSpec, MusicSpec musicSpec) {
        super(support);
        this.serviceId = (byte) 37;
        this.commandId = (byte) 2;
        this.musicStateSpec = musicStateSpec;
        this.musicSpec = musicSpec;
    }

    private byte convertMusicState(int in) {
        switch (in) {
            case 0:
                return (byte) 3;
            case 1:
                return (byte) 2;
            case 2:
                return (byte) 1;
            default:
                return (byte) 0;
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected List<byte[]> createRequest() throws Request.RequestCreationException {
        String artistName = "";
        String songName = "";
        byte playState = convertMusicState(-1);
        if (this.musicSpec != null) {
            artistName = this.musicSpec.artist;
            songName = this.musicSpec.track;
        }
        if (this.musicStateSpec != null) {
            playState = convertMusicState(this.musicStateSpec.state);
        }
        AudioManager audioManager = (AudioManager) this.supportProvider.getContext().getSystemService("audio");
        byte maxVolume = (byte) audioManager.getStreamMaxVolume(3);
        byte currentVolume = (byte) audioManager.getStreamVolume(3);
        try {
            return new MusicControl.MusicInfo.Request(this.paramsProvider, artistName, songName, playState, maxVolume, currentVolume).serialize();
        } catch (HuaweiPacket.CryptoException e) {
            throw new Request.RequestCreationException(e);
        }
    }

    @Override // id.icapps.savera.service.devices.huawei.requests.Request
    protected void processResponse() {
        if (this.receivedPacket instanceof MusicControl.MusicInfo.Response) {
            if (((MusicControl.MusicInfo.Response) this.receivedPacket).f525ok) {
                LOG.debug("Music information acknowledged by band");
                return;
            } else {
                LOG.warn(((MusicControl.MusicInfo.Response) this.receivedPacket).error);
                return;
            }
        }
        LOG.error("MusicInfo response is not of type MusicInfo response");
    }
}

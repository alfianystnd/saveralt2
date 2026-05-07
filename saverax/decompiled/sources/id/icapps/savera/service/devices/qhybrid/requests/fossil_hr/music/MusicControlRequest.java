package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.music;

import id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest;
import java.util.UUID;

/* loaded from: classes6.dex */
public class MusicControlRequest extends FossilRequest {
    private MUSIC_PHONE_REQUEST request;

    public MusicControlRequest(MUSIC_PHONE_REQUEST request) {
        this.request = request;
        this.data = new byte[]{2, 5, this.request.getCommandByte(), 0};
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest
    public boolean isFinished() {
        return true;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.Request
    public byte[] getStartSequence() {
        return null;
    }

    @Override // id.icapps.savera.service.devices.qhybrid.requests.fossil.FossilRequest, id.icapps.savera.service.devices.qhybrid.requests.Request
    public UUID getRequestUUID() {
        return UUID.fromString("3dda0006-957f-7d4a-34a6-74696673696d");
    }

    /* loaded from: classes6.dex */
    public enum MUSIC_WATCH_REQUEST {
        MUSIC_REQUEST_PLAY_PAUSE((byte) 2),
        MUSIC_REQUEST_NEXT((byte) 3),
        MUSIC_REQUEST_PREVIOUS((byte) 4),
        MUSIC_REQUEST_LOUDER((byte) 5),
        MUSIC_REQUEST_QUITER((byte) 6);

        private byte commandByte;

        MUSIC_WATCH_REQUEST(byte commandByte) {
            this.commandByte = commandByte;
        }

        public static MUSIC_WATCH_REQUEST fromCommandByte(byte commandByte) {
            for (MUSIC_WATCH_REQUEST request : values()) {
                if (request.commandByte == commandByte) {
                    return request;
                }
            }
            return null;
        }
    }

    /* loaded from: classes6.dex */
    public enum MUSIC_PHONE_REQUEST {
        MUSIC_REQUEST_SET_PLAYING((byte) 0),
        MUSIC_REQUEST_SET_PAUSED((byte) 1),
        MUSIC_REQUEST_PLAY_PAUSE((byte) 2),
        MUSIC_REQUEST_NEXT((byte) 3),
        MUSIC_REQUEST_PREVIOUS((byte) 4),
        MUSIC_REQUEST_LOUDER((byte) 5),
        MUSIC_REQUEST_QUITER((byte) 6);

        private byte commandByte;

        public byte getCommandByte() {
            return this.commandByte;
        }

        MUSIC_PHONE_REQUEST(byte commandByte) {
            this.commandByte = commandByte;
        }
    }
}

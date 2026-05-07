package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.music;

import id.icapps.savera.service.devices.qhybrid.adapter.fossil.FossilWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRequest;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/* loaded from: classes6.dex */
public class MusicInfoSetRequest extends FilePutRequest {
    public MusicInfoSetRequest(String artist, String album, String title, FossilWatchAdapter adapter) {
        super(FileHandle.MUSIC_INFO, createFile(artist, album, title), adapter);
    }

    private static byte[] createFile(String artist, String album, String title) {
        int titleLength = title.getBytes().length + 1;
        int albumLength = album.getBytes().length + 1;
        int artistLength = artist.getBytes().length + 1;
        int length = artistLength + albumLength + titleLength + 8;
        ByteBuffer buffer = ByteBuffer.allocate(length);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putShort((short) length);
        buffer.put((byte) 1);
        buffer.put((byte) titleLength);
        buffer.put((byte) artistLength);
        buffer.put((byte) albumLength);
        buffer.put((byte) 12);
        buffer.put((byte) 0);
        buffer.put(title.getBytes()).put((byte) 0);
        buffer.put(artist.getBytes()).put((byte) 0);
        buffer.put(album.getBytes()).put((byte) 0);
        return buffer.array();
    }
}

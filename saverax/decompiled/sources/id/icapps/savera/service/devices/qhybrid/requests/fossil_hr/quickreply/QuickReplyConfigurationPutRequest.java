package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.quickreply;

import id.icapps.savera.devices.xwatch.XWatchService;
import id.icapps.savera.service.devices.qhybrid.adapter.fossil_hr.FossilHRWatchAdapter;
import id.icapps.savera.service.devices.qhybrid.file.FileHandle;
import id.icapps.savera.service.devices.qhybrid.requests.fossil.file.FilePutRequest;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/* loaded from: classes16.dex */
public class QuickReplyConfigurationPutRequest extends FilePutRequest {
    public QuickReplyConfigurationPutRequest(String[] replies, FossilHRWatchAdapter adapter) {
        super(FileHandle.REPLY_MESSAGES, createFile(replies), adapter);
    }

    private static byte[] createFile(String[] replies) {
        String[] processedReplies = new String[replies.length];
        int fileLength = 0;
        byte[] mysteryHeader = {2, 11, XWatchService.COMMAND_ACTIVITY_TOTALS, 0, 3, 25, 0, 0, 0};
        Charset charsetUTF8 = StandardCharsets.UTF_8;
        String iconName = StringUtils.terminateNull("icMessage.icon");
        byte[] iconNameBytes = iconName.getBytes(charsetUTF8);
        for (int index = 0; index < replies.length; index++) {
            String reply = replies[index];
            if (reply.length() > 50) {
                reply = reply.substring(0, 50);
            }
            processedReplies[index] = StringUtils.terminateNull(reply);
            fileLength += processedReplies[index].getBytes(charsetUTF8).length + 8 + iconNameBytes.length;
        }
        int index2 = mysteryHeader.length;
        ByteBuffer mainBuffer = ByteBuffer.allocate(index2 + 4 + fileLength);
        mainBuffer.order(ByteOrder.LITTLE_ENDIAN);
        mainBuffer.put(mysteryHeader);
        mainBuffer.putInt(fileLength);
        for (int index3 = 0; index3 < processedReplies.length; index3++) {
            byte[] msgBytes = processedReplies[index3].getBytes(charsetUTF8);
            mainBuffer.putShort((short) (msgBytes.length + 8 + iconNameBytes.length));
            mainBuffer.put((byte) 8);
            mainBuffer.put((byte) index3);
            mainBuffer.putShort((short) msgBytes.length);
            mainBuffer.putShort((short) iconNameBytes.length);
            mainBuffer.put(msgBytes);
            mainBuffer.put(iconNameBytes);
        }
        return mainBuffer.array();
    }
}

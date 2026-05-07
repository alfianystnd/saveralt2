package id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification;

import id.icapps.savera.devices.miband.MiBandService;
import id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.LedColor;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.NotificationFlags;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.NotificationKind;
import id.icapps.savera.service.devices.sony.wena3.protocol.packets.notification.defines.VibrationOptions;
import id.icapps.savera.service.devices.sony.wena3.protocol.util.TimeUtil;
import id.icapps.savera.util.StringUtils;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/* loaded from: classes6.dex */
public class NotificationArrival implements Wena3Packetable {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    public final String actionLabel;
    public final Date dateTime;
    public final NotificationFlags flags;

    /* renamed from: id, reason: collision with root package name */
    public final int f215id;
    public final NotificationKind kind;
    public final LedColor ledColor;
    public final String message;
    public final String title;
    public final VibrationOptions vibration;

    public NotificationArrival(NotificationKind kind, int id2, String title, String message, String actionLabel, Date dateTime, VibrationOptions vibration, LedColor ledColor, NotificationFlags flags) {
        this.kind = kind;
        this.f215id = id2;
        this.title = title;
        this.message = message;
        this.actionLabel = actionLabel;
        this.dateTime = dateTime;
        this.vibration = vibration;
        this.ledColor = ledColor;
        this.flags = flags;
    }

    @Override // id.icapps.savera.service.devices.sony.wena3.protocol.Wena3Packetable
    public byte[] toByteArray() {
        if (this.vibration.count > 255) {
            throw new AssertionError();
        }
        byte vibraFlags = 0;
        byte vibraCount = (byte) this.vibration.count;
        if (this.vibration.continuous) {
            vibraFlags = 3;
            vibraCount = 0;
        } else if (vibraCount > 4) {
            vibraCount = 4;
        } else if (vibraCount < 0) {
            vibraCount = 1;
        }
        byte[] encodedTitle = StringUtils.truncate(this.title.trim(), 31).getBytes(StandardCharsets.UTF_8);
        byte[] encodedMessage = StringUtils.truncate(this.message.trim(), MiBandService.NOTIFY_PAIR_CANCEL).getBytes(StandardCharsets.UTF_8);
        byte[] encodedAction = StringUtils.truncate(this.actionLabel.trim(), 15).getBytes(StandardCharsets.UTF_8);
        ByteBuffer buf = ByteBuffer.allocate(encodedTitle.length + 18 + encodedMessage.length + encodedAction.length).order(ByteOrder.LITTLE_ENDIAN);
        buf.put((byte) 0).put((byte) this.ledColor.ordinal()).put(vibraFlags).put((byte) this.vibration.kind.ordinal()).put(vibraCount).put((byte) encodedTitle.length).put((byte) encodedMessage.length).put((byte) this.flags.value).put((byte) this.kind.ordinal()).put((byte) encodedAction.length).putInt(this.f215id).putInt(TimeUtil.dateToWenaTime(this.dateTime)).put(encodedTitle).put(encodedMessage).put(encodedAction);
        return buf.array();
    }
}

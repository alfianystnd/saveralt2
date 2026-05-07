package id.icapps.savera.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes15.dex */
public class NotificationSpec {
    private static final AtomicInteger c = new AtomicInteger((int) (System.currentTimeMillis() / 1000));
    public ArrayList<Action> attachedActions;
    public String body;
    public String[] cannedReplies;
    public int dndSuppressed;
    public int flags;
    public int iconId;

    /* renamed from: id, reason: collision with root package name */
    private int f195id;
    public String key;
    public byte pebbleColor;
    public String phoneNumber;
    public String sender;
    public String sourceAppId;
    public String sourceName;
    public String subject;
    public String title;
    public NotificationType type;
    public long when;

    /* loaded from: classes15.dex */
    public static class Action implements Serializable {
        public static final int TYPE_SYNTECTIC_DISMISS = 3;
        public static final int TYPE_SYNTECTIC_DISMISS_ALL = 4;
        public static final int TYPE_SYNTECTIC_MUTE = 5;
        public static final int TYPE_SYNTECTIC_OPEN = 6;
        public static final int TYPE_SYNTECTIC_REPLY_PHONENR = 2;
        static final int TYPE_UNDEFINED = -1;
        public static final int TYPE_WEARABLE_REPLY = 1;
        public static final int TYPE_WEARABLE_SIMPLE = 0;
        public long handle;
        public String title;
        public int type = -1;
    }

    public NotificationSpec() {
        this(-1);
    }

    public NotificationSpec(int id2) {
        if (id2 != -1) {
            this.f195id = id2;
        } else {
            this.f195id = c.incrementAndGet();
        }
        this.when = System.currentTimeMillis();
    }

    public int getId() {
        return this.f195id;
    }
}

package id.icapps.savera.externalevents;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.os.Bundle;
import android.os.Handler;
import android.os.PowerManager;
import android.os.Process;
import android.os.UserHandle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import androidx.core.app.NotificationCompat;
import androidx.core.app.RemoteInput;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.palette.graphics.Palette;
import de.greenrobot.dao.query.Query;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.devices.pebble.PebbleColor;
import id.icapps.savera.entities.NotificationFilter;
import id.icapps.savera.entities.NotificationFilterDao;
import id.icapps.savera.entities.NotificationFilterEntry;
import id.icapps.savera.entities.NotificationFilterEntryDao;
import id.icapps.savera.externalevents.notifications.GoogleMapsNotificationHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.AppNotificationType;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.NotificationType;
import id.icapps.savera.service.DeviceCommunicationService;
import id.icapps.savera.util.BitmapUtil;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.LimitedQueue;
import id.icapps.savera.util.MediaManager;
import id.icapps.savera.util.NotificationUtils;
import id.icapps.savera.util.PebbleUtils;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.StringUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang3.BooleanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.time.LocalTime;
import p010j$.util.Objects;

/* loaded from: classes14.dex */
public class NotificationListener extends NotificationListenerService {
    public static final String ACTION_DISMISS = "id.icapps.savera.notificationlistener.action.dismiss";
    public static final String ACTION_DISMISS_ALL = "id.icapps.savera.notificationlistener.action.dismiss_all";
    public static final String ACTION_MUTE = "id.icapps.savera.notificationlistener.action.mute";
    public static final String ACTION_OPEN = "id.icapps.savera.notificationlistener.action.open";
    public static final String ACTION_REPLY = "id.icapps.savera.notificationlistener.action.reply";
    private long activeCallPostTime;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) NotificationListener.class);
    private static final Set<String> GROUP_SUMMARY_WHITELIST = new HashSet<String>() { // from class: id.icapps.savera.externalevents.NotificationListener.1
        {
            add("com.microsoft.office.lync15");
            add("com.skype.raider");
            add("mikado.bizcalpro");
        }
    };
    public static final ArrayList<String> notificationStack = new ArrayList<>();
    private static final ArrayList<Integer> notificationsActive = new ArrayList<>();
    private final LimitedQueue<Integer, NotificationCompat.Action> mActionLookup = new LimitedQueue<>(32);
    private final LimitedQueue<Integer, String> mPackageLookup = new LimitedQueue<>(64);
    private final LimitedQueue<Integer, Long> mNotificationHandleLookup = new LimitedQueue<>(128);
    private final HashMap<String, Long> notificationBurstPrevention = new HashMap<>();
    private final HashMap<String, Long> notificationOldRepeatPrevention = new HashMap<>();
    private int mLastCallCommand = 0;
    private final Handler mHandler = new Handler();
    private Runnable mSetMusicInfoRunnable = null;
    private Runnable mSetMusicStateRunnable = null;
    private final GoogleMapsNotificationHandler googleMapsNotificationHandler = new GoogleMapsNotificationHandler();
    private final BroadcastReceiver mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.externalevents.NotificationListener.2
        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            char c;
            String action = intent.getAction();
            if (action == null) {
                NotificationListener.LOG.warn("no action");
                return;
            }
            int handle = (int) intent.getLongExtra("handle", -1L);
            int i = 0;
            switch (action.hashCode()) {
                case 370938491:
                    if (action.equals(GBApplication.ACTION_QUIT)) {
                        c = 0;
                        break;
                    }
                    c = 65535;
                    break;
                case 439887344:
                    if (action.equals(NotificationListener.ACTION_DISMISS_ALL)) {
                        c = 4;
                        break;
                    }
                    c = 65535;
                    break;
                case 1294851861:
                    if (action.equals(NotificationListener.ACTION_MUTE)) {
                        c = 2;
                        break;
                    }
                    c = 65535;
                    break;
                case 1294906182:
                    if (action.equals(NotificationListener.ACTION_OPEN)) {
                        c = 1;
                        break;
                    }
                    c = 65535;
                    break;
                case 1489839470:
                    if (action.equals(NotificationListener.ACTION_REPLY)) {
                        c = 5;
                        break;
                    }
                    c = 65535;
                    break;
                case 2088776718:
                    if (action.equals(NotificationListener.ACTION_DISMISS)) {
                        c = 3;
                        break;
                    }
                    c = 65535;
                    break;
                default:
                    c = 65535;
                    break;
            }
            switch (c) {
                case 0:
                    NotificationListener.this.stopSelf();
                    return;
                case 1:
                    StatusBarNotification[] sbns = NotificationListener.this.getActiveNotifications();
                    Long ts = (Long) NotificationListener.this.mNotificationHandleLookup.lookup(Integer.valueOf(handle));
                    if (ts == null) {
                        NotificationListener.LOG.info("could not lookup handle for open action");
                        return;
                    }
                    int length = sbns.length;
                    while (i < length) {
                        StatusBarNotification sbn = sbns[i];
                        if (sbn.getPostTime() == ts.longValue()) {
                            try {
                                PendingIntent pi = sbn.getNotification().contentIntent;
                                if (pi != null) {
                                    pi.send();
                                }
                            } catch (PendingIntent.CanceledException e) {
                                NotificationListener.LOG.error("Failed to open notification {}", Integer.valueOf(sbn.getId()));
                            }
                        }
                        i++;
                    }
                    return;
                case 2:
                    String packageName = (String) NotificationListener.this.mPackageLookup.lookup(Integer.valueOf(handle));
                    if (packageName == null) {
                        NotificationListener.LOG.info("could not lookup handle for mute action");
                        return;
                    }
                    NotificationListener.LOG.info("going to mute {}", packageName);
                    if (GBApplication.getPrefs().getString("notification_list_is_blacklist", BooleanUtils.TRUE).equals(BooleanUtils.TRUE)) {
                        GBApplication.addAppToNotifBlacklist(packageName);
                        return;
                    } else {
                        GBApplication.removeFromAppsNotifBlacklist(packageName);
                        return;
                    }
                case 3:
                    StatusBarNotification[] sbns2 = NotificationListener.this.getActiveNotifications();
                    Long ts2 = (Long) NotificationListener.this.mNotificationHandleLookup.lookup(Integer.valueOf(handle));
                    if (ts2 == null) {
                        NotificationListener.LOG.info("could not lookup handle for dismiss action");
                        return;
                    }
                    int length2 = sbns2.length;
                    while (i < length2) {
                        StatusBarNotification sbn2 = sbns2[i];
                        if (sbn2.getPostTime() == ts2.longValue()) {
                            String key = sbn2.getKey();
                            NotificationListener.this.cancelNotification(key);
                        }
                        i++;
                    }
                    return;
                case 4:
                    NotificationListener.this.cancelAllNotifications();
                    return;
                case 5:
                    NotificationCompat.Action wearableAction = (NotificationCompat.Action) NotificationListener.this.mActionLookup.lookup(Integer.valueOf(handle));
                    String reply = intent.getStringExtra("reply");
                    if (wearableAction == null) {
                        NotificationListener.LOG.warn("Received ACTION_REPLY but cannot find the corresponding wearableAction");
                        return;
                    }
                    PendingIntent actionIntent = wearableAction.getActionIntent();
                    if (actionIntent == null) {
                        NotificationListener.LOG.warn("Action intent is null");
                        return;
                    }
                    Intent localIntent = new Intent();
                    localIntent.addFlags(268435456);
                    if (wearableAction.getRemoteInputs() != null && wearableAction.getRemoteInputs().length > 0) {
                        RemoteInput[] remoteInputs = wearableAction.getRemoteInputs();
                        Bundle extras = new Bundle();
                        extras.putCharSequence(remoteInputs[0].getResultKey(), reply);
                        RemoteInput.addResultsToIntent(remoteInputs, localIntent, extras);
                    }
                    try {
                        NotificationListener.LOG.info("will send exec intent to remote application");
                        actionIntent.send(context, 0, localIntent);
                        NotificationListener.this.mActionLookup.remove(Integer.valueOf(handle));
                        return;
                    } catch (PendingIntent.CanceledException e2) {
                        NotificationListener.LOG.warn("replyToLastNotification error", (Throwable) e2);
                        return;
                    }
                default:
                    return;
            }
        }
    };

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        IntentFilter filterLocal = new IntentFilter();
        filterLocal.addAction(GBApplication.ACTION_QUIT);
        filterLocal.addAction(ACTION_OPEN);
        filterLocal.addAction(ACTION_DISMISS);
        filterLocal.addAction(ACTION_DISMISS_ALL);
        filterLocal.addAction(ACTION_MUTE);
        filterLocal.addAction(ACTION_REPLY);
        LocalBroadcastManager.getInstance(this).registerReceiver(this.mReceiver, filterLocal);
    }

    @Override // android.service.notification.NotificationListenerService, android.app.Service
    public void onDestroy() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.mReceiver);
        notificationStack.clear();
        notificationsActive.clear();
        super.onDestroy();
    }

    @Override // android.service.notification.NotificationListenerService
    public void onNotificationPosted(StatusBarNotification sbn) {
        onNotificationPosted(sbn, null);
    }

    @Override // android.service.notification.NotificationListenerService
    public void onNotificationPosted(StatusBarNotification sbn, NotificationListenerService.RankingMap rankingMap) {
        GBPrefs prefs;
        GBPrefs prefs2;
        Iterator<NotificationCompat.Action> it;
        boolean preferBigText;
        NotificationCompat.WearableExtender wearableExtender;
        List<NotificationCompat.Action> actions;
        logNotification(sbn, true);
        notificationStack.remove(sbn.getPackageName());
        notificationStack.add(sbn.getPackageName());
        if (isServiceNotRunningAndShouldIgnoreNotifications()) {
            return;
        }
        GBPrefs prefs3 = GBApplication.getPrefs();
        if (isOutsideNotificationTimes(prefs3)) {
            return;
        }
        boolean ignoreWorkProfile = prefs3.getBoolean("notifications_ignore_work_profile", false);
        if (ignoreWorkProfile && isWorkProfile(sbn)) {
            LOG.debug("Ignoring notification from work profile");
            return;
        }
        boolean mediaIgnoresAppList = prefs3.getBoolean("notification_media_ignores_application_list", false);
        if ((mediaIgnoresAppList && handleMediaSessionNotification(sbn)) || shouldIgnoreSource(sbn) || this.googleMapsNotificationHandler.handle(getApplicationContext(), sbn)) {
            return;
        }
        if (mediaIgnoresAppList || !handleMediaSessionNotification(sbn)) {
            int dndSuppressed = 0;
            if (rankingMap != null) {
                NotificationListenerService.Ranking ranking = new NotificationListenerService.Ranking();
                if (rankingMap.getRanking(sbn.getKey(), ranking) && !ranking.matchesInterruptionFilter()) {
                    dndSuppressed = 1;
                }
            }
            if (prefs3.getBoolean("notification_filter", false) && dndSuppressed == 1) {
                LOG.debug("Ignoring notification because of do not disturb");
                return;
            }
            if (NotificationCompat.CATEGORY_CALL.equals(sbn.getNotification().category) && prefs3.getBoolean("notification_support_voip_calls", false) && (sbn.isOngoing() || shouldDisplayNonOngoingCallNotification(sbn))) {
                handleCallNotification(sbn);
                return;
            }
            if (shouldIgnoreNotification(sbn, false) && !"com.sec.android.app.clockpackage".equals(sbn.getPackageName())) {
                LOG.info("Ignoring notification: {}", sbn.getPackageName());
                return;
            }
            String source = sbn.getPackageName();
            Notification notification = sbn.getNotification();
            Long notificationOldRepeatPreventionValue = this.notificationOldRepeatPrevention.get(source);
            if (notificationOldRepeatPreventionValue != null && notification.when <= notificationOldRepeatPreventionValue.longValue() && !shouldIgnoreRepeatPrevention(sbn)) {
                LOG.info("NOT processing notification, already sent newer notifications from this source.");
                return;
            }
            long curTime = System.nanoTime();
            Long notificationBurstPreventionValue = this.notificationBurstPrevention.get(source);
            if (notificationBurstPreventionValue == null) {
                prefs = prefs3;
            } else {
                long diff = curTime - notificationBurstPreventionValue.longValue();
                prefs = prefs3;
                if (diff < TimeUnit.SECONDS.toNanos(prefs.getInt("notifications_timeout", 0))) {
                    LOG.info("Ignoring frequent notification, last one was {} ms ago", Long.valueOf(TimeUnit.NANOSECONDS.toMillis(diff)));
                    return;
                }
            }
            NotificationSpec notificationSpec = new NotificationSpec();
            notificationSpec.key = sbn.getKey();
            notificationSpec.when = notification.when;
            String name = NotificationUtils.getApplicationLabel(this, source);
            if (name != null) {
                notificationSpec.sourceName = name;
            }
            notificationSpec.sourceAppId = source;
            notificationSpec.iconId = notification.icon;
            notificationSpec.type = AppNotificationType.getInstance().get(source);
            if (source.startsWith("com.fsck.k9") && NotificationCompat.isGroupSummary(notification)) {
                LOG.info("ignore K9 group summary");
                return;
            }
            if (notificationSpec.type == null) {
                notificationSpec.type = NotificationType.UNKNOWN;
            }
            notificationSpec.pebbleColor = getPebbleColorForNotification(notificationSpec);
            LOG.info("Processing notification {}, age: {}, source: {}, flags: {}", Integer.valueOf(notificationSpec.getId()), Long.valueOf(System.currentTimeMillis() - notification.when), source, Integer.valueOf(notification.flags));
            boolean preferBigText2 = prefs.getBoolean("notification_prefer_long_text", true);
            dissectNotificationTo(notification, notificationSpec, preferBigText2);
            if (notificationSpec.title != null || notificationSpec.body != null) {
                String textToCheck = StringUtils.ensureNotNull(notificationSpec.title) + org.apache.commons.lang3.StringUtils.SPACE + StringUtils.ensureNotNull(notificationSpec.body);
                if (!checkNotificationContentForWhiteAndBlackList(sbn.getPackageName().toLowerCase(), textToCheck)) {
                    return;
                }
            }
            if (getApplicationContext().getPackageName().equals(source) && !getApplicationContext().getString(C1661R.string.test_notification).equals(notificationSpec.title)) {
                return;
            }
            NotificationCompat.WearableExtender wearableExtender2 = new NotificationCompat.WearableExtender(notification);
            List<NotificationCompat.Action> actions2 = wearableExtender2.getActions();
            if (actions2.isEmpty() && NotificationCompat.isGroupSummary(notification) && !GROUP_SUMMARY_WHITELIST.contains(source)) {
                LOG.info("Not forwarding notification, FLAG_GROUP_SUMMARY is set and no wearable action present. Notification flags: " + notification.flags);
                return;
            }
            notificationSpec.attachedActions = new ArrayList<>();
            notificationSpec.dndSuppressed = dndSuppressed;
            NotificationSpec.Action dismissAction = new NotificationSpec.Action();
            dismissAction.title = "Dismiss";
            dismissAction.type = 3;
            notificationSpec.attachedActions.add(dismissAction);
            Iterator<NotificationCompat.Action> it2 = actions2.iterator();
            while (it2.hasNext()) {
                NotificationCompat.Action act = it2.next();
                if (act == null) {
                    prefs2 = prefs;
                    it = it2;
                    preferBigText = preferBigText2;
                    wearableExtender = wearableExtender2;
                    actions = actions2;
                } else {
                    NotificationSpec.Action wearableAction = new NotificationSpec.Action();
                    prefs2 = prefs;
                    it = it2;
                    wearableAction.title = act.getTitle().toString();
                    if (act.getRemoteInputs() != null && act.getRemoteInputs().length > 0) {
                        wearableAction.type = 1;
                    } else {
                        wearableAction.type = 0;
                    }
                    notificationSpec.attachedActions.add(wearableAction);
                    preferBigText = preferBigText2;
                    wearableExtender = wearableExtender2;
                    wearableAction.handle = (notificationSpec.getId() << 4) + notificationSpec.attachedActions.size();
                    this.mActionLookup.add(Integer.valueOf((int) wearableAction.handle), act);
                    actions = actions2;
                    LOG.info("Found wearable action: {} - {}  {}", Integer.valueOf(notificationSpec.attachedActions.size()), act.getTitle(), sbn.getTag());
                }
                it2 = it;
                actions2 = actions;
                preferBigText2 = preferBigText;
                prefs = prefs2;
                wearableExtender2 = wearableExtender;
            }
            NotificationSpec.Action openAction = new NotificationSpec.Action();
            openAction.title = getString(C1661R.string._pebble_watch_open_on_phone);
            openAction.type = 6;
            notificationSpec.attachedActions.add(openAction);
            NotificationSpec.Action muteAction = new NotificationSpec.Action();
            muteAction.title = getString(C1661R.string._pebble_watch_mute);
            muteAction.type = 5;
            notificationSpec.attachedActions.add(muteAction);
            this.mNotificationHandleLookup.add(Integer.valueOf(notificationSpec.getId()), Long.valueOf(sbn.getPostTime()));
            this.mPackageLookup.add(Integer.valueOf(notificationSpec.getId()), sbn.getPackageName());
            this.notificationBurstPrevention.put(source, Long.valueOf(curTime));
            if (0 != notification.when) {
                this.notificationOldRepeatPrevention.put(source, Long.valueOf(notification.when));
            } else {
                LOG.info("This app might show old/duplicate notifications. notification.when is 0 for " + source);
            }
            notificationsActive.add(Integer.valueOf(notificationSpec.getId()));
            GBApplication.deviceService().onNotification(notificationSpec);
        }
    }

    private static boolean isOutsideNotificationTimes(GBPrefs prefs) {
        boolean shouldIgnore = false;
        if (!prefs.getNotificationTimesEnabled()) {
            return false;
        }
        LocalTime now = LocalTime.now();
        LocalTime start = prefs.getNotificationTimesStart();
        LocalTime end = prefs.getNotificationTimesEnd();
        if (start.isBefore(end)) {
            if (now.isAfter(start) && now.isBefore(end)) {
                shouldIgnore = true;
            }
        } else if (now.isAfter(start) || now.isBefore(end)) {
            shouldIgnore = true;
        }
        if (shouldIgnore) {
            LOG.debug("Ignoring notification outside of notification times {}/{}", start, end);
        }
        return shouldIgnore;
    }

    private boolean checkNotificationContentForWhiteAndBlackList(String packageName, String body) {
        long start = System.currentTimeMillis();
        List<String> wordsList = new ArrayList<>();
        try {
            DBHandler db = GBApplication.acquireDB();
            try {
                NotificationFilterDao notificationFilterDao = db.getDaoSession().getNotificationFilterDao();
                NotificationFilterEntryDao notificationFilterEntryDao = db.getDaoSession().getNotificationFilterEntryDao();
                Query<NotificationFilter> query = notificationFilterDao.queryBuilder().where(NotificationFilterDao.Properties.AppIdentifier.m411eq(packageName.toLowerCase()), new WhereCondition[0]).build();
                NotificationFilter notificationFilter = query.unique();
                if (notificationFilter == null) {
                    LOG.debug("No Notification Filter found");
                    if (db != null) {
                        db.close();
                    }
                    return true;
                }
                try {
                    LOG.debug("Loaded notification filter for '{}'", packageName);
                    Query<NotificationFilterEntry> queryEntries = notificationFilterEntryDao.queryBuilder().where(NotificationFilterEntryDao.Properties.NotificationFilterId.m411eq(notificationFilter.getId()), new WhereCondition[0]).build();
                    List<NotificationFilterEntry> filterEntries = queryEntries.list();
                    if (BuildConfig.DEBUG) {
                        LOG.info("Database lookup took '{}' ms", Long.valueOf(System.currentTimeMillis() - start));
                    }
                    if (!filterEntries.isEmpty()) {
                        for (NotificationFilterEntry temp : filterEntries) {
                            wordsList.add(temp.getNotificationFilterContent());
                            LOG.debug("Loaded filter word: " + temp.getNotificationFilterContent());
                        }
                    }
                    if (db != null) {
                        try {
                            db.close();
                        } catch (Exception e) {
                            e = e;
                            LOG.error("Could not acquire DB.", (Throwable) e);
                            return true;
                        }
                    }
                    return shouldContinueAfterFilter(body, wordsList, notificationFilter);
                } catch (Throwable th) {
                    th = th;
                    Throwable th2 = th;
                    try {
                        if (db == null) {
                            throw th2;
                        }
                        try {
                            db.close();
                            throw th2;
                        } catch (Throwable th3) {
                            th2.addSuppressed(th3);
                            throw th2;
                        }
                    } catch (Exception e2) {
                        e = e2;
                        LOG.error("Could not acquire DB.", (Throwable) e);
                        return true;
                    }
                }
            } catch (Throwable th4) {
                th = th4;
            }
        } catch (Exception e3) {
            e = e3;
        }
    }

    private void handleCallNotification(StatusBarNotification sbn) {
        String number;
        String app = sbn.getPackageName();
        LOG.debug("got call from: " + app);
        if (app.equals("com.android.dialer") || app.equals("com.android.incallui") || app.equals("com.google.android.dialer") || app.equals("com.asus.asusincallui") || app.equals("com.samsung.android.incallui")) {
            LOG.debug("Ignoring non-voip call");
            return;
        }
        Notification noti = sbn.getNotification();
        dumpExtras(noti.extras);
        boolean callStarted = false;
        if (noti.actions != null && noti.actions.length > 0) {
            for (Notification.Action action : noti.actions) {
                LOG.info("Found call action: " + ((Object) action.title));
            }
            if (noti.actions.length == 1) {
                if (this.mLastCallCommand == 2) {
                    LOG.info("There is only one call action and previous state was CALL_INCOMING, assuming call started");
                    callStarted = true;
                } else {
                    LOG.info("There is only one call action and previous state was not CALL_INCOMING, assuming outgoing call / duplicate notification and ignoring");
                    return;
                }
            }
        }
        String appName = NotificationUtils.getApplicationLabel(this, app);
        if (noti.extras.containsKey(NotificationCompat.EXTRA_PEOPLE)) {
            number = noti.extras.getString(NotificationCompat.EXTRA_PEOPLE);
        } else if (noti.extras.containsKey(NotificationCompat.EXTRA_TITLE)) {
            number = noti.extras.getString(NotificationCompat.EXTRA_TITLE);
        } else {
            number = appName != null ? appName : app;
        }
        this.activeCallPostTime = sbn.getPostTime();
        CallSpec callSpec = new CallSpec();
        callSpec.number = number;
        callSpec.sourceAppId = app;
        if (appName != null) {
            callSpec.sourceName = appName;
        }
        callSpec.command = callStarted ? 5 : 2;
        this.mLastCallCommand = callSpec.command;
        GBApplication.deviceService().onSetCallState(callSpec);
    }

    boolean shouldContinueAfterFilter(String body, List<String> wordsList, NotificationFilter notificationFilter) {
        LOG.debug("Mode: '{}' Submode: '{}' WordsList: '{}'", Integer.valueOf(notificationFilter.getNotificationFilterMode()), Integer.valueOf(notificationFilter.getNotificationFilterSubMode()), wordsList);
        boolean allMode = notificationFilter.getNotificationFilterSubMode() == 1;
        switch (notificationFilter.getNotificationFilterMode()) {
            case 1:
                if (allMode) {
                    for (String word : wordsList) {
                        if (!body.contains(word)) {
                            LOG.info("Not every word was found, whitelist has no effect, processing stops.");
                            return false;
                        }
                    }
                    LOG.info("Every word was found, whitelist has effect, processing continues.");
                    return true;
                }
                boolean containsAny = org.apache.commons.lang3.StringUtils.containsAny(body, (CharSequence[]) wordsList.toArray(new CharSequence[0]));
                if (containsAny) {
                    LOG.info("At least one matching word was found, whitelist has effect, processing continues.");
                } else {
                    LOG.info("No matching word was found, whitelist has no effect, processing stops.");
                }
                return containsAny;
            case 2:
                if (allMode) {
                    for (String word2 : wordsList) {
                        if (!body.contains(word2)) {
                            LOG.info("Not every word was found, blacklist has no effect, processing continues.");
                            return true;
                        }
                    }
                    LOG.info("Every word was found, blacklist has effect, processing stops.");
                    return false;
                }
                boolean containsAny2 = org.apache.commons.lang3.StringUtils.containsAny(body, (CharSequence[]) wordsList.toArray(new CharSequence[0]));
                if (!containsAny2) {
                    LOG.info("No matching word was found, blacklist has no effect, processing continues.");
                } else {
                    LOG.info("At least one matching word was found, blacklist has effect, processing stops.");
                }
                return !containsAny2;
            default:
                return true;
        }
    }

    private String sanitizeUnicode(String orig) {
        return orig.replaceAll("[\\p{C}&&\\S]", "");
    }

    private void dissectNotificationTo(Notification notification, NotificationSpec notificationSpec, boolean preferBigText) {
        Bundle extras = NotificationCompat.getExtras(notification);
        if (extras == null) {
            return;
        }
        CharSequence title = extras.getCharSequence(NotificationCompat.EXTRA_TITLE);
        if (title != null) {
            notificationSpec.title = sanitizeUnicode(title.toString());
        }
        CharSequence contentCS = null;
        CharSequence bigText = extras.getCharSequence(NotificationCompat.EXTRA_BIG_TEXT);
        if (preferBigText && !org.apache.commons.lang3.StringUtils.isBlank(bigText)) {
            contentCS = bigText;
        } else if (extras.containsKey(NotificationCompat.EXTRA_TEXT)) {
            contentCS = extras.getCharSequence(NotificationCompat.EXTRA_TEXT);
        }
        if (contentCS != null) {
            notificationSpec.body = sanitizeUnicode(contentCS.toString());
        }
        if (notificationSpec.type == NotificationType.COL_REMINDER && notificationSpec.body == null && notificationSpec.title != null) {
            notificationSpec.body = notificationSpec.title;
            notificationSpec.title = null;
        }
    }

    private boolean handleMediaSessionNotification(StatusBarNotification sbn) {
        MediaSession.Token token = (MediaSession.Token) sbn.getNotification().extras.getParcelable(NotificationCompat.EXTRA_MEDIA_SESSION);
        return token != null && handleMediaSessionNotification(token);
    }

    public boolean handleMediaSessionNotification(MediaSession.Token mediaSession) {
        try {
            MediaController c = new MediaController(getApplicationContext(), mediaSession);
            if (c.getMetadata() == null) {
                return false;
            }
            final MusicStateSpec stateSpec = MediaManager.extractMusicStateSpec(c.getPlaybackState());
            final MusicSpec musicSpec = MediaManager.extractMusicSpec(c.getMetadata());
            if (this.mSetMusicInfoRunnable != null) {
                this.mHandler.removeCallbacks(this.mSetMusicInfoRunnable);
            }
            this.mSetMusicInfoRunnable = new Runnable() { // from class: id.icapps.savera.externalevents.NotificationListener.3
                @Override // java.lang.Runnable
                public void run() {
                    GBApplication.deviceService().onSetMusicInfo(musicSpec);
                }
            };
            this.mHandler.postDelayed(this.mSetMusicInfoRunnable, 100L);
            if (stateSpec != null) {
                if (this.mSetMusicStateRunnable != null) {
                    this.mHandler.removeCallbacks(this.mSetMusicStateRunnable);
                }
                this.mSetMusicStateRunnable = new Runnable() { // from class: id.icapps.savera.externalevents.NotificationListener.4
                    @Override // java.lang.Runnable
                    public void run() {
                        GBApplication.deviceService().onSetMusicState(stateSpec);
                    }
                };
            }
            this.mHandler.postDelayed(this.mSetMusicStateRunnable, 100L);
            return true;
        } catch (NullPointerException | SecurityException e) {
            LOG.error("Failed to handle media session notification", (Throwable) e);
            return false;
        }
    }

    @Override // android.service.notification.NotificationListenerService
    public void onNotificationRemoved(StatusBarNotification sbn) {
        logNotification(sbn, false);
        notificationStack.remove(sbn.getPackageName());
        if (isServiceNotRunningAndShouldIgnoreNotifications()) {
            return;
        }
        GBPrefs prefs = GBApplication.getPrefs();
        if (isOutsideNotificationTimes(prefs)) {
            return;
        }
        boolean ignoreWorkProfile = prefs.getBoolean("notifications_ignore_work_profile", false);
        if (ignoreWorkProfile && isWorkProfile(sbn)) {
            LOG.debug("Ignoring notification removal from work profile");
            return;
        }
        boolean mediaIgnoresAppList = prefs.getBoolean("notification_media_ignores_application_list", false);
        if ((mediaIgnoresAppList && handleMediaSessionNotification(sbn)) || shouldIgnoreSource(sbn)) {
            return;
        }
        this.googleMapsNotificationHandler.handleRemove(sbn);
        if (mediaIgnoresAppList || !handleMediaSessionNotification(sbn)) {
            if (NotificationCompat.CATEGORY_CALL.equals(sbn.getNotification().category) && this.activeCallPostTime == sbn.getPostTime()) {
                this.activeCallPostTime = 0L;
                CallSpec callSpec = new CallSpec();
                callSpec.command = 6;
                this.mLastCallCommand = callSpec.command;
                GBApplication.deviceService().onSetCallState(callSpec);
            }
            boolean z = true;
            if (shouldIgnoreNotification(sbn, true)) {
                return;
            }
            ArrayList<Integer> activeNotificationsIds = new ArrayList<>();
            for (StatusBarNotification notification : getActiveNotifications()) {
                Integer id2 = this.mNotificationHandleLookup.lookupByValue(Long.valueOf(notification.getPostTime()));
                if (id2 != null) {
                    activeNotificationsIds.add(id2);
                }
            }
            ArrayList<Integer> notificationsToRemove = new ArrayList<>();
            Iterator<Integer> it = notificationsActive.iterator();
            while (it.hasNext()) {
                int notificationId = it.next().intValue();
                if (!activeNotificationsIds.contains(Integer.valueOf(notificationId))) {
                    notificationsToRemove.add(Integer.valueOf(notificationId));
                }
            }
            notificationsActive.removeAll(notificationsToRemove);
            List<GBDevice> devices = GBApplication.app().getDeviceManager().getSelectedDevices();
            for (GBDevice device : devices) {
                if (device.isInitialized()) {
                    Prefs devicePrefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()));
                    if (devicePrefs.getBoolean(DeviceSettingsPreferenceConst.PREF_AUTOREMOVE_NOTIFICATIONS, z)) {
                        Iterator<Integer> it2 = notificationsToRemove.iterator();
                        while (it2.hasNext()) {
                            int id3 = it2.next().intValue();
                            LOG.info("Notification {} removed, deleting from {}", Integer.valueOf(id3), device.getAliasOrName());
                            GBApplication.deviceService(device).onDeleteNotification(id3);
                        }
                    }
                    z = true;
                }
            }
        }
    }

    private void logNotification(StatusBarNotification sbn, boolean posted) {
        LOG.debug("Notification {} {}: packageName={}, priority={}, category={}", Integer.valueOf(sbn.getId()), posted ? "posted" : "removed", sbn.getPackageName(), Integer.valueOf(sbn.getNotification().priority), sbn.getNotification().category);
    }

    private void dumpExtras(Bundle bundle) {
        for (String key : bundle.keySet()) {
            Object value = bundle.get(key);
            if (value != null) {
                LOG.debug(String.format("Notification extra: %s %s (%s)", key, value.toString(), value.getClass().getName()));
            }
        }
    }

    private boolean isServiceNotRunningAndShouldIgnoreNotifications() {
        if (!DeviceCommunicationService.isRunning(this)) {
            LOG.trace("Service is not running, ignoring notification");
            return true;
        }
        return false;
    }

    private boolean shouldIgnoreSource(StatusBarNotification sbn) {
        String source = sbn.getPackageName();
        Prefs prefs = GBApplication.getPrefs();
        if (source.equals("android") || source.equals("com.android.systemui") || source.equals("com.android.dialer") || source.equals("com.google.android.dialer") || source.equals("com.cyanogenmod.eleven")) {
            LOG.info("Ignoring notification, is a system event");
            return true;
        }
        if ((source.equals("com.moez.QKSMS") || source.equals("com.android.mms") || source.equals("com.sonyericsson.conversations") || source.equals("com.android.messaging") || source.equals("org.smssecure.smssecure")) && !"never".equals(prefs.getString("notification_mode_sms", "when_screen_off"))) {
            LOG.info("Ignoring notification, it's an sms notification");
            return true;
        }
        if (GBApplication.getPrefs().getString("notification_list_is_blacklist", BooleanUtils.TRUE).equals(BooleanUtils.TRUE)) {
            if (!GBApplication.appIsNotifBlacklisted(source)) {
                return false;
            }
            LOG.info("Ignoring notification, application is blacklisted");
            return true;
        }
        if (GBApplication.appIsNotifBlacklisted(source)) {
            LOG.info("Allowing notification, application is whitelisted");
            return false;
        }
        LOG.info("Ignoring notification, application is not whitelisted");
        return true;
    }

    private boolean shouldIgnoreRepeatPrevention(StatusBarNotification sbn) {
        if (isFitnessApp(sbn)) {
            return true;
        }
        return false;
    }

    private boolean shouldIgnoreOngoing(StatusBarNotification sbn, NotificationType type) {
        return isFitnessApp(sbn) || type == NotificationType.COL_REMINDER;
    }

    private boolean isFitnessApp(StatusBarNotification sbn) {
        String source = sbn.getPackageName();
        if (source.equals("de.dennisguse.opentracks") || source.equals("de.dennisguse.opentracks.debug") || source.equals("de.dennisguse.opentracks.nightly") || source.equals("de.dennisguse.opentracks.playstore") || source.equals("de.tadris.fitness") || source.equals("de.tadris.fitness.debug")) {
            return true;
        }
        return false;
    }

    private boolean isWorkProfile(StatusBarNotification sbn) {
        UserHandle currentUser = Process.myUserHandle();
        return !sbn.getUser().equals(currentUser);
    }

    private boolean shouldDisplayNonOngoingCallNotification(StatusBarNotification sbn) {
        String source = sbn.getPackageName();
        NotificationType type = AppNotificationType.getInstance().get(source);
        if (type == NotificationType.TELEGRAM) {
            return true;
        }
        return false;
    }

    private boolean shouldIgnoreNotification(StatusBarNotification sbn, boolean remove) {
        PowerManager powermanager;
        Notification notification = sbn.getNotification();
        String source = sbn.getPackageName();
        NotificationType type = AppNotificationType.getInstance().get(source);
        if (NotificationCompat.getLocalOnly(notification) && type != NotificationType.WECHAT && type != NotificationType.TELEGRAM && type != NotificationType.OUTLOOK && type != NotificationType.COL_REMINDER && type != NotificationType.SKYPE) {
            LOG.info("Ignoring notification, local only");
            return true;
        }
        Prefs prefs = GBApplication.getPrefs();
        if (!remove && !prefs.getBoolean("notifications_generic_whenscreenon", false) && (powermanager = (PowerManager) getSystemService("power")) != null && powermanager.isScreenOn()) {
            LOG.info("Not forwarding notification, screen seems to be on and settings do not allow this");
            return true;
        }
        if (sbn.getNotification().priority >= 0 || !prefs.getBoolean("notifications_ignore_low_priority", true)) {
            return !shouldIgnoreOngoing(sbn, type) && (notification.flags & 2) == 2;
        }
        LOG.info("Ignoring low priority notification");
        return true;
    }

    private byte getPebbleColorForNotification(NotificationSpec notificationSpec) {
        String appId = notificationSpec.sourceAppId;
        NotificationType existingType = notificationSpec.type;
        if (existingType != NotificationType.UNKNOWN) {
            return existingType.color;
        }
        try {
            Drawable icon = NotificationUtils.getAppIcon(getApplicationContext(), appId);
            Objects.requireNonNull(icon);
            Bitmap bitmapIcon = BitmapUtil.convertDrawableToBitmap(icon);
            int iconPrimaryColor = new Palette.Builder(bitmapIcon).generate().getVibrantColor(Color.parseColor("#aa0000"));
            return PebbleUtils.getPebbleColor(iconPrimaryColor);
        } catch (Exception ex) {
            LOG.warn("Could not get icon for AppID " + appId, (Throwable) ex);
            return PebbleColor.IslamicGreen;
        }
    }
}

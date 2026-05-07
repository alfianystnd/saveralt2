package id.icapps.savera.externalevents;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Handler;
import android.provider.CalendarContract;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.GBApplication;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.entities.CalendarSyncState;
import id.icapps.savera.entities.CalendarSyncStateDao;
import id.icapps.savera.entities.DaoSession;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.calendar.CalendarEvent;
import id.icapps.savera.util.calendar.CalendarManager;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Enumeration;
import java.util.GregorianCalendar;
import java.util.Hashtable;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class CalendarReceiver extends ContentObserver {
    private static final String ACTION_FORCE_SYNC = "FORCE_CALENDAR_SYNC";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) CalendarReceiver.class);
    private final Hashtable<Long, EventSyncState> eventState;
    private final Context mContext;
    private final BroadcastReceiver mForceSyncReceiver;
    private final GBDevice mGBDevice;
    private final Handler mSyncHandler;

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes14.dex */
    public static class EventSyncState {
        private final CalendarEvent event;
        private int state;

        EventSyncState(CalendarEvent event, int state) {
            this.state = state;
            this.event = event;
        }

        public int getState() {
            return this.state;
        }

        public void setState(int state) {
            this.state = state;
        }

        public CalendarEvent getEvent() {
            return this.event;
        }
    }

    /* loaded from: classes14.dex */
    private static class EventState {
        private static final int NEEDS_DELETE = 3;
        private static final int NEEDS_UPDATE = 2;
        private static final int NOT_SYNCED = 0;
        private static final int SYNCED = 1;

        private EventState() {
        }
    }

    public CalendarReceiver(Context context, GBDevice gbDevice) {
        super(new Handler());
        this.eventState = new Hashtable<>();
        LOG.info("Created calendar receiver");
        this.mContext = context;
        this.mGBDevice = gbDevice;
        this.mSyncHandler = new Handler();
        this.mForceSyncReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.externalevents.CalendarReceiver.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                CalendarReceiver.LOG.info("Got force sync: {}", intent.getAction());
                CalendarReceiver.this.scheduleSync();
            }
        };
        this.mContext.getContentResolver().registerContentObserver(CalendarContract.Events.CONTENT_URI, true, this);
        LocalBroadcastManager.getInstance(this.mContext).registerReceiver(this.mForceSyncReceiver, new IntentFilter(ACTION_FORCE_SYNC));
    }

    public GBDevice getGBDevice() {
        return this.mGBDevice;
    }

    @Override // android.database.ContentObserver
    public void onChange(boolean selfChange, Uri uri) {
        super.onChange(selfChange, uri);
        LOG.info("Got calendar change: {}", uri);
        scheduleSync();
    }

    public void scheduleSync() {
        LOG.debug("Scheduling calendar sync");
        this.mSyncHandler.removeCallbacksAndMessages(null);
        this.mSyncHandler.postDelayed(new Runnable() { // from class: id.icapps.savera.externalevents.CalendarReceiver$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                CalendarReceiver.this.syncCalendar();
            }
        }, 2500L);
    }

    public void syncCalendar() {
        List<CalendarEvent> eventList = new CalendarManager(this.mContext, this.mGBDevice.getAddress()).getCalendarEventList();
        LOG.debug("Syncing {} calendar events", Integer.valueOf(eventList.size()));
        syncCalendar(eventList);
    }

    public void syncCalendar(List<CalendarEvent> eventList) {
        try {
            DBHandler dbHandler = GBApplication.acquireDB();
            try {
                DaoSession session = dbHandler.getDaoSession();
                syncCalendar(eventList, session);
                if (dbHandler != null) {
                    dbHandler.close();
                }
            } finally {
            }
        } catch (Exception e1) {
            C2505GB.toast("Database Error while syncing Calendar", 0, 3, e1);
        }
    }

    public void syncCalendar(List<CalendarEvent> eventList, DaoSession session) {
        LOG.info("Syncing with calendar.");
        Hashtable<Long, CalendarEvent> eventTable = new Hashtable<>();
        Long deviceId = DBHelper.getDevice(this.mGBDevice, session).getId();
        QueryBuilder<CalendarSyncState> qb = session.getCalendarSyncStateDao().queryBuilder();
        for (CalendarEvent e : eventList) {
            long id2 = e.getId();
            eventTable.put(Long.valueOf(id2), e);
            if (!this.eventState.containsKey(Long.valueOf(e.getId()))) {
                qb = session.getCalendarSyncStateDao().queryBuilder();
                CalendarSyncState calendarSyncState = qb.where(qb.and(CalendarSyncStateDao.Properties.DeviceId.m411eq(deviceId), CalendarSyncStateDao.Properties.CalendarEntryId.m411eq(Long.valueOf(id2)), new WhereCondition[0]), new WhereCondition[0]).build().unique();
                if (calendarSyncState == null) {
                    this.eventState.put(Long.valueOf(id2), new EventSyncState(e, 0));
                    LOG.info("event id={} is yet unknown to device id={}", Long.valueOf(id2), deviceId);
                } else if (calendarSyncState.getHash() == e.hashCode()) {
                    this.eventState.put(Long.valueOf(id2), new EventSyncState(e, 1));
                    LOG.info("event id={} is up to date on device id={}", Long.valueOf(id2), deviceId);
                } else {
                    this.eventState.put(Long.valueOf(id2), new EventSyncState(e, 2));
                    LOG.info("event id={} is not up to date on device id={}", Long.valueOf(id2), deviceId);
                }
            }
        }
        List<CalendarSyncState> CalendarSyncStateList = qb.where(CalendarSyncStateDao.Properties.DeviceId.m411eq(deviceId), new WhereCondition[0]).build().list();
        for (CalendarSyncState CalendarSyncState : CalendarSyncStateList) {
            if (!this.eventState.containsKey(Long.valueOf(CalendarSyncState.getCalendarEntryId()))) {
                this.eventState.put(Long.valueOf(CalendarSyncState.getCalendarEntryId()), new EventSyncState(null, 3));
                LOG.info("insert null event for orphaned calendar id={} for device={}", Long.valueOf(CalendarSyncState.getCalendarEntryId()), this.mGBDevice.getName());
            }
        }
        Enumeration<Long> ids = this.eventState.keys();
        while (ids.hasMoreElements()) {
            QueryBuilder<CalendarSyncState> qb2 = session.getCalendarSyncStateDao().queryBuilder();
            Long i = ids.nextElement();
            EventSyncState es = this.eventState.get(i);
            if (es == null) {
                LOG.error("Failed to get event state for {}", i);
            } else {
                if (eventTable.containsKey(i)) {
                    if (es.getState() == 1 && !es.getEvent().equals(eventTable.get(i))) {
                        this.eventState.put(i, new EventSyncState(eventTable.get(i), 2));
                    }
                } else if (es.getState() == 0) {
                    qb2.where(qb2.and(CalendarSyncStateDao.Properties.DeviceId.m411eq(deviceId), CalendarSyncStateDao.Properties.CalendarEntryId.m411eq(i), new WhereCondition[0]), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
                    this.eventState.remove(i);
                } else {
                    es.setState(3);
                    this.eventState.put(i, es);
                }
                updateEvents(deviceId, session);
            }
        }
    }

    private void updateEvents(Long deviceId, DaoSession session) {
        Enumeration<Long> ids = this.eventState.keys();
        while (ids.hasMoreElements()) {
            Long i = ids.nextElement();
            EventSyncState es = this.eventState.get(i);
            if (es == null) {
                LOG.error("Failed to get event state {} for sync", i);
            } else {
                int syncState = es.getState();
                if (syncState != 0 && syncState != 2) {
                    if (syncState == 3) {
                        GBApplication.deviceService(this.mGBDevice).onDeleteCalendarEvent((byte) 0, i.longValue());
                        this.eventState.remove(i);
                        QueryBuilder<CalendarSyncState> qb = session.getCalendarSyncStateDao().queryBuilder();
                        qb.where(qb.and(CalendarSyncStateDao.Properties.DeviceId.m411eq(deviceId), CalendarSyncStateDao.Properties.CalendarEntryId.m411eq(i), new WhereCondition[0]), new WhereCondition[0]).buildDelete().executeDeleteWithoutDetachingEntities();
                    }
                }
                CalendarEvent calendarEvent = es.getEvent();
                CalendarEventSpec calendarEventSpec = new CalendarEventSpec();
                calendarEventSpec.f609id = i.longValue();
                calendarEventSpec.title = calendarEvent.getTitle();
                calendarEventSpec.allDay = calendarEvent.isAllDay();
                calendarEventSpec.reminders = new ArrayList<>(calendarEvent.getRemindersAbsoluteTs());
                calendarEventSpec.timestamp = calendarEvent.getBeginSeconds();
                calendarEventSpec.durationInSeconds = calendarEvent.getDurationSeconds();
                if (calendarEvent.isAllDay()) {
                    Calendar c = GregorianCalendar.getInstance();
                    int numDays = (int) TimeUnit.DAYS.convert(calendarEvent.getEnd() - calendarEvent.getBegin(), TimeUnit.MILLISECONDS);
                    c.setTimeInMillis(calendarEvent.getBegin());
                    c.set(11, 0);
                    if (c.getTimeZone().getRawOffset() < 0) {
                        c.add(5, 1);
                    }
                    calendarEventSpec.timestamp = (int) (c.getTimeInMillis() / 1000);
                    calendarEventSpec.durationInSeconds = 86400 * numDays;
                }
                calendarEventSpec.description = calendarEvent.getDescription();
                calendarEventSpec.location = calendarEvent.getLocation();
                calendarEventSpec.type = (byte) 0;
                calendarEventSpec.calName = calendarEvent.getUniqueCalName();
                calendarEventSpec.color = calendarEvent.getColor();
                if (syncState == 2) {
                    GBApplication.deviceService(this.mGBDevice).onDeleteCalendarEvent((byte) 0, i.longValue());
                }
                GBApplication.deviceService(this.mGBDevice).onAddCalendarEvent(calendarEventSpec);
                es.setState(1);
                this.eventState.put(i, es);
                session.insertOrReplace(new CalendarSyncState(null, deviceId.longValue(), i.longValue(), es.event.hashCode()));
            }
        }
    }

    public void dispose() {
        this.mContext.getContentResolver().unregisterContentObserver(this);
        LocalBroadcastManager.getInstance(this.mContext).unregisterReceiver(this.mForceSyncReceiver);
        this.mSyncHandler.removeCallbacksAndMessages(null);
    }

    public static void forceSync() {
        Intent intent = new Intent(ACTION_FORCE_SYNC);
        intent.setPackage(BuildConfig.APPLICATION_ID);
        GBApplication.getContext().sendBroadcast(intent);
    }
}

package id.icapps.savera.externalevents;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import ch.qos.logback.core.spi.AbstractComponentTracker;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.GBApplication;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.PendingIntentUtils;
import java.util.Calendar;
import java.util.GregorianCalendar;
import net.e175.klaus.solarpositioning.DeltaT;
import net.e175.klaus.solarpositioning.SPA;
import net.e175.klaus.solarpositioning.SunriseTransitSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.DesugarTimeZone;
import p010j$.util.GregorianCalendarRetargetClass;

/* loaded from: classes14.dex */
public class AlarmReceiver extends BroadcastReceiver {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AlarmReceiver.class);

    public AlarmReceiver() {
        Context context = GBApplication.getContext();
        Intent intent = new Intent("DAILY_ALARM");
        intent.setPackage(BuildConfig.APPLICATION_ID);
        PendingIntent pendingIntent = PendingIntentUtils.getBroadcast(context, 0, intent, 0, false);
        AlarmManager am = (AlarmManager) context.getSystemService("alarm");
        if (am != null) {
            am.setInexactRepeating(0, AbstractComponentTracker.LINGERING_TIMEOUT + Calendar.getInstance().getTimeInMillis(), 86400000L, pendingIntent);
        } else {
            LOG.warn("could not get alarm manager!");
        }
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        LOG.info("will resend sunrise and sunset events");
        GregorianCalendar dateTimeTomorrow = new GregorianCalendar(DesugarTimeZone.getTimeZone("UTC"));
        dateTimeTomorrow.set(10, 0);
        dateTimeTomorrow.set(12, 0);
        dateTimeTomorrow.set(13, 0);
        dateTimeTomorrow.set(14, 0);
        dateTimeTomorrow.add(5, 1);
        byte id_tomorrow = (byte) ((dateTimeTomorrow.getTimeInMillis() / 86400000) % 3);
        GBApplication.deviceService().onDeleteCalendarEvent((byte) 1, id_tomorrow);
        GBApplication.deviceService().onDeleteCalendarEvent((byte) 2, id_tomorrow);
        GBPrefs gbPrefs = GBApplication.getPrefs();
        float[] longlat = gbPrefs.getLongLat(context);
        float longitude = longlat[0];
        float latitude = longlat[1];
        SunriseTransitSet sunriseTransitSetTomorrow = SPA.calculateSunriseTransitSet(GregorianCalendarRetargetClass.toZonedDateTime(dateTimeTomorrow), latitude, longitude, DeltaT.estimate(GregorianCalendarRetargetClass.toZonedDateTime(dateTimeTomorrow).toLocalDate()));
        CalendarEventSpec calendarEventSpec = new CalendarEventSpec();
        calendarEventSpec.durationInSeconds = 0;
        calendarEventSpec.description = null;
        calendarEventSpec.type = (byte) 1;
        calendarEventSpec.title = "Sunrise";
        if (sunriseTransitSetTomorrow.getSunrise() != null) {
            calendarEventSpec.f609id = id_tomorrow;
            calendarEventSpec.timestamp = (int) sunriseTransitSetTomorrow.getSunrise().toInstant().getEpochSecond();
            GBApplication.deviceService().onAddCalendarEvent(calendarEventSpec);
        }
        calendarEventSpec.type = (byte) 2;
        calendarEventSpec.title = "Sunset";
        if (sunriseTransitSetTomorrow.getSunset() != null) {
            calendarEventSpec.f609id = id_tomorrow;
            calendarEventSpec.timestamp = (int) sunriseTransitSetTomorrow.getSunset().toInstant().getEpochSecond();
            GBApplication.deviceService().onAddCalendarEvent(calendarEventSpec);
        }
    }
}

package id.icapps.savera.devices;

import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import id.icapps.savera.capabilities.loyaltycards.LoyaltyCard;
import id.icapps.savera.deviceevents.GBDeviceEventCameraRemote;
import id.icapps.savera.model.Alarm;
import id.icapps.savera.model.CalendarEventSpec;
import id.icapps.savera.model.CallSpec;
import id.icapps.savera.model.CannedMessagesSpec;
import id.icapps.savera.model.Contact;
import id.icapps.savera.model.MusicSpec;
import id.icapps.savera.model.MusicStateSpec;
import id.icapps.savera.model.NavigationInfoSpec;
import id.icapps.savera.model.NotificationSpec;
import id.icapps.savera.model.Reminder;
import id.icapps.savera.model.WeatherSpec;
import id.icapps.savera.model.WorldClock;
import java.util.ArrayList;
import java.util.UUID;

/* loaded from: classes3.dex */
public interface EventHandler {
    void onAddCalendarEvent(CalendarEventSpec calendarEventSpec);

    void onAppConfiguration(UUID uuid, String str, Integer num);

    void onAppDelete(UUID uuid);

    void onAppDownload(UUID uuid);

    void onAppInfoReq();

    void onAppReorder(UUID[] uuidArr);

    void onAppStart(UUID uuid, boolean z);

    void onCameraStatusChange(GBDeviceEventCameraRemote.Event event, String str);

    void onChangePhoneSilentMode(int i);

    void onDeleteCalendarEvent(byte b, long j);

    void onDeleteNotification(int i);

    void onEnableHeartRateSleepSupport(boolean z);

    void onEnableRealtimeHeartRateMeasurement(boolean z);

    void onEnableRealtimeSteps(boolean z);

    void onFetchRecordedData(int i);

    void onFindDevice(boolean z);

    void onFindPhone(boolean z);

    void onHeartRateTest();

    void onInstallApp(Uri uri);

    void onNotification(NotificationSpec notificationSpec);

    void onPowerOff();

    void onReadConfiguration(String str);

    void onReset(int i);

    void onScreenshotReq();

    void onSendConfiguration(String str);

    void onSendWeather(ArrayList<WeatherSpec> arrayList);

    void onSetAlarms(ArrayList<? extends Alarm> arrayList);

    void onSetCallState(CallSpec callSpec);

    void onSetCannedMessages(CannedMessagesSpec cannedMessagesSpec);

    void onSetConstantVibration(int i);

    void onSetContacts(ArrayList<? extends Contact> arrayList);

    void onSetFmFrequency(float f);

    void onSetGpsLocation(Location location);

    void onSetHeartRateMeasurementInterval(int i);

    void onSetLedColor(int i);

    void onSetLoyaltyCards(ArrayList<LoyaltyCard> arrayList);

    void onSetMusicInfo(MusicSpec musicSpec);

    void onSetMusicState(MusicStateSpec musicStateSpec);

    void onSetNavigationInfo(NavigationInfoSpec navigationInfoSpec);

    void onSetPhoneVolume(float f);

    void onSetReminders(ArrayList<? extends Reminder> arrayList);

    void onSetTime();

    void onSetWorldClocks(ArrayList<? extends WorldClock> arrayList);

    void onSleepAsAndroidAction(String str, Bundle bundle);

    void onTestNewFunction();
}

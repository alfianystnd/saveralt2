package id.icapps.savera.devices.banglejs;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Parcel;
import android.os.Parcelable;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import id.icapps.savera.R;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.Prefs;
import java.util.Collections;
import java.util.Set;

/* loaded from: classes6.dex */
public class BangleJSSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    public static final Parcelable.Creator<BangleJSSettingsCustomizer> CREATOR = new Parcelable.Creator<BangleJSSettingsCustomizer>() { // from class: id.icapps.savera.devices.banglejs.BangleJSSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BangleJSSettingsCustomizer createFromParcel(Parcel in) {
            GBDevice device = (GBDevice) in.readParcelable(BangleJSSettingsCustomizer.class.getClassLoader());
            return new BangleJSSettingsCustomizer(device);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public BangleJSSettingsCustomizer[] newArray(int size) {
            return new BangleJSSettingsCustomizer[size];
        }
    };
    private ProgressDialog activityFullSyncDialog;
    final GBDevice device;

    public BangleJSSettingsCustomizer(GBDevice device) {
        this.device = device;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
        char c;
        if (preference.getKey().equals(BangleJSConstants.PREF_BANGLEJS_ACTIVITY_FULL_SYNC_STATUS)) {
            EditTextPreference fullSyncStatusPreference = (EditTextPreference) preference;
            String statusValue = fullSyncStatusPreference.getText();
            if (this.activityFullSyncDialog != null) {
                switch (statusValue.hashCode()) {
                    case 100571:
                        if (statusValue.equals("end")) {
                            c = 1;
                            break;
                        }
                        c = 65535;
                        break;
                    case 109757538:
                        if (statusValue.equals("start")) {
                            c = 0;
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
                        this.activityFullSyncDialog.setMessage(handler.getContext().getString(R.string.busy_task_fetch_activity_data));
                        return;
                    case 1:
                        this.activityFullSyncDialog.dismiss();
                        this.activityFullSyncDialog = null;
                        return;
                    default:
                        this.activityFullSyncDialog.setMessage(statusValue);
                        return;
                }
            }
        }
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(final DeviceSpecificSettingsHandler handler, Prefs prefs, String rootKey) {
        Preference fullSyncPref = handler.findPreference(BangleJSConstants.PREF_BANGLEJS_ACTIVITY_FULL_SYNC_TRIGGER);
        if (fullSyncPref != null) {
            fullSyncPref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.banglejs.BangleJSSettingsCustomizer$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return BangleJSSettingsCustomizer.this.m653x680ffbaa(handler, preference);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$customizeSettings$2$id-icapps-savera-devices-banglejs-BangleJSSettingsCustomizer, reason: not valid java name */
    public /* synthetic */ boolean m653x680ffbaa(final DeviceSpecificSettingsHandler handler, Preference preference) {
        if (this.activityFullSyncDialog != null) {
            return true;
        }
        final Context context = preference.getContext();
        new AlertDialog.Builder(context).setTitle(R.string.pref_activity_full_sync_trigger_title).setMessage(R.string.pref_activity_full_sync_trigger_warning).setIcon(R.drawable.ic_refresh).setPositiveButton(R.string.start, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.banglejs.BangleJSSettingsCustomizer$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BangleJSSettingsCustomizer.this.m652xd3d18c0b(handler, context, dialogInterface, i);
            }
        }).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$customizeSettings$1$id-icapps-savera-devices-banglejs-BangleJSSettingsCustomizer, reason: not valid java name */
    public /* synthetic */ void m652xd3d18c0b(final DeviceSpecificSettingsHandler handler, Context context, DialogInterface dialog, int whichButton) {
        handler.notifyPreferenceChanged(BangleJSConstants.PREF_BANGLEJS_ACTIVITY_FULL_SYNC_START);
        this.activityFullSyncDialog = new ProgressDialog(context);
        this.activityFullSyncDialog.setCancelable(false);
        this.activityFullSyncDialog.setMessage(context.getString(R.string.sony_anc_optimizer_status_starting));
        this.activityFullSyncDialog.setProgressStyle(0);
        this.activityFullSyncDialog.setProgress(0);
        this.activityFullSyncDialog.setButton(-2, context.getString(R.string.Cancel), new DialogInterface.OnClickListener() { // from class: id.icapps.savera.devices.banglejs.BangleJSSettingsCustomizer$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BangleJSSettingsCustomizer.this.m651x3f931c6c(handler, dialogInterface, i);
            }
        });
        this.activityFullSyncDialog.show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$customizeSettings$0$id-icapps-savera-devices-banglejs-BangleJSSettingsCustomizer, reason: not valid java name */
    public /* synthetic */ void m651x3f931c6c(DeviceSpecificSettingsHandler handler, DialogInterface dialog1, int which) {
        dialog1.dismiss();
        this.activityFullSyncDialog = null;
        handler.notifyPreferenceChanged(BangleJSConstants.PREF_BANGLEJS_ACTIVITY_FULL_SYNC_STOP);
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public Set<String> getPreferenceKeysWithSummary() {
        return Collections.emptySet();
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeParcelable(this.device, 0);
    }
}

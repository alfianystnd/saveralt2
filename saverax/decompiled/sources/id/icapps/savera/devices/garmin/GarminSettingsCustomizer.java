package id.icapps.savera.devices.garmin;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.documentfile.provider.DocumentFile;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer;
import id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.garmin.agps.GarminAgpsStatus;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.Prefs;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class GarminSettingsCustomizer implements DeviceSpecificSettingsCustomizer {
    private final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) GarminSettingsCustomizer.class);
    public static final Parcelable.Creator<GarminSettingsCustomizer> CREATOR = new Parcelable.Creator<GarminSettingsCustomizer>() { // from class: id.icapps.savera.devices.garmin.GarminSettingsCustomizer.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GarminSettingsCustomizer createFromParcel(Parcel in) {
            return new GarminSettingsCustomizer();
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public GarminSettingsCustomizer[] newArray(int size) {
            return new GarminSettingsCustomizer[size];
        }
    };

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void onPreferenceChange(Preference preference, DeviceSpecificSettingsHandler handler) {
    }

    @Override // id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsCustomizer
    public void customizeSettings(final DeviceSpecificSettingsHandler handler, final Prefs prefs, String rootKey) {
        Preference realtimeSettings = handler.findPreference(GarminPreferences.PREF_GARMIN_REALTIME_SETTINGS);
        if (realtimeSettings != null) {
            realtimeSettings.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.garmin.GarminSettingsCustomizer$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return GarminSettingsCustomizer.lambda$customizeSettings$0(DeviceSpecificSettingsHandler.this, preference);
                }
            });
        }
        PreferenceCategory prefAgpsHeader = (PreferenceCategory) handler.findPreference(DeviceSettingsPreferenceConst.PREF_HEADER_AGPS);
        if (prefAgpsHeader != null) {
            final List<String> urls = prefs.getList(GarminPreferences.PREF_AGPS_KNOWN_URLS, Collections.emptyList(), StringUtils.f882LF);
            if (urls.isEmpty()) {
                return;
            }
            String currentFolder = prefs.getString(GarminPreferences.PREF_GARMIN_AGPS_FOLDER, "");
            final Preference prefFolder = handler.findPreference(GarminPreferences.PREF_GARMIN_AGPS_FOLDER);
            final ActivityResultLauncher<Uri> agpsFolderChooser = handler.registerForActivityResult(new ActivityResultContracts.OpenDocumentTree(), new ActivityResultCallback() { // from class: id.icapps.savera.devices.garmin.GarminSettingsCustomizer$$ExternalSyntheticLambda1
                @Override // androidx.activity.result.ActivityResultCallback
                public final void onActivityResult(Object obj) {
                    GarminSettingsCustomizer.this.m580x8da1e6cb(handler, prefs, prefFolder, urls, (Uri) obj);
                }
            });
            prefFolder.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.garmin.GarminSettingsCustomizer$$ExternalSyntheticLambda2
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return GarminSettingsCustomizer.lambda$customizeSettings$2(ActivityResultLauncher.this, preference);
                }
            });
            prefFolder.setSummary(currentFolder);
            prefAgpsHeader.addPreference(prefFolder);
            int i = 0;
            for (final String url : urls) {
                int i2 = i + 1;
                Preference prefHeader = new PreferenceCategory(handler.getContext());
                prefHeader.setKey("pref_agps_url_header_" + i2);
                prefHeader.setIconSpaceReserved(false);
                ActivityResultLauncher<Uri> agpsFolderChooser2 = agpsFolderChooser;
                prefHeader.setTitle(handler.getContext().getString(C1661R.string.garmin_agps_url_i, Integer.valueOf(i2)));
                prefAgpsHeader.addPreference(prefHeader);
                Preference prefUrl = new Preference(handler.getContext());
                prefUrl.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.garmin.GarminSettingsCustomizer$$ExternalSyntheticLambda3
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return GarminSettingsCustomizer.lambda$customizeSettings$3(DeviceSpecificSettingsHandler.this, url, preference);
                    }
                });
                prefUrl.setKey("pref_garmin_agps_url_" + i2);
                prefUrl.setIcon(C1661R.drawable.ic_link);
                prefUrl.setTitle(C1661R.string.url);
                prefUrl.setSummary(url);
                prefAgpsHeader.addPreference(prefUrl);
                final Preference prefLocalFile = new Preference(handler.getContext());
                prefLocalFile.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.devices.garmin.GarminSettingsCustomizer$$ExternalSyntheticLambda4
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return GarminSettingsCustomizer.this.m581x34692c28(handler, prefs, url, prefLocalFile, preference);
                    }
                });
                prefLocalFile.setKey(GarminPreferences.agpsFilename(url));
                prefLocalFile.setIcon(C1661R.drawable.ic_file_open);
                prefLocalFile.setTitle(C1661R.string.garmin_agps_local_file);
                prefLocalFile.setSummary(prefs.getString(GarminPreferences.agpsFilename(url), ""));
                prefAgpsHeader.addPreference(prefLocalFile);
                Preference prefStatus = new Preference(handler.getContext());
                prefStatus.setKey(GarminPreferences.agpsStatus(url));
                prefStatus.setIcon(C1661R.drawable.ic_health);
                prefStatus.setTitle(C1661R.string.status);
                prefAgpsHeader.addPreference(prefStatus);
                updateAgpsStatus(handler, prefs, url);
                Preference prefUpdateTime = new Preference(handler.getContext());
                prefUpdateTime.setKey(GarminPreferences.agpsUpdateTime(url));
                prefUpdateTime.setIcon(C1661R.drawable.ic_calendar_today);
                prefUpdateTime.setTitle(C1661R.string.pref_agps_update_time);
                long ts = prefs.getLong(GarminPreferences.agpsUpdateTime(url), 0L);
                if (ts > 0) {
                    prefUpdateTime.setSummary(this.SDF.format(new Date(ts)));
                } else {
                    prefUpdateTime.setSummary(handler.getContext().getString(C1661R.string.unknown));
                }
                prefAgpsHeader.addPreference(prefUpdateTime);
                agpsFolderChooser = agpsFolderChooser2;
                i = i2;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$customizeSettings$0(DeviceSpecificSettingsHandler handler, Preference preference) {
        Intent intent = new Intent(handler.getContext(), (Class<?>) GarminRealtimeSettingsActivity.class);
        intent.putExtra(GBDevice.EXTRA_DEVICE, handler.getDevice());
        handler.getContext().startActivity(intent);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$customizeSettings$1$id-icapps-savera-devices-garmin-GarminSettingsCustomizer */
    public /* synthetic */ void m580x8da1e6cb(DeviceSpecificSettingsHandler handler, Prefs prefs, Preference prefFolder, List urls, Uri localUri) {
        LOG.info("Garmin agps folder: {}", localUri);
        if (localUri != null) {
            handler.getContext().getContentResolver().takePersistableUriPermission(localUri, 1);
            prefs.getPreferences().edit().putString(GarminPreferences.PREF_GARMIN_AGPS_FOLDER, localUri.toString()).apply();
            prefFolder.setSummary(localUri.toString());
            Iterator it = urls.iterator();
            while (it.hasNext()) {
                String url = (String) it.next();
                updateAgpsStatus(handler, prefs, url);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$customizeSettings$2(ActivityResultLauncher agpsFolderChooser, Preference preference) {
        agpsFolderChooser.launch(null);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$customizeSettings$3(DeviceSpecificSettingsHandler handler, String url, Preference preference) {
        ClipboardManager clipboard = (ClipboardManager) handler.getContext().getSystemService("clipboard");
        ClipData clip = ClipData.newPlainText(handler.getContext().getString(C1661R.string.url), url);
        clipboard.setPrimaryClip(clip);
        C2505GB.toast(handler.getContext(), handler.getContext().getString(C1661R.string.copied_to_clipboard), 0, 1);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$customizeSettings$4$id-icapps-savera-devices-garmin-GarminSettingsCustomizer */
    public /* synthetic */ boolean m581x34692c28(DeviceSpecificSettingsHandler handler, Prefs prefs, String url, Preference prefLocalFile, Preference preference) {
        selectAgpsFile(handler, prefs, url, prefLocalFile);
        return true;
    }

    /* JADX WARN: Incorrect condition in loop: B:15:0x005d */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void selectAgpsFile(final id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler r19, final id.icapps.savera.util.Prefs r20, final java.lang.String r21, final androidx.preference.Preference r22) {
        /*
            r18 = this;
            r8 = r20
            java.lang.String r0 = "garmin_agps_folder"
            java.lang.String r1 = ""
            java.lang.String r9 = r8.getString(r0, r1)
            java.lang.String r10 = r8.getString(r0, r1)
            boolean r0 = r10.isEmpty()
            r2 = 0
            r3 = 1
            if (r0 == 0) goto L24
            android.content.Context r0 = r19.getContext()
            int r1 = id.icapps.savera.C1661R.string.no_folder_selected
            java.lang.String r0 = r0.getString(r1)
            id.icapps.savera.util.C2505GB.toast(r0, r2, r3)
            return
        L24:
            android.content.Context r0 = r19.getContext()
            android.net.Uri r4 = android.net.Uri.parse(r9)
            androidx.documentfile.provider.DocumentFile r11 = androidx.documentfile.provider.DocumentFile.fromTreeUri(r0, r4)
            if (r11 == 0) goto Lc2
            androidx.documentfile.provider.DocumentFile[] r0 = r11.listFiles()
            int r0 = r0.length
            if (r0 != 0) goto L3d
            r17 = r9
            goto Lc4
        L3d:
            androidx.documentfile.provider.DocumentFile[] r12 = r11.listFiles()
            int r0 = r12.length
            int r0 = r0 + r3
            java.lang.String[] r13 = new java.lang.String[r0]
            android.content.Context r0 = r19.getContext()
            int r3 = id.icapps.savera.C1661R.string.none
            java.lang.String r0 = r0.getString(r3)
            r13[r2] = r0
            java.lang.String r0 = id.icapps.savera.devices.garmin.GarminPreferences.agpsFilename(r21)
            java.lang.String r14 = r8.getString(r0, r1)
            r0 = 0
            r1 = 0
            r15 = r0
        L5c:
            int r0 = r12.length
            if (r1 >= r0) goto L79
            int r0 = r1 + 1
            r3 = r12[r1]
            java.lang.String r3 = r3.getName()
            r13[r0] = r3
            int r0 = r1 + 1
            r0 = r13[r0]
            boolean r0 = r14.equals(r0)
            if (r0 == 0) goto L76
            int r0 = r1 + 1
            r15 = r0
        L76:
            int r1 = r1 + 1
            goto L5c
        L79:
            com.google.android.material.dialog.MaterialAlertDialogBuilder r0 = new com.google.android.material.dialog.MaterialAlertDialogBuilder
            android.content.Context r1 = r19.getContext()
            r0.<init>(r1)
            r7 = r0
            int r0 = id.icapps.savera.C1661R.string.garmin_agps_local_file
            r7.setTitle(r0)
            java.util.concurrent.atomic.AtomicInteger r0 = new java.util.concurrent.atomic.AtomicInteger
            r0.<init>(r2)
            r6 = r0
            id.icapps.savera.devices.garmin.GarminSettingsCustomizer$$ExternalSyntheticLambda5 r0 = new id.icapps.savera.devices.garmin.GarminSettingsCustomizer$$ExternalSyntheticLambda5
            r0.<init>()
            r7.setSingleChoiceItems(r13, r15, r0)
            id.icapps.savera.devices.garmin.GarminSettingsCustomizer$$ExternalSyntheticLambda6 r5 = new id.icapps.savera.devices.garmin.GarminSettingsCustomizer$$ExternalSyntheticLambda6
            r0 = r5
            r1 = r18
            r2 = r6
            r3 = r13
            r4 = r20
            r8 = r5
            r5 = r21
            r16 = r6
            r6 = r22
            r17 = r9
            r9 = r7
            r7 = r19
            r0.<init>()
            r0 = 17039370(0x104000a, float:2.42446E-38)
            r9.setPositiveButton(r0, r8)
            r0 = 17039360(0x1040000, float:2.424457E-38)
            r1 = 0
            r9.setNegativeButton(r0, r1)
            androidx.appcompat.app.AlertDialog r0 = r9.create()
            r0.show()
            return
        Lc2:
            r17 = r9
        Lc4:
            android.content.Context r0 = r19.getContext()
            int r1 = id.icapps.savera.C1661R.string.folder_is_empty
            java.lang.String r0 = r0.getString(r1)
            id.icapps.savera.util.C2505GB.toast(r0, r2, r3)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: id.icapps.savera.devices.garmin.GarminSettingsCustomizer.selectAgpsFile(id.icapps.savera.activities.devicesettings.DeviceSpecificSettingsHandler, id.icapps.savera.util.Prefs, java.lang.String, androidx.preference.Preference):void");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$selectAgpsFile$6$id-icapps-savera-devices-garmin-GarminSettingsCustomizer */
    public /* synthetic */ void m582x5f859d1(AtomicInteger selectedIdx, String[] files, Prefs prefs, String url, Preference prefLocalFile, DeviceSpecificSettingsHandler handler, DialogInterface dialog, int which) {
        String selectedFilename = selectedIdx.get() > 0 ? files[selectedIdx.get()] : null;
        prefs.getPreferences().edit().putString(GarminPreferences.agpsFilename(url), selectedFilename).apply();
        prefLocalFile.setSummary(selectedFilename);
        updateAgpsStatus(handler, prefs, url);
    }

    private void updateAgpsStatus(DeviceSpecificSettingsHandler handler, Prefs prefs, String url) {
        GarminAgpsStatus agpsStatus;
        Preference prefStatus = handler.findPreference(GarminPreferences.agpsStatus(url));
        String filename = prefs.getString(GarminPreferences.agpsFilename(url), "");
        if (filename.isEmpty()) {
            prefStatus.setSummary("");
            return;
        }
        String folderUri = prefs.getString(GarminPreferences.PREF_GARMIN_AGPS_FOLDER, "");
        if (folderUri.isEmpty()) {
            prefStatus.setSummary("");
            return;
        }
        DocumentFile folder = DocumentFile.fromTreeUri(handler.getContext(), Uri.parse(folderUri));
        if (folder == null) {
            prefStatus.setSummary("");
            return;
        }
        DocumentFile localFile = folder.findFile(filename);
        if (localFile == null || !localFile.isFile() || !localFile.canRead()) {
            agpsStatus = GarminAgpsStatus.MISSING;
        } else if (localFile.lastModified() < prefs.getLong(GarminPreferences.agpsUpdateTime(url), 0L)) {
            agpsStatus = GarminAgpsStatus.CURRENT;
        } else {
            agpsStatus = GarminAgpsStatus.PENDING;
        }
        prefStatus.setSummary(handler.getContext().getString(agpsStatus.getText()));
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
    }
}

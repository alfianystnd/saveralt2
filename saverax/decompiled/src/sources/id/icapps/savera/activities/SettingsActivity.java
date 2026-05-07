package id.icapps.savera.activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.database.Cursor;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import androidx.core.app.ActivityCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.google.android.material.color.DynamicColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.BuildConfig;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.SettingsActivity;
import id.icapps.savera.activities.charts.ChartsPreferencesActivity;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.activities.discovery.DiscoveryPairingPreferenceActivity;
import id.icapps.savera.database.PeriodicExporter;
import id.icapps.savera.externalevents.TimeChangeReceiver;
import id.icapps.savera.model.ActivityUser;
import id.icapps.savera.model.Weather;
import id.icapps.savera.util.AndroidUtils;
import id.icapps.savera.util.FileUtils;
import id.icapps.savera.util.GB;
import id.icapps.savera.util.GBPrefs;
import id.icapps.savera.util.Prefs;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class SettingsActivity extends AbstractSettingsActivityV2 {
    public static final String PREF_MEASUREMENT_SYSTEM = "measurement_system";

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected String fragmentTag() {
        return "SETTINGS_FRAGMENT";
    }

    @Override // id.icapps.savera.activities.AbstractSettingsActivityV2
    protected PreferenceFragmentCompat newFragment() {
        return new SettingsFragment();
    }

    /* loaded from: classes5.dex */
    public static class SettingsFragment extends AbstractPreferenceFragment {
        private static final int EXPORT_LOCATION_FILE_REQUEST_CODE = 4711;
        static final String FRAGMENT_TAG = "SETTINGS_FRAGMENT";
        private static final Logger LOG = LoggerFactory.getLogger((Class<?>) SettingsActivity.class);
        private EditText fitnessAppEditText = null;
        private int fitnessAppSelectionListSpinnerFirstRun = 0;

        static /* synthetic */ int access$104(SettingsFragment x0) {
            int i = x0.fitnessAppSelectionListSpinnerFirstRun + 1;
            x0.fitnessAppSelectionListSpinnerFirstRun = i;
            return i;
        }

        @Override // androidx.preference.PreferenceFragmentCompat
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            Intent mediaButtonIntent;
            setPreferencesFromResource(R.xml.preferences, rootKey);
            setInputTypeFor("rtl_max_line_length", 2);
            setInputTypeFor("location_latitude", 4098);
            setInputTypeFor("location_longitude", 4098);
            setInputTypeFor(GBPrefs.AUTO_EXPORT_INTERVAL, 2);
            setInputTypeFor("auto_fetch_interval_limit", 2);
            Prefs prefs = GBApplication.getPrefs();
            Preference pref = findPreference("pref_category_activity_personal");
            if (pref != null) {
                pref.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda0
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return SettingsActivity.SettingsFragment.this.m554x3df8687f(preference);
                    }
                });
            }
            Preference pref2 = findPreference("pref_charts");
            if (pref2 != null) {
                pref2.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda2
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return SettingsActivity.SettingsFragment.this.m555x3187ecc0(preference);
                    }
                });
            }
            Preference pref3 = findPreference("datetime_synconconnect");
            if (pref3 != null) {
                pref3.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda3
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return SettingsActivity.SettingsFragment.this.m566x25177101(preference, obj);
                    }
                });
            }
            Preference pref4 = findPreference("log_to_file");
            if (pref4 != null) {
                pref4.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda4
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return SettingsActivity.SettingsFragment.this.m569x18a6f542(preference, obj);
                    }
                });
                if (!GBApplication.getLogging().isFileLoggerInitialized()) {
                    pref4.setEnabled(false);
                    pref4.setSummary(R.string.pref_write_logfiles_not_available);
                }
            }
            Preference pref5 = findPreference("cache_weather");
            if (pref5 != null) {
                pref5.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda5
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return SettingsActivity.SettingsFragment.this.m570xc367983(preference, obj);
                    }
                });
            }
            Preference pref6 = findPreference(DeviceSettingsPreferenceConst.PREF_LANGUAGE);
            if (pref6 != null) {
                pref6.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda6
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return SettingsActivity.SettingsFragment.this.m571xffc5fdc4(preference, obj);
                    }
                });
            }
            Preference pref7 = findPreference("display_add_device_fab");
            if (pref7 != null) {
                pref7.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda7
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return SettingsActivity.SettingsFragment.this.m572xf3558205(preference, obj);
                    }
                });
            }
            Preference pref8 = findPreference("display_bottom_navigation_bar");
            if (pref8 != null) {
                pref8.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda8
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return SettingsActivity.SettingsFragment.this.m573xe6e50646(preference, obj);
                    }
                });
            }
            Preference unit = findPreference(SettingsActivity.PREF_MEASUREMENT_SYSTEM);
            if (unit != null) {
                unit.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda9
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return SettingsActivity.SettingsFragment.this.m574xce040ec8(preference, obj);
                    }
                });
            }
            Preference pref9 = findPreference("location_aquire");
            if (pref9 != null) {
                pref9.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda10
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return SettingsActivity.SettingsFragment.this.m556x51d15f36(preference);
                    }
                });
            }
            Preference pref10 = findPreference("weather_city");
            if (pref10 != null) {
                pref10.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda11
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return SettingsActivity.SettingsFragment.this.m557x4560e377(preference, obj);
                    }
                });
            }
            Preference pref11 = findPreference(GBPrefs.AUTO_EXPORT_LOCATION);
            if (pref11 != null) {
                pref11.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda15
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return SettingsActivity.SettingsFragment.this.m558x38f067b8(preference);
                    }
                });
                pref11.setSummary(getAutoExportLocationSummary());
            }
            Preference pref12 = findPreference(GBPrefs.AUTO_EXPORT_INTERVAL);
            if (pref12 != null) {
                pref12.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda16
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return SettingsActivity.SettingsFragment.this.m559x2c7febf9(preference, obj);
                    }
                });
                int autoExportInterval = GBApplication.getPrefs().getInt(GBPrefs.AUTO_EXPORT_INTERVAL, 0);
                String summary = String.format(requireContext().getApplicationContext().getString(R.string.pref_summary_auto_export_interval), Integer.valueOf(autoExportInterval));
                pref12.setSummary(summary);
            }
            Preference pref13 = findPreference(GBPrefs.AUTO_EXPORT_ENABLED);
            if (pref13 != null) {
                pref13.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda17
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return SettingsActivity.SettingsFragment.this.m560x200f703a(preference, obj);
                    }
                });
            }
            Preference pref14 = findPreference("auto_fetch_interval_limit");
            if (pref14 != null) {
                pref14.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda18
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public final boolean onPreferenceChange(Preference preference, Object obj) {
                        return SettingsActivity.SettingsFragment.this.m561x139ef47b(preference, obj);
                    }
                });
                int autoFetchInterval = GBApplication.getPrefs().getInt("auto_fetch_interval_limit", 0);
                String summary2 = String.format(requireContext().getApplicationContext().getString(R.string.pref_auto_fetch_limit_fetches_summary), Integer.valueOf(autoFetchInterval));
                pref14.setSummary(summary2);
            }
            ListPreference audioPlayer = (ListPreference) findPreference("audio_player");
            if (audioPlayer != null) {
                Intent mediaButtonIntent2 = new Intent("android.intent.action.MEDIA_BUTTON");
                PackageManager pm = requireContext().getPackageManager();
                List<ResolveInfo> mediaReceivers = pm.queryBroadcastReceivers(mediaButtonIntent2, 96);
                CharSequence[] newEntries = new CharSequence[mediaReceivers.size() + 1];
                CharSequence[] newValues = new CharSequence[mediaReceivers.size() + 1];
                newEntries[0] = getString(R.string.pref_default);
                newValues[0] = "default";
                int i = 1;
                Set<String> existingNames = new HashSet<>();
                for (ResolveInfo resolveInfo : mediaReceivers) {
                    Preference pref15 = pref14;
                    newEntries[i] = ((Object) resolveInfo.activityInfo.loadLabel(pm)) + " (" + resolveInfo.activityInfo.packageName + ")";
                    if (existingNames.contains(newEntries[i].toString().trim())) {
                        mediaButtonIntent = mediaButtonIntent2;
                        newEntries[i] = ((Object) resolveInfo.activityInfo.loadLabel(pm)) + " (" + resolveInfo.activityInfo.name + ")";
                    } else {
                        mediaButtonIntent = mediaButtonIntent2;
                        existingNames.add(newEntries[i].toString().trim());
                    }
                    newValues[i] = resolveInfo.activityInfo.packageName;
                    i++;
                    pref14 = pref15;
                    mediaButtonIntent2 = mediaButtonIntent;
                }
                audioPlayer.setEntries(newEntries);
                audioPlayer.setEntryValues(newValues);
                audioPlayer.setDefaultValue(newValues[0]);
            }
            Preference pref16 = findPreference("pref_category_dashboard");
            if (pref16 != null) {
                pref16.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda19
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return SettingsActivity.SettingsFragment.this.m562x72e78bc(preference);
                    }
                });
            }
            Preference pref17 = findPreference("pref_category_sleepasandroid");
            if (pref17 != null) {
                pref17.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda20
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return SettingsActivity.SettingsFragment.this.m563xfabdfcfd(preference);
                    }
                });
            }
            Preference pref18 = findPreference("pref_category_notifications");
            if (pref18 != null) {
                pref18.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda21
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return SettingsActivity.SettingsFragment.this.m564xee4d813e(preference);
                    }
                });
            }
            Preference theme = findPreference("pref_key_theme");
            Preference amoled_black = findPreference("pref_key_theme_amoled_black");
            if (amoled_black != null) {
                String selectedTheme = prefs.getString("pref_key_theme", requireContext().getString(R.string.pref_theme_value_system));
                if (selectedTheme.equals("light")) {
                    amoled_black.setEnabled(false);
                } else {
                    amoled_black.setEnabled(true);
                }
                amoled_black.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.SettingsActivity.SettingsFragment.2
                    @Override // androidx.preference.Preference.OnPreferenceChangeListener
                    public boolean onPreferenceChange(Preference preference, Object newVal) {
                        SettingsFragment.this.sendThemeChangeIntent();
                        return true;
                    }
                });
            }
            if (theme != null) {
                theme.setOnPreferenceChangeListener(new AnonymousClass3(amoled_black));
            }
            Preference pref19 = findPreference("pref_discovery_pairing");
            if (pref19 != null) {
                pref19.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda22
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return SettingsActivity.SettingsFragment.this.m565xe1dd057f(preference);
                    }
                });
            }
            Preference pref20 = findPreference("pref_key_opentracks_packagename");
            if (pref20 != null) {
                pref20.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda1
                    @Override // androidx.preference.Preference.OnPreferenceClickListener
                    public final boolean onPreferenceClick(Preference preference) {
                        return SettingsActivity.SettingsFragment.this.m568xb7516b97(preference);
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$0$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m554x3df8687f(Preference preference) {
            Intent enableIntent = new Intent(requireContext(), (Class<?>) AboutUserPreferencesActivity.class);
            startActivity(enableIntent);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$1$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m555x3187ecc0(Preference preference) {
            Intent enableIntent = new Intent(requireContext(), (Class<?>) ChartsPreferencesActivity.class);
            startActivity(enableIntent);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$2$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m566x25177101(Preference preference, Object newVal) {
            if (Boolean.TRUE.equals(newVal)) {
                TimeChangeReceiver.scheduleNextDstChangeOrPeriodicSync(requireContext());
                GBApplication.deviceService().onSetTime();
                return true;
            }
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$3$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m569x18a6f542(Preference preference, Object newVal) {
            boolean doEnable = Boolean.TRUE.equals(newVal);
            if (doEnable) {
                try {
                    FileUtils.getExternalFilesDir();
                } catch (IOException ex) {
                    GB.toast(requireContext().getApplicationContext(), getString(R.string.error_creating_directory_for_logfiles, ex.getLocalizedMessage()), 1, 3, ex);
                }
            }
            GBApplication.setupLogging(doEnable);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$4$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m570xc367983(Preference preference, Object newVal) {
            boolean doEnable = Boolean.TRUE.equals(newVal);
            Weather.getInstance().setCacheFile(requireContext().getCacheDir(), doEnable);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$5$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m571xffc5fdc4(Preference preference, Object newVal) {
            String newLang = newVal.toString();
            try {
                GBApplication.setLanguage(newLang);
                requireActivity().recreate();
            } catch (Exception ex) {
                GB.toast(requireContext().getApplicationContext(), "Error setting language: " + ex.getLocalizedMessage(), 1, 3, ex);
            }
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$6$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m572xf3558205(Preference preference, Object newValue) {
            sendThemeChangeIntent();
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$7$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m573xe6e50646(Preference preference, Object newVal) {
            sendThemeChangeIntent();
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$9$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m574xce040ec8(Preference preference, Object newVal) {
            invokeLater(new Runnable() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda14
                @Override // java.lang.Runnable
                public final void run() {
                    GBApplication.deviceService().onSendConfiguration(SettingsActivity.PREF_MEASUREMENT_SYSTEM);
                }
            });
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$10$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m556x51d15f36(Preference preference) {
            if (ActivityCompat.checkSelfPermission(requireContext().getApplicationContext(), "android.permission.ACCESS_COARSE_LOCATION") != 0) {
                ActivityCompat.requestPermissions(requireActivity(), new String[]{"android.permission.ACCESS_COARSE_LOCATION"}, 0);
            }
            LocationManager locationManager = (LocationManager) requireContext().getSystemService("location");
            Criteria criteria = new Criteria();
            String provider = locationManager.getBestProvider(criteria, false);
            if (provider != null) {
                Location location = locationManager.getLastKnownLocation(provider);
                if (location != null) {
                    setLocationPreferences(location);
                    return true;
                }
                locationManager.requestSingleUpdate(provider, new LocationListener() { // from class: id.icapps.savera.activities.SettingsActivity.SettingsFragment.1
                    @Override // android.location.LocationListener
                    public void onLocationChanged(Location location2) {
                        SettingsFragment.this.setLocationPreferences(location2);
                    }

                    @Override // android.location.LocationListener
                    public void onStatusChanged(String provider2, int status, Bundle extras) {
                        SettingsFragment.LOG.info("provider status changed to " + status + " (" + provider2 + ")");
                    }

                    @Override // android.location.LocationListener
                    public void onProviderEnabled(String provider2) {
                        SettingsFragment.LOG.info("provider enabled (" + provider2 + ")");
                    }

                    @Override // android.location.LocationListener
                    public void onProviderDisabled(String provider2) {
                        SettingsFragment.LOG.info("provider disabled (" + provider2 + ")");
                        GB.toast(SettingsFragment.this.requireContext(), SettingsFragment.this.getString(R.string.toast_enable_networklocationprovider), 3000, 0);
                    }
                }, (Looper) null);
                return true;
            }
            LOG.warn("No location provider found, did you deny location permission?");
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$11$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m557x4560e377(Preference preference, Object newVal) {
            GBApplication.getPrefs().getPreferences().edit().putString("weather_cityid", null).apply();
            Intent intent = new Intent("GB_UPDATE_WEATHER");
            intent.setPackage(BuildConfig.APPLICATION_ID);
            requireContext().sendBroadcast(intent);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$12$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m558x38f067b8(Preference preference) {
            Intent i = new Intent("android.intent.action.CREATE_DOCUMENT");
            i.setType("application/x-sqlite3");
            i.addCategory("android.intent.category.OPENABLE");
            i.putExtra("android.intent.extra.TITLE", "Gadgetbridge.db");
            i.addFlags(66);
            String title = requireContext().getApplicationContext().getString(R.string.choose_auto_export_location);
            startActivityForResult(Intent.createChooser(i, title), EXPORT_LOCATION_FILE_REQUEST_CODE);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$13$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m559x2c7febf9(Preference preference, Object autoExportInterval) {
            String summary = String.format(requireContext().getApplicationContext().getString(R.string.pref_summary_auto_export_interval), Integer.valueOf((String) autoExportInterval));
            preference.setSummary(summary);
            boolean auto_export_enabled = GBApplication.getPrefs().getBoolean(GBPrefs.AUTO_EXPORT_ENABLED, false);
            PeriodicExporter.scheduleAlarm(requireContext().getApplicationContext(), Integer.valueOf((String) autoExportInterval), auto_export_enabled);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$14$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m560x200f703a(Preference preference, Object autoExportEnabled) {
            int autoExportInterval = GBApplication.getPrefs().getInt(GBPrefs.AUTO_EXPORT_INTERVAL, 0);
            PeriodicExporter.scheduleAlarm(requireContext().getApplicationContext(), Integer.valueOf(autoExportInterval), ((Boolean) autoExportEnabled).booleanValue());
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$15$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m561x139ef47b(Preference preference, Object autoFetchInterval) {
            String summary = String.format(requireContext().getApplicationContext().getString(R.string.pref_auto_fetch_limit_fetches_summary), Integer.valueOf((String) autoFetchInterval));
            preference.setSummary(summary);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$16$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m562x72e78bc(Preference preference) {
            Intent enableIntent = new Intent(requireContext(), (Class<?>) DashboardPreferencesActivity.class);
            startActivity(enableIntent);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$17$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m563xfabdfcfd(Preference preference) {
            Intent enableIntent = new Intent(requireContext(), (Class<?>) SleepAsAndroidPreferencesActivity.class);
            startActivity(enableIntent);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$18$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m564xee4d813e(Preference preference) {
            Intent enableIntent = new Intent(requireContext(), (Class<?>) NotificationManagementActivity.class);
            startActivity(enableIntent);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: id.icapps.savera.activities.SettingsActivity$SettingsFragment$3, reason: invalid class name */
        /* loaded from: classes5.dex */
        public class AnonymousClass3 implements Preference.OnPreferenceChangeListener {
            final /* synthetic */ Preference val$amoled_black;

            AnonymousClass3(Preference preference) {
                this.val$amoled_black = preference;
            }

            @Override // androidx.preference.Preference.OnPreferenceChangeListener
            public boolean onPreferenceChange(Preference preference, Object newVal) {
                String val = newVal.toString();
                if (this.val$amoled_black != null) {
                    if (val.equals("light")) {
                        this.val$amoled_black.setEnabled(false);
                    } else {
                        this.val$amoled_black.setEnabled(true);
                    }
                }
                if (!val.equals(SettingsFragment.this.requireContext().getString(R.string.pref_theme_value_dynamic)) || DynamicColors.isDynamicColorAvailable()) {
                    SettingsFragment.this.sendThemeChangeIntent();
                } else {
                    new MaterialAlertDialogBuilder(SettingsFragment.this.requireContext()).setTitle(R.string.warning).setMessage(R.string.pref_theme_dynamic_colors_not_available_warning).setIcon(R.drawable.ic_warning).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$3$$ExternalSyntheticLambda0
                        @Override // android.content.DialogInterface.OnClickListener
                        public final void onClick(DialogInterface dialogInterface, int i) {
                            SettingsActivity.SettingsFragment.AnonymousClass3.this.m575x80559015(dialogInterface, i);
                        }
                    }).show();
                }
                return true;
            }

            /* JADX INFO: Access modifiers changed from: package-private */
            /* renamed from: lambda$onPreferenceChange$0$id-icapps-savera-activities-SettingsActivity$SettingsFragment$3, reason: not valid java name */
            public /* synthetic */ void m575x80559015(DialogInterface dialog, int whichButton) {
                SettingsFragment.this.sendThemeChangeIntent();
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$19$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m565xe1dd057f(Preference preference) {
            Intent enableIntent = new Intent(requireContext(), (Class<?>) DiscoveryPairingPreferenceActivity.class);
            startActivity(enableIntent);
            return true;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$22$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ boolean m568xb7516b97(Preference preference) {
            LinearLayout outerLayout = new LinearLayout(requireContext());
            outerLayout.setOrientation(1);
            LinearLayout innerLayout = new LinearLayout(requireContext());
            innerLayout.setOrientation(0);
            innerLayout.setPadding(20, 0, 20, 0);
            Spinner selectionListSpinner = new Spinner(requireContext());
            String[] appListArray = getResources().getStringArray(R.array.fitness_tracking_apps_package_names);
            ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, appListArray);
            selectionListSpinner.setAdapter((SpinnerAdapter) spinnerArrayAdapter);
            this.fitnessAppSelectionListSpinnerFirstRun = 0;
            addListenerOnSpinnerDeviceSelection(selectionListSpinner);
            Prefs prefs1 = GBApplication.getPrefs();
            String packageName = prefs1.getString("opentracks_packagename", "de.dennisguse.opentracks");
            int i = 0;
            while (true) {
                if (i >= appListArray.length) {
                    break;
                }
                if (!appListArray[i].equals(packageName)) {
                    i++;
                } else {
                    selectionListSpinner.setSelection(i);
                    break;
                }
            }
            this.fitnessAppEditText = new EditText(requireContext());
            this.fitnessAppEditText.setText(packageName);
            innerLayout.addView(this.fitnessAppEditText);
            outerLayout.addView(selectionListSpinner);
            outerLayout.addView(innerLayout);
            new MaterialAlertDialogBuilder(requireContext()).setCancelable(true).setTitle(R.string.pref_title_opentracks_packagename).setView((View) outerLayout).setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda12
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    SettingsActivity.SettingsFragment.this.m567xd0326315(dialogInterface, i2);
                }
            }).setNegativeButton(R.string.Cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.SettingsActivity$SettingsFragment$$ExternalSyntheticLambda13
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    SettingsActivity.SettingsFragment.lambda$onCreatePreferences$21(dialogInterface, i2);
                }
            }).show();
            return false;
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: lambda$onCreatePreferences$20$id-icapps-savera-activities-SettingsActivity$SettingsFragment, reason: not valid java name */
        public /* synthetic */ void m567xd0326315(DialogInterface dialog, int which) {
            SharedPreferences.Editor editor = GBApplication.getPrefs().getPreferences().edit();
            editor.putString("opentracks_packagename", this.fitnessAppEditText.getText().toString());
            editor.apply();
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public static /* synthetic */ void lambda$onCreatePreferences$21(DialogInterface dialog, int which) {
        }

        private void addListenerOnSpinnerDeviceSelection(Spinner spinner) {
            spinner.setOnItemSelectedListener(new CustomOnDeviceSelectedListener());
        }

        /* loaded from: classes5.dex */
        public class CustomOnDeviceSelectedListener implements AdapterView.OnItemSelectedListener {
            public CustomOnDeviceSelectedListener() {
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id2) {
                if (SettingsFragment.access$104(SettingsFragment.this) > 1) {
                    SettingsFragment.this.fitnessAppEditText.setText(parent.getItemAtPosition(pos).toString());
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> arg0) {
            }
        }

        @Override // androidx.fragment.app.Fragment
        public void onActivityResult(int requestCode, int resultCode, Intent intent) {
            if (requestCode == EXPORT_LOCATION_FILE_REQUEST_CODE && intent != null) {
                Uri uri = intent.getData();
                requireContext().getContentResolver().takePersistableUriPermission(uri, 2);
                GBApplication.getPrefs().getPreferences().edit().putString(GBPrefs.AUTO_EXPORT_LOCATION, uri.toString()).apply();
                String summary = getAutoExportLocationSummary();
                findPreference(GBPrefs.AUTO_EXPORT_LOCATION).setSummary(summary);
                boolean autoExportEnabled = GBApplication.getPrefs().getBoolean(GBPrefs.AUTO_EXPORT_ENABLED, false);
                int autoExportPeriod = GBApplication.getPrefs().getInt(GBPrefs.AUTO_EXPORT_INTERVAL, 0);
                PeriodicExporter.scheduleAlarm(requireContext().getApplicationContext(), Integer.valueOf(autoExportPeriod), autoExportEnabled);
            }
        }

        public String getAutoExportLocationSummary() {
            String autoExportLocation = GBApplication.getPrefs().getString(GBPrefs.AUTO_EXPORT_LOCATION, null);
            if (autoExportLocation == null) {
                return "";
            }
            Uri uri = Uri.parse(autoExportLocation);
            try {
                return AndroidUtils.getFilePath(requireContext().getApplicationContext(), uri);
            } catch (IllegalArgumentException e) {
                try {
                    Cursor cursor = requireContext().getContentResolver().query(uri, new String[]{"_display_name"}, null, null, null, null);
                    if (cursor != null && cursor.moveToFirst()) {
                        return cursor.getString(cursor.getColumnIndex("_display_name"));
                    }
                } catch (Exception e2) {
                    LOG.warn("fuck");
                }
                return "";
            }
        }

        private void invokeLater(Runnable runnable) {
            getListView().post(runnable);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLocationPreferences(Location location) {
            String latitude = String.format(Locale.US, "%.6g", Double.valueOf(location.getLatitude()));
            String longitude = String.format(Locale.US, "%.6g", Double.valueOf(location.getLongitude()));
            LOG.info("got location. Lat: {} Lng: {}", latitude, longitude);
            GB.toast(requireContext(), getString(R.string.toast_aqurired_networklocation), ActivityUser.defaultUserCaloriesBurntGoal, 0);
            GBApplication.getPrefs().getPreferences().edit().putString("location_latitude", latitude).putString("location_longitude", longitude).apply();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void sendThemeChangeIntent() {
            Intent intent = new Intent();
            intent.setAction(GBApplication.ACTION_THEME_CHANGE);
            LocalBroadcastManager.getInstance(requireContext()).sendBroadcast(intent);
        }
    }
}

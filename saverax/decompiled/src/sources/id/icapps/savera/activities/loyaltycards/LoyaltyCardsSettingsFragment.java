package id.icapps.savera.activities.loyaltycards;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.preference.ListPreference;
import androidx.preference.MultiSelectListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import id.icapps.savera.R;
import id.icapps.savera.activities.AbstractPreferenceFragment;
import id.icapps.savera.capabilities.loyaltycards.CatimaContentProvider;
import id.icapps.savera.capabilities.loyaltycards.CatimaManager;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.GB;
import id.icapps.savera.util.StringUtils;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes10.dex */
public class LoyaltyCardsSettingsFragment extends AbstractPreferenceFragment {
    static final String FRAGMENT_TAG = "LOYALTY_CARDS_SETTINGS_FRAGMENT";
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) LoyaltyCardsSettingsFragment.class);
    private GBDevice device;

    private void setSettingsFileSuffix(String settingsFileSuffix) {
        Bundle args = new Bundle();
        args.putString("settingsFileSuffix", settingsFileSuffix);
        setArguments(args);
    }

    private void setDevice(GBDevice device) {
        Bundle args = getArguments() != null ? getArguments() : new Bundle();
        args.putParcelable(GBDevice.EXTRA_DEVICE, device);
        setArguments(args);
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        Bundle arguments = getArguments();
        if (arguments == null) {
            return;
        }
        String settingsFileSuffix = arguments.getString("settingsFileSuffix", null);
        this.device = (GBDevice) arguments.getParcelable(GBDevice.EXTRA_DEVICE);
        if (settingsFileSuffix == null) {
            return;
        }
        getPreferenceManager().setSharedPreferencesName("devicesettings_" + settingsFileSuffix);
        setPreferencesFromResource(R.xml.loyalty_cards, rootKey);
        reloadPreferences(null);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static LoyaltyCardsSettingsFragment newInstance(GBDevice device) {
        String settingsFileSuffix = device.getAddress();
        LoyaltyCardsSettingsFragment fragment = new LoyaltyCardsSettingsFragment();
        fragment.setSettingsFileSuffix(settingsFileSuffix);
        fragment.setDevice(device);
        return fragment;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void reloadPreferences(String catimaPackageName) {
        final String finalCatimaPackageName;
        final CatimaManager catimaManager = new CatimaManager(requireContext());
        List<CharSequence> installedCatimaPackages = catimaManager.findInstalledCatimaPackages();
        boolean catimaInstalled = !installedCatimaPackages.isEmpty();
        final ListPreference catimaPackagePreference = (ListPreference) findPreference(LoyaltyCardsSettingsConst.LOYALTY_CARDS_CATIMA_PACKAGE);
        boolean z = false;
        if (catimaPackagePreference != null) {
            catimaPackagePreference.setEntries((CharSequence[]) installedCatimaPackages.toArray(new CharSequence[0]));
            catimaPackagePreference.setEntryValues((CharSequence[]) installedCatimaPackages.toArray(new CharSequence[0]));
            catimaPackagePreference.setVisible(installedCatimaPackages.size() > 1);
            catimaPackagePreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: id.icapps.savera.activities.loyaltycards.LoyaltyCardsSettingsFragment$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return LoyaltyCardsSettingsFragment.this.m626xb3c0207c(preference, obj);
                }
            });
            if (catimaInstalled && (StringUtils.isNullOrEmpty(catimaPackagePreference.getValue()) || !installedCatimaPackages.contains(catimaPackagePreference.getValue()))) {
                catimaPackagePreference.setValue(installedCatimaPackages.get(0).toString());
            }
        }
        if (catimaPackageName != null) {
            finalCatimaPackageName = catimaPackageName;
        } else if (catimaPackagePreference != null) {
            finalCatimaPackageName = catimaPackagePreference.getValue();
        } else {
            LOG.warn("This should never happen - catima package not found");
            finalCatimaPackageName = "this.should.never.happen";
        }
        final CatimaContentProvider catima = new CatimaContentProvider(requireContext(), finalCatimaPackageName);
        Preference openCatimaPreference = findPreference(LoyaltyCardsSettingsConst.LOYALTY_CARDS_OPEN_CATIMA);
        if (openCatimaPreference != null) {
            openCatimaPreference.setVisible(catimaInstalled);
            openCatimaPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.loyaltycards.LoyaltyCardsSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return LoyaltyCardsSettingsFragment.this.m627x96ebd3bd(catimaPackagePreference, finalCatimaPackageName, preference);
                }
            });
        }
        Preference catimaNotInstalledPreference = findPreference(LoyaltyCardsSettingsConst.LOYALTY_CARDS_CATIMA_NOT_INSTALLED);
        if (catimaNotInstalledPreference != null) {
            catimaNotInstalledPreference.setVisible(!catimaInstalled);
        }
        Preference installCatimaPreference = findPreference(LoyaltyCardsSettingsConst.LOYALTY_CARDS_INSTALL_CATIMA);
        if (installCatimaPreference != null) {
            installCatimaPreference.setVisible(!catimaInstalled);
            installCatimaPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.loyaltycards.LoyaltyCardsSettingsFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return LoyaltyCardsSettingsFragment.this.m628x7a1786fe(preference);
                }
            });
        }
        boolean permissionGranted = ContextCompat.checkSelfPermission(requireContext(), catima.getReadPermission()) == 0;
        Preference catimaPermissionsPreference = findPreference(LoyaltyCardsSettingsConst.LOYALTY_CARDS_CATIMA_PERMISSIONS);
        if (catimaPermissionsPreference != null) {
            catimaPermissionsPreference.setVisible(catimaInstalled && !permissionGranted);
            catimaPermissionsPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.loyaltycards.LoyaltyCardsSettingsFragment$$ExternalSyntheticLambda3
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return LoyaltyCardsSettingsFragment.this.m629x5d433a3f(catima, preference);
                }
            });
        }
        boolean catimaCompatible = catima.isCatimaCompatible();
        Preference catimaNotCompatiblePreference = findPreference(LoyaltyCardsSettingsConst.LOYALTY_CARDS_CATIMA_NOT_COMPATIBLE);
        if (catimaNotCompatiblePreference != null) {
            catimaNotCompatiblePreference.setVisible(catimaInstalled && permissionGranted && !catimaCompatible);
        }
        Preference syncPreference = findPreference(LoyaltyCardsSettingsConst.LOYALTY_CARDS_SYNC);
        if (syncPreference != null) {
            if (catimaInstalled && catimaCompatible && permissionGranted) {
                z = true;
            }
            syncPreference.setEnabled(z);
            syncPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: id.icapps.savera.activities.loyaltycards.LoyaltyCardsSettingsFragment$$ExternalSyntheticLambda4
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return LoyaltyCardsSettingsFragment.this.m630x406eed80(catimaManager, preference);
                }
            });
        }
        PreferenceCategory headerCatima = (PreferenceCategory) findPreference(LoyaltyCardsSettingsConst.PREF_KEY_HEADER_LOYALTY_CARDS_CATIMA);
        if (headerCatima != null) {
            boolean allHidden = true;
            int i = 0;
            while (true) {
                List<CharSequence> installedCatimaPackages2 = installedCatimaPackages;
                if (i >= headerCatima.getPreferenceCount()) {
                    break;
                }
                if (!headerCatima.getPreference(i).isVisible()) {
                    i++;
                    installedCatimaPackages = installedCatimaPackages2;
                } else {
                    allHidden = false;
                    break;
                }
            }
            headerCatima.setVisible(!allHidden);
        }
        if (catimaInstalled && catimaCompatible && permissionGranted) {
            MultiSelectListPreference syncGroups = (MultiSelectListPreference) findPreference(LoyaltyCardsSettingsConst.LOYALTY_CARDS_SYNC_GROUPS);
            if (syncGroups != null) {
                List<String> groups = catima.getGroups();
                CharSequence[] entries = (CharSequence[]) groups.toArray(new CharSequence[0]);
                syncGroups.setEntries(entries);
                syncGroups.setEntryValues(entries);
                Set<String> values = new HashSet<>(syncGroups.getValues());
                Set<String> toRemove = new HashSet<>();
                for (String group : values) {
                    PreferenceCategory headerCatima2 = headerCatima;
                    if (!groups.contains(group)) {
                        toRemove.add(group);
                    }
                    headerCatima = headerCatima2;
                }
                values.removeAll(toRemove);
                syncGroups.setSummary(TextUtils.join(", ", values));
            }
        }
        boolean allowSync = catimaInstalled && permissionGranted && catimaCompatible;
        PreferenceCategory syncCategory = (PreferenceCategory) findPreference(LoyaltyCardsSettingsConst.PREF_KEY_HEADER_LOYALTY_CARDS_SYNC);
        if (syncCategory != null) {
            for (int i2 = 0; i2 < syncCategory.getPreferenceCount(); i2++) {
                syncCategory.getPreference(i2).setEnabled(allowSync);
            }
        }
        PreferenceCategory syncOptionsCategory = (PreferenceCategory) findPreference(LoyaltyCardsSettingsConst.PREF_KEY_HEADER_LOYALTY_CARDS_SYNC_OPTIONS);
        if (syncOptionsCategory != null) {
            for (int i3 = 0; i3 < syncOptionsCategory.getPreferenceCount(); i3++) {
                syncOptionsCategory.getPreference(i3).setEnabled(allowSync);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reloadPreferences$0$id-icapps-savera-activities-loyaltycards-LoyaltyCardsSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m626xb3c0207c(Preference preference, Object newValue) {
        LOG.info("Catima package preference changed to {}", newValue);
        reloadPreferences((String) newValue);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reloadPreferences$1$id-icapps-savera-activities-loyaltycards-LoyaltyCardsSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m627x96ebd3bd(ListPreference catimaPackagePreference, String finalCatimaPackageName, Preference preference) {
        if (catimaPackagePreference != null) {
            PackageManager packageManager = requireContext().getPackageManager();
            Intent launchIntent = packageManager.getLaunchIntentForPackage(finalCatimaPackageName);
            if (launchIntent != null) {
                startActivity(launchIntent);
                return true;
            }
            return true;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reloadPreferences$2$id-icapps-savera-activities-loyaltycards-LoyaltyCardsSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m628x7a1786fe(Preference preference) {
        installCatima();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reloadPreferences$3$id-icapps-savera-activities-loyaltycards-LoyaltyCardsSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m629x5d433a3f(CatimaContentProvider catima, Preference preference) {
        ActivityCompat.requestPermissions(requireActivity(), new String[]{catima.getReadPermission()}, 0);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$reloadPreferences$4$id-icapps-savera-activities-loyaltycards-LoyaltyCardsSettingsFragment, reason: not valid java name */
    public /* synthetic */ boolean m630x406eed80(CatimaManager catimaManager, Preference preference) {
        catimaManager.sync(this.device);
        return true;
    }

    private void installCatima() {
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("market://details?id=me.hackerchick.catima")));
        } catch (ActivityNotFoundException e) {
            GB.toast(requireContext(), requireContext().getString(R.string.loyalty_cards_install_catima_fail), 1, 2);
        }
    }
}

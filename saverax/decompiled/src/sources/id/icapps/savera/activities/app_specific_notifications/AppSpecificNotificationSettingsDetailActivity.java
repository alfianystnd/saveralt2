package id.icapps.savera.activities.app_specific_notifications;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import id.icapps.savera.R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.adapter.AppSpecificNotificationSettingsAppListAdapter;
import id.icapps.savera.database.AppSpecificNotificationSettingsRepository;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.AppSpecificNotificationSetting;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.AbstractNotificationPattern;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes10.dex */
public class AppSpecificNotificationSettingsDetailActivity extends AbstractGBActivity {
    private DeviceCoordinator mCoordinator;
    private GBDevice mDevice;
    private Spinner mSpinnerLedPattern;
    private Spinner mSpinnerVibrationCount;
    private Spinner mSpinnerVibrationPattern;
    private AppSpecificNotificationSettingsRepository repository = null;
    private String bundleId = null;
    private List<String> mLedPatternValues = new ArrayList();
    private List<String> mVibrationPatternValues = new ArrayList();
    private List<String> mVibrationCountValues = new ArrayList();

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_per_app_setting_detail);
        Button mButtonSave = (Button) findViewById(R.id.buttonSaveSettings);
        Button mButtonDelete = (Button) findViewById(R.id.buttonDeleteSettings);
        this.mSpinnerLedPattern = (Spinner) findViewById(R.id.spinnerLedType);
        this.mSpinnerVibrationPattern = (Spinner) findViewById(R.id.spinnerVibraType);
        this.mSpinnerVibrationCount = (Spinner) findViewById(R.id.spinnerVibraCount);
        this.mDevice = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        this.mCoordinator = this.mDevice.getDeviceCoordinator();
        this.mLedPatternValues.clear();
        for (AbstractNotificationPattern p : this.mCoordinator.getNotificationLedPatterns()) {
            this.mLedPatternValues.add(p.getValue());
        }
        this.mVibrationPatternValues.clear();
        for (AbstractNotificationPattern p2 : this.mCoordinator.getNotificationVibrationPatterns()) {
            this.mVibrationPatternValues.add(p2.getValue());
        }
        this.mVibrationCountValues.clear();
        for (AbstractNotificationPattern p3 : this.mCoordinator.getNotificationVibrationRepetitionPatterns()) {
            this.mVibrationCountValues.add(p3.getValue());
        }
        if (!this.mCoordinator.supportsNotificationLedPatterns()) {
            this.mSpinnerLedPattern.setEnabled(false);
        } else {
            this.mSpinnerLedPattern.setAdapter((SpinnerAdapter) createAdapterFromArrayAddingDefault(this.mCoordinator.getNotificationLedPatterns()));
        }
        if (!this.mCoordinator.supportsNotificationVibrationPatterns()) {
            this.mSpinnerVibrationPattern.setEnabled(false);
        } else {
            this.mSpinnerVibrationPattern.setAdapter((SpinnerAdapter) createAdapterFromArrayAddingDefault(this.mCoordinator.getNotificationVibrationPatterns()));
        }
        if (!this.mCoordinator.supportsNotificationVibrationRepetitionPatterns()) {
            this.mSpinnerVibrationCount.setEnabled(false);
        } else {
            this.mSpinnerVibrationCount.setAdapter((SpinnerAdapter) createAdapterFromArrayAddingDefault(this.mCoordinator.getNotificationVibrationRepetitionPatterns()));
        }
        String title = getIntent().getStringExtra(AppSpecificNotificationSettingsAppListAdapter.STRING_EXTRA_PACKAGE_TITLE);
        setTitle(title);
        this.bundleId = getIntent().getStringExtra("packageName");
        this.repository = new AppSpecificNotificationSettingsRepository(this.mDevice);
        mButtonDelete.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.app_specific_notifications.AppSpecificNotificationSettingsDetailActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AppSpecificNotificationSettingsDetailActivity.this.m581xf0f0a07b(view);
            }
        });
        mButtonSave.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.app_specific_notifications.AppSpecificNotificationSettingsDetailActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AppSpecificNotificationSettingsDetailActivity.this.m582xb94ec51a(view);
            }
        });
        AppSpecificNotificationSetting setting = this.repository.getSettingsForAppId(this.bundleId);
        if (setting != null) {
            if (setting.getLedPattern() != null) {
                int idx = this.mLedPatternValues.indexOf(setting.getLedPattern());
                if (idx >= 0) {
                    this.mSpinnerLedPattern.setSelection(idx + 1);
                }
            } else {
                this.mSpinnerLedPattern.setSelection(0);
            }
            if (setting.getVibrationPattern() != null) {
                int idx2 = this.mVibrationPatternValues.indexOf(setting.getVibrationPattern());
                if (idx2 >= 0) {
                    this.mSpinnerVibrationPattern.setSelection(idx2 + 1);
                }
            } else {
                this.mSpinnerVibrationPattern.setSelection(0);
            }
            if (setting.getVibrationRepetition() != null) {
                int idx3 = this.mVibrationCountValues.indexOf(setting.getVibrationRepetition());
                if (idx3 >= 0) {
                    this.mSpinnerVibrationCount.setSelection(idx3 + 1);
                    return;
                }
                return;
            }
            this.mSpinnerVibrationCount.setSelection(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-app_specific_notifications-AppSpecificNotificationSettingsDetailActivity, reason: not valid java name */
    public /* synthetic */ void m581xf0f0a07b(View view) {
        this.repository.setSettingsForAppId(this.bundleId, null);
        finish();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$1$id-icapps-savera-activities-app_specific_notifications-AppSpecificNotificationSettingsDetailActivity, reason: not valid java name */
    public /* synthetic */ void m582xb94ec51a(View view) {
        saveSettings();
        finish();
    }

    private ArrayAdapter<String> createAdapterFromArrayAddingDefault(AbstractNotificationPattern[] array) {
        List<String> allOptions = new ArrayList<>();
        allOptions.add(getString(R.string.pref_default));
        for (AbstractNotificationPattern s : array) {
            allOptions.add(s.getUserReadableName(getApplicationContext()));
        }
        return new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, allOptions);
    }

    private void saveSettings() {
        String led = null;
        String vibra = null;
        String vibraTimes = null;
        if (this.mSpinnerLedPattern.getSelectedItemPosition() > 0) {
            String led2 = this.mLedPatternValues.get(this.mSpinnerLedPattern.getSelectedItemPosition() - 1);
            led = led2;
        }
        if (this.mSpinnerVibrationPattern.getSelectedItemPosition() > 0) {
            String vibra2 = this.mVibrationPatternValues.get(this.mSpinnerVibrationPattern.getSelectedItemPosition() - 1);
            vibra = vibra2;
        }
        if (this.mSpinnerVibrationCount.getSelectedItemPosition() > 0) {
            String vibraTimes2 = this.mVibrationCountValues.get(this.mSpinnerVibrationCount.getSelectedItemPosition() - 1);
            vibraTimes = vibraTimes2;
        }
        AppSpecificNotificationSetting setting = new AppSpecificNotificationSetting(this.bundleId, 0L, led, vibra, vibraTimes);
        this.repository.setSettingsForAppId(this.bundleId, setting);
    }
}

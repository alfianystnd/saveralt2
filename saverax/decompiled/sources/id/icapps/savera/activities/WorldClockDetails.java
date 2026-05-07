package id.icapps.savera.activities;

import android.R;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.TextView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import id.icapps.savera.C1661R;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.WorldClock;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.StringUtils;
import java.util.TimeZone;

/* loaded from: classes5.dex */
public class WorldClockDetails extends AbstractGBActivity {
    private GBDevice device;
    ArrayAdapter<String> timezoneAdapter;
    private WorldClock worldClock;
    EditText worldClockCode;
    CheckBox worldClockEnabled;
    View worldClockEnabledCard;
    EditText worldClockLabel;
    TextView worldClockTimezone;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_world_clock_details);
        this.worldClock = (WorldClock) getIntent().getSerializableExtra(id.icapps.savera.model.WorldClock.EXTRA_WORLD_CLOCK);
        if (this.worldClock == null) {
            C2505GB.toast("No worldClock provided to WorldClockDetails Activity", 1, 3);
            finish();
            return;
        }
        this.worldClockEnabledCard = findViewById(C1661R.id.card_enabled);
        this.worldClockEnabled = (CheckBox) findViewById(C1661R.id.world_clock_enabled);
        this.worldClockTimezone = (TextView) findViewById(C1661R.id.world_clock_timezone);
        this.worldClockLabel = (EditText) findViewById(C1661R.id.world_clock_label);
        this.worldClockCode = (EditText) findViewById(C1661R.id.world_clock_code);
        this.device = (GBDevice) getIntent().getParcelableExtra(GBDevice.EXTRA_DEVICE);
        if (this.device == null) {
            C2505GB.toast("No device provided to WorldClockDetails Activity", 1, 3);
            finish();
            return;
        }
        DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
        final String[] timezoneIDs = TimeZone.getAvailableIDs();
        this.timezoneAdapter = new ArrayAdapter<>(this, R.layout.simple_list_item_1, timezoneIDs);
        View cardTimezone = findViewById(C1661R.id.card_timezone);
        cardTimezone.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.WorldClockDetails.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                new MaterialAlertDialogBuilder(WorldClockDetails.this).setAdapter((ListAdapter) WorldClockDetails.this.timezoneAdapter, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.WorldClockDetails.1.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i) {
                        WorldClockDetails.this.worldClock.setTimeZoneId(timezoneIDs[i]);
                        WorldClockDetails.this.updateUiFromWorldClock();
                    }
                }).create().show();
            }
        });
        if (coordinator.supportsDisabledWorldClocks()) {
            this.worldClockEnabled.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: id.icapps.savera.activities.WorldClockDetails$$ExternalSyntheticLambda0
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                    WorldClockDetails.this.m1173lambda$onCreate$0$idicappssaveraactivitiesWorldClockDetails(compoundButton, z);
                }
            });
        } else {
            this.worldClockEnabledCard.setVisibility(8);
        }
        this.worldClockLabel.setFilters(new InputFilter[]{new InputFilter.LengthFilter(coordinator.getWorldClocksLabelLength())});
        this.worldClockLabel.addTextChangedListener(new TextWatcher() { // from class: id.icapps.savera.activities.WorldClockDetails.2
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                WorldClockDetails.this.worldClock.setLabel(s.toString());
            }
        });
        this.worldClockCode.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
        this.worldClockCode.addTextChangedListener(new TextWatcher() { // from class: id.icapps.savera.activities.WorldClockDetails.3
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                WorldClockDetails.this.worldClock.setCode(s.toString());
            }
        });
        FloatingActionButton fab = (FloatingActionButton) findViewById(C1661R.id.fab_save);
        fab.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.WorldClockDetails.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                WorldClockDetails.this.updateWorldClock();
                WorldClockDetails.this.setResult(1);
                WorldClockDetails.this.finish();
            }
        });
        updateUiFromWorldClock();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-WorldClockDetails, reason: not valid java name */
    public /* synthetic */ void m1173lambda$onCreate$0$idicappssaveraactivitiesWorldClockDetails(CompoundButton buttonView, boolean isChecked) {
        this.worldClock.setEnabled(Boolean.valueOf(isChecked));
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == 16908332) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateWorldClock() {
        DBHelper.store(this.worldClock);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putSerializable("worldClock", this.worldClock);
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        this.worldClock = (WorldClock) savedInstanceState.getSerializable("worldClock");
        updateUiFromWorldClock();
    }

    public void updateUiFromWorldClock() {
        DeviceCoordinator coordinator = this.device.getDeviceCoordinator();
        int maxLabelLength = coordinator.getWorldClocksLabelLength();
        this.worldClockEnabled.setChecked(this.worldClock.getEnabled() == null || this.worldClock.getEnabled().booleanValue());
        String oldTimezone = this.worldClockTimezone.getText().toString();
        this.worldClockTimezone.setText(this.worldClock.getTimeZoneId());
        if (!StringUtils.isNullOrEmpty(oldTimezone) && !oldTimezone.equals(this.worldClock.getTimeZoneId())) {
            String[] oldTimezoneParts = oldTimezone.split("/");
            String[] newTimezoneParts = this.worldClock.getTimeZoneId().split("/");
            String newLabel = StringUtils.truncate(newTimezoneParts[newTimezoneParts.length - 1], maxLabelLength);
            String oldLabel = StringUtils.truncate(oldTimezoneParts[oldTimezoneParts.length - 1], maxLabelLength);
            String userLabel = this.worldClockLabel.getText().toString();
            if (StringUtils.isNullOrEmpty(userLabel) || userLabel.equals(oldLabel)) {
                this.worldClock.setLabel(newLabel);
            }
            String newCode = StringUtils.truncate(newLabel, 3).toUpperCase();
            String oldCode = StringUtils.truncate(oldLabel, 3).toUpperCase();
            String userCode = this.worldClockCode.getText().toString();
            if (StringUtils.isNullOrEmpty(userCode) || userCode.equals(oldCode)) {
                this.worldClock.setCode(newCode);
            }
        }
        this.worldClockLabel.setText(this.worldClock.getLabel());
        this.worldClockCode.setText(this.worldClock.getCode());
    }
}

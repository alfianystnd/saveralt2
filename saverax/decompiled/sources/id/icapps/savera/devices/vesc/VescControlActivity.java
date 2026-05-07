package id.icapps.savera.devices.vesc;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.service.devices.vesc.VescDeviceSupport;
import id.icapps.savera.util.Prefs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes14.dex */
public class VescControlActivity extends AbstractGBActivity {
    private static final String TAG = "VescControlActivity";
    EditText breakCurrentEditText;
    LocalBroadcastManager localBroadcastManager;
    Prefs preferences;
    EditText rpmEditText;
    private boolean volumeKeyPressed = false;
    private boolean volumeKeysControl = false;
    private int currentRPM = 0;
    private int currentBreakCurrentMa = 0;
    private Logger logger = LoggerFactory.getLogger(getClass());
    private final int DELAY_SAVE = 1000;
    final String PREFS_KEY_LAST_RPM = "VESC_LAST_RPM";
    final String PREFS_KEY_LAST_BREAK_CURRENT = "VESC_LAST_BREAK_CURRENT";
    Runnable rpmSaveRunnable = new Runnable() { // from class: id.icapps.savera.devices.vesc.VescControlActivity.1
        @Override // java.lang.Runnable
        public void run() {
            VescControlActivity.this.preferences.getPreferences().edit().putInt("VESC_LAST_RPM", VescControlActivity.this.currentRPM).apply();
        }
    };
    Runnable breakCurrentSaveRunnable = new Runnable() { // from class: id.icapps.savera.devices.vesc.VescControlActivity.2
        @Override // java.lang.Runnable
        public void run() {
            VescControlActivity.this.preferences.getPreferences().edit().putInt("VESC_LAST_BREAK_CURRENT", VescControlActivity.this.currentBreakCurrentMa).apply();
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_vesc_control);
        this.localBroadcastManager = LocalBroadcastManager.getInstance(this);
        this.preferences = GBApplication.getPrefs();
        initViews();
        restoreValues();
    }

    private void restoreValues() {
        this.rpmEditText.setText(String.valueOf(this.preferences.getInt("VESC_LAST_RPM", 0)));
        this.breakCurrentEditText.setText(String.valueOf(this.preferences.getInt("VESC_LAST_BREAK_CURRENT", 0) / 1000));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        setCurrent(0);
    }

    private boolean handleKeyPress(int keyCode, boolean isPressed) {
        if (!this.volumeKeysControl) {
            return false;
        }
        if (keyCode != 24 && keyCode != 25) {
            return false;
        }
        if (this.volumeKeyPressed == isPressed) {
            return true;
        }
        this.volumeKeyPressed = isPressed;
        this.logger.debug("volume " + (keyCode == 25 ? "down" : "up") + (isPressed ? " pressed" : " released"));
        if (!isPressed) {
            setCurrent(0);
            return true;
        }
        if (keyCode == 24) {
            setRPM(this.currentRPM);
        } else {
            setBreakCurrent(this.currentBreakCurrentMa);
        }
        return true;
    }

    private void initViews() {
        ((CheckBox) findViewById(C1661R.id.vesc_control_checkbox_volume_keys)).setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: id.icapps.savera.devices.vesc.VescControlActivity.3
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                VescControlActivity.this.volumeKeysControl = isChecked;
                if (!isChecked) {
                    VescControlActivity.this.setRPM(0);
                }
            }
        });
        this.rpmEditText = (EditText) findViewById(C1661R.id.vesc_control_input_rpm);
        this.rpmEditText.addTextChangedListener(new TextWatcher() { // from class: id.icapps.savera.devices.vesc.VescControlActivity.4
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                VescControlActivity.this.rpmEditText.removeCallbacks(VescControlActivity.this.rpmSaveRunnable);
                VescControlActivity.this.rpmEditText.postDelayed(VescControlActivity.this.rpmSaveRunnable, 1000L);
                String text = s.toString();
                if (text.isEmpty()) {
                    VescControlActivity.this.currentRPM = 0;
                } else {
                    VescControlActivity.this.currentRPM = Integer.parseInt(text);
                }
            }
        });
        this.breakCurrentEditText = (EditText) findViewById(C1661R.id.vesc_control_input_break_current);
        this.breakCurrentEditText.addTextChangedListener(new TextWatcher() { // from class: id.icapps.savera.devices.vesc.VescControlActivity.5
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                VescControlActivity.this.breakCurrentEditText.removeCallbacks(VescControlActivity.this.breakCurrentSaveRunnable);
                VescControlActivity.this.breakCurrentEditText.postDelayed(VescControlActivity.this.breakCurrentSaveRunnable, 1000L);
                String text = s.toString();
                if (text.isEmpty()) {
                    VescControlActivity.this.currentBreakCurrentMa = 0;
                    return;
                }
                try {
                    VescControlActivity.this.currentBreakCurrentMa = Integer.parseInt(text) * 1000;
                } catch (NumberFormatException e) {
                    VescControlActivity.this.currentBreakCurrentMa = 0;
                }
            }
        });
        View.OnTouchListener controlTouchListener = new View.OnTouchListener() { // from class: id.icapps.savera.devices.vesc.VescControlActivity.6
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == 0) {
                    if (v.getId() == C1661R.id.vesc_control_button_fwd) {
                        VescControlActivity.this.setRPM(VescControlActivity.this.currentRPM);
                    } else {
                        VescControlActivity.this.setBreakCurrent(VescControlActivity.this.currentBreakCurrentMa);
                    }
                } else {
                    if (event.getAction() != 1) {
                        return false;
                    }
                    VescControlActivity.this.setCurrent(0);
                }
                return true;
            }
        };
        findViewById(C1661R.id.vesc_control_button_fwd).setOnTouchListener(controlTouchListener);
        findViewById(C1661R.id.vesc_control_button_break).setOnTouchListener(controlTouchListener);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setBreakCurrent(int breakCurrentMa) {
        this.logger.debug("setting break current to {}", Integer.valueOf(breakCurrentMa));
        Intent intent = new Intent(VescDeviceSupport.COMMAND_SET_BREAK_CURRENT);
        intent.putExtra(VescDeviceSupport.EXTRA_CURRENT, breakCurrentMa);
        sendLocalBroadcast(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setCurrent(int currentMa) {
        this.logger.debug("setting current to {}", Integer.valueOf(currentMa));
        Intent intent = new Intent(VescDeviceSupport.COMMAND_SET_CURRENT);
        intent.putExtra(VescDeviceSupport.EXTRA_CURRENT, currentMa);
        sendLocalBroadcast(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setRPM(int rpm) {
        this.logger.debug("setting rpm to {}", Integer.valueOf(rpm));
        Intent intent = new Intent(VescDeviceSupport.COMMAND_SET_RPM);
        intent.putExtra(VescDeviceSupport.EXTRA_RPM, rpm);
        sendLocalBroadcast(intent);
    }

    private void sendLocalBroadcast(Intent intent) {
        this.localBroadcastManager.sendBroadcast(intent);
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        return handleKeyPress(keyCode, false);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        return handleKeyPress(keyCode, true);
    }
}

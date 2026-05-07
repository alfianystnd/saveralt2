package id.icapps.savera.devices.supercars;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.devices.supercars.JoystickView;
import id.icapps.savera.devices.supercars.SuperCarsConstants;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.service.devices.supercars.SuperCarsSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes5.dex */
public class ControlActivity extends AbstractGBActivity implements JoystickView.JoystickListener {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) ControlActivity.class);
    TextView batteryPercentage;
    private GBDevice device;
    LocalBroadcastManager localBroadcastManager;
    CountDownTimer periodicDataSenderRunner;
    boolean periodicDataSenderRunnerIsRunning = false;
    boolean lights = false;
    boolean blinking = false;
    boolean turbo = false;
    int stepCounter = 0;
    SuperCarsConstants.Direction direction = SuperCarsConstants.Direction.CENTER;
    SuperCarsConstants.Movement movement = SuperCarsConstants.Movement.IDLE;
    SuperCarsConstants.Speed speed = SuperCarsConstants.Speed.NORMAL;
    SuperCarsConstants.Light light = SuperCarsConstants.Light.OFF;
    SuperCarsConstants.Tricks tricks = SuperCarsConstants.Tricks.OFF;
    BroadcastReceiver commandReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.supercars.ControlActivity.9
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            ControlActivity.LOG.debug("device receiver received " + intent.getAction());
            if (intent.getAction().equals(GBDevice.ACTION_DEVICE_CHANGED)) {
                GBDevice newDevice = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                if (newDevice.equals(ControlActivity.this.device)) {
                    ControlActivity.this.device = newDevice;
                    ControlActivity.this.setBatteryLabel();
                }
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_supercars_control);
        Intent intent = getIntent();
        Bundle bundle = intent.getExtras();
        if (bundle != null) {
            this.device = (GBDevice) bundle.getParcelable(GBDevice.EXTRA_DEVICE);
            CheckBox turboMode = (CheckBox) findViewById(C1661R.id.turboMode);
            final CheckBox lightsOn = (CheckBox) findViewById(C1661R.id.lightsOn);
            final CheckBox lightsBlinking = (CheckBox) findViewById(C1661R.id.lightsBlinking);
            this.batteryPercentage = (TextView) findViewById(C1661R.id.battery_percentage_label);
            setBatteryLabel();
            this.localBroadcastManager = LocalBroadcastManager.getInstance(this);
            IntentFilter filter = new IntentFilter();
            filter.addAction(GBDevice.ACTION_DEVICE_CHANGED);
            this.localBroadcastManager.registerReceiver(this.commandReceiver, filter);
            turboMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: id.icapps.savera.devices.supercars.ControlActivity.1
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    ControlActivity.this.turbo = isChecked;
                }
            });
            lightsOn.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: id.icapps.savera.devices.supercars.ControlActivity.2
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked && lightsBlinking.isChecked()) {
                        lightsBlinking.setChecked(false);
                        ControlActivity.this.blinking = false;
                    }
                    ControlActivity.this.lights = isChecked;
                    ControlActivity.this.setLights();
                }
            });
            lightsBlinking.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: id.icapps.savera.devices.supercars.ControlActivity.3
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked && lightsOn.isChecked()) {
                        lightsOn.setChecked(false);
                        ControlActivity.this.lights = false;
                    }
                    ControlActivity.this.blinking = isChecked;
                    ControlActivity.this.setLights();
                }
            });
            ImageButton trick1 = (ImageButton) findViewById(C1661R.id.trick1);
            ImageButton trick2 = (ImageButton) findViewById(C1661R.id.trick2);
            ImageButton trick3 = (ImageButton) findViewById(C1661R.id.trick3);
            ImageButton trick4 = (ImageButton) findViewById(C1661R.id.trick4);
            trick1.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.supercars.ControlActivity.4
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    ControlActivity.this.tricks = SuperCarsConstants.Tricks.CIRCLE_LEFT;
                    ControlActivity.this.stepCounter = 0;
                }
            });
            trick2.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.supercars.ControlActivity.5
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    ControlActivity.this.tricks = SuperCarsConstants.Tricks.CIRCLE_RIGHT;
                    ControlActivity.this.stepCounter = 0;
                }
            });
            trick3.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.supercars.ControlActivity.6
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    ControlActivity.this.tricks = SuperCarsConstants.Tricks.U_TURN_LEFT;
                    ControlActivity.this.stepCounter = 0;
                }
            });
            trick4.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.devices.supercars.ControlActivity.7
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    ControlActivity.this.tricks = SuperCarsConstants.Tricks.U_TURN_RIGHT;
                    ControlActivity.this.stepCounter = 0;
                }
            });
            if (!this.periodicDataSenderRunnerIsRunning) {
                periodicDataSender();
                return;
            }
            return;
        }
        throw new IllegalArgumentException("Must provide a device when invoking this activity");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setLights() {
        if (!this.blinking) {
            if (this.lights) {
                this.light = SuperCarsConstants.Light.ON;
                return;
            } else {
                this.light = SuperCarsConstants.Light.OFF;
                return;
            }
        }
        if (this.blinking) {
            if (this.light.equals(SuperCarsConstants.Light.ON)) {
                this.light = SuperCarsConstants.Light.OFF;
            } else {
                this.light = SuperCarsConstants.Light.ON;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setBatteryLabel() {
        String level = this.device.getBatteryLevel() > 0 ? String.format("%1s%%", Integer.valueOf(this.device.getBatteryLevel())) : this.device.getName();
        this.batteryPercentage.setText(level);
    }

    private void sendLocalBroadcast(Intent intent) {
        this.localBroadcastManager.sendBroadcast(intent);
    }

    public void periodicDataSender() {
        this.periodicDataSenderRunner = new CountDownTimer(Long.MAX_VALUE, 100L) { // from class: id.icapps.savera.devices.supercars.ControlActivity.8
            @Override // android.os.CountDownTimer
            public void onTick(long millisUntilFinished) {
                ControlActivity.this.periodicDataSenderRunnerIsRunning = true;
                ControlActivity.this.setLights();
                if (ControlActivity.this.tricks != SuperCarsConstants.Tricks.OFF) {
                    Enum[][] trick_steps = SuperCarsConstants.get_trick(ControlActivity.this.tricks);
                    int steps = trick_steps.length;
                    if (ControlActivity.this.stepCounter < steps) {
                        Enum[] step = trick_steps[ControlActivity.this.stepCounter];
                        ControlActivity.this.movement = (SuperCarsConstants.Movement) step[0];
                        ControlActivity.this.direction = (SuperCarsConstants.Direction) step[1];
                        ControlActivity.this.stepCounter++;
                    } else {
                        ControlActivity.this.tricks = SuperCarsConstants.Tricks.OFF;
                        ControlActivity.this.stepCounter = 0;
                    }
                }
                ControlActivity.this.create_intent_with_data();
            }

            @Override // android.os.CountDownTimer
            public void onFinish() {
                start();
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void create_intent_with_data() {
        Intent intent = new Intent(SuperCarsSupport.COMMAND_DRIVE_CONTROL);
        intent.putExtra(SuperCarsSupport.EXTRA_DIRECTION, this.direction);
        intent.putExtra(SuperCarsSupport.EXTRA_MOVEMENT, this.movement);
        intent.putExtra(SuperCarsSupport.EXTRA_SPEED, this.speed);
        intent.putExtra(SuperCarsSupport.EXTRA_LIGHT, this.light);
        sendLocalBroadcast(intent);
    }

    @Override // id.icapps.savera.devices.supercars.JoystickView.JoystickListener
    public void onJoystickMoved(float xPercent, float yPercent, int id2) {
        this.tricks = SuperCarsConstants.Tricks.OFF;
        this.stepCounter = 0;
        if (yPercent < 0.2d && yPercent != 0.0f) {
            this.movement = SuperCarsConstants.Movement.UP;
        } else if (yPercent > 0.2d) {
            this.movement = SuperCarsConstants.Movement.DOWN;
        } else {
            this.movement = SuperCarsConstants.Movement.IDLE;
        }
        if (xPercent < -0.5d) {
            this.direction = SuperCarsConstants.Direction.LEFT;
        } else if (xPercent > 0.5d) {
            this.direction = SuperCarsConstants.Direction.RIGHT;
        } else {
            this.direction = SuperCarsConstants.Direction.CENTER;
        }
        if (this.turbo) {
            this.speed = SuperCarsConstants.Speed.TURBO;
        } else {
            this.speed = SuperCarsConstants.Speed.NORMAL;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        this.periodicDataSenderRunner.cancel();
        this.periodicDataSenderRunnerIsRunning = false;
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.commandReceiver);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPostResume() {
        super.onPostResume();
        if (!this.periodicDataSenderRunnerIsRunning) {
            this.periodicDataSenderRunner.start();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        this.periodicDataSenderRunner.cancel();
        this.periodicDataSenderRunnerIsRunning = false;
    }
}

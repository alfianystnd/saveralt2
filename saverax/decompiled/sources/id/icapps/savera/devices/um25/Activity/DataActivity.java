package id.icapps.savera.devices.um25.Activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBActivity;
import id.icapps.savera.service.devices.um25.Data.MeasurementData;
import id.icapps.savera.service.devices.um25.Support.UM25Support;
import id.icapps.savera.util.C2505GB;
import java.lang.reflect.Field;
import java.util.HashMap;

/* loaded from: classes6.dex */
public class DataActivity extends AbstractGBActivity {
    private TextView chargeDurationTextView;
    private HashMap<Integer, TextView> valueViews = new HashMap<>(ValueDisplay.values().length);
    private BroadcastReceiver measurementReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.devices.um25.Activity.DataActivity.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            MeasurementData data = (MeasurementData) intent.getSerializableExtra(UM25Support.EXTRA_KEY_MEASUREMENT_DATA);
            DataActivity.this.displayMeasurementData(data);
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes6.dex */
    public enum ValueDisplay {
        VOLTAGE("voltage", "%.3fV", C1661R.id.um25_text_voltage, 1000.0f),
        CURRENT("current", "%.4fA", C1661R.id.um25_text_current, 10000.0f),
        CURRENT_SUM("chargedCurrent", "%.0fmAh", C1661R.id.um25_text_current_sum, 1.0f),
        WATTAGE("wattage", "%.3fW", C1661R.id.um25_text_wattage, 1000.0f),
        WATTAGE_SUM("chargedWattage", "%.3fWh", C1661R.id.um25_text_wattage_sum, 1000.0f),
        TEMPERATURE_CELCIUS("temperatureCelcius", "%.0f°", C1661R.id.um25_text_temperature, 1.0f),
        CABLE_RESISTANCE("cableResistance", "%.1fΩ", C1661R.id.um25_cable_resistance, 10.0f);

        private float divisor;
        private String formatString;
        private int textViewResource;
        private String variableName;

        ValueDisplay(String variableName, String formatString, int textViewResource, float divisor) {
            this.variableName = variableName;
            this.formatString = formatString;
            this.textViewResource = textViewResource;
            this.divisor = divisor;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(C1661R.layout.activity_um25_data);
        this.chargeDurationTextView = (TextView) findViewById(C1661R.id.um25_text_charge_duration);
        TextView wattHoursTextView = (TextView) findViewById(C1661R.id.um25_text_wattage_sum);
        TextView currentAccumulatedTextView = (TextView) findViewById(C1661R.id.um25_text_current_sum);
        View.OnLongClickListener longClickListener = new View.OnLongClickListener() { // from class: id.icapps.savera.devices.um25.Activity.DataActivity.1
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                C2505GB.toast("resetting", 0, 1);
                LocalBroadcastManager.getInstance(DataActivity.this).sendBroadcast(new Intent(UM25Support.ACTION_RESET_STATS));
                return true;
            }
        };
        this.chargeDurationTextView.setOnLongClickListener(longClickListener);
        wattHoursTextView.setOnLongClickListener(longClickListener);
        currentAccumulatedTextView.setOnLongClickListener(longClickListener);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        LocalBroadcastManager.getInstance(this).registerReceiver(this.measurementReceiver, new IntentFilter(UM25Support.ACTION_MEASUREMENT_TAKEN));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(this.measurementReceiver);
        for (TextView view : this.valueViews.values()) {
            view.setText("-");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void displayMeasurementData(MeasurementData data) {
        for (ValueDisplay display : ValueDisplay.values()) {
            try {
                TextView textView = this.valueViews.get(Integer.valueOf(display.textViewResource));
                if (textView == null) {
                    HashMap<Integer, TextView> hashMap = this.valueViews;
                    Integer valueOf = Integer.valueOf(display.textViewResource);
                    TextView textView2 = (TextView) findViewById(display.textViewResource);
                    textView = textView2;
                    hashMap.put(valueOf, textView2);
                }
                Field field = data.getClass().getDeclaredField(display.variableName);
                field.setAccessible(true);
                float value = ((Integer) field.get(data)).intValue() / display.divisor;
                String result = String.format(display.formatString, Float.valueOf(value));
                textView.setText(result);
            } catch (IllegalAccessException | NoSuchFieldException e) {
                e.printStackTrace();
            }
        }
        int durationSeconds = data.getChargingSeconds();
        int hours = durationSeconds / 3600;
        int minutes = (durationSeconds % 3600) / 60;
        int seconds = durationSeconds % 60;
        String timeString = String.format("%02d:%02d:%02d", Integer.valueOf(hours), Integer.valueOf(minutes), Integer.valueOf(seconds));
        int thresholdCurrent = data.getThresholdCurrent();
        int current = data.getCurrent() / 10;
        this.chargeDurationTextView.setTextColor(current > thresholdCurrent ? -10053376 : -3407872);
        this.chargeDurationTextView.setText(timeString);
    }
}

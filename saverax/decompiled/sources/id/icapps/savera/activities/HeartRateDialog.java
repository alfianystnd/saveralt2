package id.icapps.savera.activities;

import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import id.icapps.savera.C1661R;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivitySample;
import id.icapps.savera.model.DeviceService;
import id.icapps.savera.model.HeartRateSample;
import java.io.Serializable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Objects;

/* loaded from: classes5.dex */
public class HeartRateDialog extends Dialog {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) HeartRateDialog.class);
    private final GBDevice device;
    TextView heart_rate_dialog_label;
    RelativeLayout heart_rate_dialog_loading_layout;
    LinearLayout heart_rate_dialog_results_layout;
    LinearLayout heart_rate_hr;
    LinearLayout heart_rate_pressure;
    LinearLayout heart_rate_spo2;
    TextView heart_rate_widget_hr_value;
    TextView heart_rate_widget_pressure_value;
    TextView heart_rate_widget_spo2_value;
    final BroadcastReceiver mReceiver;

    public HeartRateDialog(GBDevice device, Context context) {
        super(context);
        this.mReceiver = new BroadcastReceiver() { // from class: id.icapps.savera.activities.HeartRateDialog.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context2, Intent intent) {
                char c;
                String str = (String) Objects.requireNonNull(intent.getAction());
                switch (str.hashCode()) {
                    case 1030670441:
                        if (str.equals(DeviceService.ACTION_REALTIME_SAMPLES)) {
                            c = 0;
                            break;
                        }
                    default:
                        c = 65535;
                        break;
                }
                switch (c) {
                    case 0:
                        GBDevice incomingDevice = (GBDevice) intent.getParcelableExtra(GBDevice.EXTRA_DEVICE);
                        if (HeartRateDialog.this.device.equals(incomingDevice)) {
                            HeartRateDialog.this.setMeasurementResults(intent.getSerializableExtra(DeviceService.EXTRA_REALTIME_SAMPLE));
                            return;
                        }
                        return;
                    default:
                        HeartRateDialog.LOG.info("ignoring intent action {}", intent.getAction());
                        return;
                }
            }
        };
        this.device = device;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setMeasurementResults(Serializable result) {
        this.heart_rate_dialog_results_layout.setVisibility(0);
        this.heart_rate_dialog_loading_layout.setVisibility(8);
        this.heart_rate_dialog_label.setText(getContext().getString(C1661R.string.heart_rate_result));
        int heartRate = 0;
        if (result instanceof ActivitySample) {
            ActivitySample sample = (ActivitySample) result;
            heartRate = sample.getHeartRate();
        }
        if (result instanceof HeartRateSample) {
            HeartRateSample sample2 = (HeartRateSample) result;
            heartRate = sample2.getHeartRate();
        }
        if (HeartRateUtils.getInstance().isValidHeartRateValue(heartRate)) {
            this.heart_rate_hr.setVisibility(0);
            this.heart_rate_widget_hr_value.setText(String.valueOf(heartRate));
        }
    }

    @Override // android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        IntentFilter filter = new IntentFilter();
        filter.addAction(DeviceService.ACTION_REALTIME_SAMPLES);
        LocalBroadcastManager.getInstance(getContext()).registerReceiver(this.mReceiver, filter);
        setContentView(C1661R.layout.heart_rate_dialog);
        this.heart_rate_dialog_results_layout = (LinearLayout) findViewById(C1661R.id.heart_rate_dialog_results_layout);
        this.heart_rate_dialog_loading_layout = (RelativeLayout) findViewById(C1661R.id.heart_rate_dialog_loading_layout);
        this.heart_rate_hr = (LinearLayout) findViewById(C1661R.id.heart_rate_measurements1);
        this.heart_rate_spo2 = (LinearLayout) findViewById(C1661R.id.heart_rate_measurements2);
        this.heart_rate_pressure = (LinearLayout) findViewById(C1661R.id.heart_rate_measurements3);
        TextView heart_rate_widget_hr_title = (TextView) this.heart_rate_hr.findViewById(C1661R.id.generic_widget_title);
        TextView heart_rate_widget_spo2_title = (TextView) this.heart_rate_spo2.findViewById(C1661R.id.generic_widget_title);
        TextView heart_rate_widget_pressure_title = (TextView) this.heart_rate_pressure.findViewById(C1661R.id.generic_widget_title);
        this.heart_rate_widget_hr_value = (TextView) this.heart_rate_hr.findViewById(C1661R.id.generic_widget_value);
        this.heart_rate_widget_spo2_value = (TextView) this.heart_rate_spo2.findViewById(C1661R.id.generic_widget_value);
        this.heart_rate_widget_pressure_value = (TextView) this.heart_rate_pressure.findViewById(C1661R.id.generic_widget_value);
        ImageView heart_rate_widget_hr_icon = (ImageView) this.heart_rate_hr.findViewById(C1661R.id.generic_widget_icon);
        ImageView heart_rate_widget_spo2_icon = (ImageView) this.heart_rate_spo2.findViewById(C1661R.id.generic_widget_icon);
        ImageView heart_rate_widget_pressure_icon = (ImageView) this.heart_rate_pressure.findViewById(C1661R.id.generic_widget_icon);
        heart_rate_widget_hr_icon.setImageResource(C1661R.drawable.ic_heart);
        heart_rate_widget_spo2_icon.setImageResource(C1661R.drawable.ic_circle);
        heart_rate_widget_pressure_icon.setImageResource(C1661R.drawable.ic_heartrate);
        this.heart_rate_hr.setVisibility(0);
        this.heart_rate_spo2.setVisibility(8);
        this.heart_rate_pressure.setVisibility(8);
        heart_rate_widget_hr_title.setText(C1661R.string.heart_rate);
        heart_rate_widget_spo2_title.setText(C1661R.string.menuitem_spo2);
        heart_rate_widget_pressure_title.setText(C1661R.string.blood_pressure);
        this.heart_rate_dialog_label = (TextView) findViewById(C1661R.id.heart_rate_dialog_title);
        this.heart_rate_dialog_results_layout.setVisibility(8);
        this.heart_rate_dialog_loading_layout.setVisibility(0);
        setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: id.icapps.savera.activities.HeartRateDialog$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnCancelListener
            public final void onCancel(DialogInterface dialogInterface) {
                HeartRateDialog.this.m1110lambda$onCreate$0$idicappssaveraactivitiesHeartRateDialog(dialogInterface);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onCreate$0$id-icapps-savera-activities-HeartRateDialog, reason: not valid java name */
    public /* synthetic */ void m1110lambda$onCreate$0$idicappssaveraactivitiesHeartRateDialog(DialogInterface dialogInterface) {
        LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(this.mReceiver);
    }
}

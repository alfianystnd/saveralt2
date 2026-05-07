package id.icapps.savera.activities.dashboard;

import android.R;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.activities.charts.AbstractChartsActivity;
import id.icapps.savera.activities.charts.ActivityChartsActivity;
import id.icapps.savera.devices.pebble.PebbleIconID;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.C2505GB;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import p010j$.util.Collection;
import p010j$.util.function.Consumer$CC;
import p010j$.util.function.Function$CC;
import p010j$.util.function.Predicate$CC;
import p010j$.util.stream.Collectors;

/* loaded from: classes12.dex */
public abstract class AbstractDashboardWidget extends Fragment {
    protected DashboardFragment.DashboardData dashboardData;
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) AbstractDashboardWidget.class);
    protected static String ARG_DASHBOARD_DATA = "dashboard_widget_argument_data";
    protected int color_unknown = Color.argb(25, 128, 128, 128);
    protected int color_not_worn = ViewCompat.MEASURED_STATE_MASK;
    protected int color_worn = Color.rgb(128, 128, 128);
    protected int color_activity = -16711936;
    protected int color_exercise = Color.rgb(255, 128, 0);
    protected int color_deep_sleep = Color.rgb(0, 84, 163);
    protected int color_light_sleep = Color.rgb(7, 158, 243);
    protected int color_rem_sleep = Color.rgb(228, 39, 199);
    protected int color_awake_sleep = Color.rgb(255, 134, PebbleIconID.NOTIFICATION_FACETIME);
    protected int color_distance = -16776961;
    protected int color_active_time = Color.rgb(170, 0, 255);

    protected abstract void fillData();

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            this.dashboardData = (DashboardFragment.DashboardData) getArguments().getSerializable(ARG_DASHBOARD_DATA);
        }
    }

    public void update() {
        fillData();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean isSupportedBy(GBDevice device) {
        return device.getDeviceCoordinator().supportsActivityTracking();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public List<GBDevice> getSupportedDevices(final DashboardFragment.DashboardData dashboardData) {
        return (List) Collection.EL.stream(GBApplication.app().getDeviceManager().getDevices()).filter(new Predicate() { // from class: id.icapps.savera.activities.dashboard.AbstractDashboardWidget$$ExternalSyntheticLambda0
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return AbstractDashboardWidget.lambda$getSupportedDevices$0(DashboardFragment.DashboardData.this, (GBDevice) obj);
            }
        }).filter(new Predicate() { // from class: id.icapps.savera.activities.dashboard.AbstractDashboardWidget$$ExternalSyntheticLambda1
            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate and(Predicate predicate) {
                return Predicate$CC.$default$and(this, predicate);
            }

            @Override // java.util.function.Predicate
            public /* synthetic */ Predicate negate() {
                return Predicate$CC.$default$negate(this);
            }

            @Override // java.util.function.Predicate
            /* renamed from: or */
            public /* synthetic */ Predicate mo298or(Predicate predicate) {
                return Predicate$CC.$default$or(this, predicate);
            }

            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return AbstractDashboardWidget.this.isSupportedBy((GBDevice) obj);
            }
        }).collect(Collectors.toList());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$getSupportedDevices$0(DashboardFragment.DashboardData dashboardData, GBDevice dev) {
        return dashboardData.showAllDevices || dashboardData.showDeviceList.contains(dev.getAddress());
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void onClickOpenChart(View view, final String chart, final int label) {
        view.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.activities.dashboard.AbstractDashboardWidget$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                AbstractDashboardWidget.this.m520xecc106a1(chart, label, view2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onClickOpenChart$2$id-icapps-savera-activities-dashboard-AbstractDashboardWidget */
    public /* synthetic */ void m520xecc106a1(final String chart, final int label, View v) {
        chooseDevice(this.dashboardData, new Consumer() { // from class: id.icapps.savera.activities.dashboard.AbstractDashboardWidget$$ExternalSyntheticLambda6
            @Override // java.util.function.Consumer
            public final void accept(Object obj) {
                AbstractDashboardWidget.this.m519xf9318260(chart, label, (GBDevice) obj);
            }

            @Override // java.util.function.Consumer
            public /* synthetic */ Consumer andThen(Consumer consumer) {
                return Consumer$CC.$default$andThen(this, consumer);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onClickOpenChart$1$id-icapps-savera-activities-dashboard-AbstractDashboardWidget */
    public /* synthetic */ void m519xf9318260(String chart, int label, GBDevice device) {
        Intent startIntent = new Intent(requireContext(), (Class<?>) ActivityChartsActivity.class);
        startIntent.putExtra(GBDevice.EXTRA_DEVICE, device);
        startIntent.putExtra(AbstractChartsActivity.EXTRA_SINGLE_FRAGMENT_NAME, chart);
        startIntent.putExtra(AbstractChartsActivity.EXTRA_ACTIONBAR_TITLE, label);
        startIntent.putExtra("timestamp", this.dashboardData.timeTo);
        requireContext().startActivity(startIntent);
    }

    protected void chooseDevice(DashboardFragment.DashboardData dashboardData, final Consumer<GBDevice> consumer) {
        final List<GBDevice> devices = getSupportedDevices(dashboardData);
        if (devices.size() == 1) {
            consumer.accept(devices.get(0));
            return;
        }
        if (devices.isEmpty()) {
            C2505GB.toast(GBApplication.getContext(), C1661R.string.no_supported_devices_found, 1, 2);
            return;
        }
        String[] deviceNames = (String[]) Collection.EL.stream(devices).map(new Function() { // from class: id.icapps.savera.activities.dashboard.AbstractDashboardWidget$$ExternalSyntheticLambda2
            @Override // java.util.function.Function
            public /* synthetic */ Function andThen(Function function) {
                return Function$CC.$default$andThen(this, function);
            }

            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return ((GBDevice) obj).getAliasOrName();
            }

            @Override // java.util.function.Function
            public /* synthetic */ Function compose(Function function) {
                return Function$CC.$default$compose(this, function);
            }
        }).toArray(new IntFunction() { // from class: id.icapps.savera.activities.dashboard.AbstractDashboardWidget$$ExternalSyntheticLambda3
            @Override // java.util.function.IntFunction
            public final Object apply(int i) {
                return AbstractDashboardWidget.lambda$chooseDevice$3(i);
            }
        });
        Context activity = getActivity();
        if (activity == null) {
            return;
        }
        new MaterialAlertDialogBuilder(activity).setCancelable(true).setTitle(C1661R.string.choose_device).setItems((CharSequence[]) deviceNames, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.dashboard.AbstractDashboardWidget$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                Consumer.this.accept((GBDevice) devices.get(i));
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: id.icapps.savera.activities.dashboard.AbstractDashboardWidget$$ExternalSyntheticLambda5
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                AbstractDashboardWidget.lambda$chooseDevice$5(dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ String[] lambda$chooseDevice$3(int x$0) {
        return new String[x$0];
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$chooseDevice$5(DialogInterface dialog, int which) {
    }
}

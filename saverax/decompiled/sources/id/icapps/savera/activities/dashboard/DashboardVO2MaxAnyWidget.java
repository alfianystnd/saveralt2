package id.icapps.savera.activities.dashboard;

import android.os.Bundle;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.DashboardFragment;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.Vo2MaxSample;

/* loaded from: classes12.dex */
public class DashboardVO2MaxAnyWidget extends AbstractDashboardVO2MaxWidget {
    public DashboardVO2MaxAnyWidget() {
        super(C1661R.string.menuitem_vo2_max, "vo2max");
    }

    public static DashboardVO2MaxAnyWidget newInstance(DashboardFragment.DashboardData dashboardData) {
        DashboardVO2MaxAnyWidget fragment = new DashboardVO2MaxAnyWidget();
        Bundle args = new Bundle();
        args.putSerializable(ARG_DASHBOARD_DATA, dashboardData);
        fragment.setArguments(args);
        return fragment;
    }

    @Override // id.icapps.savera.activities.dashboard.DashboardVO2MaxWidgetInterface
    public Vo2MaxSample.Type getVO2MaxType() {
        return Vo2MaxSample.Type.ANY;
    }

    @Override // id.icapps.savera.activities.dashboard.DashboardVO2MaxWidgetInterface
    public String getWidgetKey() {
        return "vo2max";
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.dashboard.AbstractDashboardWidget
    public boolean isSupportedBy(GBDevice device) {
        return device.getDeviceCoordinator().supportsVO2Max();
    }
}

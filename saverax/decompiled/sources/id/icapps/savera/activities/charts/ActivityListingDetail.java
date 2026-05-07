package id.icapps.savera.activities.charts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.DialogFragment;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.ActivitySummariesChartFragment;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityListItem;
import id.icapps.savera.model.ActivitySession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes15.dex */
public class ActivityListingDetail extends DialogFragment {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivityListingDetail.class);

    public static ActivityListingDetail newInstance(int tsFrom, int tsTo, ActivitySession item, GBDevice device) {
        ActivityListingDetail frag = new ActivityListingDetail();
        Bundle args = new Bundle();
        args.putInt("tsFrom", tsFrom);
        args.putInt("tsTo", tsTo);
        args.putSerializable("item", item);
        args.putParcelable(GBDevice.EXTRA_DEVICE, device);
        frag.setArguments(args);
        return frag;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(C1661R.layout.activity_list_detail, container);
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        int tsFrom = getArguments().getInt("tsFrom");
        int tsTo = getArguments().getInt("tsTo");
        ActivitySession item = (ActivitySession) getArguments().getSerializable("item");
        GBDevice gbDevice = (GBDevice) getArguments().getParcelable(GBDevice.EXTRA_DEVICE);
        if (gbDevice == null) {
            throw new IllegalArgumentException("Must provide a device when invoking this activity");
        }
        ActivitySummariesChartFragment activitySummariesChartFragment = new ActivitySummariesChartFragment();
        getChildFragmentManager().beginTransaction().replace(C1661R.id.chartsFragmentHolder, activitySummariesChartFragment).commit();
        activitySummariesChartFragment.setDateAndGetData(null, gbDevice, tsFrom, tsTo);
        new ActivityListingAdapter(getContext());
        View activityItem = view.findViewById(C1661R.id.activityItemHolder);
        ActivityListItem activityListItem = new ActivityListItem(activityItem);
        activityListItem.update(item.getStartTime(), item.getEndTime(), item.getActivityKind(), null, item.getActiveSteps(), item.getDistance(), item.getHeartRateAverage(), item.getIntensity(), item.getEndTime().getTime() - item.getStartTime().getTime(), false, null, false, false);
    }
}

package id.icapps.savera.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import de.greenrobot.dao.query.QueryBuilder;
import de.greenrobot.dao.query.WhereCondition;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.ActivitySummariesFilter;
import id.icapps.savera.adapter.AbstractActivityListingAdapter;
import id.icapps.savera.database.DBHandler;
import id.icapps.savera.database.DBHelper;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.entities.BaseActivitySummary;
import id.icapps.savera.entities.BaseActivitySummaryDao;
import id.icapps.savera.entities.Device;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.model.ActivityKind;
import id.icapps.savera.model.ActivityListItem;
import id.icapps.savera.model.ActivitySummaryData;
import id.icapps.savera.model.ActivitySummaryEntries;
import id.icapps.savera.model.ActivitySummaryJsonSummary;
import id.icapps.savera.model.ActivitySummaryParser;
import id.icapps.savera.util.C2505GB;
import id.icapps.savera.util.DateTimeUtils;
import id.icapps.savera.util.FormatUtils;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class ActivitySummariesAdapter extends AbstractActivityListingAdapter<BaseActivitySummary> {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) ActivitySummariesAdapter.class);
    private int activityKindFilter;
    long dateFromFilter;
    long dateToFilter;
    private final GBDevice device;
    long deviceFilter;
    List<Long> itemsFilter;
    String nameContainsFilter;

    public ActivitySummariesAdapter(Context context, GBDevice device, int activityKindFilter, long dateFromFilter, long dateToFilter, String nameContainsFilter, long deviceFilter, List itemsFilter) {
        super(context);
        this.dateFromFilter = 0L;
        this.dateToFilter = 0L;
        this.device = device;
        this.activityKindFilter = activityKindFilter;
        this.dateFromFilter = dateFromFilter;
        this.dateToFilter = dateToFilter;
        this.nameContainsFilter = nameContainsFilter;
        this.deviceFilter = deviceFilter;
        this.itemsFilter = itemsFilter;
        loadItems();
    }

    @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter
    public void loadItems() {
        try {
            DBHandler handler = GBApplication.acquireDB();
            try {
                BaseActivitySummaryDao summaryDao = handler.getDaoSession().getBaseActivitySummaryDao();
                Device dbDevice = DBHelper.findDevice(this.device, handler.getDaoSession());
                QueryBuilder<BaseActivitySummary> qb = summaryDao.queryBuilder();
                if (this.deviceFilter == ActivitySummariesFilter.ALL_DEVICES) {
                    qb.orderDesc(BaseActivitySummaryDao.Properties.StartTime);
                } else if (this.deviceFilter != 0) {
                    qb.where(BaseActivitySummaryDao.Properties.DeviceId.m411eq(Long.valueOf(this.deviceFilter)), new WhereCondition[0]).orderDesc(BaseActivitySummaryDao.Properties.StartTime);
                } else {
                    qb.where(BaseActivitySummaryDao.Properties.DeviceId.m411eq(dbDevice.getId()), new WhereCondition[0]).orderDesc(BaseActivitySummaryDao.Properties.StartTime);
                }
                if (this.activityKindFilter != 0) {
                    qb.where(BaseActivitySummaryDao.Properties.ActivityKind.m411eq(Integer.valueOf(this.activityKindFilter)), new WhereCondition[0]);
                }
                if (this.dateFromFilter != 0) {
                    qb.where(BaseActivitySummaryDao.Properties.StartTime.m413gt(new Date(this.dateFromFilter)), new WhereCondition[0]);
                }
                if (this.dateToFilter != 0) {
                    qb.where(BaseActivitySummaryDao.Properties.EndTime.m417lt(new Date(this.dateToFilter)), new WhereCondition[0]);
                }
                if (this.nameContainsFilter != null && !this.nameContainsFilter.isEmpty()) {
                    qb.where(BaseActivitySummaryDao.Properties.Name.like(ActivitySummaryEntries.UNIT_PERCENTAGE + this.nameContainsFilter + ActivitySummaryEntries.UNIT_PERCENTAGE), new WhereCondition[0]);
                }
                if (this.itemsFilter != null) {
                    qb.where(BaseActivitySummaryDao.Properties.f586Id.m414in(this.itemsFilter), new WhereCondition[0]);
                }
                ArrayList arrayList = new ArrayList();
                BaseActivitySummary dashboardSummary = new BaseActivitySummary();
                List<BaseActivitySummary> summaries = qb.build().list();
                dashboardSummary.setSummaryData(StatsContainer.from(this.device.getDeviceCoordinator().getActivitySummaryParser(this.device, getContext()), summaries).toJson());
                arrayList.add(dashboardSummary);
                arrayList.addAll(summaries);
                arrayList.add(new BaseActivitySummary());
                setItems(arrayList, true);
                if (handler != null) {
                    handler.close();
                }
            } finally {
            }
        } catch (Exception e) {
            C2505GB.toast("Error loading activity summaries.", 0, 3, e);
        }
    }

    @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter, androidx.recyclerview.widget.RecyclerView.Adapter
    public AbstractActivityListingAdapter.AbstractActivityListingViewHolder<BaseActivitySummary> onCreateViewHolder(ViewGroup parent, int viewType) {
        switch (viewType) {
            case 0:
                return new DashboardViewHolder(LayoutInflater.from(getContext()).inflate(C1661R.layout.activity_summary_dashboard_item, parent, false));
            case 1:
            default:
                return super.onCreateViewHolder(parent, viewType);
            case 2:
                return new ActivityItemViewHolder(LayoutInflater.from(getContext()).inflate(C1661R.layout.activity_list_item, parent, false));
        }
    }

    @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter
    public void setActivityKindFilter(int filter) {
        this.activityKindFilter = filter;
    }

    @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter
    public void setDateFromFilter(long date) {
        this.dateFromFilter = date;
    }

    @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter
    public void setDateToFilter(long date) {
        this.dateToFilter = date;
    }

    @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter
    public void setNameContainsFilter(String name) {
        this.nameContainsFilter = name;
    }

    @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter
    public void setItemsFilter(List<Long> items) {
        this.itemsFilter = items;
    }

    @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter
    public void setDeviceFilter(long device) {
        this.deviceFilter = device;
    }

    public int gettActivityKindFilter() {
        return this.activityKindFilter;
    }

    /* loaded from: classes17.dex */
    public static class ActivityItemViewHolder extends AbstractActivityListingAdapter.AbstractActivityListingViewHolder<BaseActivitySummary> {
        final ActivityListItem activityListItem;
        final View rootView;

        public ActivityItemViewHolder(View itemView) {
            super(itemView);
            this.rootView = itemView;
            this.activityListItem = new ActivityListItem(itemView);
        }

        @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter.AbstractActivityListingViewHolder
        public void fill(int position, BaseActivitySummary summary, boolean selected) {
            boolean hasGps;
            if (summary.getGpxTrack() != null) {
                hasGps = true;
            } else if (summary.getSummaryData() != null && summary.getSummaryData().contains(ActivitySummaryEntries.INTERNAL_HAS_GPS)) {
                ActivitySummaryData summaryData = ActivitySummaryData.fromJson(summary.getSummaryData());
                hasGps = summaryData != null && summaryData.getBoolean(ActivitySummaryEntries.INTERNAL_HAS_GPS, false);
            } else {
                hasGps = false;
            }
            this.activityListItem.update(null, null, ActivityKind.fromCode(summary.getActivityKind()), summary.getName(), -1, -1.0f, -1, -1.0f, summary.getEndTime().getTime() - summary.getStartTime().getTime(), hasGps, summary.getStartTime(), position % 2 == 1, selected);
        }
    }

    /* loaded from: classes17.dex */
    public class DashboardViewHolder extends AbstractActivityListingAdapter.AbstractActivityListingViewHolder<BaseActivitySummary> {
        final TextView activeSecondsSumView;
        final TextView activitiesCountView;
        final ImageView activityIconBigView;
        final ImageView activityIconView;
        final TextView activityKindView;
        final TextView caloriesBurntSumView;
        final TextView distanceSumView;
        final TextView durationSumView;
        final TextView timeEndView;
        final TextView timeStartView;

        public DashboardViewHolder(View itemView) {
            super(itemView);
            this.durationSumView = (TextView) itemView.findViewById(C1661R.id.summary_dashboard_layout_duration_label);
            this.caloriesBurntSumView = (TextView) itemView.findViewById(C1661R.id.summary_dashboard_layout_calories_label);
            this.distanceSumView = (TextView) itemView.findViewById(C1661R.id.summary_dashboard_layout_distance_label);
            this.activeSecondsSumView = (TextView) itemView.findViewById(C1661R.id.summary_dashboard_layout_active_duration_label);
            this.timeStartView = (TextView) itemView.findViewById(C1661R.id.summary_dashboard_layout_from_label);
            this.timeEndView = (TextView) itemView.findViewById(C1661R.id.summary_dashboard_layout_to_label);
            this.activitiesCountView = (TextView) itemView.findViewById(C1661R.id.summary_dashboard_layout_count_label);
            this.activityKindView = (TextView) itemView.findViewById(C1661R.id.summary_dashboard_layout_activity_label);
            this.activityIconView = (ImageView) itemView.findViewById(C1661R.id.summary_dashboard_layout_activity_icon);
            this.activityIconBigView = (ImageView) itemView.findViewById(C1661R.id.summary_dashboard_layout_big_activity_icon);
        }

        @Override // id.icapps.savera.adapter.AbstractActivityListingAdapter.AbstractActivityListingViewHolder
        public void fill(int position, BaseActivitySummary summary, boolean selected) {
            StatsContainer stats;
            Date date;
            Date date2;
            int activitiesCount = ActivitySummariesAdapter.this.getItemCount() - 2;
            DeviceCoordinator coordinator = ActivitySummariesAdapter.this.device.getDeviceCoordinator();
            String summaryData = summary.getSummaryData();
            if (StringUtils.isNotBlank(summaryData)) {
                stats = StatsContainer.fromJson(summaryData);
            } else {
                stats = StatsContainer.from(coordinator.getActivitySummaryParser(ActivitySummariesAdapter.this.device, ActivitySummariesAdapter.this.getContext()), ActivitySummariesAdapter.this.getItems());
            }
            DecimalFormat df = new DecimalFormat("#.##");
            this.durationSumView.setText(String.format("%s", DateTimeUtils.formatDurationHoursMinutes((long) stats.durationSum, TimeUnit.MILLISECONDS)));
            this.caloriesBurntSumView.setText(String.format("%s %s", Long.valueOf((long) stats.caloriesBurntSum), ActivitySummariesAdapter.this.getContext().getString(C1661R.string.calories_unit)));
            this.distanceSumView.setText(String.format("%s %s", df.format(stats.distanceSum / 1000.0d), ActivitySummariesAdapter.this.getContext().getString(C1661R.string.f359km)));
            this.distanceSumView.setText(FormatUtils.getFormattedDistanceLabel(stats.distanceSum));
            this.activeSecondsSumView.setText(String.format("%s", DateTimeUtils.formatDurationHoursMinutes((long) stats.activeSecondsSum, TimeUnit.SECONDS)));
            this.activitiesCountView.setText(String.valueOf(activitiesCount));
            String activityName = ActivitySummariesAdapter.this.getContext().getString(C1661R.string.activity_summaries_all_activities);
            if (ActivitySummariesAdapter.this.gettActivityKindFilter() != 0) {
                ActivityKind activityKind = ActivityKind.fromCode(ActivitySummariesAdapter.this.gettActivityKindFilter());
                activityName = activityKind.getLabel(ActivitySummariesAdapter.this.getContext());
                this.activityIconView.setImageResource(activityKind.getIcon());
                this.activityIconBigView.setImageResource(activityKind.getIcon());
            } else if (stats.activityIcon == 0) {
                this.activityIconView.setImageResource(C1661R.drawable.ic_activity_unknown_small);
                this.activityIconBigView.setImageResource(C1661R.drawable.ic_activity_unknown_small);
            } else {
                ActivityKind activityKind2 = ActivityKind.fromCode(stats.activityIcon);
                this.activityIconView.setImageResource(activityKind2.getIcon());
                this.activityIconBigView.setImageResource(activityKind2.getIcon());
            }
            this.activityKindView.setText(activityName);
            TextView textView = this.timeStartView;
            if (ActivitySummariesAdapter.this.dateFromFilter != 0) {
                date = new Date(ActivitySummariesAdapter.this.dateFromFilter);
            } else {
                date = new Date((long) stats.lastItemDate);
            }
            textView.setText(DateTimeUtils.formatDate(date));
            TextView textView2 = this.timeEndView;
            if (ActivitySummariesAdapter.this.dateToFilter != 0) {
                date2 = new Date(ActivitySummariesAdapter.this.dateToFilter);
            } else {
                date2 = new Date((long) stats.firstItemDate);
            }
            textView2.setText(DateTimeUtils.formatDate(date2));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes17.dex */
    public static class StatsContainer {
        private static final Gson GSON = new GsonBuilder().create();
        private final double activeSecondsSum;
        private final int activityIcon;
        private final double caloriesBurntSum;
        private final double distanceSum;
        private final double durationSum;
        private final double firstItemDate;
        private final double lastItemDate;

        public StatsContainer(double durationSum, double caloriesBurntSum, double distanceSum, double activeSecondsSum, double firstItemDate, double lastItemDate, int activityIcon) {
            this.durationSum = durationSum;
            this.caloriesBurntSum = caloriesBurntSum;
            this.distanceSum = distanceSum;
            this.activeSecondsSum = activeSecondsSum;
            this.firstItemDate = firstItemDate;
            this.lastItemDate = lastItemDate;
            this.activityIcon = activityIcon;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static StatsContainer from(ActivitySummaryParser summaryParser, List<BaseActivitySummary> activities) {
            double lastItemDate;
            BaseActivitySummary summary;
            double caloriesBurntSum;
            double durationSum = 0.0d;
            double caloriesBurntSum2 = 0.0d;
            double distanceSum = 0.0d;
            double activeSecondsSum = 0.0d;
            double firstItemDate = 0.0d;
            double lastItemDate2 = 0.0d;
            int activityIcon = 0;
            boolean activitySame = true;
            Iterator<BaseActivitySummary> it = activities.iterator();
            while (true) {
                lastItemDate = lastItemDate2;
                if (!it.hasNext()) {
                    break;
                }
                BaseActivitySummary summary2 = it.next();
                if (summary2.getStartTime() == null) {
                    lastItemDate2 = lastItemDate;
                } else {
                    if (firstItemDate == 0.0d) {
                        summary = summary2;
                        firstItemDate = summary2.getStartTime().getTime();
                    } else {
                        summary = summary2;
                    }
                    lastItemDate2 = summary.getEndTime().getTime();
                    double firstItemDate2 = firstItemDate;
                    double durationSum2 = durationSum + (summary.getEndTime().getTime() - summary.getStartTime().getTime());
                    if (activityIcon == 0) {
                        activityIcon = summary.getActivityKind();
                    } else {
                        int activityIcon2 = summary.getActivityKind();
                        if (activityIcon != activityIcon2) {
                            activitySame = false;
                        }
                    }
                    ActivitySummaryJsonSummary activitySummaryJsonSummary = new ActivitySummaryJsonSummary(summaryParser, summary);
                    ActivitySummaryData summarySubdata = activitySummaryJsonSummary.getSummaryData(false);
                    if (summarySubdata != null) {
                        if (summarySubdata.has(ActivitySummaryEntries.CALORIES_BURNT)) {
                            caloriesBurntSum2 += summarySubdata.getNumber(ActivitySummaryEntries.CALORIES_BURNT, 0).doubleValue();
                        }
                        if (!summarySubdata.has(ActivitySummaryEntries.DISTANCE_METERS)) {
                            caloriesBurntSum = caloriesBurntSum2;
                        } else {
                            caloriesBurntSum = caloriesBurntSum2;
                            distanceSum += summarySubdata.getNumber(ActivitySummaryEntries.DISTANCE_METERS, 0).doubleValue();
                        }
                        if (summarySubdata.has(ActivitySummaryEntries.ACTIVE_SECONDS)) {
                            activeSecondsSum += summarySubdata.getNumber(ActivitySummaryEntries.ACTIVE_SECONDS, 0).doubleValue();
                            caloriesBurntSum2 = caloriesBurntSum;
                        } else {
                            caloriesBurntSum2 = caloriesBurntSum;
                        }
                    }
                    durationSum = durationSum2;
                    firstItemDate = firstItemDate2;
                }
            }
            return new StatsContainer(durationSum, caloriesBurntSum2, distanceSum, activeSecondsSum, firstItemDate, lastItemDate, activitySame ? activityIcon : 0);
        }

        public static StatsContainer fromJson(String json) {
            return (StatsContainer) GSON.fromJson(json, StatsContainer.class);
        }

        public String toJson() {
            return GSON.toJson(this);
        }
    }
}

package id.icapps.savera.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.content.pm.PackageManager;
import android.os.Process;
import android.os.UserHandle;
import android.os.UserManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.GBApplication;
import id.icapps.savera.R;
import id.icapps.savera.activities.app_specific_notifications.AppSpecificNotificationSettingsDetailActivity;
import id.icapps.savera.impl.GBDevice;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import org.apache.commons.lang3.BooleanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes17.dex */
public class AppSpecificNotificationSettingsAppListAdapter extends RecyclerView.Adapter<AppNotificationSettingsViewHolder> implements Filterable {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) AppSpecificNotificationSettingsAppListAdapter.class);
    public static final String STRING_EXTRA_PACKAGE_NAME = "packageName";
    public static final String STRING_EXTRA_PACKAGE_TITLE = "packageTitle";
    private ApplicationFilter applicationFilter;
    private final Context mContext;
    private GBDevice mDevice;
    private final int mLayoutId;
    private final PackageManager mPm;
    private final List<ApplicationInfo> applicationInfoList = getAllApplications();
    private final IdentityHashMap<ApplicationInfo, String> mNameMap = new IdentityHashMap<>(this.applicationInfoList.size());

    public AppSpecificNotificationSettingsAppListAdapter(int layoutId, Context context, GBDevice device) {
        this.mLayoutId = layoutId;
        this.mContext = context;
        this.mPm = context.getPackageManager();
        this.mDevice = device;
        for (ApplicationInfo ai : this.applicationInfoList) {
            CharSequence name = this.mPm.getApplicationLabel(ai);
            if (name == null) {
                name = ai.packageName;
            }
            this.mNameMap.put(ai, name.toString());
        }
        Collections.sort(this.applicationInfoList, new Comparator() { // from class: id.icapps.savera.adapter.AppSpecificNotificationSettingsAppListAdapter$$ExternalSyntheticLambda0
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return AppSpecificNotificationSettingsAppListAdapter.this.m644xbe9069f6((ApplicationInfo) obj, (ApplicationInfo) obj2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$new$0$id-icapps-savera-adapter-AppSpecificNotificationSettingsAppListAdapter, reason: not valid java name */
    public /* synthetic */ int m644xbe9069f6(ApplicationInfo ai1, ApplicationInfo ai2) {
        String s1 = this.mNameMap.get(ai1);
        String s2 = this.mNameMap.get(ai2);
        return s1.compareToIgnoreCase(s2);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public AppNotificationSettingsViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mContext).inflate(this.mLayoutId, parent, false);
        return new AppNotificationSettingsViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(AppNotificationSettingsViewHolder holder, int position) {
        final ApplicationInfo appInfo = this.applicationInfoList.get(position);
        holder.deviceAppVersionAuthorLabel.setText(appInfo.packageName);
        holder.deviceAppNameLabel.setText(this.mNameMap.get(appInfo));
        holder.deviceImageView.setImageDrawable(appInfo.loadIcon(this.mPm));
        holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.AppSpecificNotificationSettingsAppListAdapter$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AppSpecificNotificationSettingsAppListAdapter.this.m645xb52aae2e(appInfo, view);
            }
        });
        holder.btnConfigureApp.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.AppSpecificNotificationSettingsAppListAdapter$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AppSpecificNotificationSettingsAppListAdapter.this.m646x3775630d(appInfo, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$1$id-icapps-savera-adapter-AppSpecificNotificationSettingsAppListAdapter, reason: not valid java name */
    public /* synthetic */ void m645xb52aae2e(ApplicationInfo appInfo, View v) {
        Intent intentStartNotificationFilterActivity = new Intent(this.mContext, (Class<?>) AppSpecificNotificationSettingsDetailActivity.class);
        intentStartNotificationFilterActivity.putExtra("packageName", appInfo.packageName);
        intentStartNotificationFilterActivity.putExtra(STRING_EXTRA_PACKAGE_TITLE, this.mNameMap.get(appInfo));
        intentStartNotificationFilterActivity.putExtra(GBDevice.EXTRA_DEVICE, this.mDevice);
        this.mContext.startActivity(intentStartNotificationFilterActivity);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onBindViewHolder$2$id-icapps-savera-adapter-AppSpecificNotificationSettingsAppListAdapter, reason: not valid java name */
    public /* synthetic */ void m646x3775630d(ApplicationInfo appInfo, View view) {
        Intent intentStartNotificationFilterActivity = new Intent(this.mContext, (Class<?>) AppSpecificNotificationSettingsDetailActivity.class);
        intentStartNotificationFilterActivity.putExtra("packageName", appInfo.packageName);
        intentStartNotificationFilterActivity.putExtra(STRING_EXTRA_PACKAGE_TITLE, this.mNameMap.get(appInfo));
        intentStartNotificationFilterActivity.putExtra(GBDevice.EXTRA_DEVICE, this.mDevice);
        this.mContext.startActivity(intentStartNotificationFilterActivity);
    }

    public List<ApplicationInfo> getAllApplications() {
        boolean blacklisted;
        Set<String> allPackageNames = new HashSet<>();
        List<ApplicationInfo> ret = new LinkedList<>();
        boolean filterInverted = !GBApplication.getPrefs().getString("notification_list_is_blacklist", BooleanUtils.TRUE).equals(BooleanUtils.TRUE);
        List<ApplicationInfo> currentUserApps = this.mPm.getInstalledApplications(128);
        for (ApplicationInfo app : currentUserApps) {
            boolean blacklisted2 = GBApplication.appIsNotifBlacklisted(app.packageName) || GBApplication.appIsPebbleBlacklisted(GBApplication.packageNameToPebbleMsgSender(app.packageName));
            if ((!filterInverted && !blacklisted2) || (filterInverted && blacklisted2)) {
                allPackageNames.add(app.packageName);
                ret.add(app);
            }
        }
        try {
            UserHandle currentUser = Process.myUserHandle();
            LauncherApps launcher = (LauncherApps) this.mContext.getSystemService("launcherapps");
            UserManager um = (UserManager) this.mContext.getSystemService("user");
            List<UserHandle> userProfiles = um.getUserProfiles();
            for (UserHandle userProfile : userProfiles) {
                if (!userProfile.equals(currentUser)) {
                    List<LauncherActivityInfo> userActivityList = launcher.getActivityList(null, userProfile);
                    for (LauncherActivityInfo app2 : userActivityList) {
                        if (!allPackageNames.contains(app2.getApplicationInfo().packageName)) {
                            if (!GBApplication.appIsNotifBlacklisted(app2.getApplicationInfo().packageName) && !GBApplication.appIsPebbleBlacklisted(GBApplication.packageNameToPebbleMsgSender(app2.getApplicationInfo().packageName))) {
                                blacklisted = false;
                                if ((!filterInverted && !blacklisted) || (filterInverted && blacklisted)) {
                                    allPackageNames.add(app2.getApplicationInfo().packageName);
                                    ret.add(app2.getApplicationInfo());
                                }
                            }
                            blacklisted = true;
                            if (!filterInverted) {
                                allPackageNames.add(app2.getApplicationInfo().packageName);
                                ret.add(app2.getApplicationInfo());
                            }
                            allPackageNames.add(app2.getApplicationInfo().packageName);
                            ret.add(app2.getApplicationInfo());
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOG.error("Failed to get apps from other users", (Throwable) e);
        }
        return ret;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.applicationInfoList.size();
    }

    @Override // android.widget.Filterable
    public Filter getFilter() {
        if (this.applicationFilter == null) {
            this.applicationFilter = new ApplicationFilter(this, this.applicationInfoList);
        }
        return this.applicationFilter;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes17.dex */
    public class AppNotificationSettingsViewHolder extends RecyclerView.ViewHolder {
        final ImageView btnConfigureApp;
        final TextView deviceAppNameLabel;
        final TextView deviceAppVersionAuthorLabel;
        final ImageView deviceImageView;

        AppNotificationSettingsViewHolder(View itemView) {
            super(itemView);
            this.deviceImageView = (ImageView) itemView.findViewById(R.id.item_image);
            this.deviceAppVersionAuthorLabel = (TextView) itemView.findViewById(R.id.item_details);
            this.deviceAppNameLabel = (TextView) itemView.findViewById(R.id.item_name);
            this.btnConfigureApp = (ImageView) itemView.findViewById(R.id.btn_configureApp);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes17.dex */
    public class ApplicationFilter extends Filter {
        private final AppSpecificNotificationSettingsAppListAdapter adapter;
        private final List<ApplicationInfo> filteredList;
        private final List<ApplicationInfo> originalList;

        private ApplicationFilter(AppSpecificNotificationSettingsAppListAdapter adapter, List<ApplicationInfo> originalList) {
            this.originalList = new ArrayList(originalList);
            this.filteredList = new ArrayList();
            this.adapter = adapter;
        }

        @Override // android.widget.Filter
        protected Filter.FilterResults performFiltering(CharSequence filter) {
            this.filteredList.clear();
            Filter.FilterResults results = new Filter.FilterResults();
            if (filter == null || filter.length() == 0) {
                this.filteredList.addAll(this.originalList);
            } else {
                String filterPattern = filter.toString().toLowerCase().trim();
                for (ApplicationInfo ai : this.originalList) {
                    CharSequence name = AppSpecificNotificationSettingsAppListAdapter.this.mPm.getApplicationLabel(ai);
                    if (name.toString().toLowerCase().contains(filterPattern) || ai.packageName.contains(filterPattern)) {
                        this.filteredList.add(ai);
                    }
                }
            }
            results.values = this.filteredList;
            results.count = this.filteredList.size();
            return results;
        }

        @Override // android.widget.Filter
        protected void publishResults(CharSequence charSequence, Filter.FilterResults filterResults) {
            this.adapter.applicationInfoList.clear();
            this.adapter.applicationInfoList.addAll((List) filterResults.values);
            this.adapter.notifyDataSetChanged();
        }
    }
}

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
import android.widget.CheckedTextView;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import id.icapps.savera.C1661R;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.NotificationFilterActivity;
import id.icapps.savera.util.C2505GB;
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
public class AppBlacklistAdapter extends RecyclerView.Adapter<AppBLViewHolder> implements Filterable {
    protected static final Logger LOG = LoggerFactory.getLogger((Class<?>) AppBlacklistAdapter.class);
    public static final String STRING_EXTRA_PACKAGE_NAME = "packageName";
    private ApplicationFilter applicationFilter;
    private final Context mContext;
    private final int mLayoutId;
    private final PackageManager mPm;
    private final List<ApplicationInfo> applicationInfoList = getAllApplications();
    private final IdentityHashMap<ApplicationInfo, String> mNameMap = new IdentityHashMap<>(this.applicationInfoList.size());

    public AppBlacklistAdapter(int layoutId, Context context) {
        this.mLayoutId = layoutId;
        this.mContext = context;
        this.mPm = context.getPackageManager();
        for (ApplicationInfo ai : this.applicationInfoList) {
            CharSequence name = this.mPm.getApplicationLabel(ai);
            name = name == null ? ai.packageName : name;
            if (GBApplication.appIsNotifBlacklisted(ai.packageName) || GBApplication.appIsPebbleBlacklisted(GBApplication.packageNameToPebbleMsgSender(ai.packageName))) {
                name = "!" + ((Object) name);
            }
            this.mNameMap.put(ai, name.toString());
        }
        Collections.sort(this.applicationInfoList, new Comparator<ApplicationInfo>() { // from class: id.icapps.savera.adapter.AppBlacklistAdapter.1
            @Override // java.util.Comparator
            public int compare(ApplicationInfo ai1, ApplicationInfo ai2) {
                String s1 = (String) AppBlacklistAdapter.this.mNameMap.get(ai1);
                String s2 = (String) AppBlacklistAdapter.this.mNameMap.get(ai2);
                return s1.compareToIgnoreCase(s2);
            }
        });
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public AppBLViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(this.mContext).inflate(this.mLayoutId, parent, false);
        return new AppBLViewHolder(view);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(final AppBLViewHolder holder, int position) {
        final ApplicationInfo appInfo = this.applicationInfoList.get(position);
        holder.deviceAppVersionAuthorLabel.setText(appInfo.packageName);
        holder.deviceAppNameLabel.setText(this.mNameMap.get(appInfo));
        holder.deviceImageView.setImageDrawable(appInfo.loadIcon(this.mPm));
        holder.blacklist_checkbox.setChecked(GBApplication.appIsNotifBlacklisted(appInfo.packageName));
        holder.blacklist_pebble_checkbox.setChecked(GBApplication.appIsPebbleBlacklisted(GBApplication.packageNameToPebbleMsgSender(appInfo.packageName)));
        holder.blacklist_pebble_checkbox.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.AppBlacklistAdapter.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ((CheckedTextView) view).toggle();
                if (((CheckedTextView) view).isChecked()) {
                    GBApplication.addAppToPebbleBlacklist(appInfo.packageName);
                } else {
                    GBApplication.removeFromAppsPebbleBlacklist(appInfo.packageName);
                }
            }
        });
        holder.itemView.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.AppBlacklistAdapter.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                CheckedTextView checkBox = (CheckedTextView) v.findViewById(C1661R.id.item_checkbox);
                checkBox.toggle();
                if (checkBox.isChecked()) {
                    GBApplication.addAppToNotifBlacklist(appInfo.packageName);
                } else {
                    GBApplication.removeFromAppsNotifBlacklist(appInfo.packageName);
                }
            }
        });
        holder.btnConfigureApp.setOnClickListener(new View.OnClickListener() { // from class: id.icapps.savera.adapter.AppBlacklistAdapter.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (GBApplication.getPrefs().getString("notification_list_is_blacklist", BooleanUtils.TRUE).equals(BooleanUtils.TRUE)) {
                    if (holder.blacklist_checkbox.isChecked()) {
                        C2505GB.toast(AppBlacklistAdapter.this.mContext, AppBlacklistAdapter.this.mContext.getString(C1661R.string.toast_app_must_not_be_selected), 0, 1);
                        return;
                    }
                    Intent intentStartNotificationFilterActivity = new Intent(AppBlacklistAdapter.this.mContext, (Class<?>) NotificationFilterActivity.class);
                    intentStartNotificationFilterActivity.putExtra("packageName", appInfo.packageName);
                    AppBlacklistAdapter.this.mContext.startActivity(intentStartNotificationFilterActivity);
                    return;
                }
                if (!holder.blacklist_checkbox.isChecked()) {
                    C2505GB.toast(AppBlacklistAdapter.this.mContext, AppBlacklistAdapter.this.mContext.getString(C1661R.string.toast_app_must_be_selected), 0, 1);
                    return;
                }
                Intent intentStartNotificationFilterActivity2 = new Intent(AppBlacklistAdapter.this.mContext, (Class<?>) NotificationFilterActivity.class);
                intentStartNotificationFilterActivity2.putExtra("packageName", appInfo.packageName);
                AppBlacklistAdapter.this.mContext.startActivity(intentStartNotificationFilterActivity2);
            }
        });
    }

    public List<ApplicationInfo> getAllApplications() {
        Set<String> allPackageNames = new HashSet<>();
        List<ApplicationInfo> ret = new LinkedList<>();
        List<ApplicationInfo> currentUserApps = this.mPm.getInstalledApplications(128);
        for (ApplicationInfo app : currentUserApps) {
            allPackageNames.add(app.packageName);
            ret.add(app);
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

    public void checkAllApplications() {
        Set<String> apps_blacklist = new HashSet<>();
        List<ApplicationInfo> allApps = getAllApplications();
        for (ApplicationInfo ai : allApps) {
            apps_blacklist.add(ai.packageName);
        }
        GBApplication.setAppsNotifBlackList(apps_blacklist);
        notifyDataSetChanged();
    }

    public void uncheckAllApplications() {
        Set<String> apps_blacklist = new HashSet<>();
        GBApplication.setAppsNotifBlackList(apps_blacklist);
        notifyDataSetChanged();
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
    public class AppBLViewHolder extends RecyclerView.ViewHolder {
        final CheckedTextView blacklist_checkbox;
        final CheckedTextView blacklist_pebble_checkbox;
        final ImageView btnConfigureApp;
        final TextView deviceAppNameLabel;
        final TextView deviceAppVersionAuthorLabel;
        final ImageView deviceImageView;

        AppBLViewHolder(View itemView) {
            super(itemView);
            this.blacklist_checkbox = (CheckedTextView) itemView.findViewById(C1661R.id.item_checkbox);
            this.blacklist_pebble_checkbox = (CheckedTextView) itemView.findViewById(C1661R.id.item_pebble_checkbox);
            this.deviceImageView = (ImageView) itemView.findViewById(C1661R.id.item_image);
            this.deviceAppVersionAuthorLabel = (TextView) itemView.findViewById(C1661R.id.item_details);
            this.deviceAppNameLabel = (TextView) itemView.findViewById(C1661R.id.item_name);
            this.btnConfigureApp = (ImageView) itemView.findViewById(C1661R.id.btn_configureApp);
        }
    }

    /* loaded from: classes17.dex */
    private class ApplicationFilter extends Filter {
        private final AppBlacklistAdapter adapter;
        private final List<ApplicationInfo> filteredList;
        private final List<ApplicationInfo> originalList;

        private ApplicationFilter(AppBlacklistAdapter adapter, List<ApplicationInfo> originalList) {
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
                    CharSequence name = AppBlacklistAdapter.this.mPm.getApplicationLabel(ai);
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

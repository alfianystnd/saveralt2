package id.icapps.savera.activities.charts;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import id.icapps.savera.C1661R;
import id.icapps.savera.activities.AbstractGBFragment;
import id.icapps.savera.adapter.NestedFragmentAdapter;

/* loaded from: classes15.dex */
public abstract class AbstractCollectionFragment extends AbstractGBFragment {
    protected static final String ARG_ALLOW_SWIPE = "allow_swipe";
    private boolean allowSwipe;
    private int last_position = 0;
    protected NestedFragmentAdapter nestedFragmentsAdapter;
    protected ViewPager2 viewPager;

    public abstract NestedFragmentAdapter getNestedFragmentAdapter(AbstractGBFragment abstractGBFragment, FragmentManager fragmentManager);

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            this.allowSwipe = getArguments().getBoolean(ARG_ALLOW_SWIPE, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // id.icapps.savera.activities.AbstractGBFragment
    public void onMadeVisibleInActivity() {
        super.onMadeVisibleInActivity();
        this.nestedFragmentsAdapter.updateFragments(this.last_position);
    }

    @Override // id.icapps.savera.activities.AbstractGBFragment
    public void onMadeInvisibleInActivity() {
        if (this.nestedFragmentsAdapter != null) {
            this.nestedFragmentsAdapter.updateFragments(-1);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(C1661R.layout.fragment_nested_tabs, container, false);
        this.nestedFragmentsAdapter = getNestedFragmentAdapter(this, getChildFragmentManager());
        this.viewPager = (ViewPager2) rootView.findViewById(C1661R.id.pager);
        this.viewPager.setAdapter(this.nestedFragmentsAdapter);
        if (!this.allowSwipe) {
            this.viewPager.setOrientation(1);
            this.viewPager.setUserInputEnabled(false);
        }
        this.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() { // from class: id.icapps.savera.activities.charts.AbstractCollectionFragment.1
            @Override // androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback
            public void onPageSelected(final int position) {
                super.onPageSelected(position);
                AbstractCollectionFragment.this.last_position = position;
                AbstractCollectionFragment.this.viewPager.post(new Runnable() { // from class: id.icapps.savera.activities.charts.AbstractCollectionFragment.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (AbstractCollectionFragment.this.isVisibleInActivity()) {
                            AbstractCollectionFragment.this.nestedFragmentsAdapter.updateFragments(position);
                        }
                    }
                });
            }
        });
        return rootView;
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        TabLayout tabLayout = (TabLayout) view.findViewById(C1661R.id.tab_layout);
        new TabLayoutMediator(tabLayout, this.viewPager, new TabLayoutMediator.TabConfigurationStrategy() { // from class: id.icapps.savera.activities.charts.AbstractCollectionFragment$$ExternalSyntheticLambda0
            @Override // com.google.android.material.tabs.TabLayoutMediator.TabConfigurationStrategy
            public final void onConfigureTab(TabLayout.Tab tab, int i) {
                AbstractCollectionFragment.this.m506x25b49d69(tab, i);
            }
        }).attach();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: lambda$onViewCreated$0$id-icapps-savera-activities-charts-AbstractCollectionFragment */
    public /* synthetic */ void m506x25b49d69(TabLayout.Tab tab, int position) {
        switch (position) {
            case 0:
                tab.setText(getString(C1661R.string.calendar_day));
                return;
            case 1:
                tab.setText(getString(C1661R.string.calendar_week));
                return;
            case 2:
                tab.setText(getString(C1661R.string.calendar_month));
                return;
            default:
                return;
        }
    }

    @Override // id.icapps.savera.activities.AbstractGBFragment
    protected CharSequence getTitle() {
        return null;
    }
}

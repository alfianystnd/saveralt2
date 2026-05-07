package id.icapps.savera.adapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import id.icapps.savera.activities.AbstractGBFragment;
import id.icapps.savera.activities.charts.StepsDailyFragment;
import id.icapps.savera.activities.charts.StepsPeriodFragment;

/* loaded from: classes17.dex */
public class StepsFragmentAdapter extends NestedFragmentAdapter {
    protected FragmentManager fragmentManager;

    public StepsFragmentAdapter(AbstractGBFragment fragment, FragmentManager childFragmentManager) {
        super(fragment, childFragmentManager);
        this.fragmentManager = childFragmentManager;
    }

    @Override // androidx.viewpager2.adapter.FragmentStateAdapter
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new StepsDailyFragment();
            case 1:
                return StepsPeriodFragment.newInstance(7);
            case 2:
                return StepsPeriodFragment.newInstance(30);
            default:
                return new StepsDailyFragment();
        }
    }
}

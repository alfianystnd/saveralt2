package id.icapps.savera.activities.charts;

import android.os.Bundle;
import androidx.fragment.app.FragmentManager;
import id.icapps.savera.activities.AbstractGBFragment;
import id.icapps.savera.adapter.NestedFragmentAdapter;
import id.icapps.savera.adapter.StepsFragmentAdapter;

/* loaded from: classes15.dex */
public class StepsCollectionFragment extends AbstractCollectionFragment {
    public static StepsCollectionFragment newInstance(boolean allowSwipe) {
        StepsCollectionFragment fragment = new StepsCollectionFragment();
        Bundle args = new Bundle();
        args.putBoolean("allow_swipe", allowSwipe);
        fragment.setArguments(args);
        return fragment;
    }

    @Override // id.icapps.savera.activities.charts.AbstractCollectionFragment
    public NestedFragmentAdapter getNestedFragmentAdapter(AbstractGBFragment fragment, FragmentManager childFragmentManager) {
        return new StepsFragmentAdapter(this, getChildFragmentManager());
    }
}

package id.icapps.savera.adapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import id.icapps.savera.activities.AbstractGBFragment;
import java.util.List;
import java.util.function.Function;
import p010j$.util.Collection;
import p010j$.util.function.Function$CC;
import p010j$.util.stream.Collectors;

/* loaded from: classes17.dex */
public abstract class NestedFragmentAdapter extends FragmentStateAdapter {
    protected FragmentManager fragmentManager;

    public NestedFragmentAdapter(AbstractGBFragment fragment, FragmentManager childFragmentManager) {
        super(fragment);
        this.fragmentManager = childFragmentManager;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return 3;
    }

    public void updateFragments(int position) {
        List<AbstractGBFragment> fragments = (List) Collection.EL.stream(this.fragmentManager.getFragments()).map(new Function() { // from class: id.icapps.savera.adapter.NestedFragmentAdapter$$ExternalSyntheticLambda0
            @Override // java.util.function.Function
            public /* synthetic */ Function andThen(Function function) {
                return Function$CC.$default$andThen(this, function);
            }

            @Override // java.util.function.Function
            public final Object apply(Object obj) {
                return NestedFragmentAdapter.lambda$updateFragments$0((Fragment) obj);
            }

            @Override // java.util.function.Function
            public /* synthetic */ Function compose(Function function) {
                return Function$CC.$default$compose(this, function);
            }
        }).collect(Collectors.toList());
        for (AbstractGBFragment fragment : fragments) {
            if (position < 0 || fragment != this.fragmentManager.findFragmentByTag("f" + position)) {
                fragment.onMadeInvisibleInActivity();
            } else {
                fragment.onMadeVisibleInActivityInternal();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ AbstractGBFragment lambda$updateFragments$0(Fragment e) {
        return (AbstractGBFragment) e;
    }
}

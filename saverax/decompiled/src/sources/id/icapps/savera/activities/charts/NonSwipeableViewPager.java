package id.icapps.savera.activities.charts;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import androidx.viewpager.widget.ViewPager;

/* loaded from: classes15.dex */
public class NonSwipeableViewPager extends ViewPager {
    private boolean allowSwipe;

    public NonSwipeableViewPager(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.allowSwipe = true;
    }

    public void setAllowSwipe(boolean allowSwipe) {
        this.allowSwipe = allowSwipe;
    }

    @Override // androidx.viewpager.widget.ViewPager, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (this.allowSwipe) {
            return super.onInterceptTouchEvent(ev);
        }
        return false;
    }

    @Override // androidx.viewpager.widget.ViewPager, android.view.View
    public boolean onTouchEvent(MotionEvent ev) {
        if (this.allowSwipe) {
            return super.onTouchEvent(ev);
        }
        return false;
    }
}

package com.denzcoskun.imageslider.animations;

import android.view.View;
import androidx.viewpager.widget.ViewPager;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: FidgetSpinner.kt */
@Metadata(m857bv = {1, 0, 3}, m858d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0016¨\u0006\t"}, m859d2 = {"Lcom/denzcoskun/imageslider/animations/FidgetSpinner;", "Landroidx/viewpager/widget/ViewPager$PageTransformer;", "()V", "transformPage", "", "view", "Landroid/view/View;", "position", "", "imageslider_release"}, m860k = 1, m861mv = {1, 1, 16})
/* loaded from: classes.dex */
public final class FidgetSpinner implements ViewPager.PageTransformer {
    @Override // androidx.viewpager.widget.ViewPager.PageTransformer
    public void transformPage(View view, float position) {
        Intrinsics.checkParameterIsNotNull(view, "view");
        view.setTranslationX((-position) * view.getWidth());
        if (Math.abs(position) < 0.5d) {
            view.setVisibility(0);
            float f = 1;
            view.setScaleX(f - Math.abs(position));
            view.setScaleY(f - Math.abs(position));
        } else if (Math.abs(position) > 0.5d) {
            view.setVisibility(8);
        }
        if (position < -1) {
            view.setAlpha(0.0f);
            return;
        }
        if (position <= 0) {
            view.setAlpha(1.0f);
            view.setRotation(36000 * Math.abs(position) * Math.abs(position) * Math.abs(position) * Math.abs(position) * Math.abs(position) * Math.abs(position) * Math.abs(position));
        } else if (position <= 1) {
            view.setAlpha(1.0f);
            view.setRotation((-36000) * Math.abs(position) * Math.abs(position) * Math.abs(position) * Math.abs(position) * Math.abs(position) * Math.abs(position) * Math.abs(position));
        } else {
            view.setAlpha(0.0f);
        }
    }
}

package com.denzcoskun.imageslider.animations;

import android.view.View;
import androidx.viewpager.widget.ViewPager;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: DepthSlide.kt */
@Metadata(m857bv = {1, 0, 3}, m858d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u0004H\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082D¢\u0006\u0002\n\u0000¨\u0006\n"}, m859d2 = {"Lcom/denzcoskun/imageslider/animations/DepthSlide;", "Landroidx/viewpager/widget/ViewPager$PageTransformer;", "()V", "MIN_SCALE", "", "transformPage", "", "view", "Landroid/view/View;", "position", "imageslider_release"}, m860k = 1, m861mv = {1, 1, 16})
/* loaded from: classes.dex */
public final class DepthSlide implements ViewPager.PageTransformer {
    private final float MIN_SCALE = 0.75f;

    @Override // androidx.viewpager.widget.ViewPager.PageTransformer
    public void transformPage(View view, float position) {
        Intrinsics.checkParameterIsNotNull(view, "view");
        int pageWidth = view.getWidth();
        if (position < -1) {
            view.setAlpha(0.0f);
            return;
        }
        if (position <= 0) {
            view.setAlpha(1.0f);
            view.setTranslationX(0.0f);
            view.setScaleX(1.0f);
            view.setScaleY(1.0f);
            return;
        }
        float f = 1;
        if (position <= f) {
            view.setAlpha(f - position);
            view.setTranslationX(pageWidth * (-position));
            float scaleFactor = this.MIN_SCALE + ((f - this.MIN_SCALE) * (f - Math.abs(position)));
            view.setScaleX(scaleFactor);
            view.setScaleY(scaleFactor);
            return;
        }
        view.setAlpha(0.0f);
    }
}

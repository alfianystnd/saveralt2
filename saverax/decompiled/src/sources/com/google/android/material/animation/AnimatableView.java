package com.google.android.material.animation;

/* loaded from: classes19.dex */
public interface AnimatableView {

    /* loaded from: classes19.dex */
    public interface Listener {
        void onAnimationEnd();
    }

    void startAnimation(Listener listener);

    void stopAnimation();
}

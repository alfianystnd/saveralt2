package cyanogenmod.externalviews;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.view.View;

/* loaded from: classes19.dex */
public class ExternalViewProperties {
    private final View mDecorView;
    private int mHeight;
    private final View mView;
    private boolean mVisible;
    private int mWidth;
    private final int[] mScreenCoords = new int[2];
    private Rect mHitRect = new Rect();

    /* JADX INFO: Access modifiers changed from: package-private */
    public ExternalViewProperties(View view, Context context) {
        this.mView = view;
        if (context instanceof Activity) {
            this.mDecorView = ((Activity) context).getWindow().getDecorView();
        } else {
            this.mDecorView = null;
        }
    }

    public Rect getHitRect() {
        return this.mHitRect;
    }

    public int getX() {
        return this.mScreenCoords[0];
    }

    public int getY() {
        return this.mScreenCoords[1];
    }

    public int getWidth() {
        return this.mWidth;
    }

    public int getHeight() {
        return this.mHeight;
    }

    public boolean isVisible() {
        return this.mVisible;
    }

    public boolean hasChanged() {
        int previousWidth = this.mWidth;
        int previousHeight = this.mHeight;
        this.mWidth = this.mView.getWidth();
        this.mHeight = this.mView.getHeight();
        int previousX = this.mScreenCoords[0];
        int previousY = this.mScreenCoords[1];
        this.mView.getLocationOnScreen(this.mScreenCoords);
        int newX = this.mScreenCoords[0];
        int newY = this.mScreenCoords[1];
        this.mHitRect.setEmpty();
        if (this.mDecorView != null) {
            this.mDecorView.getHitRect(this.mHitRect);
        }
        boolean visible = this.mView.getLocalVisibleRect(this.mHitRect);
        this.mVisible = visible;
        return (previousX == newX && previousY == newY && previousWidth == this.mWidth && previousHeight == this.mHeight && this.mVisible == visible) ? false : true;
    }
}

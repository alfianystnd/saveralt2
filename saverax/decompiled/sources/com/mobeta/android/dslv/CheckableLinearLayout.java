package com.mobeta.android.dslv;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.Checkable;
import android.widget.LinearLayout;

/* loaded from: classes11.dex */
public class CheckableLinearLayout extends LinearLayout implements Checkable {
    private static final int CHECKABLE_CHILD_INDEX = 0;
    private Checkable child;

    public CheckableLinearLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.child = (Checkable) getChildAt(0);
    }

    @Override // android.widget.Checkable
    public boolean isChecked() {
        return this.child.isChecked();
    }

    @Override // android.widget.Checkable
    public void setChecked(boolean checked) {
        this.child.setChecked(checked);
    }

    @Override // android.widget.Checkable
    public void toggle() {
        this.child.toggle();
    }
}

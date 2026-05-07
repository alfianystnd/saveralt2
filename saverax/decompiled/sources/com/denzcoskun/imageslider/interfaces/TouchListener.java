package com.denzcoskun.imageslider.interfaces;

import com.denzcoskun.imageslider.constants.ActionTypes;
import kotlin.Metadata;

/* compiled from: TouchListener.kt */
@Metadata(m857bv = {1, 0, 3}, m858d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\bf\u0018\u00002\u00020\u0001J\u0018\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&¨\u0006\b"}, m859d2 = {"Lcom/denzcoskun/imageslider/interfaces/TouchListener;", "", "onTouched", "", "touched", "Lcom/denzcoskun/imageslider/constants/ActionTypes;", "position", "", "imageslider_release"}, m860k = 1, m861mv = {1, 1, 16})
/* loaded from: classes.dex */
public interface TouchListener {
    void onTouched(ActionTypes touched, int position);
}

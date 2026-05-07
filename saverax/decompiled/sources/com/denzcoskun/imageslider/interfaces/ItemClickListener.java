package com.denzcoskun.imageslider.interfaces;

import kotlin.Metadata;

/* compiled from: ItemClickListener.kt */
@Metadata(m857bv = {1, 0, 3}, m858d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0010\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0007"}, m859d2 = {"Lcom/denzcoskun/imageslider/interfaces/ItemClickListener;", "", "doubleClick", "", "position", "", "onItemSelected", "imageslider_release"}, m860k = 1, m861mv = {1, 1, 16})
/* loaded from: classes.dex */
public interface ItemClickListener {
    void doubleClick(int position);

    void onItemSelected(int position);
}

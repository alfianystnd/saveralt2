package androidx.camera.core.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import p010j$.util.DesugarCollections;

/* loaded from: classes.dex */
public abstract class MultiValueSet<C> {
    private Set<C> mSet = new HashSet();

    @Override // 
    /* renamed from: clone */
    public abstract MultiValueSet<C> mo962clone();

    public void addAll(List<C> value) {
        this.mSet.addAll(value);
    }

    public List<C> getAllItems() {
        return DesugarCollections.unmodifiableList(new ArrayList(this.mSet));
    }
}

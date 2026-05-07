package de.greenrobot.dao.converter;

/* loaded from: classes19.dex */
public interface PropertyConverter<P, D> {
    D convertToDatabaseValue(P p);

    P convertToEntityProperty(D d);
}

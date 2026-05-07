package id.icapps.savera.model;

import java.io.Serializable;

/* loaded from: classes15.dex */
public interface Contact extends Serializable {
    public static final String EXTRA_CONTACT = "contact";

    String getContactId();

    String getName();

    String getNumber();
}

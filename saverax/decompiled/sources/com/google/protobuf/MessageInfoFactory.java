package com.google.protobuf;

@CheckReturnValue
/* loaded from: classes19.dex */
interface MessageInfoFactory {
    boolean isSupported(Class<?> clazz);

    MessageInfo messageInfoFor(Class<?> clazz);
}

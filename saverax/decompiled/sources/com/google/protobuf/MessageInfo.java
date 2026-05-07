package com.google.protobuf;

@CheckReturnValue
/* loaded from: classes19.dex */
interface MessageInfo {
    MessageLite getDefaultInstance();

    ProtoSyntax getSyntax();

    boolean isMessageSetWireFormat();
}

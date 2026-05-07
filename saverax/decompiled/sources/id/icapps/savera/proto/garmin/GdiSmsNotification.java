package id.icapps.savera.proto.garmin;

import com.google.protobuf.AbstractMessageLite;
import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.ExtensionRegistryLite;
import com.google.protobuf.GeneratedMessageLite;
import com.google.protobuf.Internal;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.MessageLiteOrBuilder;
import com.google.protobuf.Parser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.List;
import p010j$.util.DesugarCollections;

/* loaded from: classes7.dex */
public final class GdiSmsNotification {

    /* loaded from: classes7.dex */
    public interface SmsNotificationServiceOrBuilder extends MessageLiteOrBuilder {
        SmsNotificationService.SmsCannedListChangedNotification getSmsCannedListChangedNotification();

        SmsNotificationService.SmsCannedListRequest getSmsCannedListRequest();

        SmsNotificationService.SmsCannedListResponse getSmsCannedListResponse();

        SmsNotificationService.SmsSendMessageRequest getSmsSendMessageRequest();

        SmsNotificationService.SmsSendMessageResponse getSmsSendMessageResponse();

        boolean hasSmsCannedListChangedNotification();

        boolean hasSmsCannedListRequest();

        boolean hasSmsCannedListResponse();

        boolean hasSmsSendMessageRequest();

        boolean hasSmsSendMessageResponse();
    }

    private GdiSmsNotification() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes7.dex */
    public static final class SmsNotificationService extends GeneratedMessageLite<SmsNotificationService, Builder> implements SmsNotificationServiceOrBuilder {
        private static final SmsNotificationService DEFAULT_INSTANCE;
        private static volatile Parser<SmsNotificationService> PARSER = null;
        public static final int SMS_CANNED_LIST_CHANGED_NOTIFICATION_FIELD_NUMBER = 3;
        public static final int SMS_CANNED_LIST_REQUEST_FIELD_NUMBER = 4;
        public static final int SMS_CANNED_LIST_RESPONSE_FIELD_NUMBER = 5;
        public static final int SMS_SEND_MESSAGE_REQUEST_FIELD_NUMBER = 1;
        public static final int SMS_SEND_MESSAGE_RESPONSE_FIELD_NUMBER = 2;
        private int bitField0_;
        private SmsCannedListChangedNotification smsCannedListChangedNotification_;
        private SmsCannedListRequest smsCannedListRequest_;
        private SmsCannedListResponse smsCannedListResponse_;
        private SmsSendMessageRequest smsSendMessageRequest_;
        private SmsSendMessageResponse smsSendMessageResponse_;

        /* loaded from: classes7.dex */
        public interface SmsCannedListChangedNotificationOrBuilder extends MessageLiteOrBuilder {
            CannedListType getChangedType(int i);

            int getChangedTypeCount();

            List<CannedListType> getChangedTypeList();
        }

        /* loaded from: classes7.dex */
        public interface SmsCannedListOrBuilder extends MessageLiteOrBuilder {
            String getResponse(int i);

            ByteString getResponseBytes(int i);

            int getResponseCount();

            List<String> getResponseList();

            CannedListType getType();

            boolean hasType();
        }

        /* loaded from: classes7.dex */
        public interface SmsCannedListRequestOrBuilder extends MessageLiteOrBuilder {
            CannedListType getRequestedTypes(int i);

            int getRequestedTypesCount();

            List<CannedListType> getRequestedTypesList();
        }

        /* loaded from: classes7.dex */
        public interface SmsCannedListResponseOrBuilder extends MessageLiteOrBuilder {
            SmsCannedList getLists(int i);

            int getListsCount();

            List<SmsCannedList> getListsList();

            ResponseStatus getStatus();

            boolean hasStatus();
        }

        /* loaded from: classes7.dex */
        public interface SmsSendMessageRequestOrBuilder extends MessageLiteOrBuilder {
            String getMessage();

            ByteString getMessageBytes();

            String getReceiverNumber();

            ByteString getReceiverNumberBytes();

            boolean hasMessage();

            boolean hasReceiverNumber();
        }

        /* loaded from: classes7.dex */
        public interface SmsSendMessageResponseOrBuilder extends MessageLiteOrBuilder {
            ResponseStatus getStatus();

            boolean hasStatus();
        }

        private SmsNotificationService() {
        }

        /* loaded from: classes7.dex */
        public enum CannedListType implements Internal.EnumLite {
            PHONE_CALL_RESPONSE(0),
            SMS_MESSAGE_RESPONSE(1);

            public static final int PHONE_CALL_RESPONSE_VALUE = 0;
            public static final int SMS_MESSAGE_RESPONSE_VALUE = 1;
            private static final Internal.EnumLiteMap<CannedListType> internalValueMap = new Internal.EnumLiteMap<CannedListType>() { // from class: id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.CannedListType.1
                @Override // com.google.protobuf.Internal.EnumLiteMap
                public CannedListType findValueByNumber(int number) {
                    return CannedListType.forNumber(number);
                }
            };
            private final int value;

            @Override // com.google.protobuf.Internal.EnumLite
            public final int getNumber() {
                return this.value;
            }

            @Deprecated
            public static CannedListType valueOf(int value) {
                return forNumber(value);
            }

            public static CannedListType forNumber(int value) {
                switch (value) {
                    case 0:
                        return PHONE_CALL_RESPONSE;
                    case 1:
                        return SMS_MESSAGE_RESPONSE;
                    default:
                        return null;
                }
            }

            public static Internal.EnumLiteMap<CannedListType> internalGetValueMap() {
                return internalValueMap;
            }

            public static Internal.EnumVerifier internalGetVerifier() {
                return CannedListTypeVerifier.INSTANCE;
            }

            /* JADX INFO: Access modifiers changed from: private */
            /* loaded from: classes7.dex */
            public static final class CannedListTypeVerifier implements Internal.EnumVerifier {
                static final Internal.EnumVerifier INSTANCE = new CannedListTypeVerifier();

                private CannedListTypeVerifier() {
                }

                @Override // com.google.protobuf.Internal.EnumVerifier
                public boolean isInRange(int number) {
                    return CannedListType.forNumber(number) != null;
                }
            }

            CannedListType(int value) {
                this.value = value;
            }
        }

        /* loaded from: classes7.dex */
        public enum ResponseStatus implements Internal.EnumLite {
            SUCCESS(0),
            GENERIC_ERROR(1);

            public static final int GENERIC_ERROR_VALUE = 1;
            public static final int SUCCESS_VALUE = 0;
            private static final Internal.EnumLiteMap<ResponseStatus> internalValueMap = new Internal.EnumLiteMap<ResponseStatus>() { // from class: id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.ResponseStatus.1
                @Override // com.google.protobuf.Internal.EnumLiteMap
                public ResponseStatus findValueByNumber(int number) {
                    return ResponseStatus.forNumber(number);
                }
            };
            private final int value;

            @Override // com.google.protobuf.Internal.EnumLite
            public final int getNumber() {
                return this.value;
            }

            @Deprecated
            public static ResponseStatus valueOf(int value) {
                return forNumber(value);
            }

            public static ResponseStatus forNumber(int value) {
                switch (value) {
                    case 0:
                        return SUCCESS;
                    case 1:
                        return GENERIC_ERROR;
                    default:
                        return null;
                }
            }

            public static Internal.EnumLiteMap<ResponseStatus> internalGetValueMap() {
                return internalValueMap;
            }

            public static Internal.EnumVerifier internalGetVerifier() {
                return ResponseStatusVerifier.INSTANCE;
            }

            /* JADX INFO: Access modifiers changed from: private */
            /* loaded from: classes7.dex */
            public static final class ResponseStatusVerifier implements Internal.EnumVerifier {
                static final Internal.EnumVerifier INSTANCE = new ResponseStatusVerifier();

                private ResponseStatusVerifier() {
                }

                @Override // com.google.protobuf.Internal.EnumVerifier
                public boolean isInRange(int number) {
                    return ResponseStatus.forNumber(number) != null;
                }
            }

            ResponseStatus(int value) {
                this.value = value;
            }
        }

        /* loaded from: classes7.dex */
        public static final class SmsSendMessageRequest extends GeneratedMessageLite<SmsSendMessageRequest, Builder> implements SmsSendMessageRequestOrBuilder {
            private static final SmsSendMessageRequest DEFAULT_INSTANCE;
            public static final int MESSAGE_FIELD_NUMBER = 2;
            private static volatile Parser<SmsSendMessageRequest> PARSER = null;
            public static final int RECEIVER_NUMBER_FIELD_NUMBER = 1;
            private int bitField0_;
            private String receiverNumber_ = "";
            private String message_ = "";

            private SmsSendMessageRequest() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
            public boolean hasReceiverNumber() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
            public String getReceiverNumber() {
                return this.receiverNumber_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
            public ByteString getReceiverNumberBytes() {
                return ByteString.copyFromUtf8(this.receiverNumber_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setReceiverNumber(String value) {
                value.getClass();
                this.bitField0_ |= 1;
                this.receiverNumber_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearReceiverNumber() {
                this.bitField0_ &= -2;
                this.receiverNumber_ = getDefaultInstance().getReceiverNumber();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setReceiverNumberBytes(ByteString value) {
                this.receiverNumber_ = value.toStringUtf8();
                this.bitField0_ |= 1;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
            public boolean hasMessage() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
            public String getMessage() {
                return this.message_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
            public ByteString getMessageBytes() {
                return ByteString.copyFromUtf8(this.message_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setMessage(String value) {
                value.getClass();
                this.bitField0_ |= 2;
                this.message_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearMessage() {
                this.bitField0_ &= -3;
                this.message_ = getDefaultInstance().getMessage();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setMessageBytes(ByteString value) {
                this.message_ = value.toStringUtf8();
                this.bitField0_ |= 2;
            }

            public static SmsSendMessageRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (SmsSendMessageRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsSendMessageRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsSendMessageRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsSendMessageRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (SmsSendMessageRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsSendMessageRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsSendMessageRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsSendMessageRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (SmsSendMessageRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsSendMessageRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsSendMessageRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsSendMessageRequest parseFrom(InputStream input) throws IOException {
                return (SmsSendMessageRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsSendMessageRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsSendMessageRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsSendMessageRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (SmsSendMessageRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsSendMessageRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsSendMessageRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsSendMessageRequest parseFrom(CodedInputStream input) throws IOException {
                return (SmsSendMessageRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsSendMessageRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsSendMessageRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(SmsSendMessageRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<SmsSendMessageRequest, Builder> implements SmsSendMessageRequestOrBuilder {
                private Builder() {
                    super(SmsSendMessageRequest.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
                public boolean hasReceiverNumber() {
                    return ((SmsSendMessageRequest) this.instance).hasReceiverNumber();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
                public String getReceiverNumber() {
                    return ((SmsSendMessageRequest) this.instance).getReceiverNumber();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
                public ByteString getReceiverNumberBytes() {
                    return ((SmsSendMessageRequest) this.instance).getReceiverNumberBytes();
                }

                public Builder setReceiverNumber(String value) {
                    copyOnWrite();
                    ((SmsSendMessageRequest) this.instance).setReceiverNumber(value);
                    return this;
                }

                public Builder clearReceiverNumber() {
                    copyOnWrite();
                    ((SmsSendMessageRequest) this.instance).clearReceiverNumber();
                    return this;
                }

                public Builder setReceiverNumberBytes(ByteString value) {
                    copyOnWrite();
                    ((SmsSendMessageRequest) this.instance).setReceiverNumberBytes(value);
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
                public boolean hasMessage() {
                    return ((SmsSendMessageRequest) this.instance).hasMessage();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
                public String getMessage() {
                    return ((SmsSendMessageRequest) this.instance).getMessage();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageRequestOrBuilder
                public ByteString getMessageBytes() {
                    return ((SmsSendMessageRequest) this.instance).getMessageBytes();
                }

                public Builder setMessage(String value) {
                    copyOnWrite();
                    ((SmsSendMessageRequest) this.instance).setMessage(value);
                    return this;
                }

                public Builder clearMessage() {
                    copyOnWrite();
                    ((SmsSendMessageRequest) this.instance).clearMessage();
                    return this;
                }

                public Builder setMessageBytes(ByteString value) {
                    copyOnWrite();
                    ((SmsSendMessageRequest) this.instance).setMessageBytes(value);
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new SmsSendMessageRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "receiverNumber_", "message_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဈ\u0000\u0002ဈ\u0001", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<SmsSendMessageRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (SmsSendMessageRequest.class) {
                                parser = PARSER;
                                if (parser == null) {
                                    parser = new GeneratedMessageLite.DefaultInstanceBasedParser(DEFAULT_INSTANCE);
                                    PARSER = parser;
                                }
                            }
                        }
                        return parser;
                    case GET_MEMOIZED_IS_INITIALIZED:
                        return (byte) 1;
                    case SET_MEMOIZED_IS_INITIALIZED:
                        return null;
                    default:
                        throw new UnsupportedOperationException();
                }
            }

            static {
                SmsSendMessageRequest defaultInstance = new SmsSendMessageRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(SmsSendMessageRequest.class, defaultInstance);
            }

            public static SmsSendMessageRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<SmsSendMessageRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class SmsSendMessageResponse extends GeneratedMessageLite<SmsSendMessageResponse, Builder> implements SmsSendMessageResponseOrBuilder {
            private static final SmsSendMessageResponse DEFAULT_INSTANCE;
            private static volatile Parser<SmsSendMessageResponse> PARSER = null;
            public static final int STATUS_FIELD_NUMBER = 1;
            private int bitField0_;
            private int status_;

            private SmsSendMessageResponse() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageResponseOrBuilder
            public ResponseStatus getStatus() {
                ResponseStatus result = ResponseStatus.forNumber(this.status_);
                return result == null ? ResponseStatus.SUCCESS : result;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setStatus(ResponseStatus value) {
                this.status_ = value.getNumber();
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearStatus() {
                this.bitField0_ &= -2;
                this.status_ = 0;
            }

            public static SmsSendMessageResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (SmsSendMessageResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsSendMessageResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsSendMessageResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsSendMessageResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (SmsSendMessageResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsSendMessageResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsSendMessageResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsSendMessageResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (SmsSendMessageResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsSendMessageResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsSendMessageResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsSendMessageResponse parseFrom(InputStream input) throws IOException {
                return (SmsSendMessageResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsSendMessageResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsSendMessageResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsSendMessageResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (SmsSendMessageResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsSendMessageResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsSendMessageResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsSendMessageResponse parseFrom(CodedInputStream input) throws IOException {
                return (SmsSendMessageResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsSendMessageResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsSendMessageResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(SmsSendMessageResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<SmsSendMessageResponse, Builder> implements SmsSendMessageResponseOrBuilder {
                private Builder() {
                    super(SmsSendMessageResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageResponseOrBuilder
                public boolean hasStatus() {
                    return ((SmsSendMessageResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsSendMessageResponseOrBuilder
                public ResponseStatus getStatus() {
                    return ((SmsSendMessageResponse) this.instance).getStatus();
                }

                public Builder setStatus(ResponseStatus value) {
                    copyOnWrite();
                    ((SmsSendMessageResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((SmsSendMessageResponse) this.instance).clearStatus();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new SmsSendMessageResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", ResponseStatus.internalGetVerifier()};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001᠌\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<SmsSendMessageResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (SmsSendMessageResponse.class) {
                                parser = PARSER;
                                if (parser == null) {
                                    parser = new GeneratedMessageLite.DefaultInstanceBasedParser(DEFAULT_INSTANCE);
                                    PARSER = parser;
                                }
                            }
                        }
                        return parser;
                    case GET_MEMOIZED_IS_INITIALIZED:
                        return (byte) 1;
                    case SET_MEMOIZED_IS_INITIALIZED:
                        return null;
                    default:
                        throw new UnsupportedOperationException();
                }
            }

            static {
                SmsSendMessageResponse defaultInstance = new SmsSendMessageResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(SmsSendMessageResponse.class, defaultInstance);
            }

            public static SmsSendMessageResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<SmsSendMessageResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class SmsCannedListChangedNotification extends GeneratedMessageLite<SmsCannedListChangedNotification, Builder> implements SmsCannedListChangedNotificationOrBuilder {
            public static final int CHANGED_TYPE_FIELD_NUMBER = 1;
            private static final SmsCannedListChangedNotification DEFAULT_INSTANCE;
            private static volatile Parser<SmsCannedListChangedNotification> PARSER;
            private static final Internal.IntListAdapter.IntConverter<CannedListType> changedType_converter_ = new Internal.IntListAdapter.IntConverter<CannedListType>() { // from class: id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListChangedNotification.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.google.protobuf.Internal.IntListAdapter.IntConverter
                public CannedListType convert(int from) {
                    CannedListType result = CannedListType.forNumber(from);
                    return result == null ? CannedListType.PHONE_CALL_RESPONSE : result;
                }
            };
            private Internal.IntList changedType_ = emptyIntList();

            private SmsCannedListChangedNotification() {
            }

            static {
                SmsCannedListChangedNotification defaultInstance = new SmsCannedListChangedNotification();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(SmsCannedListChangedNotification.class, defaultInstance);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListChangedNotificationOrBuilder
            public List<CannedListType> getChangedTypeList() {
                return new Internal.IntListAdapter(this.changedType_, changedType_converter_);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListChangedNotificationOrBuilder
            public int getChangedTypeCount() {
                return this.changedType_.size();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListChangedNotificationOrBuilder
            public CannedListType getChangedType(int index) {
                CannedListType result = CannedListType.forNumber(this.changedType_.getInt(index));
                return result == null ? CannedListType.PHONE_CALL_RESPONSE : result;
            }

            private void ensureChangedTypeIsMutable() {
                Internal.IntList tmp = this.changedType_;
                if (!tmp.isModifiable()) {
                    this.changedType_ = GeneratedMessageLite.mutableCopy(tmp);
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setChangedType(int index, CannedListType value) {
                value.getClass();
                ensureChangedTypeIsMutable();
                this.changedType_.setInt(index, value.getNumber());
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addChangedType(CannedListType value) {
                value.getClass();
                ensureChangedTypeIsMutable();
                this.changedType_.addInt(value.getNumber());
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addAllChangedType(Iterable<? extends CannedListType> values) {
                ensureChangedTypeIsMutable();
                for (CannedListType value : values) {
                    this.changedType_.addInt(value.getNumber());
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearChangedType() {
                this.changedType_ = emptyIntList();
            }

            public static SmsCannedListChangedNotification parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (SmsCannedListChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedListChangedNotification parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedListChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedListChangedNotification parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (SmsCannedListChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedListChangedNotification parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedListChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedListChangedNotification parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (SmsCannedListChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedListChangedNotification parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedListChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedListChangedNotification parseFrom(InputStream input) throws IOException {
                return (SmsCannedListChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedListChangedNotification parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedListChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsCannedListChangedNotification parseDelimitedFrom(InputStream input) throws IOException {
                return (SmsCannedListChangedNotification) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedListChangedNotification parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedListChangedNotification) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsCannedListChangedNotification parseFrom(CodedInputStream input) throws IOException {
                return (SmsCannedListChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedListChangedNotification parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedListChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(SmsCannedListChangedNotification prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<SmsCannedListChangedNotification, Builder> implements SmsCannedListChangedNotificationOrBuilder {
                private Builder() {
                    super(SmsCannedListChangedNotification.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListChangedNotificationOrBuilder
                public List<CannedListType> getChangedTypeList() {
                    return ((SmsCannedListChangedNotification) this.instance).getChangedTypeList();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListChangedNotificationOrBuilder
                public int getChangedTypeCount() {
                    return ((SmsCannedListChangedNotification) this.instance).getChangedTypeCount();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListChangedNotificationOrBuilder
                public CannedListType getChangedType(int index) {
                    return ((SmsCannedListChangedNotification) this.instance).getChangedType(index);
                }

                public Builder setChangedType(int index, CannedListType value) {
                    copyOnWrite();
                    ((SmsCannedListChangedNotification) this.instance).setChangedType(index, value);
                    return this;
                }

                public Builder addChangedType(CannedListType value) {
                    copyOnWrite();
                    ((SmsCannedListChangedNotification) this.instance).addChangedType(value);
                    return this;
                }

                public Builder addAllChangedType(Iterable<? extends CannedListType> values) {
                    copyOnWrite();
                    ((SmsCannedListChangedNotification) this.instance).addAllChangedType(values);
                    return this;
                }

                public Builder clearChangedType() {
                    copyOnWrite();
                    ((SmsCannedListChangedNotification) this.instance).clearChangedType();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new SmsCannedListChangedNotification();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"changedType_", CannedListType.internalGetVerifier()};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0000\u0001\u0001\u0001\u0000\u0001\u0000\u0001ࠞ", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<SmsCannedListChangedNotification> parser = PARSER;
                        if (parser == null) {
                            synchronized (SmsCannedListChangedNotification.class) {
                                parser = PARSER;
                                if (parser == null) {
                                    parser = new GeneratedMessageLite.DefaultInstanceBasedParser(DEFAULT_INSTANCE);
                                    PARSER = parser;
                                }
                            }
                        }
                        return parser;
                    case GET_MEMOIZED_IS_INITIALIZED:
                        return (byte) 1;
                    case SET_MEMOIZED_IS_INITIALIZED:
                        return null;
                    default:
                        throw new UnsupportedOperationException();
                }
            }

            public static SmsCannedListChangedNotification getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<SmsCannedListChangedNotification> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class SmsCannedListRequest extends GeneratedMessageLite<SmsCannedListRequest, Builder> implements SmsCannedListRequestOrBuilder {
            private static final SmsCannedListRequest DEFAULT_INSTANCE;
            private static volatile Parser<SmsCannedListRequest> PARSER = null;
            public static final int REQUESTED_TYPES_FIELD_NUMBER = 1;
            private static final Internal.IntListAdapter.IntConverter<CannedListType> requestedTypes_converter_ = new Internal.IntListAdapter.IntConverter<CannedListType>() { // from class: id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListRequest.1
                /* JADX WARN: Can't rename method to resolve collision */
                @Override // com.google.protobuf.Internal.IntListAdapter.IntConverter
                public CannedListType convert(int from) {
                    CannedListType result = CannedListType.forNumber(from);
                    return result == null ? CannedListType.PHONE_CALL_RESPONSE : result;
                }
            };
            private Internal.IntList requestedTypes_ = emptyIntList();

            private SmsCannedListRequest() {
            }

            static {
                SmsCannedListRequest defaultInstance = new SmsCannedListRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(SmsCannedListRequest.class, defaultInstance);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListRequestOrBuilder
            public List<CannedListType> getRequestedTypesList() {
                return new Internal.IntListAdapter(this.requestedTypes_, requestedTypes_converter_);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListRequestOrBuilder
            public int getRequestedTypesCount() {
                return this.requestedTypes_.size();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListRequestOrBuilder
            public CannedListType getRequestedTypes(int index) {
                CannedListType result = CannedListType.forNumber(this.requestedTypes_.getInt(index));
                return result == null ? CannedListType.PHONE_CALL_RESPONSE : result;
            }

            private void ensureRequestedTypesIsMutable() {
                Internal.IntList tmp = this.requestedTypes_;
                if (!tmp.isModifiable()) {
                    this.requestedTypes_ = GeneratedMessageLite.mutableCopy(tmp);
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setRequestedTypes(int index, CannedListType value) {
                value.getClass();
                ensureRequestedTypesIsMutable();
                this.requestedTypes_.setInt(index, value.getNumber());
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addRequestedTypes(CannedListType value) {
                value.getClass();
                ensureRequestedTypesIsMutable();
                this.requestedTypes_.addInt(value.getNumber());
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addAllRequestedTypes(Iterable<? extends CannedListType> values) {
                ensureRequestedTypesIsMutable();
                for (CannedListType value : values) {
                    this.requestedTypes_.addInt(value.getNumber());
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearRequestedTypes() {
                this.requestedTypes_ = emptyIntList();
            }

            public static SmsCannedListRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (SmsCannedListRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedListRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedListRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedListRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (SmsCannedListRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedListRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedListRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedListRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (SmsCannedListRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedListRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedListRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedListRequest parseFrom(InputStream input) throws IOException {
                return (SmsCannedListRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedListRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedListRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsCannedListRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (SmsCannedListRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedListRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedListRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsCannedListRequest parseFrom(CodedInputStream input) throws IOException {
                return (SmsCannedListRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedListRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedListRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(SmsCannedListRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<SmsCannedListRequest, Builder> implements SmsCannedListRequestOrBuilder {
                private Builder() {
                    super(SmsCannedListRequest.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListRequestOrBuilder
                public List<CannedListType> getRequestedTypesList() {
                    return ((SmsCannedListRequest) this.instance).getRequestedTypesList();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListRequestOrBuilder
                public int getRequestedTypesCount() {
                    return ((SmsCannedListRequest) this.instance).getRequestedTypesCount();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListRequestOrBuilder
                public CannedListType getRequestedTypes(int index) {
                    return ((SmsCannedListRequest) this.instance).getRequestedTypes(index);
                }

                public Builder setRequestedTypes(int index, CannedListType value) {
                    copyOnWrite();
                    ((SmsCannedListRequest) this.instance).setRequestedTypes(index, value);
                    return this;
                }

                public Builder addRequestedTypes(CannedListType value) {
                    copyOnWrite();
                    ((SmsCannedListRequest) this.instance).addRequestedTypes(value);
                    return this;
                }

                public Builder addAllRequestedTypes(Iterable<? extends CannedListType> values) {
                    copyOnWrite();
                    ((SmsCannedListRequest) this.instance).addAllRequestedTypes(values);
                    return this;
                }

                public Builder clearRequestedTypes() {
                    copyOnWrite();
                    ((SmsCannedListRequest) this.instance).clearRequestedTypes();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new SmsCannedListRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"requestedTypes_", CannedListType.internalGetVerifier()};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0000\u0001\u0001\u0001\u0000\u0001\u0000\u0001ࠞ", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<SmsCannedListRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (SmsCannedListRequest.class) {
                                parser = PARSER;
                                if (parser == null) {
                                    parser = new GeneratedMessageLite.DefaultInstanceBasedParser(DEFAULT_INSTANCE);
                                    PARSER = parser;
                                }
                            }
                        }
                        return parser;
                    case GET_MEMOIZED_IS_INITIALIZED:
                        return (byte) 1;
                    case SET_MEMOIZED_IS_INITIALIZED:
                        return null;
                    default:
                        throw new UnsupportedOperationException();
                }
            }

            public static SmsCannedListRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<SmsCannedListRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class SmsCannedListResponse extends GeneratedMessageLite<SmsCannedListResponse, Builder> implements SmsCannedListResponseOrBuilder {
            private static final SmsCannedListResponse DEFAULT_INSTANCE;
            public static final int LISTS_FIELD_NUMBER = 2;
            private static volatile Parser<SmsCannedListResponse> PARSER = null;
            public static final int STATUS_FIELD_NUMBER = 1;
            private int bitField0_;
            private Internal.ProtobufList<SmsCannedList> lists_ = emptyProtobufList();
            private int status_;

            private SmsCannedListResponse() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListResponseOrBuilder
            public ResponseStatus getStatus() {
                ResponseStatus result = ResponseStatus.forNumber(this.status_);
                return result == null ? ResponseStatus.SUCCESS : result;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setStatus(ResponseStatus value) {
                this.status_ = value.getNumber();
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearStatus() {
                this.bitField0_ &= -2;
                this.status_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListResponseOrBuilder
            public List<SmsCannedList> getListsList() {
                return this.lists_;
            }

            public List<? extends SmsCannedListOrBuilder> getListsOrBuilderList() {
                return this.lists_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListResponseOrBuilder
            public int getListsCount() {
                return this.lists_.size();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListResponseOrBuilder
            public SmsCannedList getLists(int index) {
                return this.lists_.get(index);
            }

            public SmsCannedListOrBuilder getListsOrBuilder(int index) {
                return this.lists_.get(index);
            }

            private void ensureListsIsMutable() {
                Internal.ProtobufList<SmsCannedList> tmp = this.lists_;
                if (!tmp.isModifiable()) {
                    this.lists_ = GeneratedMessageLite.mutableCopy(tmp);
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setLists(int index, SmsCannedList value) {
                value.getClass();
                ensureListsIsMutable();
                this.lists_.set(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addLists(SmsCannedList value) {
                value.getClass();
                ensureListsIsMutable();
                this.lists_.add(value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addLists(int index, SmsCannedList value) {
                value.getClass();
                ensureListsIsMutable();
                this.lists_.add(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addAllLists(Iterable<? extends SmsCannedList> values) {
                ensureListsIsMutable();
                AbstractMessageLite.addAll(values, this.lists_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearLists() {
                this.lists_ = emptyProtobufList();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void removeLists(int index) {
                ensureListsIsMutable();
                this.lists_.remove(index);
            }

            public static SmsCannedListResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (SmsCannedListResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedListResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedListResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedListResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (SmsCannedListResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedListResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedListResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedListResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (SmsCannedListResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedListResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedListResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedListResponse parseFrom(InputStream input) throws IOException {
                return (SmsCannedListResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedListResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedListResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsCannedListResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (SmsCannedListResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedListResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedListResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsCannedListResponse parseFrom(CodedInputStream input) throws IOException {
                return (SmsCannedListResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedListResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedListResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(SmsCannedListResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<SmsCannedListResponse, Builder> implements SmsCannedListResponseOrBuilder {
                private Builder() {
                    super(SmsCannedListResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListResponseOrBuilder
                public boolean hasStatus() {
                    return ((SmsCannedListResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListResponseOrBuilder
                public ResponseStatus getStatus() {
                    return ((SmsCannedListResponse) this.instance).getStatus();
                }

                public Builder setStatus(ResponseStatus value) {
                    copyOnWrite();
                    ((SmsCannedListResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((SmsCannedListResponse) this.instance).clearStatus();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListResponseOrBuilder
                public List<SmsCannedList> getListsList() {
                    return DesugarCollections.unmodifiableList(((SmsCannedListResponse) this.instance).getListsList());
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListResponseOrBuilder
                public int getListsCount() {
                    return ((SmsCannedListResponse) this.instance).getListsCount();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListResponseOrBuilder
                public SmsCannedList getLists(int index) {
                    return ((SmsCannedListResponse) this.instance).getLists(index);
                }

                public Builder setLists(int index, SmsCannedList value) {
                    copyOnWrite();
                    ((SmsCannedListResponse) this.instance).setLists(index, value);
                    return this;
                }

                public Builder setLists(int index, SmsCannedList.Builder builderForValue) {
                    copyOnWrite();
                    ((SmsCannedListResponse) this.instance).setLists(index, builderForValue.build());
                    return this;
                }

                public Builder addLists(SmsCannedList value) {
                    copyOnWrite();
                    ((SmsCannedListResponse) this.instance).addLists(value);
                    return this;
                }

                public Builder addLists(int index, SmsCannedList value) {
                    copyOnWrite();
                    ((SmsCannedListResponse) this.instance).addLists(index, value);
                    return this;
                }

                public Builder addLists(SmsCannedList.Builder builderForValue) {
                    copyOnWrite();
                    ((SmsCannedListResponse) this.instance).addLists(builderForValue.build());
                    return this;
                }

                public Builder addLists(int index, SmsCannedList.Builder builderForValue) {
                    copyOnWrite();
                    ((SmsCannedListResponse) this.instance).addLists(index, builderForValue.build());
                    return this;
                }

                public Builder addAllLists(Iterable<? extends SmsCannedList> values) {
                    copyOnWrite();
                    ((SmsCannedListResponse) this.instance).addAllLists(values);
                    return this;
                }

                public Builder clearLists() {
                    copyOnWrite();
                    ((SmsCannedListResponse) this.instance).clearLists();
                    return this;
                }

                public Builder removeLists(int index) {
                    copyOnWrite();
                    ((SmsCannedListResponse) this.instance).removeLists(index);
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new SmsCannedListResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", ResponseStatus.internalGetVerifier(), "lists_", SmsCannedList.class};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0001\u0000\u0001᠌\u0000\u0002\u001b", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<SmsCannedListResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (SmsCannedListResponse.class) {
                                parser = PARSER;
                                if (parser == null) {
                                    parser = new GeneratedMessageLite.DefaultInstanceBasedParser(DEFAULT_INSTANCE);
                                    PARSER = parser;
                                }
                            }
                        }
                        return parser;
                    case GET_MEMOIZED_IS_INITIALIZED:
                        return (byte) 1;
                    case SET_MEMOIZED_IS_INITIALIZED:
                        return null;
                    default:
                        throw new UnsupportedOperationException();
                }
            }

            static {
                SmsCannedListResponse defaultInstance = new SmsCannedListResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(SmsCannedListResponse.class, defaultInstance);
            }

            public static SmsCannedListResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<SmsCannedListResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class SmsCannedList extends GeneratedMessageLite<SmsCannedList, Builder> implements SmsCannedListOrBuilder {
            private static final SmsCannedList DEFAULT_INSTANCE;
            private static volatile Parser<SmsCannedList> PARSER = null;
            public static final int RESPONSE_FIELD_NUMBER = 2;
            public static final int TYPE_FIELD_NUMBER = 1;
            private int bitField0_;
            private Internal.ProtobufList<String> response_ = GeneratedMessageLite.emptyProtobufList();
            private int type_;

            private SmsCannedList() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
            public boolean hasType() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
            public CannedListType getType() {
                CannedListType result = CannedListType.forNumber(this.type_);
                return result == null ? CannedListType.PHONE_CALL_RESPONSE : result;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setType(CannedListType value) {
                this.type_ = value.getNumber();
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearType() {
                this.bitField0_ &= -2;
                this.type_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
            public List<String> getResponseList() {
                return this.response_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
            public int getResponseCount() {
                return this.response_.size();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
            public String getResponse(int index) {
                return this.response_.get(index);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
            public ByteString getResponseBytes(int index) {
                return ByteString.copyFromUtf8(this.response_.get(index));
            }

            private void ensureResponseIsMutable() {
                Internal.ProtobufList<String> tmp = this.response_;
                if (!tmp.isModifiable()) {
                    this.response_ = GeneratedMessageLite.mutableCopy(tmp);
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setResponse(int index, String value) {
                value.getClass();
                ensureResponseIsMutable();
                this.response_.set(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addResponse(String value) {
                value.getClass();
                ensureResponseIsMutable();
                this.response_.add(value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addAllResponse(Iterable<String> values) {
                ensureResponseIsMutable();
                AbstractMessageLite.addAll(values, this.response_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearResponse() {
                this.response_ = GeneratedMessageLite.emptyProtobufList();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addResponseBytes(ByteString value) {
                ensureResponseIsMutable();
                this.response_.add(value.toStringUtf8());
            }

            public static SmsCannedList parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (SmsCannedList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedList parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedList parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (SmsCannedList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedList parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedList parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (SmsCannedList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SmsCannedList parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SmsCannedList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SmsCannedList parseFrom(InputStream input) throws IOException {
                return (SmsCannedList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedList parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsCannedList parseDelimitedFrom(InputStream input) throws IOException {
                return (SmsCannedList) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedList parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedList) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SmsCannedList parseFrom(CodedInputStream input) throws IOException {
                return (SmsCannedList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SmsCannedList parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SmsCannedList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(SmsCannedList prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<SmsCannedList, Builder> implements SmsCannedListOrBuilder {
                private Builder() {
                    super(SmsCannedList.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
                public boolean hasType() {
                    return ((SmsCannedList) this.instance).hasType();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
                public CannedListType getType() {
                    return ((SmsCannedList) this.instance).getType();
                }

                public Builder setType(CannedListType value) {
                    copyOnWrite();
                    ((SmsCannedList) this.instance).setType(value);
                    return this;
                }

                public Builder clearType() {
                    copyOnWrite();
                    ((SmsCannedList) this.instance).clearType();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
                public List<String> getResponseList() {
                    return DesugarCollections.unmodifiableList(((SmsCannedList) this.instance).getResponseList());
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
                public int getResponseCount() {
                    return ((SmsCannedList) this.instance).getResponseCount();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
                public String getResponse(int index) {
                    return ((SmsCannedList) this.instance).getResponse(index);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationService.SmsCannedListOrBuilder
                public ByteString getResponseBytes(int index) {
                    return ((SmsCannedList) this.instance).getResponseBytes(index);
                }

                public Builder setResponse(int index, String value) {
                    copyOnWrite();
                    ((SmsCannedList) this.instance).setResponse(index, value);
                    return this;
                }

                public Builder addResponse(String value) {
                    copyOnWrite();
                    ((SmsCannedList) this.instance).addResponse(value);
                    return this;
                }

                public Builder addAllResponse(Iterable<String> values) {
                    copyOnWrite();
                    ((SmsCannedList) this.instance).addAllResponse(values);
                    return this;
                }

                public Builder clearResponse() {
                    copyOnWrite();
                    ((SmsCannedList) this.instance).clearResponse();
                    return this;
                }

                public Builder addResponseBytes(ByteString value) {
                    copyOnWrite();
                    ((SmsCannedList) this.instance).addResponseBytes(value);
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new SmsCannedList();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "type_", CannedListType.internalGetVerifier(), "response_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0001\u0000\u0001᠌\u0000\u0002\u001a", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<SmsCannedList> parser = PARSER;
                        if (parser == null) {
                            synchronized (SmsCannedList.class) {
                                parser = PARSER;
                                if (parser == null) {
                                    parser = new GeneratedMessageLite.DefaultInstanceBasedParser(DEFAULT_INSTANCE);
                                    PARSER = parser;
                                }
                            }
                        }
                        return parser;
                    case GET_MEMOIZED_IS_INITIALIZED:
                        return (byte) 1;
                    case SET_MEMOIZED_IS_INITIALIZED:
                        return null;
                    default:
                        throw new UnsupportedOperationException();
                }
            }

            static {
                SmsCannedList defaultInstance = new SmsCannedList();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(SmsCannedList.class, defaultInstance);
            }

            public static SmsCannedList getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<SmsCannedList> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
        public boolean hasSmsSendMessageRequest() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
        public SmsSendMessageRequest getSmsSendMessageRequest() {
            return this.smsSendMessageRequest_ == null ? SmsSendMessageRequest.getDefaultInstance() : this.smsSendMessageRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSmsSendMessageRequest(SmsSendMessageRequest value) {
            value.getClass();
            this.smsSendMessageRequest_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSmsSendMessageRequest(SmsSendMessageRequest value) {
            value.getClass();
            if (this.smsSendMessageRequest_ != null && this.smsSendMessageRequest_ != SmsSendMessageRequest.getDefaultInstance()) {
                this.smsSendMessageRequest_ = SmsSendMessageRequest.newBuilder(this.smsSendMessageRequest_).mergeFrom((SmsSendMessageRequest.Builder) value).buildPartial();
            } else {
                this.smsSendMessageRequest_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSmsSendMessageRequest() {
            this.smsSendMessageRequest_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
        public boolean hasSmsSendMessageResponse() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
        public SmsSendMessageResponse getSmsSendMessageResponse() {
            return this.smsSendMessageResponse_ == null ? SmsSendMessageResponse.getDefaultInstance() : this.smsSendMessageResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSmsSendMessageResponse(SmsSendMessageResponse value) {
            value.getClass();
            this.smsSendMessageResponse_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSmsSendMessageResponse(SmsSendMessageResponse value) {
            value.getClass();
            if (this.smsSendMessageResponse_ != null && this.smsSendMessageResponse_ != SmsSendMessageResponse.getDefaultInstance()) {
                this.smsSendMessageResponse_ = SmsSendMessageResponse.newBuilder(this.smsSendMessageResponse_).mergeFrom((SmsSendMessageResponse.Builder) value).buildPartial();
            } else {
                this.smsSendMessageResponse_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSmsSendMessageResponse() {
            this.smsSendMessageResponse_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
        public boolean hasSmsCannedListChangedNotification() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
        public SmsCannedListChangedNotification getSmsCannedListChangedNotification() {
            return this.smsCannedListChangedNotification_ == null ? SmsCannedListChangedNotification.getDefaultInstance() : this.smsCannedListChangedNotification_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSmsCannedListChangedNotification(SmsCannedListChangedNotification value) {
            value.getClass();
            this.smsCannedListChangedNotification_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSmsCannedListChangedNotification(SmsCannedListChangedNotification value) {
            value.getClass();
            if (this.smsCannedListChangedNotification_ != null && this.smsCannedListChangedNotification_ != SmsCannedListChangedNotification.getDefaultInstance()) {
                this.smsCannedListChangedNotification_ = SmsCannedListChangedNotification.newBuilder(this.smsCannedListChangedNotification_).mergeFrom((SmsCannedListChangedNotification.Builder) value).buildPartial();
            } else {
                this.smsCannedListChangedNotification_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSmsCannedListChangedNotification() {
            this.smsCannedListChangedNotification_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
        public boolean hasSmsCannedListRequest() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
        public SmsCannedListRequest getSmsCannedListRequest() {
            return this.smsCannedListRequest_ == null ? SmsCannedListRequest.getDefaultInstance() : this.smsCannedListRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSmsCannedListRequest(SmsCannedListRequest value) {
            value.getClass();
            this.smsCannedListRequest_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSmsCannedListRequest(SmsCannedListRequest value) {
            value.getClass();
            if (this.smsCannedListRequest_ != null && this.smsCannedListRequest_ != SmsCannedListRequest.getDefaultInstance()) {
                this.smsCannedListRequest_ = SmsCannedListRequest.newBuilder(this.smsCannedListRequest_).mergeFrom((SmsCannedListRequest.Builder) value).buildPartial();
            } else {
                this.smsCannedListRequest_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSmsCannedListRequest() {
            this.smsCannedListRequest_ = null;
            this.bitField0_ &= -9;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
        public boolean hasSmsCannedListResponse() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
        public SmsCannedListResponse getSmsCannedListResponse() {
            return this.smsCannedListResponse_ == null ? SmsCannedListResponse.getDefaultInstance() : this.smsCannedListResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSmsCannedListResponse(SmsCannedListResponse value) {
            value.getClass();
            this.smsCannedListResponse_ = value;
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSmsCannedListResponse(SmsCannedListResponse value) {
            value.getClass();
            if (this.smsCannedListResponse_ != null && this.smsCannedListResponse_ != SmsCannedListResponse.getDefaultInstance()) {
                this.smsCannedListResponse_ = SmsCannedListResponse.newBuilder(this.smsCannedListResponse_).mergeFrom((SmsCannedListResponse.Builder) value).buildPartial();
            } else {
                this.smsCannedListResponse_ = value;
            }
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSmsCannedListResponse() {
            this.smsCannedListResponse_ = null;
            this.bitField0_ &= -17;
        }

        public static SmsNotificationService parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (SmsNotificationService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SmsNotificationService parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SmsNotificationService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SmsNotificationService parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (SmsNotificationService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SmsNotificationService parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SmsNotificationService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SmsNotificationService parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (SmsNotificationService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SmsNotificationService parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SmsNotificationService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SmsNotificationService parseFrom(InputStream input) throws IOException {
            return (SmsNotificationService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SmsNotificationService parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SmsNotificationService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SmsNotificationService parseDelimitedFrom(InputStream input) throws IOException {
            return (SmsNotificationService) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static SmsNotificationService parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SmsNotificationService) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SmsNotificationService parseFrom(CodedInputStream input) throws IOException {
            return (SmsNotificationService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SmsNotificationService parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SmsNotificationService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(SmsNotificationService prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<SmsNotificationService, Builder> implements SmsNotificationServiceOrBuilder {
            private Builder() {
                super(SmsNotificationService.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
            public boolean hasSmsSendMessageRequest() {
                return ((SmsNotificationService) this.instance).hasSmsSendMessageRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
            public SmsSendMessageRequest getSmsSendMessageRequest() {
                return ((SmsNotificationService) this.instance).getSmsSendMessageRequest();
            }

            public Builder setSmsSendMessageRequest(SmsSendMessageRequest value) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).setSmsSendMessageRequest(value);
                return this;
            }

            public Builder setSmsSendMessageRequest(SmsSendMessageRequest.Builder builderForValue) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).setSmsSendMessageRequest(builderForValue.build());
                return this;
            }

            public Builder mergeSmsSendMessageRequest(SmsSendMessageRequest value) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).mergeSmsSendMessageRequest(value);
                return this;
            }

            public Builder clearSmsSendMessageRequest() {
                copyOnWrite();
                ((SmsNotificationService) this.instance).clearSmsSendMessageRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
            public boolean hasSmsSendMessageResponse() {
                return ((SmsNotificationService) this.instance).hasSmsSendMessageResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
            public SmsSendMessageResponse getSmsSendMessageResponse() {
                return ((SmsNotificationService) this.instance).getSmsSendMessageResponse();
            }

            public Builder setSmsSendMessageResponse(SmsSendMessageResponse value) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).setSmsSendMessageResponse(value);
                return this;
            }

            public Builder setSmsSendMessageResponse(SmsSendMessageResponse.Builder builderForValue) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).setSmsSendMessageResponse(builderForValue.build());
                return this;
            }

            public Builder mergeSmsSendMessageResponse(SmsSendMessageResponse value) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).mergeSmsSendMessageResponse(value);
                return this;
            }

            public Builder clearSmsSendMessageResponse() {
                copyOnWrite();
                ((SmsNotificationService) this.instance).clearSmsSendMessageResponse();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
            public boolean hasSmsCannedListChangedNotification() {
                return ((SmsNotificationService) this.instance).hasSmsCannedListChangedNotification();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
            public SmsCannedListChangedNotification getSmsCannedListChangedNotification() {
                return ((SmsNotificationService) this.instance).getSmsCannedListChangedNotification();
            }

            public Builder setSmsCannedListChangedNotification(SmsCannedListChangedNotification value) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).setSmsCannedListChangedNotification(value);
                return this;
            }

            public Builder setSmsCannedListChangedNotification(SmsCannedListChangedNotification.Builder builderForValue) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).setSmsCannedListChangedNotification(builderForValue.build());
                return this;
            }

            public Builder mergeSmsCannedListChangedNotification(SmsCannedListChangedNotification value) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).mergeSmsCannedListChangedNotification(value);
                return this;
            }

            public Builder clearSmsCannedListChangedNotification() {
                copyOnWrite();
                ((SmsNotificationService) this.instance).clearSmsCannedListChangedNotification();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
            public boolean hasSmsCannedListRequest() {
                return ((SmsNotificationService) this.instance).hasSmsCannedListRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
            public SmsCannedListRequest getSmsCannedListRequest() {
                return ((SmsNotificationService) this.instance).getSmsCannedListRequest();
            }

            public Builder setSmsCannedListRequest(SmsCannedListRequest value) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).setSmsCannedListRequest(value);
                return this;
            }

            public Builder setSmsCannedListRequest(SmsCannedListRequest.Builder builderForValue) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).setSmsCannedListRequest(builderForValue.build());
                return this;
            }

            public Builder mergeSmsCannedListRequest(SmsCannedListRequest value) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).mergeSmsCannedListRequest(value);
                return this;
            }

            public Builder clearSmsCannedListRequest() {
                copyOnWrite();
                ((SmsNotificationService) this.instance).clearSmsCannedListRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
            public boolean hasSmsCannedListResponse() {
                return ((SmsNotificationService) this.instance).hasSmsCannedListResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmsNotification.SmsNotificationServiceOrBuilder
            public SmsCannedListResponse getSmsCannedListResponse() {
                return ((SmsNotificationService) this.instance).getSmsCannedListResponse();
            }

            public Builder setSmsCannedListResponse(SmsCannedListResponse value) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).setSmsCannedListResponse(value);
                return this;
            }

            public Builder setSmsCannedListResponse(SmsCannedListResponse.Builder builderForValue) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).setSmsCannedListResponse(builderForValue.build());
                return this;
            }

            public Builder mergeSmsCannedListResponse(SmsCannedListResponse value) {
                copyOnWrite();
                ((SmsNotificationService) this.instance).mergeSmsCannedListResponse(value);
                return this;
            }

            public Builder clearSmsCannedListResponse() {
                copyOnWrite();
                ((SmsNotificationService) this.instance).clearSmsCannedListResponse();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new SmsNotificationService();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "smsSendMessageRequest_", "smsSendMessageResponse_", "smsCannedListChangedNotification_", "smsCannedListRequest_", "smsCannedListResponse_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0005\u0000\u0001\u0001\u0005\u0005\u0000\u0000\u0000\u0001ဉ\u0000\u0002ဉ\u0001\u0003ဉ\u0002\u0004ဉ\u0003\u0005ဉ\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<SmsNotificationService> parser = PARSER;
                    if (parser == null) {
                        synchronized (SmsNotificationService.class) {
                            parser = PARSER;
                            if (parser == null) {
                                parser = new GeneratedMessageLite.DefaultInstanceBasedParser(DEFAULT_INSTANCE);
                                PARSER = parser;
                            }
                        }
                    }
                    return parser;
                case GET_MEMOIZED_IS_INITIALIZED:
                    return (byte) 1;
                case SET_MEMOIZED_IS_INITIALIZED:
                    return null;
                default:
                    throw new UnsupportedOperationException();
            }
        }

        static {
            SmsNotificationService defaultInstance = new SmsNotificationService();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(SmsNotificationService.class, defaultInstance);
        }

        public static SmsNotificationService getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<SmsNotificationService> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

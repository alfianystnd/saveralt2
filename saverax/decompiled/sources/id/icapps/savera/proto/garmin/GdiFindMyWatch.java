package id.icapps.savera.proto.garmin;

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

/* loaded from: classes7.dex */
public final class GdiFindMyWatch {

    /* loaded from: classes7.dex */
    public interface FindMyWatchServiceOrBuilder extends MessageLiteOrBuilder {
        FindMyWatchService.FindMyWatchCancelRequest getCancelRequest();

        FindMyWatchService.FindMyWatchCancelResponse getCancelResponse();

        FindMyWatchService.FindMyWatchRequest getFindRequest();

        FindMyWatchService.FindMyWatchResponse getFindResponse();

        boolean hasCancelRequest();

        boolean hasCancelResponse();

        boolean hasFindRequest();

        boolean hasFindResponse();
    }

    private GdiFindMyWatch() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes7.dex */
    public static final class FindMyWatchService extends GeneratedMessageLite<FindMyWatchService, Builder> implements FindMyWatchServiceOrBuilder {
        public static final int CANCEL_REQUEST_FIELD_NUMBER = 3;
        public static final int CANCEL_RESPONSE_FIELD_NUMBER = 4;
        private static final FindMyWatchService DEFAULT_INSTANCE;
        public static final int FIND_REQUEST_FIELD_NUMBER = 1;
        public static final int FIND_RESPONSE_FIELD_NUMBER = 2;
        private static volatile Parser<FindMyWatchService> PARSER;
        private int bitField0_;
        private FindMyWatchCancelRequest cancelRequest_;
        private FindMyWatchCancelResponse cancelResponse_;
        private FindMyWatchRequest findRequest_;
        private FindMyWatchResponse findResponse_;
        private byte memoizedIsInitialized = 2;

        /* loaded from: classes7.dex */
        public interface FindMyWatchCancelRequestOrBuilder extends MessageLiteOrBuilder {
        }

        /* loaded from: classes7.dex */
        public interface FindMyWatchCancelResponseOrBuilder extends MessageLiteOrBuilder {
            ResponseStatus getStatus();

            boolean hasStatus();
        }

        /* loaded from: classes7.dex */
        public interface FindMyWatchRequestOrBuilder extends MessageLiteOrBuilder {
            int getTimeout();

            boolean hasTimeout();
        }

        /* loaded from: classes7.dex */
        public interface FindMyWatchResponseOrBuilder extends MessageLiteOrBuilder {
            ResponseStatus getStatus();

            boolean hasStatus();
        }

        private FindMyWatchService() {
        }

        /* loaded from: classes7.dex */
        public enum ResponseStatus implements Internal.EnumLite {
            UNKNOWN_RESPONSE_STATUS(0),
            OK(100),
            ERROR(200);

            public static final int ERROR_VALUE = 200;
            public static final int OK_VALUE = 100;
            public static final int UNKNOWN_RESPONSE_STATUS_VALUE = 0;
            private static final Internal.EnumLiteMap<ResponseStatus> internalValueMap = new Internal.EnumLiteMap<ResponseStatus>() { // from class: id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.ResponseStatus.1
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
                        return UNKNOWN_RESPONSE_STATUS;
                    case 100:
                        return OK;
                    case 200:
                        return ERROR;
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
        public static final class FindMyWatchRequest extends GeneratedMessageLite<FindMyWatchRequest, Builder> implements FindMyWatchRequestOrBuilder {
            private static final FindMyWatchRequest DEFAULT_INSTANCE;
            private static volatile Parser<FindMyWatchRequest> PARSER = null;
            public static final int TIMEOUT_FIELD_NUMBER = 1;
            private int bitField0_;
            private byte memoizedIsInitialized = 2;
            private int timeout_;

            private FindMyWatchRequest() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchRequestOrBuilder
            public boolean hasTimeout() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchRequestOrBuilder
            public int getTimeout() {
                return this.timeout_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setTimeout(int value) {
                this.bitField0_ |= 1;
                this.timeout_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearTimeout() {
                this.bitField0_ &= -2;
                this.timeout_ = 0;
            }

            public static FindMyWatchRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (FindMyWatchRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (FindMyWatchRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (FindMyWatchRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchRequest parseFrom(InputStream input) throws IOException {
                return (FindMyWatchRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static FindMyWatchRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (FindMyWatchRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static FindMyWatchRequest parseFrom(CodedInputStream input) throws IOException {
                return (FindMyWatchRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(FindMyWatchRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<FindMyWatchRequest, Builder> implements FindMyWatchRequestOrBuilder {
                private Builder() {
                    super(FindMyWatchRequest.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchRequestOrBuilder
                public boolean hasTimeout() {
                    return ((FindMyWatchRequest) this.instance).hasTimeout();
                }

                @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchRequestOrBuilder
                public int getTimeout() {
                    return ((FindMyWatchRequest) this.instance).getTimeout();
                }

                public Builder setTimeout(int value) {
                    copyOnWrite();
                    ((FindMyWatchRequest) this.instance).setTimeout(value);
                    return this;
                }

                public Builder clearTimeout() {
                    copyOnWrite();
                    ((FindMyWatchRequest) this.instance).clearTimeout();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new FindMyWatchRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "timeout_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0001\u0001ᔄ\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<FindMyWatchRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (FindMyWatchRequest.class) {
                                parser = PARSER;
                                if (parser == null) {
                                    parser = new GeneratedMessageLite.DefaultInstanceBasedParser(DEFAULT_INSTANCE);
                                    PARSER = parser;
                                }
                            }
                        }
                        return parser;
                    case GET_MEMOIZED_IS_INITIALIZED:
                        return Byte.valueOf(this.memoizedIsInitialized);
                    case SET_MEMOIZED_IS_INITIALIZED:
                        this.memoizedIsInitialized = (byte) (arg0 == null ? 0 : 1);
                        return null;
                    default:
                        throw new UnsupportedOperationException();
                }
            }

            static {
                FindMyWatchRequest defaultInstance = new FindMyWatchRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(FindMyWatchRequest.class, defaultInstance);
            }

            public static FindMyWatchRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<FindMyWatchRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class FindMyWatchResponse extends GeneratedMessageLite<FindMyWatchResponse, Builder> implements FindMyWatchResponseOrBuilder {
            private static final FindMyWatchResponse DEFAULT_INSTANCE;
            private static volatile Parser<FindMyWatchResponse> PARSER = null;
            public static final int STATUS_FIELD_NUMBER = 1;
            private int bitField0_;
            private int status_;

            private FindMyWatchResponse() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchResponseOrBuilder
            public ResponseStatus getStatus() {
                ResponseStatus result = ResponseStatus.forNumber(this.status_);
                return result == null ? ResponseStatus.UNKNOWN_RESPONSE_STATUS : result;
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

            public static FindMyWatchResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (FindMyWatchResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (FindMyWatchResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (FindMyWatchResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchResponse parseFrom(InputStream input) throws IOException {
                return (FindMyWatchResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static FindMyWatchResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (FindMyWatchResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static FindMyWatchResponse parseFrom(CodedInputStream input) throws IOException {
                return (FindMyWatchResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(FindMyWatchResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<FindMyWatchResponse, Builder> implements FindMyWatchResponseOrBuilder {
                private Builder() {
                    super(FindMyWatchResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchResponseOrBuilder
                public boolean hasStatus() {
                    return ((FindMyWatchResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchResponseOrBuilder
                public ResponseStatus getStatus() {
                    return ((FindMyWatchResponse) this.instance).getStatus();
                }

                public Builder setStatus(ResponseStatus value) {
                    copyOnWrite();
                    ((FindMyWatchResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((FindMyWatchResponse) this.instance).clearStatus();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new FindMyWatchResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", ResponseStatus.internalGetVerifier()};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001᠌\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<FindMyWatchResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (FindMyWatchResponse.class) {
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
                FindMyWatchResponse defaultInstance = new FindMyWatchResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(FindMyWatchResponse.class, defaultInstance);
            }

            public static FindMyWatchResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<FindMyWatchResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class FindMyWatchCancelRequest extends GeneratedMessageLite<FindMyWatchCancelRequest, Builder> implements FindMyWatchCancelRequestOrBuilder {
            private static final FindMyWatchCancelRequest DEFAULT_INSTANCE;
            private static volatile Parser<FindMyWatchCancelRequest> PARSER;

            private FindMyWatchCancelRequest() {
            }

            public static FindMyWatchCancelRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchCancelRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchCancelRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchCancelRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchCancelRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchCancelRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchCancelRequest parseFrom(InputStream input) throws IOException {
                return (FindMyWatchCancelRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchCancelRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchCancelRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static FindMyWatchCancelRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (FindMyWatchCancelRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchCancelRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchCancelRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static FindMyWatchCancelRequest parseFrom(CodedInputStream input) throws IOException {
                return (FindMyWatchCancelRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchCancelRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchCancelRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(FindMyWatchCancelRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<FindMyWatchCancelRequest, Builder> implements FindMyWatchCancelRequestOrBuilder {
                private Builder() {
                    super(FindMyWatchCancelRequest.DEFAULT_INSTANCE);
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new FindMyWatchCancelRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0000", null);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<FindMyWatchCancelRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (FindMyWatchCancelRequest.class) {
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
                FindMyWatchCancelRequest defaultInstance = new FindMyWatchCancelRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(FindMyWatchCancelRequest.class, defaultInstance);
            }

            public static FindMyWatchCancelRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<FindMyWatchCancelRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class FindMyWatchCancelResponse extends GeneratedMessageLite<FindMyWatchCancelResponse, Builder> implements FindMyWatchCancelResponseOrBuilder {
            private static final FindMyWatchCancelResponse DEFAULT_INSTANCE;
            private static volatile Parser<FindMyWatchCancelResponse> PARSER = null;
            public static final int STATUS_FIELD_NUMBER = 1;
            private int bitField0_;
            private int status_;

            private FindMyWatchCancelResponse() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchCancelResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchCancelResponseOrBuilder
            public ResponseStatus getStatus() {
                ResponseStatus result = ResponseStatus.forNumber(this.status_);
                return result == null ? ResponseStatus.UNKNOWN_RESPONSE_STATUS : result;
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

            public static FindMyWatchCancelResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchCancelResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchCancelResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchCancelResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchCancelResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static FindMyWatchCancelResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (FindMyWatchCancelResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static FindMyWatchCancelResponse parseFrom(InputStream input) throws IOException {
                return (FindMyWatchCancelResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchCancelResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchCancelResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static FindMyWatchCancelResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (FindMyWatchCancelResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchCancelResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchCancelResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static FindMyWatchCancelResponse parseFrom(CodedInputStream input) throws IOException {
                return (FindMyWatchCancelResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static FindMyWatchCancelResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (FindMyWatchCancelResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(FindMyWatchCancelResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<FindMyWatchCancelResponse, Builder> implements FindMyWatchCancelResponseOrBuilder {
                private Builder() {
                    super(FindMyWatchCancelResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchCancelResponseOrBuilder
                public boolean hasStatus() {
                    return ((FindMyWatchCancelResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchService.FindMyWatchCancelResponseOrBuilder
                public ResponseStatus getStatus() {
                    return ((FindMyWatchCancelResponse) this.instance).getStatus();
                }

                public Builder setStatus(ResponseStatus value) {
                    copyOnWrite();
                    ((FindMyWatchCancelResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((FindMyWatchCancelResponse) this.instance).clearStatus();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new FindMyWatchCancelResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", ResponseStatus.internalGetVerifier()};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001᠌\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<FindMyWatchCancelResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (FindMyWatchCancelResponse.class) {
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
                FindMyWatchCancelResponse defaultInstance = new FindMyWatchCancelResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(FindMyWatchCancelResponse.class, defaultInstance);
            }

            public static FindMyWatchCancelResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<FindMyWatchCancelResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
        public boolean hasFindRequest() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
        public FindMyWatchRequest getFindRequest() {
            return this.findRequest_ == null ? FindMyWatchRequest.getDefaultInstance() : this.findRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setFindRequest(FindMyWatchRequest value) {
            value.getClass();
            this.findRequest_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeFindRequest(FindMyWatchRequest value) {
            value.getClass();
            if (this.findRequest_ != null && this.findRequest_ != FindMyWatchRequest.getDefaultInstance()) {
                this.findRequest_ = FindMyWatchRequest.newBuilder(this.findRequest_).mergeFrom((FindMyWatchRequest.Builder) value).buildPartial();
            } else {
                this.findRequest_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearFindRequest() {
            this.findRequest_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
        public boolean hasFindResponse() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
        public FindMyWatchResponse getFindResponse() {
            return this.findResponse_ == null ? FindMyWatchResponse.getDefaultInstance() : this.findResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setFindResponse(FindMyWatchResponse value) {
            value.getClass();
            this.findResponse_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeFindResponse(FindMyWatchResponse value) {
            value.getClass();
            if (this.findResponse_ != null && this.findResponse_ != FindMyWatchResponse.getDefaultInstance()) {
                this.findResponse_ = FindMyWatchResponse.newBuilder(this.findResponse_).mergeFrom((FindMyWatchResponse.Builder) value).buildPartial();
            } else {
                this.findResponse_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearFindResponse() {
            this.findResponse_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
        public boolean hasCancelRequest() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
        public FindMyWatchCancelRequest getCancelRequest() {
            return this.cancelRequest_ == null ? FindMyWatchCancelRequest.getDefaultInstance() : this.cancelRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCancelRequest(FindMyWatchCancelRequest value) {
            value.getClass();
            this.cancelRequest_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeCancelRequest(FindMyWatchCancelRequest value) {
            value.getClass();
            if (this.cancelRequest_ != null && this.cancelRequest_ != FindMyWatchCancelRequest.getDefaultInstance()) {
                this.cancelRequest_ = FindMyWatchCancelRequest.newBuilder(this.cancelRequest_).mergeFrom((FindMyWatchCancelRequest.Builder) value).buildPartial();
            } else {
                this.cancelRequest_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCancelRequest() {
            this.cancelRequest_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
        public boolean hasCancelResponse() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
        public FindMyWatchCancelResponse getCancelResponse() {
            return this.cancelResponse_ == null ? FindMyWatchCancelResponse.getDefaultInstance() : this.cancelResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCancelResponse(FindMyWatchCancelResponse value) {
            value.getClass();
            this.cancelResponse_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeCancelResponse(FindMyWatchCancelResponse value) {
            value.getClass();
            if (this.cancelResponse_ != null && this.cancelResponse_ != FindMyWatchCancelResponse.getDefaultInstance()) {
                this.cancelResponse_ = FindMyWatchCancelResponse.newBuilder(this.cancelResponse_).mergeFrom((FindMyWatchCancelResponse.Builder) value).buildPartial();
            } else {
                this.cancelResponse_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCancelResponse() {
            this.cancelResponse_ = null;
            this.bitField0_ &= -9;
        }

        public static FindMyWatchService parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (FindMyWatchService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static FindMyWatchService parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (FindMyWatchService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static FindMyWatchService parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (FindMyWatchService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static FindMyWatchService parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (FindMyWatchService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static FindMyWatchService parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (FindMyWatchService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static FindMyWatchService parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (FindMyWatchService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static FindMyWatchService parseFrom(InputStream input) throws IOException {
            return (FindMyWatchService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static FindMyWatchService parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (FindMyWatchService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static FindMyWatchService parseDelimitedFrom(InputStream input) throws IOException {
            return (FindMyWatchService) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static FindMyWatchService parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (FindMyWatchService) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static FindMyWatchService parseFrom(CodedInputStream input) throws IOException {
            return (FindMyWatchService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static FindMyWatchService parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (FindMyWatchService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(FindMyWatchService prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<FindMyWatchService, Builder> implements FindMyWatchServiceOrBuilder {
            private Builder() {
                super(FindMyWatchService.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
            public boolean hasFindRequest() {
                return ((FindMyWatchService) this.instance).hasFindRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
            public FindMyWatchRequest getFindRequest() {
                return ((FindMyWatchService) this.instance).getFindRequest();
            }

            public Builder setFindRequest(FindMyWatchRequest value) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).setFindRequest(value);
                return this;
            }

            public Builder setFindRequest(FindMyWatchRequest.Builder builderForValue) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).setFindRequest(builderForValue.build());
                return this;
            }

            public Builder mergeFindRequest(FindMyWatchRequest value) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).mergeFindRequest(value);
                return this;
            }

            public Builder clearFindRequest() {
                copyOnWrite();
                ((FindMyWatchService) this.instance).clearFindRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
            public boolean hasFindResponse() {
                return ((FindMyWatchService) this.instance).hasFindResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
            public FindMyWatchResponse getFindResponse() {
                return ((FindMyWatchService) this.instance).getFindResponse();
            }

            public Builder setFindResponse(FindMyWatchResponse value) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).setFindResponse(value);
                return this;
            }

            public Builder setFindResponse(FindMyWatchResponse.Builder builderForValue) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).setFindResponse(builderForValue.build());
                return this;
            }

            public Builder mergeFindResponse(FindMyWatchResponse value) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).mergeFindResponse(value);
                return this;
            }

            public Builder clearFindResponse() {
                copyOnWrite();
                ((FindMyWatchService) this.instance).clearFindResponse();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
            public boolean hasCancelRequest() {
                return ((FindMyWatchService) this.instance).hasCancelRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
            public FindMyWatchCancelRequest getCancelRequest() {
                return ((FindMyWatchService) this.instance).getCancelRequest();
            }

            public Builder setCancelRequest(FindMyWatchCancelRequest value) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).setCancelRequest(value);
                return this;
            }

            public Builder setCancelRequest(FindMyWatchCancelRequest.Builder builderForValue) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).setCancelRequest(builderForValue.build());
                return this;
            }

            public Builder mergeCancelRequest(FindMyWatchCancelRequest value) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).mergeCancelRequest(value);
                return this;
            }

            public Builder clearCancelRequest() {
                copyOnWrite();
                ((FindMyWatchService) this.instance).clearCancelRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
            public boolean hasCancelResponse() {
                return ((FindMyWatchService) this.instance).hasCancelResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiFindMyWatch.FindMyWatchServiceOrBuilder
            public FindMyWatchCancelResponse getCancelResponse() {
                return ((FindMyWatchService) this.instance).getCancelResponse();
            }

            public Builder setCancelResponse(FindMyWatchCancelResponse value) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).setCancelResponse(value);
                return this;
            }

            public Builder setCancelResponse(FindMyWatchCancelResponse.Builder builderForValue) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).setCancelResponse(builderForValue.build());
                return this;
            }

            public Builder mergeCancelResponse(FindMyWatchCancelResponse value) {
                copyOnWrite();
                ((FindMyWatchService) this.instance).mergeCancelResponse(value);
                return this;
            }

            public Builder clearCancelResponse() {
                copyOnWrite();
                ((FindMyWatchService) this.instance).clearCancelResponse();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new FindMyWatchService();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "findRequest_", "findResponse_", "cancelRequest_", "cancelResponse_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0004\u0000\u0001\u0001\u0004\u0004\u0000\u0000\u0001\u0001ᐉ\u0000\u0002ဉ\u0001\u0003ဉ\u0002\u0004ဉ\u0003", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<FindMyWatchService> parser = PARSER;
                    if (parser == null) {
                        synchronized (FindMyWatchService.class) {
                            parser = PARSER;
                            if (parser == null) {
                                parser = new GeneratedMessageLite.DefaultInstanceBasedParser(DEFAULT_INSTANCE);
                                PARSER = parser;
                            }
                        }
                    }
                    return parser;
                case GET_MEMOIZED_IS_INITIALIZED:
                    return Byte.valueOf(this.memoizedIsInitialized);
                case SET_MEMOIZED_IS_INITIALIZED:
                    this.memoizedIsInitialized = (byte) (arg0 == null ? 0 : 1);
                    return null;
                default:
                    throw new UnsupportedOperationException();
            }
        }

        static {
            FindMyWatchService defaultInstance = new FindMyWatchService();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(FindMyWatchService.class, defaultInstance);
        }

        public static FindMyWatchService getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<FindMyWatchService> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

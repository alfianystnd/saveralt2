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
public final class GdiHttpService {

    /* loaded from: classes7.dex */
    public interface HttpServiceOrBuilder extends MessageLiteOrBuilder {
        HttpService.RawRequest getRawRequest();

        HttpService.RawResponse getRawResponse();

        boolean hasRawRequest();

        boolean hasRawResponse();
    }

    private GdiHttpService() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes7.dex */
    public static final class HttpService extends GeneratedMessageLite<HttpService, Builder> implements HttpServiceOrBuilder {
        private static final HttpService DEFAULT_INSTANCE;
        private static volatile Parser<HttpService> PARSER = null;
        public static final int RAWREQUEST_FIELD_NUMBER = 5;
        public static final int RAWRESPONSE_FIELD_NUMBER = 6;
        private int bitField0_;
        private byte memoizedIsInitialized = 2;
        private RawRequest rawRequest_;
        private RawResponse rawResponse_;

        /* loaded from: classes7.dex */
        public interface DataTransferItemOrBuilder extends MessageLiteOrBuilder {
            int getId();

            int getSize();

            boolean hasId();

            boolean hasSize();
        }

        /* loaded from: classes7.dex */
        public interface HeaderOrBuilder extends MessageLiteOrBuilder {
            String getKey();

            ByteString getKeyBytes();

            String getValue();

            ByteString getValueBytes();

            boolean hasKey();

            boolean hasValue();
        }

        /* loaded from: classes7.dex */
        public interface RawRequestOrBuilder extends MessageLiteOrBuilder {
            Header getHeader(int i);

            int getHeaderCount();

            List<Header> getHeaderList();

            Method getMethod();

            String getUrl();

            ByteString getUrlBytes();

            boolean getUseDataXfer();

            boolean hasMethod();

            boolean hasUrl();

            boolean hasUseDataXfer();
        }

        /* loaded from: classes7.dex */
        public interface RawResponseOrBuilder extends MessageLiteOrBuilder {
            ByteString getBody();

            Header getHeader(int i);

            int getHeaderCount();

            List<Header> getHeaderList();

            int getHttpStatus();

            Status getStatus();

            DataTransferItem getXferData();

            boolean hasBody();

            boolean hasHttpStatus();

            boolean hasStatus();

            boolean hasXferData();
        }

        private HttpService() {
        }

        /* loaded from: classes7.dex */
        public enum Method implements Internal.EnumLite {
            UNKNOWN_METHOD(0),
            GET(1),
            PUT(2),
            POST(3),
            DELETE(4),
            PATCH(5),
            HEAD(6);

            public static final int DELETE_VALUE = 4;
            public static final int GET_VALUE = 1;
            public static final int HEAD_VALUE = 6;
            public static final int PATCH_VALUE = 5;
            public static final int POST_VALUE = 3;
            public static final int PUT_VALUE = 2;
            public static final int UNKNOWN_METHOD_VALUE = 0;
            private static final Internal.EnumLiteMap<Method> internalValueMap = new Internal.EnumLiteMap<Method>() { // from class: id.icapps.savera.proto.garmin.GdiHttpService.HttpService.Method.1
                @Override // com.google.protobuf.Internal.EnumLiteMap
                public Method findValueByNumber(int number) {
                    return Method.forNumber(number);
                }
            };
            private final int value;

            @Override // com.google.protobuf.Internal.EnumLite
            public final int getNumber() {
                return this.value;
            }

            @Deprecated
            public static Method valueOf(int value) {
                return forNumber(value);
            }

            public static Method forNumber(int value) {
                switch (value) {
                    case 0:
                        return UNKNOWN_METHOD;
                    case 1:
                        return GET;
                    case 2:
                        return PUT;
                    case 3:
                        return POST;
                    case 4:
                        return DELETE;
                    case 5:
                        return PATCH;
                    case 6:
                        return HEAD;
                    default:
                        return null;
                }
            }

            public static Internal.EnumLiteMap<Method> internalGetValueMap() {
                return internalValueMap;
            }

            public static Internal.EnumVerifier internalGetVerifier() {
                return MethodVerifier.INSTANCE;
            }

            /* JADX INFO: Access modifiers changed from: private */
            /* loaded from: classes7.dex */
            public static final class MethodVerifier implements Internal.EnumVerifier {
                static final Internal.EnumVerifier INSTANCE = new MethodVerifier();

                private MethodVerifier() {
                }

                @Override // com.google.protobuf.Internal.EnumVerifier
                public boolean isInRange(int number) {
                    return Method.forNumber(number) != null;
                }
            }

            Method(int value) {
                this.value = value;
            }
        }

        /* loaded from: classes7.dex */
        public enum Status implements Internal.EnumLite {
            UNKNOWN_STATUS(0),
            OK(100),
            NETWORK_REQUEST_TIMED_OUT(200),
            FILE_TOO_LARGE(300),
            DATA_TRANSFER_ITEM_FAILURE(400);

            public static final int DATA_TRANSFER_ITEM_FAILURE_VALUE = 400;
            public static final int FILE_TOO_LARGE_VALUE = 300;
            public static final int NETWORK_REQUEST_TIMED_OUT_VALUE = 200;
            public static final int OK_VALUE = 100;
            public static final int UNKNOWN_STATUS_VALUE = 0;
            private static final Internal.EnumLiteMap<Status> internalValueMap = new Internal.EnumLiteMap<Status>() { // from class: id.icapps.savera.proto.garmin.GdiHttpService.HttpService.Status.1
                @Override // com.google.protobuf.Internal.EnumLiteMap
                public Status findValueByNumber(int number) {
                    return Status.forNumber(number);
                }
            };
            private final int value;

            @Override // com.google.protobuf.Internal.EnumLite
            public final int getNumber() {
                return this.value;
            }

            @Deprecated
            public static Status valueOf(int value) {
                return forNumber(value);
            }

            public static Status forNumber(int value) {
                switch (value) {
                    case 0:
                        return UNKNOWN_STATUS;
                    case 100:
                        return OK;
                    case 200:
                        return NETWORK_REQUEST_TIMED_OUT;
                    case 300:
                        return FILE_TOO_LARGE;
                    case 400:
                        return DATA_TRANSFER_ITEM_FAILURE;
                    default:
                        return null;
                }
            }

            public static Internal.EnumLiteMap<Status> internalGetValueMap() {
                return internalValueMap;
            }

            public static Internal.EnumVerifier internalGetVerifier() {
                return StatusVerifier.INSTANCE;
            }

            /* JADX INFO: Access modifiers changed from: private */
            /* loaded from: classes7.dex */
            public static final class StatusVerifier implements Internal.EnumVerifier {
                static final Internal.EnumVerifier INSTANCE = new StatusVerifier();

                private StatusVerifier() {
                }

                @Override // com.google.protobuf.Internal.EnumVerifier
                public boolean isInRange(int number) {
                    return Status.forNumber(number) != null;
                }
            }

            Status(int value) {
                this.value = value;
            }
        }

        /* loaded from: classes7.dex */
        public static final class RawRequest extends GeneratedMessageLite<RawRequest, Builder> implements RawRequestOrBuilder {
            private static final RawRequest DEFAULT_INSTANCE;
            public static final int HEADER_FIELD_NUMBER = 5;
            public static final int METHOD_FIELD_NUMBER = 3;
            private static volatile Parser<RawRequest> PARSER = null;
            public static final int URL_FIELD_NUMBER = 1;
            public static final int USEDATAXFER_FIELD_NUMBER = 6;
            private int bitField0_;
            private int method_;
            private boolean useDataXfer_;
            private byte memoizedIsInitialized = 2;
            private String url_ = "";
            private Internal.ProtobufList<Header> header_ = emptyProtobufList();

            private RawRequest() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
            public boolean hasUrl() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
            public String getUrl() {
                return this.url_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
            public ByteString getUrlBytes() {
                return ByteString.copyFromUtf8(this.url_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setUrl(String value) {
                value.getClass();
                this.bitField0_ |= 1;
                this.url_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearUrl() {
                this.bitField0_ &= -2;
                this.url_ = getDefaultInstance().getUrl();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setUrlBytes(ByteString value) {
                this.url_ = value.toStringUtf8();
                this.bitField0_ |= 1;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
            public boolean hasMethod() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
            public Method getMethod() {
                Method result = Method.forNumber(this.method_);
                return result == null ? Method.UNKNOWN_METHOD : result;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setMethod(Method value) {
                this.method_ = value.getNumber();
                this.bitField0_ |= 2;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearMethod() {
                this.bitField0_ &= -3;
                this.method_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
            public List<Header> getHeaderList() {
                return this.header_;
            }

            public List<? extends HeaderOrBuilder> getHeaderOrBuilderList() {
                return this.header_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
            public int getHeaderCount() {
                return this.header_.size();
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
            public Header getHeader(int index) {
                return this.header_.get(index);
            }

            public HeaderOrBuilder getHeaderOrBuilder(int index) {
                return this.header_.get(index);
            }

            private void ensureHeaderIsMutable() {
                Internal.ProtobufList<Header> tmp = this.header_;
                if (!tmp.isModifiable()) {
                    this.header_ = GeneratedMessageLite.mutableCopy(tmp);
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setHeader(int index, Header value) {
                value.getClass();
                ensureHeaderIsMutable();
                this.header_.set(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addHeader(Header value) {
                value.getClass();
                ensureHeaderIsMutable();
                this.header_.add(value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addHeader(int index, Header value) {
                value.getClass();
                ensureHeaderIsMutable();
                this.header_.add(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addAllHeader(Iterable<? extends Header> values) {
                ensureHeaderIsMutable();
                AbstractMessageLite.addAll(values, this.header_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearHeader() {
                this.header_ = emptyProtobufList();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void removeHeader(int index) {
                ensureHeaderIsMutable();
                this.header_.remove(index);
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
            public boolean hasUseDataXfer() {
                return (this.bitField0_ & 4) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
            public boolean getUseDataXfer() {
                return this.useDataXfer_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setUseDataXfer(boolean value) {
                this.bitField0_ |= 4;
                this.useDataXfer_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearUseDataXfer() {
                this.bitField0_ &= -5;
                this.useDataXfer_ = false;
            }

            public static RawRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (RawRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RawRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RawRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RawRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (RawRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RawRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RawRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RawRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (RawRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RawRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RawRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RawRequest parseFrom(InputStream input) throws IOException {
                return (RawRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static RawRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RawRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static RawRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (RawRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static RawRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RawRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static RawRequest parseFrom(CodedInputStream input) throws IOException {
                return (RawRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static RawRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RawRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(RawRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<RawRequest, Builder> implements RawRequestOrBuilder {
                private Builder() {
                    super(RawRequest.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
                public boolean hasUrl() {
                    return ((RawRequest) this.instance).hasUrl();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
                public String getUrl() {
                    return ((RawRequest) this.instance).getUrl();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
                public ByteString getUrlBytes() {
                    return ((RawRequest) this.instance).getUrlBytes();
                }

                public Builder setUrl(String value) {
                    copyOnWrite();
                    ((RawRequest) this.instance).setUrl(value);
                    return this;
                }

                public Builder clearUrl() {
                    copyOnWrite();
                    ((RawRequest) this.instance).clearUrl();
                    return this;
                }

                public Builder setUrlBytes(ByteString value) {
                    copyOnWrite();
                    ((RawRequest) this.instance).setUrlBytes(value);
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
                public boolean hasMethod() {
                    return ((RawRequest) this.instance).hasMethod();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
                public Method getMethod() {
                    return ((RawRequest) this.instance).getMethod();
                }

                public Builder setMethod(Method value) {
                    copyOnWrite();
                    ((RawRequest) this.instance).setMethod(value);
                    return this;
                }

                public Builder clearMethod() {
                    copyOnWrite();
                    ((RawRequest) this.instance).clearMethod();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
                public List<Header> getHeaderList() {
                    return DesugarCollections.unmodifiableList(((RawRequest) this.instance).getHeaderList());
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
                public int getHeaderCount() {
                    return ((RawRequest) this.instance).getHeaderCount();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
                public Header getHeader(int index) {
                    return ((RawRequest) this.instance).getHeader(index);
                }

                public Builder setHeader(int index, Header value) {
                    copyOnWrite();
                    ((RawRequest) this.instance).setHeader(index, value);
                    return this;
                }

                public Builder setHeader(int index, Header.Builder builderForValue) {
                    copyOnWrite();
                    ((RawRequest) this.instance).setHeader(index, builderForValue.build());
                    return this;
                }

                public Builder addHeader(Header value) {
                    copyOnWrite();
                    ((RawRequest) this.instance).addHeader(value);
                    return this;
                }

                public Builder addHeader(int index, Header value) {
                    copyOnWrite();
                    ((RawRequest) this.instance).addHeader(index, value);
                    return this;
                }

                public Builder addHeader(Header.Builder builderForValue) {
                    copyOnWrite();
                    ((RawRequest) this.instance).addHeader(builderForValue.build());
                    return this;
                }

                public Builder addHeader(int index, Header.Builder builderForValue) {
                    copyOnWrite();
                    ((RawRequest) this.instance).addHeader(index, builderForValue.build());
                    return this;
                }

                public Builder addAllHeader(Iterable<? extends Header> values) {
                    copyOnWrite();
                    ((RawRequest) this.instance).addAllHeader(values);
                    return this;
                }

                public Builder clearHeader() {
                    copyOnWrite();
                    ((RawRequest) this.instance).clearHeader();
                    return this;
                }

                public Builder removeHeader(int index) {
                    copyOnWrite();
                    ((RawRequest) this.instance).removeHeader(index);
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
                public boolean hasUseDataXfer() {
                    return ((RawRequest) this.instance).hasUseDataXfer();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawRequestOrBuilder
                public boolean getUseDataXfer() {
                    return ((RawRequest) this.instance).getUseDataXfer();
                }

                public Builder setUseDataXfer(boolean value) {
                    copyOnWrite();
                    ((RawRequest) this.instance).setUseDataXfer(value);
                    return this;
                }

                public Builder clearUseDataXfer() {
                    copyOnWrite();
                    ((RawRequest) this.instance).clearUseDataXfer();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new RawRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "url_", "method_", Method.internalGetVerifier(), "header_", Header.class, "useDataXfer_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0004\u0000\u0001\u0001\u0006\u0004\u0000\u0001\u0002\u0001ᔈ\u0000\u0003᠌\u0001\u0005Л\u0006ဇ\u0002", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<RawRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (RawRequest.class) {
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
                RawRequest defaultInstance = new RawRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(RawRequest.class, defaultInstance);
            }

            public static RawRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<RawRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class RawResponse extends GeneratedMessageLite<RawResponse, Builder> implements RawResponseOrBuilder {
            public static final int BODY_FIELD_NUMBER = 3;
            private static final RawResponse DEFAULT_INSTANCE;
            public static final int HEADER_FIELD_NUMBER = 5;
            public static final int HTTPSTATUS_FIELD_NUMBER = 2;
            private static volatile Parser<RawResponse> PARSER = null;
            public static final int STATUS_FIELD_NUMBER = 1;
            public static final int XFERDATA_FIELD_NUMBER = 4;
            private int bitField0_;
            private int httpStatus_;
            private int status_;
            private DataTransferItem xferData_;
            private byte memoizedIsInitialized = 2;
            private ByteString body_ = ByteString.EMPTY;
            private Internal.ProtobufList<Header> header_ = emptyProtobufList();

            private RawResponse() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
            public Status getStatus() {
                Status result = Status.forNumber(this.status_);
                return result == null ? Status.UNKNOWN_STATUS : result;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setStatus(Status value) {
                this.status_ = value.getNumber();
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearStatus() {
                this.bitField0_ &= -2;
                this.status_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
            public boolean hasHttpStatus() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
            public int getHttpStatus() {
                return this.httpStatus_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setHttpStatus(int value) {
                this.bitField0_ |= 2;
                this.httpStatus_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearHttpStatus() {
                this.bitField0_ &= -3;
                this.httpStatus_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
            public boolean hasBody() {
                return (this.bitField0_ & 4) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
            public ByteString getBody() {
                return this.body_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setBody(ByteString value) {
                value.getClass();
                this.bitField0_ |= 4;
                this.body_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearBody() {
                this.bitField0_ &= -5;
                this.body_ = getDefaultInstance().getBody();
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
            public boolean hasXferData() {
                return (this.bitField0_ & 8) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
            public DataTransferItem getXferData() {
                return this.xferData_ == null ? DataTransferItem.getDefaultInstance() : this.xferData_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setXferData(DataTransferItem value) {
                value.getClass();
                this.xferData_ = value;
                this.bitField0_ |= 8;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void mergeXferData(DataTransferItem value) {
                value.getClass();
                if (this.xferData_ != null && this.xferData_ != DataTransferItem.getDefaultInstance()) {
                    this.xferData_ = DataTransferItem.newBuilder(this.xferData_).mergeFrom((DataTransferItem.Builder) value).buildPartial();
                } else {
                    this.xferData_ = value;
                }
                this.bitField0_ |= 8;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearXferData() {
                this.xferData_ = null;
                this.bitField0_ &= -9;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
            public List<Header> getHeaderList() {
                return this.header_;
            }

            public List<? extends HeaderOrBuilder> getHeaderOrBuilderList() {
                return this.header_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
            public int getHeaderCount() {
                return this.header_.size();
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
            public Header getHeader(int index) {
                return this.header_.get(index);
            }

            public HeaderOrBuilder getHeaderOrBuilder(int index) {
                return this.header_.get(index);
            }

            private void ensureHeaderIsMutable() {
                Internal.ProtobufList<Header> tmp = this.header_;
                if (!tmp.isModifiable()) {
                    this.header_ = GeneratedMessageLite.mutableCopy(tmp);
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setHeader(int index, Header value) {
                value.getClass();
                ensureHeaderIsMutable();
                this.header_.set(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addHeader(Header value) {
                value.getClass();
                ensureHeaderIsMutable();
                this.header_.add(value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addHeader(int index, Header value) {
                value.getClass();
                ensureHeaderIsMutable();
                this.header_.add(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addAllHeader(Iterable<? extends Header> values) {
                ensureHeaderIsMutable();
                AbstractMessageLite.addAll(values, this.header_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearHeader() {
                this.header_ = emptyProtobufList();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void removeHeader(int index) {
                ensureHeaderIsMutable();
                this.header_.remove(index);
            }

            public static RawResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (RawResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RawResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RawResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RawResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (RawResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RawResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RawResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RawResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (RawResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RawResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RawResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RawResponse parseFrom(InputStream input) throws IOException {
                return (RawResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static RawResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RawResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static RawResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (RawResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static RawResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RawResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static RawResponse parseFrom(CodedInputStream input) throws IOException {
                return (RawResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static RawResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RawResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(RawResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<RawResponse, Builder> implements RawResponseOrBuilder {
                private Builder() {
                    super(RawResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
                public boolean hasStatus() {
                    return ((RawResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
                public Status getStatus() {
                    return ((RawResponse) this.instance).getStatus();
                }

                public Builder setStatus(Status value) {
                    copyOnWrite();
                    ((RawResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((RawResponse) this.instance).clearStatus();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
                public boolean hasHttpStatus() {
                    return ((RawResponse) this.instance).hasHttpStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
                public int getHttpStatus() {
                    return ((RawResponse) this.instance).getHttpStatus();
                }

                public Builder setHttpStatus(int value) {
                    copyOnWrite();
                    ((RawResponse) this.instance).setHttpStatus(value);
                    return this;
                }

                public Builder clearHttpStatus() {
                    copyOnWrite();
                    ((RawResponse) this.instance).clearHttpStatus();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
                public boolean hasBody() {
                    return ((RawResponse) this.instance).hasBody();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
                public ByteString getBody() {
                    return ((RawResponse) this.instance).getBody();
                }

                public Builder setBody(ByteString value) {
                    copyOnWrite();
                    ((RawResponse) this.instance).setBody(value);
                    return this;
                }

                public Builder clearBody() {
                    copyOnWrite();
                    ((RawResponse) this.instance).clearBody();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
                public boolean hasXferData() {
                    return ((RawResponse) this.instance).hasXferData();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
                public DataTransferItem getXferData() {
                    return ((RawResponse) this.instance).getXferData();
                }

                public Builder setXferData(DataTransferItem value) {
                    copyOnWrite();
                    ((RawResponse) this.instance).setXferData(value);
                    return this;
                }

                public Builder setXferData(DataTransferItem.Builder builderForValue) {
                    copyOnWrite();
                    ((RawResponse) this.instance).setXferData(builderForValue.build());
                    return this;
                }

                public Builder mergeXferData(DataTransferItem value) {
                    copyOnWrite();
                    ((RawResponse) this.instance).mergeXferData(value);
                    return this;
                }

                public Builder clearXferData() {
                    copyOnWrite();
                    ((RawResponse) this.instance).clearXferData();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
                public List<Header> getHeaderList() {
                    return DesugarCollections.unmodifiableList(((RawResponse) this.instance).getHeaderList());
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
                public int getHeaderCount() {
                    return ((RawResponse) this.instance).getHeaderCount();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.RawResponseOrBuilder
                public Header getHeader(int index) {
                    return ((RawResponse) this.instance).getHeader(index);
                }

                public Builder setHeader(int index, Header value) {
                    copyOnWrite();
                    ((RawResponse) this.instance).setHeader(index, value);
                    return this;
                }

                public Builder setHeader(int index, Header.Builder builderForValue) {
                    copyOnWrite();
                    ((RawResponse) this.instance).setHeader(index, builderForValue.build());
                    return this;
                }

                public Builder addHeader(Header value) {
                    copyOnWrite();
                    ((RawResponse) this.instance).addHeader(value);
                    return this;
                }

                public Builder addHeader(int index, Header value) {
                    copyOnWrite();
                    ((RawResponse) this.instance).addHeader(index, value);
                    return this;
                }

                public Builder addHeader(Header.Builder builderForValue) {
                    copyOnWrite();
                    ((RawResponse) this.instance).addHeader(builderForValue.build());
                    return this;
                }

                public Builder addHeader(int index, Header.Builder builderForValue) {
                    copyOnWrite();
                    ((RawResponse) this.instance).addHeader(index, builderForValue.build());
                    return this;
                }

                public Builder addAllHeader(Iterable<? extends Header> values) {
                    copyOnWrite();
                    ((RawResponse) this.instance).addAllHeader(values);
                    return this;
                }

                public Builder clearHeader() {
                    copyOnWrite();
                    ((RawResponse) this.instance).clearHeader();
                    return this;
                }

                public Builder removeHeader(int index) {
                    copyOnWrite();
                    ((RawResponse) this.instance).removeHeader(index);
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new RawResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", Status.internalGetVerifier(), "httpStatus_", "body_", "xferData_", "header_", Header.class};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0005\u0000\u0001\u0001\u0005\u0005\u0000\u0001\u0002\u0001᠌\u0000\u0002ဋ\u0001\u0003ည\u0002\u0004ᐉ\u0003\u0005Л", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<RawResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (RawResponse.class) {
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
                RawResponse defaultInstance = new RawResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(RawResponse.class, defaultInstance);
            }

            public static RawResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<RawResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class DataTransferItem extends GeneratedMessageLite<DataTransferItem, Builder> implements DataTransferItemOrBuilder {
            private static final DataTransferItem DEFAULT_INSTANCE;
            public static final int ID_FIELD_NUMBER = 1;
            private static volatile Parser<DataTransferItem> PARSER = null;
            public static final int SIZE_FIELD_NUMBER = 2;
            private int bitField0_;
            private int id_;
            private byte memoizedIsInitialized = 2;
            private int size_;

            private DataTransferItem() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.DataTransferItemOrBuilder
            public boolean hasId() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.DataTransferItemOrBuilder
            public int getId() {
                return this.id_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setId(int value) {
                this.bitField0_ |= 1;
                this.id_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearId() {
                this.bitField0_ &= -2;
                this.id_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.DataTransferItemOrBuilder
            public boolean hasSize() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.DataTransferItemOrBuilder
            public int getSize() {
                return this.size_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setSize(int value) {
                this.bitField0_ |= 2;
                this.size_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearSize() {
                this.bitField0_ &= -3;
                this.size_ = 0;
            }

            public static DataTransferItem parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (DataTransferItem) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static DataTransferItem parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (DataTransferItem) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static DataTransferItem parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (DataTransferItem) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static DataTransferItem parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (DataTransferItem) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static DataTransferItem parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (DataTransferItem) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static DataTransferItem parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (DataTransferItem) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static DataTransferItem parseFrom(InputStream input) throws IOException {
                return (DataTransferItem) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static DataTransferItem parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (DataTransferItem) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static DataTransferItem parseDelimitedFrom(InputStream input) throws IOException {
                return (DataTransferItem) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static DataTransferItem parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (DataTransferItem) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static DataTransferItem parseFrom(CodedInputStream input) throws IOException {
                return (DataTransferItem) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static DataTransferItem parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (DataTransferItem) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(DataTransferItem prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<DataTransferItem, Builder> implements DataTransferItemOrBuilder {
                private Builder() {
                    super(DataTransferItem.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.DataTransferItemOrBuilder
                public boolean hasId() {
                    return ((DataTransferItem) this.instance).hasId();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.DataTransferItemOrBuilder
                public int getId() {
                    return ((DataTransferItem) this.instance).getId();
                }

                public Builder setId(int value) {
                    copyOnWrite();
                    ((DataTransferItem) this.instance).setId(value);
                    return this;
                }

                public Builder clearId() {
                    copyOnWrite();
                    ((DataTransferItem) this.instance).clearId();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.DataTransferItemOrBuilder
                public boolean hasSize() {
                    return ((DataTransferItem) this.instance).hasSize();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.DataTransferItemOrBuilder
                public int getSize() {
                    return ((DataTransferItem) this.instance).getSize();
                }

                public Builder setSize(int value) {
                    copyOnWrite();
                    ((DataTransferItem) this.instance).setSize(value);
                    return this;
                }

                public Builder clearSize() {
                    copyOnWrite();
                    ((DataTransferItem) this.instance).clearSize();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new DataTransferItem();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "id_", "size_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0002\u0001ᔋ\u0000\u0002ᔋ\u0001", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<DataTransferItem> parser = PARSER;
                        if (parser == null) {
                            synchronized (DataTransferItem.class) {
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
                DataTransferItem defaultInstance = new DataTransferItem();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(DataTransferItem.class, defaultInstance);
            }

            public static DataTransferItem getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<DataTransferItem> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class Header extends GeneratedMessageLite<Header, Builder> implements HeaderOrBuilder {
            private static final Header DEFAULT_INSTANCE;
            public static final int KEY_FIELD_NUMBER = 1;
            private static volatile Parser<Header> PARSER = null;
            public static final int VALUE_FIELD_NUMBER = 2;
            private int bitField0_;
            private byte memoizedIsInitialized = 2;
            private String key_ = "";
            private String value_ = "";

            private Header() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
            public boolean hasKey() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
            public String getKey() {
                return this.key_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
            public ByteString getKeyBytes() {
                return ByteString.copyFromUtf8(this.key_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setKey(String value) {
                value.getClass();
                this.bitField0_ |= 1;
                this.key_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearKey() {
                this.bitField0_ &= -2;
                this.key_ = getDefaultInstance().getKey();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setKeyBytes(ByteString value) {
                this.key_ = value.toStringUtf8();
                this.bitField0_ |= 1;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
            public boolean hasValue() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
            public String getValue() {
                return this.value_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
            public ByteString getValueBytes() {
                return ByteString.copyFromUtf8(this.value_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setValue(String value) {
                value.getClass();
                this.bitField0_ |= 2;
                this.value_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearValue() {
                this.bitField0_ &= -3;
                this.value_ = getDefaultInstance().getValue();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setValueBytes(ByteString value) {
                this.value_ = value.toStringUtf8();
                this.bitField0_ |= 2;
            }

            public static Header parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (Header) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Header parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Header) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Header parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (Header) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Header parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Header) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Header parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (Header) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Header parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Header) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Header parseFrom(InputStream input) throws IOException {
                return (Header) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Header parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Header) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Header parseDelimitedFrom(InputStream input) throws IOException {
                return (Header) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static Header parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Header) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Header parseFrom(CodedInputStream input) throws IOException {
                return (Header) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Header parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Header) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(Header prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<Header, Builder> implements HeaderOrBuilder {
                private Builder() {
                    super(Header.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
                public boolean hasKey() {
                    return ((Header) this.instance).hasKey();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
                public String getKey() {
                    return ((Header) this.instance).getKey();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
                public ByteString getKeyBytes() {
                    return ((Header) this.instance).getKeyBytes();
                }

                public Builder setKey(String value) {
                    copyOnWrite();
                    ((Header) this.instance).setKey(value);
                    return this;
                }

                public Builder clearKey() {
                    copyOnWrite();
                    ((Header) this.instance).clearKey();
                    return this;
                }

                public Builder setKeyBytes(ByteString value) {
                    copyOnWrite();
                    ((Header) this.instance).setKeyBytes(value);
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
                public boolean hasValue() {
                    return ((Header) this.instance).hasValue();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
                public String getValue() {
                    return ((Header) this.instance).getValue();
                }

                @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpService.HeaderOrBuilder
                public ByteString getValueBytes() {
                    return ((Header) this.instance).getValueBytes();
                }

                public Builder setValue(String value) {
                    copyOnWrite();
                    ((Header) this.instance).setValue(value);
                    return this;
                }

                public Builder clearValue() {
                    copyOnWrite();
                    ((Header) this.instance).clearValue();
                    return this;
                }

                public Builder setValueBytes(ByteString value) {
                    copyOnWrite();
                    ((Header) this.instance).setValueBytes(value);
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new Header();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "key_", "value_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0002\u0001ᔈ\u0000\u0002ᔈ\u0001", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<Header> parser = PARSER;
                        if (parser == null) {
                            synchronized (Header.class) {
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
                Header defaultInstance = new Header();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(Header.class, defaultInstance);
            }

            public static Header getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<Header> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpServiceOrBuilder
        public boolean hasRawRequest() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpServiceOrBuilder
        public RawRequest getRawRequest() {
            return this.rawRequest_ == null ? RawRequest.getDefaultInstance() : this.rawRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setRawRequest(RawRequest value) {
            value.getClass();
            this.rawRequest_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeRawRequest(RawRequest value) {
            value.getClass();
            if (this.rawRequest_ != null && this.rawRequest_ != RawRequest.getDefaultInstance()) {
                this.rawRequest_ = RawRequest.newBuilder(this.rawRequest_).mergeFrom((RawRequest.Builder) value).buildPartial();
            } else {
                this.rawRequest_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearRawRequest() {
            this.rawRequest_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpServiceOrBuilder
        public boolean hasRawResponse() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpServiceOrBuilder
        public RawResponse getRawResponse() {
            return this.rawResponse_ == null ? RawResponse.getDefaultInstance() : this.rawResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setRawResponse(RawResponse value) {
            value.getClass();
            this.rawResponse_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeRawResponse(RawResponse value) {
            value.getClass();
            if (this.rawResponse_ != null && this.rawResponse_ != RawResponse.getDefaultInstance()) {
                this.rawResponse_ = RawResponse.newBuilder(this.rawResponse_).mergeFrom((RawResponse.Builder) value).buildPartial();
            } else {
                this.rawResponse_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearRawResponse() {
            this.rawResponse_ = null;
            this.bitField0_ &= -3;
        }

        public static HttpService parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (HttpService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static HttpService parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (HttpService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static HttpService parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (HttpService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static HttpService parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (HttpService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static HttpService parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (HttpService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static HttpService parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (HttpService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static HttpService parseFrom(InputStream input) throws IOException {
            return (HttpService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static HttpService parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (HttpService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static HttpService parseDelimitedFrom(InputStream input) throws IOException {
            return (HttpService) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static HttpService parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (HttpService) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static HttpService parseFrom(CodedInputStream input) throws IOException {
            return (HttpService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static HttpService parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (HttpService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(HttpService prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<HttpService, Builder> implements HttpServiceOrBuilder {
            private Builder() {
                super(HttpService.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpServiceOrBuilder
            public boolean hasRawRequest() {
                return ((HttpService) this.instance).hasRawRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpServiceOrBuilder
            public RawRequest getRawRequest() {
                return ((HttpService) this.instance).getRawRequest();
            }

            public Builder setRawRequest(RawRequest value) {
                copyOnWrite();
                ((HttpService) this.instance).setRawRequest(value);
                return this;
            }

            public Builder setRawRequest(RawRequest.Builder builderForValue) {
                copyOnWrite();
                ((HttpService) this.instance).setRawRequest(builderForValue.build());
                return this;
            }

            public Builder mergeRawRequest(RawRequest value) {
                copyOnWrite();
                ((HttpService) this.instance).mergeRawRequest(value);
                return this;
            }

            public Builder clearRawRequest() {
                copyOnWrite();
                ((HttpService) this.instance).clearRawRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpServiceOrBuilder
            public boolean hasRawResponse() {
                return ((HttpService) this.instance).hasRawResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiHttpService.HttpServiceOrBuilder
            public RawResponse getRawResponse() {
                return ((HttpService) this.instance).getRawResponse();
            }

            public Builder setRawResponse(RawResponse value) {
                copyOnWrite();
                ((HttpService) this.instance).setRawResponse(value);
                return this;
            }

            public Builder setRawResponse(RawResponse.Builder builderForValue) {
                copyOnWrite();
                ((HttpService) this.instance).setRawResponse(builderForValue.build());
                return this;
            }

            public Builder mergeRawResponse(RawResponse value) {
                copyOnWrite();
                ((HttpService) this.instance).mergeRawResponse(value);
                return this;
            }

            public Builder clearRawResponse() {
                copyOnWrite();
                ((HttpService) this.instance).clearRawResponse();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new HttpService();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "rawRequest_", "rawResponse_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0005\u0006\u0002\u0000\u0000\u0002\u0005ᐉ\u0000\u0006ᐉ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<HttpService> parser = PARSER;
                    if (parser == null) {
                        synchronized (HttpService.class) {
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
            HttpService defaultInstance = new HttpService();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(HttpService.class, defaultInstance);
        }

        public static HttpService getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<HttpService> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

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
public final class GdiDataTransferService {

    /* loaded from: classes7.dex */
    public interface DataTransferServiceOrBuilder extends MessageLiteOrBuilder {
        DataTransferService.DataDownloadRequest getDataDownloadRequest();

        DataTransferService.DataDownloadResponse getDataDownloadResponse();

        boolean hasDataDownloadRequest();

        boolean hasDataDownloadResponse();
    }

    private GdiDataTransferService() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes7.dex */
    public static final class DataTransferService extends GeneratedMessageLite<DataTransferService, Builder> implements DataTransferServiceOrBuilder {
        public static final int DATADOWNLOADREQUEST_FIELD_NUMBER = 1;
        public static final int DATADOWNLOADRESPONSE_FIELD_NUMBER = 2;
        private static final DataTransferService DEFAULT_INSTANCE;
        private static volatile Parser<DataTransferService> PARSER;
        private int bitField0_;
        private DataDownloadRequest dataDownloadRequest_;
        private DataDownloadResponse dataDownloadResponse_;
        private byte memoizedIsInitialized = 2;

        /* loaded from: classes7.dex */
        public interface DataDownloadRequestOrBuilder extends MessageLiteOrBuilder {
            int getId();

            int getMaxChunkSize();

            int getOffset();

            boolean hasId();

            boolean hasMaxChunkSize();

            boolean hasOffset();
        }

        /* loaded from: classes7.dex */
        public interface DataDownloadResponseOrBuilder extends MessageLiteOrBuilder {
            int getId();

            int getOffset();

            ByteString getPayload();

            Status getStatus();

            boolean hasId();

            boolean hasOffset();

            boolean hasPayload();

            boolean hasStatus();
        }

        private DataTransferService() {
        }

        /* loaded from: classes7.dex */
        public enum Status implements Internal.EnumLite {
            UNKNOWN(0),
            SUCCESS(1),
            INVALID_ID(2),
            INVALID_OFFSET(3);

            public static final int INVALID_ID_VALUE = 2;
            public static final int INVALID_OFFSET_VALUE = 3;
            public static final int SUCCESS_VALUE = 1;
            public static final int UNKNOWN_VALUE = 0;
            private static final Internal.EnumLiteMap<Status> internalValueMap = new Internal.EnumLiteMap<Status>() { // from class: id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.Status.1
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
                        return UNKNOWN;
                    case 1:
                        return SUCCESS;
                    case 2:
                        return INVALID_ID;
                    case 3:
                        return INVALID_OFFSET;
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
        public static final class DataDownloadRequest extends GeneratedMessageLite<DataDownloadRequest, Builder> implements DataDownloadRequestOrBuilder {
            private static final DataDownloadRequest DEFAULT_INSTANCE;
            public static final int ID_FIELD_NUMBER = 1;
            public static final int MAXCHUNKSIZE_FIELD_NUMBER = 3;
            public static final int OFFSET_FIELD_NUMBER = 2;
            private static volatile Parser<DataDownloadRequest> PARSER;
            private int bitField0_;
            private int id_;
            private int maxChunkSize_;
            private byte memoizedIsInitialized = 2;
            private int offset_;

            private DataDownloadRequest() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
            public boolean hasId() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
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

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
            public boolean hasOffset() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
            public int getOffset() {
                return this.offset_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setOffset(int value) {
                this.bitField0_ |= 2;
                this.offset_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearOffset() {
                this.bitField0_ &= -3;
                this.offset_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
            public boolean hasMaxChunkSize() {
                return (this.bitField0_ & 4) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
            public int getMaxChunkSize() {
                return this.maxChunkSize_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setMaxChunkSize(int value) {
                this.bitField0_ |= 4;
                this.maxChunkSize_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearMaxChunkSize() {
                this.bitField0_ &= -5;
                this.maxChunkSize_ = 0;
            }

            public static DataDownloadRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (DataDownloadRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static DataDownloadRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (DataDownloadRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static DataDownloadRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (DataDownloadRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static DataDownloadRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (DataDownloadRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static DataDownloadRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (DataDownloadRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static DataDownloadRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (DataDownloadRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static DataDownloadRequest parseFrom(InputStream input) throws IOException {
                return (DataDownloadRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static DataDownloadRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (DataDownloadRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static DataDownloadRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (DataDownloadRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static DataDownloadRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (DataDownloadRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static DataDownloadRequest parseFrom(CodedInputStream input) throws IOException {
                return (DataDownloadRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static DataDownloadRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (DataDownloadRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(DataDownloadRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<DataDownloadRequest, Builder> implements DataDownloadRequestOrBuilder {
                private Builder() {
                    super(DataDownloadRequest.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
                public boolean hasId() {
                    return ((DataDownloadRequest) this.instance).hasId();
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
                public int getId() {
                    return ((DataDownloadRequest) this.instance).getId();
                }

                public Builder setId(int value) {
                    copyOnWrite();
                    ((DataDownloadRequest) this.instance).setId(value);
                    return this;
                }

                public Builder clearId() {
                    copyOnWrite();
                    ((DataDownloadRequest) this.instance).clearId();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
                public boolean hasOffset() {
                    return ((DataDownloadRequest) this.instance).hasOffset();
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
                public int getOffset() {
                    return ((DataDownloadRequest) this.instance).getOffset();
                }

                public Builder setOffset(int value) {
                    copyOnWrite();
                    ((DataDownloadRequest) this.instance).setOffset(value);
                    return this;
                }

                public Builder clearOffset() {
                    copyOnWrite();
                    ((DataDownloadRequest) this.instance).clearOffset();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
                public boolean hasMaxChunkSize() {
                    return ((DataDownloadRequest) this.instance).hasMaxChunkSize();
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadRequestOrBuilder
                public int getMaxChunkSize() {
                    return ((DataDownloadRequest) this.instance).getMaxChunkSize();
                }

                public Builder setMaxChunkSize(int value) {
                    copyOnWrite();
                    ((DataDownloadRequest) this.instance).setMaxChunkSize(value);
                    return this;
                }

                public Builder clearMaxChunkSize() {
                    copyOnWrite();
                    ((DataDownloadRequest) this.instance).clearMaxChunkSize();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new DataDownloadRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "id_", "offset_", "maxChunkSize_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0003\u0000\u0001\u0001\u0003\u0003\u0000\u0000\u0002\u0001ᔋ\u0000\u0002ᔋ\u0001\u0003ဋ\u0002", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<DataDownloadRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (DataDownloadRequest.class) {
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
                DataDownloadRequest defaultInstance = new DataDownloadRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(DataDownloadRequest.class, defaultInstance);
            }

            public static DataDownloadRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<DataDownloadRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class DataDownloadResponse extends GeneratedMessageLite<DataDownloadResponse, Builder> implements DataDownloadResponseOrBuilder {
            private static final DataDownloadResponse DEFAULT_INSTANCE;
            public static final int ID_FIELD_NUMBER = 2;
            public static final int OFFSET_FIELD_NUMBER = 3;
            private static volatile Parser<DataDownloadResponse> PARSER = null;
            public static final int PAYLOAD_FIELD_NUMBER = 4;
            public static final int STATUS_FIELD_NUMBER = 1;
            private int bitField0_;
            private int id_;
            private int offset_;
            private int status_;
            private byte memoizedIsInitialized = 2;
            private ByteString payload_ = ByteString.EMPTY;

            private DataDownloadResponse() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
            public Status getStatus() {
                Status result = Status.forNumber(this.status_);
                return result == null ? Status.UNKNOWN : result;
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

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
            public boolean hasId() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
            public int getId() {
                return this.id_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setId(int value) {
                this.bitField0_ |= 2;
                this.id_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearId() {
                this.bitField0_ &= -3;
                this.id_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
            public boolean hasOffset() {
                return (this.bitField0_ & 4) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
            public int getOffset() {
                return this.offset_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setOffset(int value) {
                this.bitField0_ |= 4;
                this.offset_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearOffset() {
                this.bitField0_ &= -5;
                this.offset_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
            public boolean hasPayload() {
                return (this.bitField0_ & 8) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
            public ByteString getPayload() {
                return this.payload_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setPayload(ByteString value) {
                value.getClass();
                this.bitField0_ |= 8;
                this.payload_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearPayload() {
                this.bitField0_ &= -9;
                this.payload_ = getDefaultInstance().getPayload();
            }

            public static DataDownloadResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (DataDownloadResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static DataDownloadResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (DataDownloadResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static DataDownloadResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (DataDownloadResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static DataDownloadResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (DataDownloadResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static DataDownloadResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (DataDownloadResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static DataDownloadResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (DataDownloadResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static DataDownloadResponse parseFrom(InputStream input) throws IOException {
                return (DataDownloadResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static DataDownloadResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (DataDownloadResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static DataDownloadResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (DataDownloadResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static DataDownloadResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (DataDownloadResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static DataDownloadResponse parseFrom(CodedInputStream input) throws IOException {
                return (DataDownloadResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static DataDownloadResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (DataDownloadResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(DataDownloadResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<DataDownloadResponse, Builder> implements DataDownloadResponseOrBuilder {
                private Builder() {
                    super(DataDownloadResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
                public boolean hasStatus() {
                    return ((DataDownloadResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
                public Status getStatus() {
                    return ((DataDownloadResponse) this.instance).getStatus();
                }

                public Builder setStatus(Status value) {
                    copyOnWrite();
                    ((DataDownloadResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((DataDownloadResponse) this.instance).clearStatus();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
                public boolean hasId() {
                    return ((DataDownloadResponse) this.instance).hasId();
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
                public int getId() {
                    return ((DataDownloadResponse) this.instance).getId();
                }

                public Builder setId(int value) {
                    copyOnWrite();
                    ((DataDownloadResponse) this.instance).setId(value);
                    return this;
                }

                public Builder clearId() {
                    copyOnWrite();
                    ((DataDownloadResponse) this.instance).clearId();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
                public boolean hasOffset() {
                    return ((DataDownloadResponse) this.instance).hasOffset();
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
                public int getOffset() {
                    return ((DataDownloadResponse) this.instance).getOffset();
                }

                public Builder setOffset(int value) {
                    copyOnWrite();
                    ((DataDownloadResponse) this.instance).setOffset(value);
                    return this;
                }

                public Builder clearOffset() {
                    copyOnWrite();
                    ((DataDownloadResponse) this.instance).clearOffset();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
                public boolean hasPayload() {
                    return ((DataDownloadResponse) this.instance).hasPayload();
                }

                @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferService.DataDownloadResponseOrBuilder
                public ByteString getPayload() {
                    return ((DataDownloadResponse) this.instance).getPayload();
                }

                public Builder setPayload(ByteString value) {
                    copyOnWrite();
                    ((DataDownloadResponse) this.instance).setPayload(value);
                    return this;
                }

                public Builder clearPayload() {
                    copyOnWrite();
                    ((DataDownloadResponse) this.instance).clearPayload();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new DataDownloadResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", Status.internalGetVerifier(), "id_", "offset_", "payload_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0004\u0000\u0001\u0001\u0004\u0004\u0000\u0000\u0003\u0001ᴌ\u0000\u0002ᔋ\u0001\u0003ᔋ\u0002\u0004ည\u0003", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<DataDownloadResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (DataDownloadResponse.class) {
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
                DataDownloadResponse defaultInstance = new DataDownloadResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(DataDownloadResponse.class, defaultInstance);
            }

            public static DataDownloadResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<DataDownloadResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferServiceOrBuilder
        public boolean hasDataDownloadRequest() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferServiceOrBuilder
        public DataDownloadRequest getDataDownloadRequest() {
            return this.dataDownloadRequest_ == null ? DataDownloadRequest.getDefaultInstance() : this.dataDownloadRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setDataDownloadRequest(DataDownloadRequest value) {
            value.getClass();
            this.dataDownloadRequest_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeDataDownloadRequest(DataDownloadRequest value) {
            value.getClass();
            if (this.dataDownloadRequest_ != null && this.dataDownloadRequest_ != DataDownloadRequest.getDefaultInstance()) {
                this.dataDownloadRequest_ = DataDownloadRequest.newBuilder(this.dataDownloadRequest_).mergeFrom((DataDownloadRequest.Builder) value).buildPartial();
            } else {
                this.dataDownloadRequest_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearDataDownloadRequest() {
            this.dataDownloadRequest_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferServiceOrBuilder
        public boolean hasDataDownloadResponse() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferServiceOrBuilder
        public DataDownloadResponse getDataDownloadResponse() {
            return this.dataDownloadResponse_ == null ? DataDownloadResponse.getDefaultInstance() : this.dataDownloadResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setDataDownloadResponse(DataDownloadResponse value) {
            value.getClass();
            this.dataDownloadResponse_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeDataDownloadResponse(DataDownloadResponse value) {
            value.getClass();
            if (this.dataDownloadResponse_ != null && this.dataDownloadResponse_ != DataDownloadResponse.getDefaultInstance()) {
                this.dataDownloadResponse_ = DataDownloadResponse.newBuilder(this.dataDownloadResponse_).mergeFrom((DataDownloadResponse.Builder) value).buildPartial();
            } else {
                this.dataDownloadResponse_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearDataDownloadResponse() {
            this.dataDownloadResponse_ = null;
            this.bitField0_ &= -3;
        }

        public static DataTransferService parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (DataTransferService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static DataTransferService parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (DataTransferService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static DataTransferService parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (DataTransferService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static DataTransferService parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (DataTransferService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static DataTransferService parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (DataTransferService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static DataTransferService parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (DataTransferService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static DataTransferService parseFrom(InputStream input) throws IOException {
            return (DataTransferService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static DataTransferService parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (DataTransferService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static DataTransferService parseDelimitedFrom(InputStream input) throws IOException {
            return (DataTransferService) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static DataTransferService parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (DataTransferService) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static DataTransferService parseFrom(CodedInputStream input) throws IOException {
            return (DataTransferService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static DataTransferService parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (DataTransferService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(DataTransferService prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<DataTransferService, Builder> implements DataTransferServiceOrBuilder {
            private Builder() {
                super(DataTransferService.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferServiceOrBuilder
            public boolean hasDataDownloadRequest() {
                return ((DataTransferService) this.instance).hasDataDownloadRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferServiceOrBuilder
            public DataDownloadRequest getDataDownloadRequest() {
                return ((DataTransferService) this.instance).getDataDownloadRequest();
            }

            public Builder setDataDownloadRequest(DataDownloadRequest value) {
                copyOnWrite();
                ((DataTransferService) this.instance).setDataDownloadRequest(value);
                return this;
            }

            public Builder setDataDownloadRequest(DataDownloadRequest.Builder builderForValue) {
                copyOnWrite();
                ((DataTransferService) this.instance).setDataDownloadRequest(builderForValue.build());
                return this;
            }

            public Builder mergeDataDownloadRequest(DataDownloadRequest value) {
                copyOnWrite();
                ((DataTransferService) this.instance).mergeDataDownloadRequest(value);
                return this;
            }

            public Builder clearDataDownloadRequest() {
                copyOnWrite();
                ((DataTransferService) this.instance).clearDataDownloadRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferServiceOrBuilder
            public boolean hasDataDownloadResponse() {
                return ((DataTransferService) this.instance).hasDataDownloadResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiDataTransferService.DataTransferServiceOrBuilder
            public DataDownloadResponse getDataDownloadResponse() {
                return ((DataTransferService) this.instance).getDataDownloadResponse();
            }

            public Builder setDataDownloadResponse(DataDownloadResponse value) {
                copyOnWrite();
                ((DataTransferService) this.instance).setDataDownloadResponse(value);
                return this;
            }

            public Builder setDataDownloadResponse(DataDownloadResponse.Builder builderForValue) {
                copyOnWrite();
                ((DataTransferService) this.instance).setDataDownloadResponse(builderForValue.build());
                return this;
            }

            public Builder mergeDataDownloadResponse(DataDownloadResponse value) {
                copyOnWrite();
                ((DataTransferService) this.instance).mergeDataDownloadResponse(value);
                return this;
            }

            public Builder clearDataDownloadResponse() {
                copyOnWrite();
                ((DataTransferService) this.instance).clearDataDownloadResponse();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new DataTransferService();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "dataDownloadRequest_", "dataDownloadResponse_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0002\u0001ᐉ\u0000\u0002ᐉ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<DataTransferService> parser = PARSER;
                    if (parser == null) {
                        synchronized (DataTransferService.class) {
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
            DataTransferService defaultInstance = new DataTransferService();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(DataTransferService.class, defaultInstance);
        }

        public static DataTransferService getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<DataTransferService> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

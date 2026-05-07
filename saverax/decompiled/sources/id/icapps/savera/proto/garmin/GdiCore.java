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
public final class GdiCore {

    /* loaded from: classes7.dex */
    public interface CoreServiceOrBuilder extends MessageLiteOrBuilder {
        CoreService.GetLocationRequest getGetLocationRequest();

        CoreService.GetLocationResponse getGetLocationResponse();

        CoreService.LocationUpdatedNotification getLocationUpdatedNotification();

        CoreService.LocationUpdatedSetEnabledRequest getLocationUpdatedSetEnabledRequest();

        CoreService.LocationUpdatedSetEnabledResponse getLocationUpdatedSetEnabledResponse();

        CoreService.SyncRequest getSyncRequest();

        CoreService.SyncResponse getSyncResponse();

        boolean hasGetLocationRequest();

        boolean hasGetLocationResponse();

        boolean hasLocationUpdatedNotification();

        boolean hasLocationUpdatedSetEnabledRequest();

        boolean hasLocationUpdatedSetEnabledResponse();

        boolean hasSyncRequest();

        boolean hasSyncResponse();
    }

    private GdiCore() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes7.dex */
    public static final class CoreService extends GeneratedMessageLite<CoreService, Builder> implements CoreServiceOrBuilder {
        private static final CoreService DEFAULT_INSTANCE;
        public static final int GET_LOCATION_REQUEST_FIELD_NUMBER = 3;
        public static final int GET_LOCATION_RESPONSE_FIELD_NUMBER = 4;
        public static final int LOCATION_UPDATED_NOTIFICATION_FIELD_NUMBER = 7;
        public static final int LOCATION_UPDATED_SET_ENABLED_REQUEST_FIELD_NUMBER = 5;
        public static final int LOCATION_UPDATED_SET_ENABLED_RESPONSE_FIELD_NUMBER = 6;
        private static volatile Parser<CoreService> PARSER = null;
        public static final int SYNC_REQUEST_FIELD_NUMBER = 1;
        public static final int SYNC_RESPONSE_FIELD_NUMBER = 2;
        private int bitField0_;
        private GetLocationRequest getLocationRequest_;
        private GetLocationResponse getLocationResponse_;
        private LocationUpdatedNotification locationUpdatedNotification_;
        private LocationUpdatedSetEnabledRequest locationUpdatedSetEnabledRequest_;
        private LocationUpdatedSetEnabledResponse locationUpdatedSetEnabledResponse_;
        private byte memoizedIsInitialized = 2;
        private SyncRequest syncRequest_;
        private SyncResponse syncResponse_;

        /* loaded from: classes7.dex */
        public interface GetLocationRequestOrBuilder extends MessageLiteOrBuilder {
            GetLocationRequest.RequestType getRequestType();

            boolean hasRequestType();
        }

        /* loaded from: classes7.dex */
        public interface GetLocationResponseOrBuilder extends MessageLiteOrBuilder {
            LocationData getLocationData();

            GetLocationResponse.Status getStatus();

            boolean hasLocationData();

            boolean hasStatus();
        }

        /* loaded from: classes7.dex */
        public interface LatLonOrBuilder extends MessageLiteOrBuilder {
            int getLat();

            int getLon();

            boolean hasLat();

            boolean hasLon();
        }

        /* loaded from: classes7.dex */
        public interface LocationDataOrBuilder extends MessageLiteOrBuilder {
            float getAltitude();

            float getBearing();

            float getHAccuracy();

            LatLon getPosition();

            DataType getPositionType();

            float getSpeed();

            int getTimestamp();

            float getVAccuracy();

            boolean hasAltitude();

            boolean hasBearing();

            boolean hasHAccuracy();

            boolean hasPosition();

            boolean hasPositionType();

            boolean hasSpeed();

            boolean hasTimestamp();

            boolean hasVAccuracy();
        }

        /* loaded from: classes7.dex */
        public interface LocationUpdatedNotificationOrBuilder extends MessageLiteOrBuilder {
            LocationData getLocationData(int i);

            int getLocationDataCount();

            List<LocationData> getLocationDataList();
        }

        /* loaded from: classes7.dex */
        public interface LocationUpdatedSetEnabledRequestOrBuilder extends MessageLiteOrBuilder {
            boolean getEnabled();

            Request getRequests(int i);

            int getRequestsCount();

            List<Request> getRequestsList();

            boolean hasEnabled();
        }

        /* loaded from: classes7.dex */
        public interface LocationUpdatedSetEnabledResponseOrBuilder extends MessageLiteOrBuilder {
            LocationUpdatedSetEnabledResponse.Requested getRequests(int i);

            int getRequestsCount();

            List<LocationUpdatedSetEnabledResponse.Requested> getRequestsList();

            LocationUpdatedSetEnabledResponse.Status getStatus();

            boolean hasStatus();
        }

        /* loaded from: classes7.dex */
        public interface RequestOrBuilder extends MessageLiteOrBuilder {
            float getDistanceThreshold();

            float getMinUpdateThreshold();

            DataType getRequested();

            boolean hasDistanceThreshold();

            boolean hasMinUpdateThreshold();

            boolean hasRequested();
        }

        /* loaded from: classes7.dex */
        public interface SyncRequestOrBuilder extends MessageLiteOrBuilder {
        }

        /* loaded from: classes7.dex */
        public interface SyncResponseOrBuilder extends MessageLiteOrBuilder {
            SyncResponse.ResponseStatus getStatus();

            boolean hasStatus();
        }

        private CoreService() {
        }

        /* loaded from: classes7.dex */
        public enum DataType implements Internal.EnumLite {
            SIGNIFICANT_LOCATION(0),
            GENERAL_LOCATION(1),
            REALTIME_TRACKING(2),
            INREACH_TRACKING(3),
            TRACKING_EVENT(4);

            public static final int GENERAL_LOCATION_VALUE = 1;
            public static final int INREACH_TRACKING_VALUE = 3;
            public static final int REALTIME_TRACKING_VALUE = 2;
            public static final int SIGNIFICANT_LOCATION_VALUE = 0;
            public static final int TRACKING_EVENT_VALUE = 4;
            private static final Internal.EnumLiteMap<DataType> internalValueMap = new Internal.EnumLiteMap<DataType>() { // from class: id.icapps.savera.proto.garmin.GdiCore.CoreService.DataType.1
                @Override // com.google.protobuf.Internal.EnumLiteMap
                public DataType findValueByNumber(int number) {
                    return DataType.forNumber(number);
                }
            };
            private final int value;

            @Override // com.google.protobuf.Internal.EnumLite
            public final int getNumber() {
                return this.value;
            }

            @Deprecated
            public static DataType valueOf(int value) {
                return forNumber(value);
            }

            public static DataType forNumber(int value) {
                switch (value) {
                    case 0:
                        return SIGNIFICANT_LOCATION;
                    case 1:
                        return GENERAL_LOCATION;
                    case 2:
                        return REALTIME_TRACKING;
                    case 3:
                        return INREACH_TRACKING;
                    case 4:
                        return TRACKING_EVENT;
                    default:
                        return null;
                }
            }

            public static Internal.EnumLiteMap<DataType> internalGetValueMap() {
                return internalValueMap;
            }

            public static Internal.EnumVerifier internalGetVerifier() {
                return DataTypeVerifier.INSTANCE;
            }

            /* JADX INFO: Access modifiers changed from: private */
            /* loaded from: classes7.dex */
            public static final class DataTypeVerifier implements Internal.EnumVerifier {
                static final Internal.EnumVerifier INSTANCE = new DataTypeVerifier();

                private DataTypeVerifier() {
                }

                @Override // com.google.protobuf.Internal.EnumVerifier
                public boolean isInRange(int number) {
                    return DataType.forNumber(number) != null;
                }
            }

            DataType(int value) {
                this.value = value;
            }
        }

        /* loaded from: classes7.dex */
        public static final class SyncRequest extends GeneratedMessageLite<SyncRequest, Builder> implements SyncRequestOrBuilder {
            private static final SyncRequest DEFAULT_INSTANCE;
            private static volatile Parser<SyncRequest> PARSER;

            private SyncRequest() {
            }

            public static SyncRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (SyncRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SyncRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SyncRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SyncRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (SyncRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SyncRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SyncRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SyncRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (SyncRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SyncRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SyncRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SyncRequest parseFrom(InputStream input) throws IOException {
                return (SyncRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SyncRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SyncRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SyncRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (SyncRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static SyncRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SyncRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SyncRequest parseFrom(CodedInputStream input) throws IOException {
                return (SyncRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SyncRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SyncRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(SyncRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<SyncRequest, Builder> implements SyncRequestOrBuilder {
                private Builder() {
                    super(SyncRequest.DEFAULT_INSTANCE);
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new SyncRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0000", null);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<SyncRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (SyncRequest.class) {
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
                SyncRequest defaultInstance = new SyncRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(SyncRequest.class, defaultInstance);
            }

            public static SyncRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<SyncRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class SyncResponse extends GeneratedMessageLite<SyncResponse, Builder> implements SyncResponseOrBuilder {
            private static final SyncResponse DEFAULT_INSTANCE;
            private static volatile Parser<SyncResponse> PARSER = null;
            public static final int STATUS_FIELD_NUMBER = 1;
            private int bitField0_;
            private int status_;

            private SyncResponse() {
            }

            /* loaded from: classes7.dex */
            public enum ResponseStatus implements Internal.EnumLite {
                UNKNOWN_RESPONSE_STATUS(0),
                OK(1);

                public static final int OK_VALUE = 1;
                public static final int UNKNOWN_RESPONSE_STATUS_VALUE = 0;
                private static final Internal.EnumLiteMap<ResponseStatus> internalValueMap = new Internal.EnumLiteMap<ResponseStatus>() { // from class: id.icapps.savera.proto.garmin.GdiCore.CoreService.SyncResponse.ResponseStatus.1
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
                        case 1:
                            return OK;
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

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.SyncResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.SyncResponseOrBuilder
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

            public static SyncResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (SyncResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SyncResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SyncResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SyncResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (SyncResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SyncResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SyncResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SyncResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (SyncResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static SyncResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (SyncResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static SyncResponse parseFrom(InputStream input) throws IOException {
                return (SyncResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SyncResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SyncResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SyncResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (SyncResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static SyncResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SyncResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static SyncResponse parseFrom(CodedInputStream input) throws IOException {
                return (SyncResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static SyncResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (SyncResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(SyncResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<SyncResponse, Builder> implements SyncResponseOrBuilder {
                private Builder() {
                    super(SyncResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.SyncResponseOrBuilder
                public boolean hasStatus() {
                    return ((SyncResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.SyncResponseOrBuilder
                public ResponseStatus getStatus() {
                    return ((SyncResponse) this.instance).getStatus();
                }

                public Builder setStatus(ResponseStatus value) {
                    copyOnWrite();
                    ((SyncResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((SyncResponse) this.instance).clearStatus();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new SyncResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", ResponseStatus.internalGetVerifier()};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001᠌\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<SyncResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (SyncResponse.class) {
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
                SyncResponse defaultInstance = new SyncResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(SyncResponse.class, defaultInstance);
            }

            public static SyncResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<SyncResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class GetLocationRequest extends GeneratedMessageLite<GetLocationRequest, Builder> implements GetLocationRequestOrBuilder {
            private static final GetLocationRequest DEFAULT_INSTANCE;
            private static volatile Parser<GetLocationRequest> PARSER = null;
            public static final int REQUEST_TYPE_FIELD_NUMBER = 1;
            private int bitField0_;
            private int requestType_;

            private GetLocationRequest() {
            }

            /* loaded from: classes7.dex */
            public enum RequestType implements Internal.EnumLite {
                STANDARD(0),
                EMERGENCY(1);

                public static final int EMERGENCY_VALUE = 1;
                public static final int STANDARD_VALUE = 0;
                private static final Internal.EnumLiteMap<RequestType> internalValueMap = new Internal.EnumLiteMap<RequestType>() { // from class: id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationRequest.RequestType.1
                    @Override // com.google.protobuf.Internal.EnumLiteMap
                    public RequestType findValueByNumber(int number) {
                        return RequestType.forNumber(number);
                    }
                };
                private final int value;

                @Override // com.google.protobuf.Internal.EnumLite
                public final int getNumber() {
                    return this.value;
                }

                @Deprecated
                public static RequestType valueOf(int value) {
                    return forNumber(value);
                }

                public static RequestType forNumber(int value) {
                    switch (value) {
                        case 0:
                            return STANDARD;
                        case 1:
                            return EMERGENCY;
                        default:
                            return null;
                    }
                }

                public static Internal.EnumLiteMap<RequestType> internalGetValueMap() {
                    return internalValueMap;
                }

                public static Internal.EnumVerifier internalGetVerifier() {
                    return RequestTypeVerifier.INSTANCE;
                }

                /* JADX INFO: Access modifiers changed from: private */
                /* loaded from: classes7.dex */
                public static final class RequestTypeVerifier implements Internal.EnumVerifier {
                    static final Internal.EnumVerifier INSTANCE = new RequestTypeVerifier();

                    private RequestTypeVerifier() {
                    }

                    @Override // com.google.protobuf.Internal.EnumVerifier
                    public boolean isInRange(int number) {
                        return RequestType.forNumber(number) != null;
                    }
                }

                RequestType(int value) {
                    this.value = value;
                }
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationRequestOrBuilder
            public boolean hasRequestType() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationRequestOrBuilder
            public RequestType getRequestType() {
                RequestType result = RequestType.forNumber(this.requestType_);
                return result == null ? RequestType.STANDARD : result;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setRequestType(RequestType value) {
                this.requestType_ = value.getNumber();
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearRequestType() {
                this.bitField0_ &= -2;
                this.requestType_ = 0;
            }

            public static GetLocationRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (GetLocationRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static GetLocationRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (GetLocationRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static GetLocationRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (GetLocationRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static GetLocationRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (GetLocationRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static GetLocationRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (GetLocationRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static GetLocationRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (GetLocationRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static GetLocationRequest parseFrom(InputStream input) throws IOException {
                return (GetLocationRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static GetLocationRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (GetLocationRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static GetLocationRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (GetLocationRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static GetLocationRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (GetLocationRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static GetLocationRequest parseFrom(CodedInputStream input) throws IOException {
                return (GetLocationRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static GetLocationRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (GetLocationRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(GetLocationRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<GetLocationRequest, Builder> implements GetLocationRequestOrBuilder {
                private Builder() {
                    super(GetLocationRequest.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationRequestOrBuilder
                public boolean hasRequestType() {
                    return ((GetLocationRequest) this.instance).hasRequestType();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationRequestOrBuilder
                public RequestType getRequestType() {
                    return ((GetLocationRequest) this.instance).getRequestType();
                }

                public Builder setRequestType(RequestType value) {
                    copyOnWrite();
                    ((GetLocationRequest) this.instance).setRequestType(value);
                    return this;
                }

                public Builder clearRequestType() {
                    copyOnWrite();
                    ((GetLocationRequest) this.instance).clearRequestType();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new GetLocationRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "requestType_", RequestType.internalGetVerifier()};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001᠌\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<GetLocationRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (GetLocationRequest.class) {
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
                GetLocationRequest defaultInstance = new GetLocationRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(GetLocationRequest.class, defaultInstance);
            }

            public static GetLocationRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<GetLocationRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class GetLocationResponse extends GeneratedMessageLite<GetLocationResponse, Builder> implements GetLocationResponseOrBuilder {
            private static final GetLocationResponse DEFAULT_INSTANCE;
            public static final int LOCATION_DATA_FIELD_NUMBER = 2;
            private static volatile Parser<GetLocationResponse> PARSER = null;
            public static final int STATUS_FIELD_NUMBER = 1;
            private int bitField0_;
            private LocationData locationData_;
            private byte memoizedIsInitialized = 2;
            private int status_ = 1;

            private GetLocationResponse() {
            }

            /* loaded from: classes7.dex */
            public enum Status implements Internal.EnumLite {
                OK(1),
                NO_VALID_LOCATION(2),
                LOCATION_SERVICES_UNAVAILABLE(3),
                LOCATION_SERVICES_DISABLED(4),
                TRY_AGAIN_LATER(5);

                public static final int LOCATION_SERVICES_DISABLED_VALUE = 4;
                public static final int LOCATION_SERVICES_UNAVAILABLE_VALUE = 3;
                public static final int NO_VALID_LOCATION_VALUE = 2;
                public static final int OK_VALUE = 1;
                public static final int TRY_AGAIN_LATER_VALUE = 5;
                private static final Internal.EnumLiteMap<Status> internalValueMap = new Internal.EnumLiteMap<Status>() { // from class: id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationResponse.Status.1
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
                        case 1:
                            return OK;
                        case 2:
                            return NO_VALID_LOCATION;
                        case 3:
                            return LOCATION_SERVICES_UNAVAILABLE;
                        case 4:
                            return LOCATION_SERVICES_DISABLED;
                        case 5:
                            return TRY_AGAIN_LATER;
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

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationResponseOrBuilder
            public Status getStatus() {
                Status result = Status.forNumber(this.status_);
                return result == null ? Status.OK : result;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setStatus(Status value) {
                this.status_ = value.getNumber();
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearStatus() {
                this.bitField0_ &= -2;
                this.status_ = 1;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationResponseOrBuilder
            public boolean hasLocationData() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationResponseOrBuilder
            public LocationData getLocationData() {
                return this.locationData_ == null ? LocationData.getDefaultInstance() : this.locationData_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setLocationData(LocationData value) {
                value.getClass();
                this.locationData_ = value;
                this.bitField0_ |= 2;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void mergeLocationData(LocationData value) {
                value.getClass();
                if (this.locationData_ != null && this.locationData_ != LocationData.getDefaultInstance()) {
                    this.locationData_ = LocationData.newBuilder(this.locationData_).mergeFrom((LocationData.Builder) value).buildPartial();
                } else {
                    this.locationData_ = value;
                }
                this.bitField0_ |= 2;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearLocationData() {
                this.locationData_ = null;
                this.bitField0_ &= -3;
            }

            public static GetLocationResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (GetLocationResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static GetLocationResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (GetLocationResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static GetLocationResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (GetLocationResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static GetLocationResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (GetLocationResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static GetLocationResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (GetLocationResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static GetLocationResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (GetLocationResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static GetLocationResponse parseFrom(InputStream input) throws IOException {
                return (GetLocationResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static GetLocationResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (GetLocationResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static GetLocationResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (GetLocationResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static GetLocationResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (GetLocationResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static GetLocationResponse parseFrom(CodedInputStream input) throws IOException {
                return (GetLocationResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static GetLocationResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (GetLocationResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(GetLocationResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<GetLocationResponse, Builder> implements GetLocationResponseOrBuilder {
                private Builder() {
                    super(GetLocationResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationResponseOrBuilder
                public boolean hasStatus() {
                    return ((GetLocationResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationResponseOrBuilder
                public Status getStatus() {
                    return ((GetLocationResponse) this.instance).getStatus();
                }

                public Builder setStatus(Status value) {
                    copyOnWrite();
                    ((GetLocationResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((GetLocationResponse) this.instance).clearStatus();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationResponseOrBuilder
                public boolean hasLocationData() {
                    return ((GetLocationResponse) this.instance).hasLocationData();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.GetLocationResponseOrBuilder
                public LocationData getLocationData() {
                    return ((GetLocationResponse) this.instance).getLocationData();
                }

                public Builder setLocationData(LocationData value) {
                    copyOnWrite();
                    ((GetLocationResponse) this.instance).setLocationData(value);
                    return this;
                }

                public Builder setLocationData(LocationData.Builder builderForValue) {
                    copyOnWrite();
                    ((GetLocationResponse) this.instance).setLocationData(builderForValue.build());
                    return this;
                }

                public Builder mergeLocationData(LocationData value) {
                    copyOnWrite();
                    ((GetLocationResponse) this.instance).mergeLocationData(value);
                    return this;
                }

                public Builder clearLocationData() {
                    copyOnWrite();
                    ((GetLocationResponse) this.instance).clearLocationData();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new GetLocationResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", Status.internalGetVerifier(), "locationData_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0001\u0001᠌\u0000\u0002ᐉ\u0001", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<GetLocationResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (GetLocationResponse.class) {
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
                GetLocationResponse defaultInstance = new GetLocationResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(GetLocationResponse.class, defaultInstance);
            }

            public static GetLocationResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<GetLocationResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class LocationUpdatedSetEnabledRequest extends GeneratedMessageLite<LocationUpdatedSetEnabledRequest, Builder> implements LocationUpdatedSetEnabledRequestOrBuilder {
            private static final LocationUpdatedSetEnabledRequest DEFAULT_INSTANCE;
            public static final int ENABLED_FIELD_NUMBER = 1;
            private static volatile Parser<LocationUpdatedSetEnabledRequest> PARSER = null;
            public static final int REQUESTS_FIELD_NUMBER = 2;
            private int bitField0_;
            private boolean enabled_;
            private Internal.ProtobufList<Request> requests_ = emptyProtobufList();

            private LocationUpdatedSetEnabledRequest() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledRequestOrBuilder
            public boolean hasEnabled() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledRequestOrBuilder
            public boolean getEnabled() {
                return this.enabled_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setEnabled(boolean value) {
                this.bitField0_ |= 1;
                this.enabled_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearEnabled() {
                this.bitField0_ &= -2;
                this.enabled_ = false;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledRequestOrBuilder
            public List<Request> getRequestsList() {
                return this.requests_;
            }

            public List<? extends RequestOrBuilder> getRequestsOrBuilderList() {
                return this.requests_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledRequestOrBuilder
            public int getRequestsCount() {
                return this.requests_.size();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledRequestOrBuilder
            public Request getRequests(int index) {
                return this.requests_.get(index);
            }

            public RequestOrBuilder getRequestsOrBuilder(int index) {
                return this.requests_.get(index);
            }

            private void ensureRequestsIsMutable() {
                Internal.ProtobufList<Request> tmp = this.requests_;
                if (!tmp.isModifiable()) {
                    this.requests_ = GeneratedMessageLite.mutableCopy(tmp);
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setRequests(int index, Request value) {
                value.getClass();
                ensureRequestsIsMutable();
                this.requests_.set(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addRequests(Request value) {
                value.getClass();
                ensureRequestsIsMutable();
                this.requests_.add(value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addRequests(int index, Request value) {
                value.getClass();
                ensureRequestsIsMutable();
                this.requests_.add(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addAllRequests(Iterable<? extends Request> values) {
                ensureRequestsIsMutable();
                AbstractMessageLite.addAll(values, this.requests_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearRequests() {
                this.requests_ = emptyProtobufList();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void removeRequests(int index) {
                ensureRequestsIsMutable();
                this.requests_.remove(index);
            }

            public static LocationUpdatedSetEnabledRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationUpdatedSetEnabledRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationUpdatedSetEnabledRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationUpdatedSetEnabledRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationUpdatedSetEnabledRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationUpdatedSetEnabledRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationUpdatedSetEnabledRequest parseFrom(InputStream input) throws IOException {
                return (LocationUpdatedSetEnabledRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationUpdatedSetEnabledRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationUpdatedSetEnabledRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static LocationUpdatedSetEnabledRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (LocationUpdatedSetEnabledRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationUpdatedSetEnabledRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationUpdatedSetEnabledRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static LocationUpdatedSetEnabledRequest parseFrom(CodedInputStream input) throws IOException {
                return (LocationUpdatedSetEnabledRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationUpdatedSetEnabledRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationUpdatedSetEnabledRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(LocationUpdatedSetEnabledRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<LocationUpdatedSetEnabledRequest, Builder> implements LocationUpdatedSetEnabledRequestOrBuilder {
                private Builder() {
                    super(LocationUpdatedSetEnabledRequest.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledRequestOrBuilder
                public boolean hasEnabled() {
                    return ((LocationUpdatedSetEnabledRequest) this.instance).hasEnabled();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledRequestOrBuilder
                public boolean getEnabled() {
                    return ((LocationUpdatedSetEnabledRequest) this.instance).getEnabled();
                }

                public Builder setEnabled(boolean value) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledRequest) this.instance).setEnabled(value);
                    return this;
                }

                public Builder clearEnabled() {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledRequest) this.instance).clearEnabled();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledRequestOrBuilder
                public List<Request> getRequestsList() {
                    return DesugarCollections.unmodifiableList(((LocationUpdatedSetEnabledRequest) this.instance).getRequestsList());
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledRequestOrBuilder
                public int getRequestsCount() {
                    return ((LocationUpdatedSetEnabledRequest) this.instance).getRequestsCount();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledRequestOrBuilder
                public Request getRequests(int index) {
                    return ((LocationUpdatedSetEnabledRequest) this.instance).getRequests(index);
                }

                public Builder setRequests(int index, Request value) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledRequest) this.instance).setRequests(index, value);
                    return this;
                }

                public Builder setRequests(int index, Request.Builder builderForValue) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledRequest) this.instance).setRequests(index, builderForValue.build());
                    return this;
                }

                public Builder addRequests(Request value) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledRequest) this.instance).addRequests(value);
                    return this;
                }

                public Builder addRequests(int index, Request value) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledRequest) this.instance).addRequests(index, value);
                    return this;
                }

                public Builder addRequests(Request.Builder builderForValue) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledRequest) this.instance).addRequests(builderForValue.build());
                    return this;
                }

                public Builder addRequests(int index, Request.Builder builderForValue) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledRequest) this.instance).addRequests(index, builderForValue.build());
                    return this;
                }

                public Builder addAllRequests(Iterable<? extends Request> values) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledRequest) this.instance).addAllRequests(values);
                    return this;
                }

                public Builder clearRequests() {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledRequest) this.instance).clearRequests();
                    return this;
                }

                public Builder removeRequests(int index) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledRequest) this.instance).removeRequests(index);
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new LocationUpdatedSetEnabledRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "enabled_", "requests_", Request.class};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0001\u0000\u0001ဇ\u0000\u0002\u001b", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<LocationUpdatedSetEnabledRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (LocationUpdatedSetEnabledRequest.class) {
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
                LocationUpdatedSetEnabledRequest defaultInstance = new LocationUpdatedSetEnabledRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(LocationUpdatedSetEnabledRequest.class, defaultInstance);
            }

            public static LocationUpdatedSetEnabledRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<LocationUpdatedSetEnabledRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class Request extends GeneratedMessageLite<Request, Builder> implements RequestOrBuilder {
            private static final Request DEFAULT_INSTANCE;
            public static final int DISTANCE_THRESHOLD_FIELD_NUMBER = 3;
            public static final int MIN_UPDATE_THRESHOLD_FIELD_NUMBER = 2;
            private static volatile Parser<Request> PARSER = null;
            public static final int REQUESTED_FIELD_NUMBER = 1;
            private int bitField0_;
            private float distanceThreshold_;
            private float minUpdateThreshold_;
            private int requested_;

            private Request() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
            public boolean hasRequested() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
            public DataType getRequested() {
                DataType result = DataType.forNumber(this.requested_);
                return result == null ? DataType.SIGNIFICANT_LOCATION : result;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setRequested(DataType value) {
                this.requested_ = value.getNumber();
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearRequested() {
                this.bitField0_ &= -2;
                this.requested_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
            public boolean hasMinUpdateThreshold() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
            public float getMinUpdateThreshold() {
                return this.minUpdateThreshold_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setMinUpdateThreshold(float value) {
                this.bitField0_ |= 2;
                this.minUpdateThreshold_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearMinUpdateThreshold() {
                this.bitField0_ &= -3;
                this.minUpdateThreshold_ = 0.0f;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
            public boolean hasDistanceThreshold() {
                return (this.bitField0_ & 4) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
            public float getDistanceThreshold() {
                return this.distanceThreshold_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setDistanceThreshold(float value) {
                this.bitField0_ |= 4;
                this.distanceThreshold_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearDistanceThreshold() {
                this.bitField0_ &= -5;
                this.distanceThreshold_ = 0.0f;
            }

            public static Request parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (Request) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Request parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Request) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Request parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (Request) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Request parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Request) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Request parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (Request) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Request parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Request) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Request parseFrom(InputStream input) throws IOException {
                return (Request) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Request parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Request) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Request parseDelimitedFrom(InputStream input) throws IOException {
                return (Request) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static Request parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Request) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Request parseFrom(CodedInputStream input) throws IOException {
                return (Request) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Request parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Request) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(Request prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<Request, Builder> implements RequestOrBuilder {
                private Builder() {
                    super(Request.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
                public boolean hasRequested() {
                    return ((Request) this.instance).hasRequested();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
                public DataType getRequested() {
                    return ((Request) this.instance).getRequested();
                }

                public Builder setRequested(DataType value) {
                    copyOnWrite();
                    ((Request) this.instance).setRequested(value);
                    return this;
                }

                public Builder clearRequested() {
                    copyOnWrite();
                    ((Request) this.instance).clearRequested();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
                public boolean hasMinUpdateThreshold() {
                    return ((Request) this.instance).hasMinUpdateThreshold();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
                public float getMinUpdateThreshold() {
                    return ((Request) this.instance).getMinUpdateThreshold();
                }

                public Builder setMinUpdateThreshold(float value) {
                    copyOnWrite();
                    ((Request) this.instance).setMinUpdateThreshold(value);
                    return this;
                }

                public Builder clearMinUpdateThreshold() {
                    copyOnWrite();
                    ((Request) this.instance).clearMinUpdateThreshold();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
                public boolean hasDistanceThreshold() {
                    return ((Request) this.instance).hasDistanceThreshold();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.RequestOrBuilder
                public float getDistanceThreshold() {
                    return ((Request) this.instance).getDistanceThreshold();
                }

                public Builder setDistanceThreshold(float value) {
                    copyOnWrite();
                    ((Request) this.instance).setDistanceThreshold(value);
                    return this;
                }

                public Builder clearDistanceThreshold() {
                    copyOnWrite();
                    ((Request) this.instance).clearDistanceThreshold();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new Request();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "requested_", DataType.internalGetVerifier(), "minUpdateThreshold_", "distanceThreshold_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0003\u0000\u0001\u0001\u0003\u0003\u0000\u0000\u0000\u0001᠌\u0000\u0002ခ\u0001\u0003ခ\u0002", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<Request> parser = PARSER;
                        if (parser == null) {
                            synchronized (Request.class) {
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
                Request defaultInstance = new Request();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(Request.class, defaultInstance);
            }

            public static Request getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<Request> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class LocationUpdatedSetEnabledResponse extends GeneratedMessageLite<LocationUpdatedSetEnabledResponse, Builder> implements LocationUpdatedSetEnabledResponseOrBuilder {
            private static final LocationUpdatedSetEnabledResponse DEFAULT_INSTANCE;
            private static volatile Parser<LocationUpdatedSetEnabledResponse> PARSER = null;
            public static final int REQUESTS_FIELD_NUMBER = 2;
            public static final int STATUS_FIELD_NUMBER = 1;
            private int bitField0_;
            private int status_ = 1;
            private Internal.ProtobufList<Requested> requests_ = emptyProtobufList();

            /* loaded from: classes7.dex */
            public interface RequestedOrBuilder extends MessageLiteOrBuilder {
                DataType getRequested();

                Requested.RequestedStatus getStatus();

                boolean hasRequested();

                boolean hasStatus();
            }

            private LocationUpdatedSetEnabledResponse() {
            }

            /* loaded from: classes7.dex */
            public enum Status implements Internal.EnumLite {
                OK(1),
                UNAVAILABLE(2),
                UNKNOWN3(3),
                UNKNOWN4(4);

                public static final int OK_VALUE = 1;
                public static final int UNAVAILABLE_VALUE = 2;
                public static final int UNKNOWN3_VALUE = 3;
                public static final int UNKNOWN4_VALUE = 4;
                private static final Internal.EnumLiteMap<Status> internalValueMap = new Internal.EnumLiteMap<Status>() { // from class: id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponse.Status.1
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
                        case 1:
                            return OK;
                        case 2:
                            return UNAVAILABLE;
                        case 3:
                            return UNKNOWN3;
                        case 4:
                            return UNKNOWN4;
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
            public static final class Requested extends GeneratedMessageLite<Requested, Builder> implements RequestedOrBuilder {
                private static final Requested DEFAULT_INSTANCE;
                private static volatile Parser<Requested> PARSER = null;
                public static final int REQUESTED_FIELD_NUMBER = 1;
                public static final int STATUS_FIELD_NUMBER = 2;
                private int bitField0_;
                private int requested_;
                private int status_ = 1;

                private Requested() {
                }

                /* loaded from: classes7.dex */
                public enum RequestedStatus implements Internal.EnumLite {
                    OK(1),
                    KO(2);

                    public static final int KO_VALUE = 2;
                    public static final int OK_VALUE = 1;
                    private static final Internal.EnumLiteMap<RequestedStatus> internalValueMap = new Internal.EnumLiteMap<RequestedStatus>() { // from class: id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponse.Requested.RequestedStatus.1
                        @Override // com.google.protobuf.Internal.EnumLiteMap
                        public RequestedStatus findValueByNumber(int number) {
                            return RequestedStatus.forNumber(number);
                        }
                    };
                    private final int value;

                    @Override // com.google.protobuf.Internal.EnumLite
                    public final int getNumber() {
                        return this.value;
                    }

                    @Deprecated
                    public static RequestedStatus valueOf(int value) {
                        return forNumber(value);
                    }

                    public static RequestedStatus forNumber(int value) {
                        switch (value) {
                            case 1:
                                return OK;
                            case 2:
                                return KO;
                            default:
                                return null;
                        }
                    }

                    public static Internal.EnumLiteMap<RequestedStatus> internalGetValueMap() {
                        return internalValueMap;
                    }

                    public static Internal.EnumVerifier internalGetVerifier() {
                        return RequestedStatusVerifier.INSTANCE;
                    }

                    /* JADX INFO: Access modifiers changed from: private */
                    /* loaded from: classes7.dex */
                    public static final class RequestedStatusVerifier implements Internal.EnumVerifier {
                        static final Internal.EnumVerifier INSTANCE = new RequestedStatusVerifier();

                        private RequestedStatusVerifier() {
                        }

                        @Override // com.google.protobuf.Internal.EnumVerifier
                        public boolean isInRange(int number) {
                            return RequestedStatus.forNumber(number) != null;
                        }
                    }

                    RequestedStatus(int value) {
                        this.value = value;
                    }
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponse.RequestedOrBuilder
                public boolean hasRequested() {
                    return (this.bitField0_ & 1) != 0;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponse.RequestedOrBuilder
                public DataType getRequested() {
                    DataType result = DataType.forNumber(this.requested_);
                    return result == null ? DataType.SIGNIFICANT_LOCATION : result;
                }

                /* JADX INFO: Access modifiers changed from: private */
                public void setRequested(DataType value) {
                    this.requested_ = value.getNumber();
                    this.bitField0_ |= 1;
                }

                /* JADX INFO: Access modifiers changed from: private */
                public void clearRequested() {
                    this.bitField0_ &= -2;
                    this.requested_ = 0;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponse.RequestedOrBuilder
                public boolean hasStatus() {
                    return (this.bitField0_ & 2) != 0;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponse.RequestedOrBuilder
                public RequestedStatus getStatus() {
                    RequestedStatus result = RequestedStatus.forNumber(this.status_);
                    return result == null ? RequestedStatus.OK : result;
                }

                /* JADX INFO: Access modifiers changed from: private */
                public void setStatus(RequestedStatus value) {
                    this.status_ = value.getNumber();
                    this.bitField0_ |= 2;
                }

                /* JADX INFO: Access modifiers changed from: private */
                public void clearStatus() {
                    this.bitField0_ &= -3;
                    this.status_ = 1;
                }

                public static Requested parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                    return (Requested) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
                }

                public static Requested parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                    return (Requested) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
                }

                public static Requested parseFrom(ByteString data) throws InvalidProtocolBufferException {
                    return (Requested) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
                }

                public static Requested parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                    return (Requested) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
                }

                public static Requested parseFrom(byte[] data) throws InvalidProtocolBufferException {
                    return (Requested) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
                }

                public static Requested parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                    return (Requested) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
                }

                public static Requested parseFrom(InputStream input) throws IOException {
                    return (Requested) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
                }

                public static Requested parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                    return (Requested) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
                }

                public static Requested parseDelimitedFrom(InputStream input) throws IOException {
                    return (Requested) parseDelimitedFrom(DEFAULT_INSTANCE, input);
                }

                public static Requested parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                    return (Requested) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
                }

                public static Requested parseFrom(CodedInputStream input) throws IOException {
                    return (Requested) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
                }

                public static Requested parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                    return (Requested) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
                }

                public static Builder newBuilder() {
                    return DEFAULT_INSTANCE.createBuilder();
                }

                public static Builder newBuilder(Requested prototype) {
                    return DEFAULT_INSTANCE.createBuilder(prototype);
                }

                /* loaded from: classes7.dex */
                public static final class Builder extends GeneratedMessageLite.Builder<Requested, Builder> implements RequestedOrBuilder {
                    private Builder() {
                        super(Requested.DEFAULT_INSTANCE);
                    }

                    @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponse.RequestedOrBuilder
                    public boolean hasRequested() {
                        return ((Requested) this.instance).hasRequested();
                    }

                    @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponse.RequestedOrBuilder
                    public DataType getRequested() {
                        return ((Requested) this.instance).getRequested();
                    }

                    public Builder setRequested(DataType value) {
                        copyOnWrite();
                        ((Requested) this.instance).setRequested(value);
                        return this;
                    }

                    public Builder clearRequested() {
                        copyOnWrite();
                        ((Requested) this.instance).clearRequested();
                        return this;
                    }

                    @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponse.RequestedOrBuilder
                    public boolean hasStatus() {
                        return ((Requested) this.instance).hasStatus();
                    }

                    @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponse.RequestedOrBuilder
                    public RequestedStatus getStatus() {
                        return ((Requested) this.instance).getStatus();
                    }

                    public Builder setStatus(RequestedStatus value) {
                        copyOnWrite();
                        ((Requested) this.instance).setStatus(value);
                        return this;
                    }

                    public Builder clearStatus() {
                        copyOnWrite();
                        ((Requested) this.instance).clearStatus();
                        return this;
                    }
                }

                @Override // com.google.protobuf.GeneratedMessageLite
                protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                    switch (method) {
                        case NEW_MUTABLE_INSTANCE:
                            return new Requested();
                        case NEW_BUILDER:
                            return new Builder();
                        case BUILD_MESSAGE_INFO:
                            Object[] objects = {"bitField0_", "requested_", DataType.internalGetVerifier(), "status_", RequestedStatus.internalGetVerifier()};
                            return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001᠌\u0000\u0002᠌\u0001", objects);
                        case GET_DEFAULT_INSTANCE:
                            return DEFAULT_INSTANCE;
                        case GET_PARSER:
                            Parser<Requested> parser = PARSER;
                            if (parser == null) {
                                synchronized (Requested.class) {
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
                    Requested defaultInstance = new Requested();
                    DEFAULT_INSTANCE = defaultInstance;
                    GeneratedMessageLite.registerDefaultInstance(Requested.class, defaultInstance);
                }

                public static Requested getDefaultInstance() {
                    return DEFAULT_INSTANCE;
                }

                public static Parser<Requested> parser() {
                    return DEFAULT_INSTANCE.getParserForType();
                }
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponseOrBuilder
            public Status getStatus() {
                Status result = Status.forNumber(this.status_);
                return result == null ? Status.OK : result;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setStatus(Status value) {
                this.status_ = value.getNumber();
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearStatus() {
                this.bitField0_ &= -2;
                this.status_ = 1;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponseOrBuilder
            public List<Requested> getRequestsList() {
                return this.requests_;
            }

            public List<? extends RequestedOrBuilder> getRequestsOrBuilderList() {
                return this.requests_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponseOrBuilder
            public int getRequestsCount() {
                return this.requests_.size();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponseOrBuilder
            public Requested getRequests(int index) {
                return this.requests_.get(index);
            }

            public RequestedOrBuilder getRequestsOrBuilder(int index) {
                return this.requests_.get(index);
            }

            private void ensureRequestsIsMutable() {
                Internal.ProtobufList<Requested> tmp = this.requests_;
                if (!tmp.isModifiable()) {
                    this.requests_ = GeneratedMessageLite.mutableCopy(tmp);
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setRequests(int index, Requested value) {
                value.getClass();
                ensureRequestsIsMutable();
                this.requests_.set(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addRequests(Requested value) {
                value.getClass();
                ensureRequestsIsMutable();
                this.requests_.add(value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addRequests(int index, Requested value) {
                value.getClass();
                ensureRequestsIsMutable();
                this.requests_.add(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addAllRequests(Iterable<? extends Requested> values) {
                ensureRequestsIsMutable();
                AbstractMessageLite.addAll(values, this.requests_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearRequests() {
                this.requests_ = emptyProtobufList();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void removeRequests(int index) {
                ensureRequestsIsMutable();
                this.requests_.remove(index);
            }

            public static LocationUpdatedSetEnabledResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationUpdatedSetEnabledResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationUpdatedSetEnabledResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationUpdatedSetEnabledResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationUpdatedSetEnabledResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationUpdatedSetEnabledResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationUpdatedSetEnabledResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationUpdatedSetEnabledResponse parseFrom(InputStream input) throws IOException {
                return (LocationUpdatedSetEnabledResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationUpdatedSetEnabledResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationUpdatedSetEnabledResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static LocationUpdatedSetEnabledResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (LocationUpdatedSetEnabledResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationUpdatedSetEnabledResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationUpdatedSetEnabledResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static LocationUpdatedSetEnabledResponse parseFrom(CodedInputStream input) throws IOException {
                return (LocationUpdatedSetEnabledResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationUpdatedSetEnabledResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationUpdatedSetEnabledResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(LocationUpdatedSetEnabledResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<LocationUpdatedSetEnabledResponse, Builder> implements LocationUpdatedSetEnabledResponseOrBuilder {
                private Builder() {
                    super(LocationUpdatedSetEnabledResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponseOrBuilder
                public boolean hasStatus() {
                    return ((LocationUpdatedSetEnabledResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponseOrBuilder
                public Status getStatus() {
                    return ((LocationUpdatedSetEnabledResponse) this.instance).getStatus();
                }

                public Builder setStatus(Status value) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledResponse) this.instance).clearStatus();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponseOrBuilder
                public List<Requested> getRequestsList() {
                    return DesugarCollections.unmodifiableList(((LocationUpdatedSetEnabledResponse) this.instance).getRequestsList());
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponseOrBuilder
                public int getRequestsCount() {
                    return ((LocationUpdatedSetEnabledResponse) this.instance).getRequestsCount();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedSetEnabledResponseOrBuilder
                public Requested getRequests(int index) {
                    return ((LocationUpdatedSetEnabledResponse) this.instance).getRequests(index);
                }

                public Builder setRequests(int index, Requested value) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledResponse) this.instance).setRequests(index, value);
                    return this;
                }

                public Builder setRequests(int index, Requested.Builder builderForValue) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledResponse) this.instance).setRequests(index, builderForValue.build());
                    return this;
                }

                public Builder addRequests(Requested value) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledResponse) this.instance).addRequests(value);
                    return this;
                }

                public Builder addRequests(int index, Requested value) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledResponse) this.instance).addRequests(index, value);
                    return this;
                }

                public Builder addRequests(Requested.Builder builderForValue) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledResponse) this.instance).addRequests(builderForValue.build());
                    return this;
                }

                public Builder addRequests(int index, Requested.Builder builderForValue) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledResponse) this.instance).addRequests(index, builderForValue.build());
                    return this;
                }

                public Builder addAllRequests(Iterable<? extends Requested> values) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledResponse) this.instance).addAllRequests(values);
                    return this;
                }

                public Builder clearRequests() {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledResponse) this.instance).clearRequests();
                    return this;
                }

                public Builder removeRequests(int index) {
                    copyOnWrite();
                    ((LocationUpdatedSetEnabledResponse) this.instance).removeRequests(index);
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new LocationUpdatedSetEnabledResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", Status.internalGetVerifier(), "requests_", Requested.class};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0001\u0000\u0001᠌\u0000\u0002\u001b", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<LocationUpdatedSetEnabledResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (LocationUpdatedSetEnabledResponse.class) {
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
                LocationUpdatedSetEnabledResponse defaultInstance = new LocationUpdatedSetEnabledResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(LocationUpdatedSetEnabledResponse.class, defaultInstance);
            }

            public static LocationUpdatedSetEnabledResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<LocationUpdatedSetEnabledResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class LocationUpdatedNotification extends GeneratedMessageLite<LocationUpdatedNotification, Builder> implements LocationUpdatedNotificationOrBuilder {
            private static final LocationUpdatedNotification DEFAULT_INSTANCE;
            public static final int LOCATION_DATA_FIELD_NUMBER = 1;
            private static volatile Parser<LocationUpdatedNotification> PARSER;
            private byte memoizedIsInitialized = 2;
            private Internal.ProtobufList<LocationData> locationData_ = emptyProtobufList();

            private LocationUpdatedNotification() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedNotificationOrBuilder
            public List<LocationData> getLocationDataList() {
                return this.locationData_;
            }

            public List<? extends LocationDataOrBuilder> getLocationDataOrBuilderList() {
                return this.locationData_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedNotificationOrBuilder
            public int getLocationDataCount() {
                return this.locationData_.size();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedNotificationOrBuilder
            public LocationData getLocationData(int index) {
                return this.locationData_.get(index);
            }

            public LocationDataOrBuilder getLocationDataOrBuilder(int index) {
                return this.locationData_.get(index);
            }

            private void ensureLocationDataIsMutable() {
                Internal.ProtobufList<LocationData> tmp = this.locationData_;
                if (!tmp.isModifiable()) {
                    this.locationData_ = GeneratedMessageLite.mutableCopy(tmp);
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setLocationData(int index, LocationData value) {
                value.getClass();
                ensureLocationDataIsMutable();
                this.locationData_.set(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addLocationData(LocationData value) {
                value.getClass();
                ensureLocationDataIsMutable();
                this.locationData_.add(value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addLocationData(int index, LocationData value) {
                value.getClass();
                ensureLocationDataIsMutable();
                this.locationData_.add(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addAllLocationData(Iterable<? extends LocationData> values) {
                ensureLocationDataIsMutable();
                AbstractMessageLite.addAll(values, this.locationData_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearLocationData() {
                this.locationData_ = emptyProtobufList();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void removeLocationData(int index) {
                ensureLocationDataIsMutable();
                this.locationData_.remove(index);
            }

            public static LocationUpdatedNotification parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (LocationUpdatedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationUpdatedNotification parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationUpdatedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationUpdatedNotification parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (LocationUpdatedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationUpdatedNotification parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationUpdatedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationUpdatedNotification parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (LocationUpdatedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationUpdatedNotification parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationUpdatedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationUpdatedNotification parseFrom(InputStream input) throws IOException {
                return (LocationUpdatedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationUpdatedNotification parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationUpdatedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static LocationUpdatedNotification parseDelimitedFrom(InputStream input) throws IOException {
                return (LocationUpdatedNotification) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationUpdatedNotification parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationUpdatedNotification) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static LocationUpdatedNotification parseFrom(CodedInputStream input) throws IOException {
                return (LocationUpdatedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationUpdatedNotification parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationUpdatedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(LocationUpdatedNotification prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<LocationUpdatedNotification, Builder> implements LocationUpdatedNotificationOrBuilder {
                private Builder() {
                    super(LocationUpdatedNotification.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedNotificationOrBuilder
                public List<LocationData> getLocationDataList() {
                    return DesugarCollections.unmodifiableList(((LocationUpdatedNotification) this.instance).getLocationDataList());
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedNotificationOrBuilder
                public int getLocationDataCount() {
                    return ((LocationUpdatedNotification) this.instance).getLocationDataCount();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationUpdatedNotificationOrBuilder
                public LocationData getLocationData(int index) {
                    return ((LocationUpdatedNotification) this.instance).getLocationData(index);
                }

                public Builder setLocationData(int index, LocationData value) {
                    copyOnWrite();
                    ((LocationUpdatedNotification) this.instance).setLocationData(index, value);
                    return this;
                }

                public Builder setLocationData(int index, LocationData.Builder builderForValue) {
                    copyOnWrite();
                    ((LocationUpdatedNotification) this.instance).setLocationData(index, builderForValue.build());
                    return this;
                }

                public Builder addLocationData(LocationData value) {
                    copyOnWrite();
                    ((LocationUpdatedNotification) this.instance).addLocationData(value);
                    return this;
                }

                public Builder addLocationData(int index, LocationData value) {
                    copyOnWrite();
                    ((LocationUpdatedNotification) this.instance).addLocationData(index, value);
                    return this;
                }

                public Builder addLocationData(LocationData.Builder builderForValue) {
                    copyOnWrite();
                    ((LocationUpdatedNotification) this.instance).addLocationData(builderForValue.build());
                    return this;
                }

                public Builder addLocationData(int index, LocationData.Builder builderForValue) {
                    copyOnWrite();
                    ((LocationUpdatedNotification) this.instance).addLocationData(index, builderForValue.build());
                    return this;
                }

                public Builder addAllLocationData(Iterable<? extends LocationData> values) {
                    copyOnWrite();
                    ((LocationUpdatedNotification) this.instance).addAllLocationData(values);
                    return this;
                }

                public Builder clearLocationData() {
                    copyOnWrite();
                    ((LocationUpdatedNotification) this.instance).clearLocationData();
                    return this;
                }

                public Builder removeLocationData(int index) {
                    copyOnWrite();
                    ((LocationUpdatedNotification) this.instance).removeLocationData(index);
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new LocationUpdatedNotification();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"locationData_", LocationData.class};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0000\u0001\u0001\u0001\u0000\u0001\u0001\u0001Л", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<LocationUpdatedNotification> parser = PARSER;
                        if (parser == null) {
                            synchronized (LocationUpdatedNotification.class) {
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
                LocationUpdatedNotification defaultInstance = new LocationUpdatedNotification();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(LocationUpdatedNotification.class, defaultInstance);
            }

            public static LocationUpdatedNotification getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<LocationUpdatedNotification> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class LocationData extends GeneratedMessageLite<LocationData, Builder> implements LocationDataOrBuilder {
            public static final int ALTITUDE_FIELD_NUMBER = 2;
            public static final int BEARING_FIELD_NUMBER = 9;
            private static final LocationData DEFAULT_INSTANCE;
            public static final int H_ACCURACY_FIELD_NUMBER = 4;
            private static volatile Parser<LocationData> PARSER = null;
            public static final int POSITION_FIELD_NUMBER = 1;
            public static final int POSITION_TYPE_FIELD_NUMBER = 6;
            public static final int SPEED_FIELD_NUMBER = 10;
            public static final int TIMESTAMP_FIELD_NUMBER = 3;
            public static final int V_ACCURACY_FIELD_NUMBER = 5;
            private float altitude_;
            private float bearing_;
            private int bitField0_;
            private float hAccuracy_;
            private byte memoizedIsInitialized = 2;
            private int positionType_;
            private LatLon position_;
            private float speed_;
            private int timestamp_;
            private float vAccuracy_;

            private LocationData() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public boolean hasPosition() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public LatLon getPosition() {
                return this.position_ == null ? LatLon.getDefaultInstance() : this.position_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setPosition(LatLon value) {
                value.getClass();
                this.position_ = value;
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void mergePosition(LatLon value) {
                value.getClass();
                if (this.position_ != null && this.position_ != LatLon.getDefaultInstance()) {
                    this.position_ = LatLon.newBuilder(this.position_).mergeFrom((LatLon.Builder) value).buildPartial();
                } else {
                    this.position_ = value;
                }
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearPosition() {
                this.position_ = null;
                this.bitField0_ &= -2;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public boolean hasAltitude() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public float getAltitude() {
                return this.altitude_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setAltitude(float value) {
                this.bitField0_ |= 2;
                this.altitude_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearAltitude() {
                this.bitField0_ &= -3;
                this.altitude_ = 0.0f;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public boolean hasTimestamp() {
                return (this.bitField0_ & 4) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public int getTimestamp() {
                return this.timestamp_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setTimestamp(int value) {
                this.bitField0_ |= 4;
                this.timestamp_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearTimestamp() {
                this.bitField0_ &= -5;
                this.timestamp_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public boolean hasHAccuracy() {
                return (this.bitField0_ & 8) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public float getHAccuracy() {
                return this.hAccuracy_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setHAccuracy(float value) {
                this.bitField0_ |= 8;
                this.hAccuracy_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearHAccuracy() {
                this.bitField0_ &= -9;
                this.hAccuracy_ = 0.0f;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public boolean hasVAccuracy() {
                return (this.bitField0_ & 16) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public float getVAccuracy() {
                return this.vAccuracy_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setVAccuracy(float value) {
                this.bitField0_ |= 16;
                this.vAccuracy_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearVAccuracy() {
                this.bitField0_ &= -17;
                this.vAccuracy_ = 0.0f;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public boolean hasPositionType() {
                return (this.bitField0_ & 32) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public DataType getPositionType() {
                DataType result = DataType.forNumber(this.positionType_);
                return result == null ? DataType.SIGNIFICANT_LOCATION : result;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setPositionType(DataType value) {
                this.positionType_ = value.getNumber();
                this.bitField0_ |= 32;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearPositionType() {
                this.bitField0_ &= -33;
                this.positionType_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public boolean hasBearing() {
                return (this.bitField0_ & 64) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public float getBearing() {
                return this.bearing_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setBearing(float value) {
                this.bitField0_ |= 64;
                this.bearing_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearBearing() {
                this.bitField0_ &= -65;
                this.bearing_ = 0.0f;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public boolean hasSpeed() {
                return (this.bitField0_ & 128) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
            public float getSpeed() {
                return this.speed_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setSpeed(float value) {
                this.bitField0_ |= 128;
                this.speed_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearSpeed() {
                this.bitField0_ &= -129;
                this.speed_ = 0.0f;
            }

            public static LocationData parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (LocationData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationData parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationData parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (LocationData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationData parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationData parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (LocationData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LocationData parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LocationData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LocationData parseFrom(InputStream input) throws IOException {
                return (LocationData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationData parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static LocationData parseDelimitedFrom(InputStream input) throws IOException {
                return (LocationData) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationData parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationData) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static LocationData parseFrom(CodedInputStream input) throws IOException {
                return (LocationData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static LocationData parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LocationData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(LocationData prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<LocationData, Builder> implements LocationDataOrBuilder {
                private Builder() {
                    super(LocationData.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public boolean hasPosition() {
                    return ((LocationData) this.instance).hasPosition();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public LatLon getPosition() {
                    return ((LocationData) this.instance).getPosition();
                }

                public Builder setPosition(LatLon value) {
                    copyOnWrite();
                    ((LocationData) this.instance).setPosition(value);
                    return this;
                }

                public Builder setPosition(LatLon.Builder builderForValue) {
                    copyOnWrite();
                    ((LocationData) this.instance).setPosition(builderForValue.build());
                    return this;
                }

                public Builder mergePosition(LatLon value) {
                    copyOnWrite();
                    ((LocationData) this.instance).mergePosition(value);
                    return this;
                }

                public Builder clearPosition() {
                    copyOnWrite();
                    ((LocationData) this.instance).clearPosition();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public boolean hasAltitude() {
                    return ((LocationData) this.instance).hasAltitude();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public float getAltitude() {
                    return ((LocationData) this.instance).getAltitude();
                }

                public Builder setAltitude(float value) {
                    copyOnWrite();
                    ((LocationData) this.instance).setAltitude(value);
                    return this;
                }

                public Builder clearAltitude() {
                    copyOnWrite();
                    ((LocationData) this.instance).clearAltitude();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public boolean hasTimestamp() {
                    return ((LocationData) this.instance).hasTimestamp();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public int getTimestamp() {
                    return ((LocationData) this.instance).getTimestamp();
                }

                public Builder setTimestamp(int value) {
                    copyOnWrite();
                    ((LocationData) this.instance).setTimestamp(value);
                    return this;
                }

                public Builder clearTimestamp() {
                    copyOnWrite();
                    ((LocationData) this.instance).clearTimestamp();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public boolean hasHAccuracy() {
                    return ((LocationData) this.instance).hasHAccuracy();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public float getHAccuracy() {
                    return ((LocationData) this.instance).getHAccuracy();
                }

                public Builder setHAccuracy(float value) {
                    copyOnWrite();
                    ((LocationData) this.instance).setHAccuracy(value);
                    return this;
                }

                public Builder clearHAccuracy() {
                    copyOnWrite();
                    ((LocationData) this.instance).clearHAccuracy();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public boolean hasVAccuracy() {
                    return ((LocationData) this.instance).hasVAccuracy();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public float getVAccuracy() {
                    return ((LocationData) this.instance).getVAccuracy();
                }

                public Builder setVAccuracy(float value) {
                    copyOnWrite();
                    ((LocationData) this.instance).setVAccuracy(value);
                    return this;
                }

                public Builder clearVAccuracy() {
                    copyOnWrite();
                    ((LocationData) this.instance).clearVAccuracy();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public boolean hasPositionType() {
                    return ((LocationData) this.instance).hasPositionType();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public DataType getPositionType() {
                    return ((LocationData) this.instance).getPositionType();
                }

                public Builder setPositionType(DataType value) {
                    copyOnWrite();
                    ((LocationData) this.instance).setPositionType(value);
                    return this;
                }

                public Builder clearPositionType() {
                    copyOnWrite();
                    ((LocationData) this.instance).clearPositionType();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public boolean hasBearing() {
                    return ((LocationData) this.instance).hasBearing();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public float getBearing() {
                    return ((LocationData) this.instance).getBearing();
                }

                public Builder setBearing(float value) {
                    copyOnWrite();
                    ((LocationData) this.instance).setBearing(value);
                    return this;
                }

                public Builder clearBearing() {
                    copyOnWrite();
                    ((LocationData) this.instance).clearBearing();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public boolean hasSpeed() {
                    return ((LocationData) this.instance).hasSpeed();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LocationDataOrBuilder
                public float getSpeed() {
                    return ((LocationData) this.instance).getSpeed();
                }

                public Builder setSpeed(float value) {
                    copyOnWrite();
                    ((LocationData) this.instance).setSpeed(value);
                    return this;
                }

                public Builder clearSpeed() {
                    copyOnWrite();
                    ((LocationData) this.instance).clearSpeed();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new LocationData();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "position_", "altitude_", "timestamp_", "hAccuracy_", "vAccuracy_", "positionType_", DataType.internalGetVerifier(), "bearing_", "speed_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\b\u0000\u0001\u0001\n\b\u0000\u0000\b\u0001ᔉ\u0000\u0002ᔁ\u0001\u0003ᔋ\u0002\u0004ᔁ\u0003\u0005ᔁ\u0004\u0006ᴌ\u0005\tᔁ\u0006\nᔁ\u0007", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<LocationData> parser = PARSER;
                        if (parser == null) {
                            synchronized (LocationData.class) {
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
                LocationData defaultInstance = new LocationData();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(LocationData.class, defaultInstance);
            }

            public static LocationData getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<LocationData> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class LatLon extends GeneratedMessageLite<LatLon, Builder> implements LatLonOrBuilder {
            private static final LatLon DEFAULT_INSTANCE;
            public static final int LAT_FIELD_NUMBER = 1;
            public static final int LON_FIELD_NUMBER = 2;
            private static volatile Parser<LatLon> PARSER;
            private int bitField0_;
            private int lat_;
            private int lon_;
            private byte memoizedIsInitialized = 2;

            private LatLon() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LatLonOrBuilder
            public boolean hasLat() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LatLonOrBuilder
            public int getLat() {
                return this.lat_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setLat(int value) {
                this.bitField0_ |= 1;
                this.lat_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearLat() {
                this.bitField0_ &= -2;
                this.lat_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LatLonOrBuilder
            public boolean hasLon() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LatLonOrBuilder
            public int getLon() {
                return this.lon_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setLon(int value) {
                this.bitField0_ |= 2;
                this.lon_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearLon() {
                this.bitField0_ &= -3;
                this.lon_ = 0;
            }

            public static LatLon parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (LatLon) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LatLon parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LatLon) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LatLon parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (LatLon) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LatLon parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LatLon) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LatLon parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (LatLon) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static LatLon parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (LatLon) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static LatLon parseFrom(InputStream input) throws IOException {
                return (LatLon) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static LatLon parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LatLon) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static LatLon parseDelimitedFrom(InputStream input) throws IOException {
                return (LatLon) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static LatLon parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LatLon) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static LatLon parseFrom(CodedInputStream input) throws IOException {
                return (LatLon) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static LatLon parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (LatLon) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(LatLon prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<LatLon, Builder> implements LatLonOrBuilder {
                private Builder() {
                    super(LatLon.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LatLonOrBuilder
                public boolean hasLat() {
                    return ((LatLon) this.instance).hasLat();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LatLonOrBuilder
                public int getLat() {
                    return ((LatLon) this.instance).getLat();
                }

                public Builder setLat(int value) {
                    copyOnWrite();
                    ((LatLon) this.instance).setLat(value);
                    return this;
                }

                public Builder clearLat() {
                    copyOnWrite();
                    ((LatLon) this.instance).clearLat();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LatLonOrBuilder
                public boolean hasLon() {
                    return ((LatLon) this.instance).hasLon();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCore.CoreService.LatLonOrBuilder
                public int getLon() {
                    return ((LatLon) this.instance).getLon();
                }

                public Builder setLon(int value) {
                    copyOnWrite();
                    ((LatLon) this.instance).setLon(value);
                    return this;
                }

                public Builder clearLon() {
                    copyOnWrite();
                    ((LatLon) this.instance).clearLon();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new LatLon();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "lat_", "lon_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0002\u0001ᔏ\u0000\u0002ᔏ\u0001", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<LatLon> parser = PARSER;
                        if (parser == null) {
                            synchronized (LatLon.class) {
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
                LatLon defaultInstance = new LatLon();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(LatLon.class, defaultInstance);
            }

            public static LatLon getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<LatLon> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public boolean hasSyncRequest() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public SyncRequest getSyncRequest() {
            return this.syncRequest_ == null ? SyncRequest.getDefaultInstance() : this.syncRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSyncRequest(SyncRequest value) {
            value.getClass();
            this.syncRequest_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSyncRequest(SyncRequest value) {
            value.getClass();
            if (this.syncRequest_ != null && this.syncRequest_ != SyncRequest.getDefaultInstance()) {
                this.syncRequest_ = SyncRequest.newBuilder(this.syncRequest_).mergeFrom((SyncRequest.Builder) value).buildPartial();
            } else {
                this.syncRequest_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSyncRequest() {
            this.syncRequest_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public boolean hasSyncResponse() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public SyncResponse getSyncResponse() {
            return this.syncResponse_ == null ? SyncResponse.getDefaultInstance() : this.syncResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSyncResponse(SyncResponse value) {
            value.getClass();
            this.syncResponse_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSyncResponse(SyncResponse value) {
            value.getClass();
            if (this.syncResponse_ != null && this.syncResponse_ != SyncResponse.getDefaultInstance()) {
                this.syncResponse_ = SyncResponse.newBuilder(this.syncResponse_).mergeFrom((SyncResponse.Builder) value).buildPartial();
            } else {
                this.syncResponse_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSyncResponse() {
            this.syncResponse_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public boolean hasGetLocationRequest() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public GetLocationRequest getGetLocationRequest() {
            return this.getLocationRequest_ == null ? GetLocationRequest.getDefaultInstance() : this.getLocationRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setGetLocationRequest(GetLocationRequest value) {
            value.getClass();
            this.getLocationRequest_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeGetLocationRequest(GetLocationRequest value) {
            value.getClass();
            if (this.getLocationRequest_ != null && this.getLocationRequest_ != GetLocationRequest.getDefaultInstance()) {
                this.getLocationRequest_ = GetLocationRequest.newBuilder(this.getLocationRequest_).mergeFrom((GetLocationRequest.Builder) value).buildPartial();
            } else {
                this.getLocationRequest_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearGetLocationRequest() {
            this.getLocationRequest_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public boolean hasGetLocationResponse() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public GetLocationResponse getGetLocationResponse() {
            return this.getLocationResponse_ == null ? GetLocationResponse.getDefaultInstance() : this.getLocationResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setGetLocationResponse(GetLocationResponse value) {
            value.getClass();
            this.getLocationResponse_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeGetLocationResponse(GetLocationResponse value) {
            value.getClass();
            if (this.getLocationResponse_ != null && this.getLocationResponse_ != GetLocationResponse.getDefaultInstance()) {
                this.getLocationResponse_ = GetLocationResponse.newBuilder(this.getLocationResponse_).mergeFrom((GetLocationResponse.Builder) value).buildPartial();
            } else {
                this.getLocationResponse_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearGetLocationResponse() {
            this.getLocationResponse_ = null;
            this.bitField0_ &= -9;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public boolean hasLocationUpdatedSetEnabledRequest() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public LocationUpdatedSetEnabledRequest getLocationUpdatedSetEnabledRequest() {
            return this.locationUpdatedSetEnabledRequest_ == null ? LocationUpdatedSetEnabledRequest.getDefaultInstance() : this.locationUpdatedSetEnabledRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLocationUpdatedSetEnabledRequest(LocationUpdatedSetEnabledRequest value) {
            value.getClass();
            this.locationUpdatedSetEnabledRequest_ = value;
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeLocationUpdatedSetEnabledRequest(LocationUpdatedSetEnabledRequest value) {
            value.getClass();
            if (this.locationUpdatedSetEnabledRequest_ != null && this.locationUpdatedSetEnabledRequest_ != LocationUpdatedSetEnabledRequest.getDefaultInstance()) {
                this.locationUpdatedSetEnabledRequest_ = LocationUpdatedSetEnabledRequest.newBuilder(this.locationUpdatedSetEnabledRequest_).mergeFrom((LocationUpdatedSetEnabledRequest.Builder) value).buildPartial();
            } else {
                this.locationUpdatedSetEnabledRequest_ = value;
            }
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearLocationUpdatedSetEnabledRequest() {
            this.locationUpdatedSetEnabledRequest_ = null;
            this.bitField0_ &= -17;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public boolean hasLocationUpdatedSetEnabledResponse() {
            return (this.bitField0_ & 32) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public LocationUpdatedSetEnabledResponse getLocationUpdatedSetEnabledResponse() {
            return this.locationUpdatedSetEnabledResponse_ == null ? LocationUpdatedSetEnabledResponse.getDefaultInstance() : this.locationUpdatedSetEnabledResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLocationUpdatedSetEnabledResponse(LocationUpdatedSetEnabledResponse value) {
            value.getClass();
            this.locationUpdatedSetEnabledResponse_ = value;
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeLocationUpdatedSetEnabledResponse(LocationUpdatedSetEnabledResponse value) {
            value.getClass();
            if (this.locationUpdatedSetEnabledResponse_ != null && this.locationUpdatedSetEnabledResponse_ != LocationUpdatedSetEnabledResponse.getDefaultInstance()) {
                this.locationUpdatedSetEnabledResponse_ = LocationUpdatedSetEnabledResponse.newBuilder(this.locationUpdatedSetEnabledResponse_).mergeFrom((LocationUpdatedSetEnabledResponse.Builder) value).buildPartial();
            } else {
                this.locationUpdatedSetEnabledResponse_ = value;
            }
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearLocationUpdatedSetEnabledResponse() {
            this.locationUpdatedSetEnabledResponse_ = null;
            this.bitField0_ &= -33;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public boolean hasLocationUpdatedNotification() {
            return (this.bitField0_ & 64) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
        public LocationUpdatedNotification getLocationUpdatedNotification() {
            return this.locationUpdatedNotification_ == null ? LocationUpdatedNotification.getDefaultInstance() : this.locationUpdatedNotification_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLocationUpdatedNotification(LocationUpdatedNotification value) {
            value.getClass();
            this.locationUpdatedNotification_ = value;
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeLocationUpdatedNotification(LocationUpdatedNotification value) {
            value.getClass();
            if (this.locationUpdatedNotification_ != null && this.locationUpdatedNotification_ != LocationUpdatedNotification.getDefaultInstance()) {
                this.locationUpdatedNotification_ = LocationUpdatedNotification.newBuilder(this.locationUpdatedNotification_).mergeFrom((LocationUpdatedNotification.Builder) value).buildPartial();
            } else {
                this.locationUpdatedNotification_ = value;
            }
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearLocationUpdatedNotification() {
            this.locationUpdatedNotification_ = null;
            this.bitField0_ &= -65;
        }

        public static CoreService parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (CoreService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CoreService parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CoreService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CoreService parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (CoreService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CoreService parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CoreService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CoreService parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (CoreService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CoreService parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CoreService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CoreService parseFrom(InputStream input) throws IOException {
            return (CoreService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static CoreService parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CoreService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static CoreService parseDelimitedFrom(InputStream input) throws IOException {
            return (CoreService) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static CoreService parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CoreService) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static CoreService parseFrom(CodedInputStream input) throws IOException {
            return (CoreService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static CoreService parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CoreService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(CoreService prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<CoreService, Builder> implements CoreServiceOrBuilder {
            private Builder() {
                super(CoreService.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public boolean hasSyncRequest() {
                return ((CoreService) this.instance).hasSyncRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public SyncRequest getSyncRequest() {
                return ((CoreService) this.instance).getSyncRequest();
            }

            public Builder setSyncRequest(SyncRequest value) {
                copyOnWrite();
                ((CoreService) this.instance).setSyncRequest(value);
                return this;
            }

            public Builder setSyncRequest(SyncRequest.Builder builderForValue) {
                copyOnWrite();
                ((CoreService) this.instance).setSyncRequest(builderForValue.build());
                return this;
            }

            public Builder mergeSyncRequest(SyncRequest value) {
                copyOnWrite();
                ((CoreService) this.instance).mergeSyncRequest(value);
                return this;
            }

            public Builder clearSyncRequest() {
                copyOnWrite();
                ((CoreService) this.instance).clearSyncRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public boolean hasSyncResponse() {
                return ((CoreService) this.instance).hasSyncResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public SyncResponse getSyncResponse() {
                return ((CoreService) this.instance).getSyncResponse();
            }

            public Builder setSyncResponse(SyncResponse value) {
                copyOnWrite();
                ((CoreService) this.instance).setSyncResponse(value);
                return this;
            }

            public Builder setSyncResponse(SyncResponse.Builder builderForValue) {
                copyOnWrite();
                ((CoreService) this.instance).setSyncResponse(builderForValue.build());
                return this;
            }

            public Builder mergeSyncResponse(SyncResponse value) {
                copyOnWrite();
                ((CoreService) this.instance).mergeSyncResponse(value);
                return this;
            }

            public Builder clearSyncResponse() {
                copyOnWrite();
                ((CoreService) this.instance).clearSyncResponse();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public boolean hasGetLocationRequest() {
                return ((CoreService) this.instance).hasGetLocationRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public GetLocationRequest getGetLocationRequest() {
                return ((CoreService) this.instance).getGetLocationRequest();
            }

            public Builder setGetLocationRequest(GetLocationRequest value) {
                copyOnWrite();
                ((CoreService) this.instance).setGetLocationRequest(value);
                return this;
            }

            public Builder setGetLocationRequest(GetLocationRequest.Builder builderForValue) {
                copyOnWrite();
                ((CoreService) this.instance).setGetLocationRequest(builderForValue.build());
                return this;
            }

            public Builder mergeGetLocationRequest(GetLocationRequest value) {
                copyOnWrite();
                ((CoreService) this.instance).mergeGetLocationRequest(value);
                return this;
            }

            public Builder clearGetLocationRequest() {
                copyOnWrite();
                ((CoreService) this.instance).clearGetLocationRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public boolean hasGetLocationResponse() {
                return ((CoreService) this.instance).hasGetLocationResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public GetLocationResponse getGetLocationResponse() {
                return ((CoreService) this.instance).getGetLocationResponse();
            }

            public Builder setGetLocationResponse(GetLocationResponse value) {
                copyOnWrite();
                ((CoreService) this.instance).setGetLocationResponse(value);
                return this;
            }

            public Builder setGetLocationResponse(GetLocationResponse.Builder builderForValue) {
                copyOnWrite();
                ((CoreService) this.instance).setGetLocationResponse(builderForValue.build());
                return this;
            }

            public Builder mergeGetLocationResponse(GetLocationResponse value) {
                copyOnWrite();
                ((CoreService) this.instance).mergeGetLocationResponse(value);
                return this;
            }

            public Builder clearGetLocationResponse() {
                copyOnWrite();
                ((CoreService) this.instance).clearGetLocationResponse();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public boolean hasLocationUpdatedSetEnabledRequest() {
                return ((CoreService) this.instance).hasLocationUpdatedSetEnabledRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public LocationUpdatedSetEnabledRequest getLocationUpdatedSetEnabledRequest() {
                return ((CoreService) this.instance).getLocationUpdatedSetEnabledRequest();
            }

            public Builder setLocationUpdatedSetEnabledRequest(LocationUpdatedSetEnabledRequest value) {
                copyOnWrite();
                ((CoreService) this.instance).setLocationUpdatedSetEnabledRequest(value);
                return this;
            }

            public Builder setLocationUpdatedSetEnabledRequest(LocationUpdatedSetEnabledRequest.Builder builderForValue) {
                copyOnWrite();
                ((CoreService) this.instance).setLocationUpdatedSetEnabledRequest(builderForValue.build());
                return this;
            }

            public Builder mergeLocationUpdatedSetEnabledRequest(LocationUpdatedSetEnabledRequest value) {
                copyOnWrite();
                ((CoreService) this.instance).mergeLocationUpdatedSetEnabledRequest(value);
                return this;
            }

            public Builder clearLocationUpdatedSetEnabledRequest() {
                copyOnWrite();
                ((CoreService) this.instance).clearLocationUpdatedSetEnabledRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public boolean hasLocationUpdatedSetEnabledResponse() {
                return ((CoreService) this.instance).hasLocationUpdatedSetEnabledResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public LocationUpdatedSetEnabledResponse getLocationUpdatedSetEnabledResponse() {
                return ((CoreService) this.instance).getLocationUpdatedSetEnabledResponse();
            }

            public Builder setLocationUpdatedSetEnabledResponse(LocationUpdatedSetEnabledResponse value) {
                copyOnWrite();
                ((CoreService) this.instance).setLocationUpdatedSetEnabledResponse(value);
                return this;
            }

            public Builder setLocationUpdatedSetEnabledResponse(LocationUpdatedSetEnabledResponse.Builder builderForValue) {
                copyOnWrite();
                ((CoreService) this.instance).setLocationUpdatedSetEnabledResponse(builderForValue.build());
                return this;
            }

            public Builder mergeLocationUpdatedSetEnabledResponse(LocationUpdatedSetEnabledResponse value) {
                copyOnWrite();
                ((CoreService) this.instance).mergeLocationUpdatedSetEnabledResponse(value);
                return this;
            }

            public Builder clearLocationUpdatedSetEnabledResponse() {
                copyOnWrite();
                ((CoreService) this.instance).clearLocationUpdatedSetEnabledResponse();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public boolean hasLocationUpdatedNotification() {
                return ((CoreService) this.instance).hasLocationUpdatedNotification();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCore.CoreServiceOrBuilder
            public LocationUpdatedNotification getLocationUpdatedNotification() {
                return ((CoreService) this.instance).getLocationUpdatedNotification();
            }

            public Builder setLocationUpdatedNotification(LocationUpdatedNotification value) {
                copyOnWrite();
                ((CoreService) this.instance).setLocationUpdatedNotification(value);
                return this;
            }

            public Builder setLocationUpdatedNotification(LocationUpdatedNotification.Builder builderForValue) {
                copyOnWrite();
                ((CoreService) this.instance).setLocationUpdatedNotification(builderForValue.build());
                return this;
            }

            public Builder mergeLocationUpdatedNotification(LocationUpdatedNotification value) {
                copyOnWrite();
                ((CoreService) this.instance).mergeLocationUpdatedNotification(value);
                return this;
            }

            public Builder clearLocationUpdatedNotification() {
                copyOnWrite();
                ((CoreService) this.instance).clearLocationUpdatedNotification();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new CoreService();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "syncRequest_", "syncResponse_", "getLocationRequest_", "getLocationResponse_", "locationUpdatedSetEnabledRequest_", "locationUpdatedSetEnabledResponse_", "locationUpdatedNotification_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0007\u0000\u0001\u0001\u0007\u0007\u0000\u0000\u0002\u0001ဉ\u0000\u0002ဉ\u0001\u0003ဉ\u0002\u0004ᐉ\u0003\u0005ဉ\u0004\u0006ဉ\u0005\u0007ᐉ\u0006", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<CoreService> parser = PARSER;
                    if (parser == null) {
                        synchronized (CoreService.class) {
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
            CoreService defaultInstance = new CoreService();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(CoreService.class, defaultInstance);
        }

        public static CoreService getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<CoreService> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

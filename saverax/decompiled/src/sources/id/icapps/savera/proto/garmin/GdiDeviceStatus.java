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
public final class GdiDeviceStatus {

    /* loaded from: classes7.dex */
    public interface DeviceStatusServiceOrBuilder extends MessageLiteOrBuilder {
        DeviceStatusService.ActivityStatusRequest getActivityStatusRequest();

        DeviceStatusService.ActivityStatusResponse getActivityStatusResponse();

        DeviceStatusService.RemoteDeviceBatteryStatusChangedNotification getRemoteDeviceBatteryStatusChangedNotification();

        DeviceStatusService.RemoteDeviceBatteryStatusRequest getRemoteDeviceBatteryStatusRequest();

        DeviceStatusService.RemoteDeviceBatteryStatusResponse getRemoteDeviceBatteryStatusResponse();

        boolean hasActivityStatusRequest();

        boolean hasActivityStatusResponse();

        boolean hasRemoteDeviceBatteryStatusChangedNotification();

        boolean hasRemoteDeviceBatteryStatusRequest();

        boolean hasRemoteDeviceBatteryStatusResponse();
    }

    private GdiDeviceStatus() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes7.dex */
    public static final class DeviceStatusService extends GeneratedMessageLite<DeviceStatusService, Builder> implements DeviceStatusServiceOrBuilder {
        public static final int ACTIVITY_STATUS_REQUEST_FIELD_NUMBER = 4;
        public static final int ACTIVITY_STATUS_RESPONSE_FIELD_NUMBER = 5;
        private static final DeviceStatusService DEFAULT_INSTANCE;
        private static volatile Parser<DeviceStatusService> PARSER = null;
        public static final int REMOTE_DEVICE_BATTERY_STATUS_CHANGED_NOTIFICATION_FIELD_NUMBER = 1;
        public static final int REMOTE_DEVICE_BATTERY_STATUS_REQUEST_FIELD_NUMBER = 2;
        public static final int REMOTE_DEVICE_BATTERY_STATUS_RESPONSE_FIELD_NUMBER = 3;
        private ActivityStatusRequest activityStatusRequest_;
        private ActivityStatusResponse activityStatusResponse_;
        private int bitField0_;
        private RemoteDeviceBatteryStatusChangedNotification remoteDeviceBatteryStatusChangedNotification_;
        private RemoteDeviceBatteryStatusRequest remoteDeviceBatteryStatusRequest_;
        private RemoteDeviceBatteryStatusResponse remoteDeviceBatteryStatusResponse_;

        /* loaded from: classes7.dex */
        public interface ActivityStatusRequestOrBuilder extends MessageLiteOrBuilder {
        }

        /* loaded from: classes7.dex */
        public interface ActivityStatusResponseOrBuilder extends MessageLiteOrBuilder {
            ActivityStatusResponse.ActivityStatus getStatus();

            boolean hasStatus();
        }

        /* loaded from: classes7.dex */
        public interface RemoteDeviceBatteryStatusChangedNotificationOrBuilder extends MessageLiteOrBuilder {
        }

        /* loaded from: classes7.dex */
        public interface RemoteDeviceBatteryStatusRequestOrBuilder extends MessageLiteOrBuilder {
        }

        /* loaded from: classes7.dex */
        public interface RemoteDeviceBatteryStatusResponseOrBuilder extends MessageLiteOrBuilder {
            int getCurrentBatteryLevel();

            ResponseStatus getStatus();

            boolean hasCurrentBatteryLevel();

            boolean hasStatus();
        }

        private DeviceStatusService() {
        }

        /* loaded from: classes7.dex */
        public enum ResponseStatus implements Internal.EnumLite {
            UNKNOWN_RESPONSE_STATUS(0),
            OK(1),
            NO_REMOTE_DEVICE(2);

            public static final int NO_REMOTE_DEVICE_VALUE = 2;
            public static final int OK_VALUE = 1;
            public static final int UNKNOWN_RESPONSE_STATUS_VALUE = 0;
            private static final Internal.EnumLiteMap<ResponseStatus> internalValueMap = new Internal.EnumLiteMap<ResponseStatus>() { // from class: id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.ResponseStatus.1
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
                    case 2:
                        return NO_REMOTE_DEVICE;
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
        public static final class RemoteDeviceBatteryStatusChangedNotification extends GeneratedMessageLite<RemoteDeviceBatteryStatusChangedNotification, Builder> implements RemoteDeviceBatteryStatusChangedNotificationOrBuilder {
            private static final RemoteDeviceBatteryStatusChangedNotification DEFAULT_INSTANCE;
            private static volatile Parser<RemoteDeviceBatteryStatusChangedNotification> PARSER;

            private RemoteDeviceBatteryStatusChangedNotification() {
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseFrom(InputStream input) throws IOException {
                return (RemoteDeviceBatteryStatusChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RemoteDeviceBatteryStatusChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseDelimitedFrom(InputStream input) throws IOException {
                return (RemoteDeviceBatteryStatusChangedNotification) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RemoteDeviceBatteryStatusChangedNotification) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseFrom(CodedInputStream input) throws IOException {
                return (RemoteDeviceBatteryStatusChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static RemoteDeviceBatteryStatusChangedNotification parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RemoteDeviceBatteryStatusChangedNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(RemoteDeviceBatteryStatusChangedNotification prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<RemoteDeviceBatteryStatusChangedNotification, Builder> implements RemoteDeviceBatteryStatusChangedNotificationOrBuilder {
                private Builder() {
                    super(RemoteDeviceBatteryStatusChangedNotification.DEFAULT_INSTANCE);
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new RemoteDeviceBatteryStatusChangedNotification();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0000", null);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<RemoteDeviceBatteryStatusChangedNotification> parser = PARSER;
                        if (parser == null) {
                            synchronized (RemoteDeviceBatteryStatusChangedNotification.class) {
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
                RemoteDeviceBatteryStatusChangedNotification defaultInstance = new RemoteDeviceBatteryStatusChangedNotification();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(RemoteDeviceBatteryStatusChangedNotification.class, defaultInstance);
            }

            public static RemoteDeviceBatteryStatusChangedNotification getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<RemoteDeviceBatteryStatusChangedNotification> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class RemoteDeviceBatteryStatusRequest extends GeneratedMessageLite<RemoteDeviceBatteryStatusRequest, Builder> implements RemoteDeviceBatteryStatusRequestOrBuilder {
            private static final RemoteDeviceBatteryStatusRequest DEFAULT_INSTANCE;
            private static volatile Parser<RemoteDeviceBatteryStatusRequest> PARSER;

            private RemoteDeviceBatteryStatusRequest() {
            }

            public static RemoteDeviceBatteryStatusRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RemoteDeviceBatteryStatusRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RemoteDeviceBatteryStatusRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RemoteDeviceBatteryStatusRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusRequest parseFrom(InputStream input) throws IOException {
                return (RemoteDeviceBatteryStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static RemoteDeviceBatteryStatusRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RemoteDeviceBatteryStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (RemoteDeviceBatteryStatusRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static RemoteDeviceBatteryStatusRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RemoteDeviceBatteryStatusRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusRequest parseFrom(CodedInputStream input) throws IOException {
                return (RemoteDeviceBatteryStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static RemoteDeviceBatteryStatusRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RemoteDeviceBatteryStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(RemoteDeviceBatteryStatusRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<RemoteDeviceBatteryStatusRequest, Builder> implements RemoteDeviceBatteryStatusRequestOrBuilder {
                private Builder() {
                    super(RemoteDeviceBatteryStatusRequest.DEFAULT_INSTANCE);
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new RemoteDeviceBatteryStatusRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0000", null);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<RemoteDeviceBatteryStatusRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (RemoteDeviceBatteryStatusRequest.class) {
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
                RemoteDeviceBatteryStatusRequest defaultInstance = new RemoteDeviceBatteryStatusRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(RemoteDeviceBatteryStatusRequest.class, defaultInstance);
            }

            public static RemoteDeviceBatteryStatusRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<RemoteDeviceBatteryStatusRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class RemoteDeviceBatteryStatusResponse extends GeneratedMessageLite<RemoteDeviceBatteryStatusResponse, Builder> implements RemoteDeviceBatteryStatusResponseOrBuilder {
            public static final int CURRENT_BATTERY_LEVEL_FIELD_NUMBER = 2;
            private static final RemoteDeviceBatteryStatusResponse DEFAULT_INSTANCE;
            private static volatile Parser<RemoteDeviceBatteryStatusResponse> PARSER = null;
            public static final int STATUS_FIELD_NUMBER = 1;
            private int bitField0_;
            private int currentBatteryLevel_;
            private int status_;

            private RemoteDeviceBatteryStatusResponse() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.RemoteDeviceBatteryStatusResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.RemoteDeviceBatteryStatusResponseOrBuilder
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

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.RemoteDeviceBatteryStatusResponseOrBuilder
            public boolean hasCurrentBatteryLevel() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.RemoteDeviceBatteryStatusResponseOrBuilder
            public int getCurrentBatteryLevel() {
                return this.currentBatteryLevel_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setCurrentBatteryLevel(int value) {
                this.bitField0_ |= 2;
                this.currentBatteryLevel_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearCurrentBatteryLevel() {
                this.bitField0_ &= -3;
                this.currentBatteryLevel_ = 0;
            }

            public static RemoteDeviceBatteryStatusResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RemoteDeviceBatteryStatusResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RemoteDeviceBatteryStatusResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static RemoteDeviceBatteryStatusResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (RemoteDeviceBatteryStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusResponse parseFrom(InputStream input) throws IOException {
                return (RemoteDeviceBatteryStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static RemoteDeviceBatteryStatusResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RemoteDeviceBatteryStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (RemoteDeviceBatteryStatusResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static RemoteDeviceBatteryStatusResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RemoteDeviceBatteryStatusResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static RemoteDeviceBatteryStatusResponse parseFrom(CodedInputStream input) throws IOException {
                return (RemoteDeviceBatteryStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static RemoteDeviceBatteryStatusResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (RemoteDeviceBatteryStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(RemoteDeviceBatteryStatusResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<RemoteDeviceBatteryStatusResponse, Builder> implements RemoteDeviceBatteryStatusResponseOrBuilder {
                private Builder() {
                    super(RemoteDeviceBatteryStatusResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.RemoteDeviceBatteryStatusResponseOrBuilder
                public boolean hasStatus() {
                    return ((RemoteDeviceBatteryStatusResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.RemoteDeviceBatteryStatusResponseOrBuilder
                public ResponseStatus getStatus() {
                    return ((RemoteDeviceBatteryStatusResponse) this.instance).getStatus();
                }

                public Builder setStatus(ResponseStatus value) {
                    copyOnWrite();
                    ((RemoteDeviceBatteryStatusResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((RemoteDeviceBatteryStatusResponse) this.instance).clearStatus();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.RemoteDeviceBatteryStatusResponseOrBuilder
                public boolean hasCurrentBatteryLevel() {
                    return ((RemoteDeviceBatteryStatusResponse) this.instance).hasCurrentBatteryLevel();
                }

                @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.RemoteDeviceBatteryStatusResponseOrBuilder
                public int getCurrentBatteryLevel() {
                    return ((RemoteDeviceBatteryStatusResponse) this.instance).getCurrentBatteryLevel();
                }

                public Builder setCurrentBatteryLevel(int value) {
                    copyOnWrite();
                    ((RemoteDeviceBatteryStatusResponse) this.instance).setCurrentBatteryLevel(value);
                    return this;
                }

                public Builder clearCurrentBatteryLevel() {
                    copyOnWrite();
                    ((RemoteDeviceBatteryStatusResponse) this.instance).clearCurrentBatteryLevel();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new RemoteDeviceBatteryStatusResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", ResponseStatus.internalGetVerifier(), "currentBatteryLevel_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001᠌\u0000\u0002င\u0001", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<RemoteDeviceBatteryStatusResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (RemoteDeviceBatteryStatusResponse.class) {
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
                RemoteDeviceBatteryStatusResponse defaultInstance = new RemoteDeviceBatteryStatusResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(RemoteDeviceBatteryStatusResponse.class, defaultInstance);
            }

            public static RemoteDeviceBatteryStatusResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<RemoteDeviceBatteryStatusResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class ActivityStatusRequest extends GeneratedMessageLite<ActivityStatusRequest, Builder> implements ActivityStatusRequestOrBuilder {
            private static final ActivityStatusRequest DEFAULT_INSTANCE;
            private static volatile Parser<ActivityStatusRequest> PARSER;

            private ActivityStatusRequest() {
            }

            public static ActivityStatusRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (ActivityStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static ActivityStatusRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (ActivityStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static ActivityStatusRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (ActivityStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static ActivityStatusRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (ActivityStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static ActivityStatusRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (ActivityStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static ActivityStatusRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (ActivityStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static ActivityStatusRequest parseFrom(InputStream input) throws IOException {
                return (ActivityStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static ActivityStatusRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (ActivityStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static ActivityStatusRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (ActivityStatusRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static ActivityStatusRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (ActivityStatusRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static ActivityStatusRequest parseFrom(CodedInputStream input) throws IOException {
                return (ActivityStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static ActivityStatusRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (ActivityStatusRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(ActivityStatusRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<ActivityStatusRequest, Builder> implements ActivityStatusRequestOrBuilder {
                private Builder() {
                    super(ActivityStatusRequest.DEFAULT_INSTANCE);
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new ActivityStatusRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0000", null);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<ActivityStatusRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (ActivityStatusRequest.class) {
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
                ActivityStatusRequest defaultInstance = new ActivityStatusRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(ActivityStatusRequest.class, defaultInstance);
            }

            public static ActivityStatusRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<ActivityStatusRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class ActivityStatusResponse extends GeneratedMessageLite<ActivityStatusResponse, Builder> implements ActivityStatusResponseOrBuilder {
            private static final ActivityStatusResponse DEFAULT_INSTANCE;
            private static volatile Parser<ActivityStatusResponse> PARSER = null;
            public static final int STATUS_FIELD_NUMBER = 1;
            private int bitField0_;
            private int status_;

            private ActivityStatusResponse() {
            }

            /* loaded from: classes7.dex */
            public enum ActivityStatus implements Internal.EnumLite {
                OFF(0),
                STOPPED(1),
                PAUSED(2),
                ON(3);

                public static final int OFF_VALUE = 0;
                public static final int ON_VALUE = 3;
                public static final int PAUSED_VALUE = 2;
                public static final int STOPPED_VALUE = 1;
                private static final Internal.EnumLiteMap<ActivityStatus> internalValueMap = new Internal.EnumLiteMap<ActivityStatus>() { // from class: id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.ActivityStatusResponse.ActivityStatus.1
                    @Override // com.google.protobuf.Internal.EnumLiteMap
                    public ActivityStatus findValueByNumber(int number) {
                        return ActivityStatus.forNumber(number);
                    }
                };
                private final int value;

                @Override // com.google.protobuf.Internal.EnumLite
                public final int getNumber() {
                    return this.value;
                }

                @Deprecated
                public static ActivityStatus valueOf(int value) {
                    return forNumber(value);
                }

                public static ActivityStatus forNumber(int value) {
                    switch (value) {
                        case 0:
                            return OFF;
                        case 1:
                            return STOPPED;
                        case 2:
                            return PAUSED;
                        case 3:
                            return ON;
                        default:
                            return null;
                    }
                }

                public static Internal.EnumLiteMap<ActivityStatus> internalGetValueMap() {
                    return internalValueMap;
                }

                public static Internal.EnumVerifier internalGetVerifier() {
                    return ActivityStatusVerifier.INSTANCE;
                }

                /* JADX INFO: Access modifiers changed from: private */
                /* loaded from: classes7.dex */
                public static final class ActivityStatusVerifier implements Internal.EnumVerifier {
                    static final Internal.EnumVerifier INSTANCE = new ActivityStatusVerifier();

                    private ActivityStatusVerifier() {
                    }

                    @Override // com.google.protobuf.Internal.EnumVerifier
                    public boolean isInRange(int number) {
                        return ActivityStatus.forNumber(number) != null;
                    }
                }

                ActivityStatus(int value) {
                    this.value = value;
                }
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.ActivityStatusResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.ActivityStatusResponseOrBuilder
            public ActivityStatus getStatus() {
                ActivityStatus result = ActivityStatus.forNumber(this.status_);
                return result == null ? ActivityStatus.OFF : result;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setStatus(ActivityStatus value) {
                this.status_ = value.getNumber();
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearStatus() {
                this.bitField0_ &= -2;
                this.status_ = 0;
            }

            public static ActivityStatusResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (ActivityStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static ActivityStatusResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (ActivityStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static ActivityStatusResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (ActivityStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static ActivityStatusResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (ActivityStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static ActivityStatusResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (ActivityStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static ActivityStatusResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (ActivityStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static ActivityStatusResponse parseFrom(InputStream input) throws IOException {
                return (ActivityStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static ActivityStatusResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (ActivityStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static ActivityStatusResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (ActivityStatusResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static ActivityStatusResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (ActivityStatusResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static ActivityStatusResponse parseFrom(CodedInputStream input) throws IOException {
                return (ActivityStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static ActivityStatusResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (ActivityStatusResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(ActivityStatusResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<ActivityStatusResponse, Builder> implements ActivityStatusResponseOrBuilder {
                private Builder() {
                    super(ActivityStatusResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.ActivityStatusResponseOrBuilder
                public boolean hasStatus() {
                    return ((ActivityStatusResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusService.ActivityStatusResponseOrBuilder
                public ActivityStatus getStatus() {
                    return ((ActivityStatusResponse) this.instance).getStatus();
                }

                public Builder setStatus(ActivityStatus value) {
                    copyOnWrite();
                    ((ActivityStatusResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((ActivityStatusResponse) this.instance).clearStatus();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new ActivityStatusResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", ActivityStatus.internalGetVerifier()};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001᠌\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<ActivityStatusResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (ActivityStatusResponse.class) {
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
                ActivityStatusResponse defaultInstance = new ActivityStatusResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(ActivityStatusResponse.class, defaultInstance);
            }

            public static ActivityStatusResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<ActivityStatusResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
        public boolean hasRemoteDeviceBatteryStatusChangedNotification() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
        public RemoteDeviceBatteryStatusChangedNotification getRemoteDeviceBatteryStatusChangedNotification() {
            return this.remoteDeviceBatteryStatusChangedNotification_ == null ? RemoteDeviceBatteryStatusChangedNotification.getDefaultInstance() : this.remoteDeviceBatteryStatusChangedNotification_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setRemoteDeviceBatteryStatusChangedNotification(RemoteDeviceBatteryStatusChangedNotification value) {
            value.getClass();
            this.remoteDeviceBatteryStatusChangedNotification_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeRemoteDeviceBatteryStatusChangedNotification(RemoteDeviceBatteryStatusChangedNotification value) {
            value.getClass();
            if (this.remoteDeviceBatteryStatusChangedNotification_ != null && this.remoteDeviceBatteryStatusChangedNotification_ != RemoteDeviceBatteryStatusChangedNotification.getDefaultInstance()) {
                this.remoteDeviceBatteryStatusChangedNotification_ = RemoteDeviceBatteryStatusChangedNotification.newBuilder(this.remoteDeviceBatteryStatusChangedNotification_).mergeFrom((RemoteDeviceBatteryStatusChangedNotification.Builder) value).buildPartial();
            } else {
                this.remoteDeviceBatteryStatusChangedNotification_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearRemoteDeviceBatteryStatusChangedNotification() {
            this.remoteDeviceBatteryStatusChangedNotification_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
        public boolean hasRemoteDeviceBatteryStatusRequest() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
        public RemoteDeviceBatteryStatusRequest getRemoteDeviceBatteryStatusRequest() {
            return this.remoteDeviceBatteryStatusRequest_ == null ? RemoteDeviceBatteryStatusRequest.getDefaultInstance() : this.remoteDeviceBatteryStatusRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setRemoteDeviceBatteryStatusRequest(RemoteDeviceBatteryStatusRequest value) {
            value.getClass();
            this.remoteDeviceBatteryStatusRequest_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeRemoteDeviceBatteryStatusRequest(RemoteDeviceBatteryStatusRequest value) {
            value.getClass();
            if (this.remoteDeviceBatteryStatusRequest_ != null && this.remoteDeviceBatteryStatusRequest_ != RemoteDeviceBatteryStatusRequest.getDefaultInstance()) {
                this.remoteDeviceBatteryStatusRequest_ = RemoteDeviceBatteryStatusRequest.newBuilder(this.remoteDeviceBatteryStatusRequest_).mergeFrom((RemoteDeviceBatteryStatusRequest.Builder) value).buildPartial();
            } else {
                this.remoteDeviceBatteryStatusRequest_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearRemoteDeviceBatteryStatusRequest() {
            this.remoteDeviceBatteryStatusRequest_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
        public boolean hasRemoteDeviceBatteryStatusResponse() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
        public RemoteDeviceBatteryStatusResponse getRemoteDeviceBatteryStatusResponse() {
            return this.remoteDeviceBatteryStatusResponse_ == null ? RemoteDeviceBatteryStatusResponse.getDefaultInstance() : this.remoteDeviceBatteryStatusResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setRemoteDeviceBatteryStatusResponse(RemoteDeviceBatteryStatusResponse value) {
            value.getClass();
            this.remoteDeviceBatteryStatusResponse_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeRemoteDeviceBatteryStatusResponse(RemoteDeviceBatteryStatusResponse value) {
            value.getClass();
            if (this.remoteDeviceBatteryStatusResponse_ != null && this.remoteDeviceBatteryStatusResponse_ != RemoteDeviceBatteryStatusResponse.getDefaultInstance()) {
                this.remoteDeviceBatteryStatusResponse_ = RemoteDeviceBatteryStatusResponse.newBuilder(this.remoteDeviceBatteryStatusResponse_).mergeFrom((RemoteDeviceBatteryStatusResponse.Builder) value).buildPartial();
            } else {
                this.remoteDeviceBatteryStatusResponse_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearRemoteDeviceBatteryStatusResponse() {
            this.remoteDeviceBatteryStatusResponse_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
        public boolean hasActivityStatusRequest() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
        public ActivityStatusRequest getActivityStatusRequest() {
            return this.activityStatusRequest_ == null ? ActivityStatusRequest.getDefaultInstance() : this.activityStatusRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setActivityStatusRequest(ActivityStatusRequest value) {
            value.getClass();
            this.activityStatusRequest_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeActivityStatusRequest(ActivityStatusRequest value) {
            value.getClass();
            if (this.activityStatusRequest_ != null && this.activityStatusRequest_ != ActivityStatusRequest.getDefaultInstance()) {
                this.activityStatusRequest_ = ActivityStatusRequest.newBuilder(this.activityStatusRequest_).mergeFrom((ActivityStatusRequest.Builder) value).buildPartial();
            } else {
                this.activityStatusRequest_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearActivityStatusRequest() {
            this.activityStatusRequest_ = null;
            this.bitField0_ &= -9;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
        public boolean hasActivityStatusResponse() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
        public ActivityStatusResponse getActivityStatusResponse() {
            return this.activityStatusResponse_ == null ? ActivityStatusResponse.getDefaultInstance() : this.activityStatusResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setActivityStatusResponse(ActivityStatusResponse value) {
            value.getClass();
            this.activityStatusResponse_ = value;
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeActivityStatusResponse(ActivityStatusResponse value) {
            value.getClass();
            if (this.activityStatusResponse_ != null && this.activityStatusResponse_ != ActivityStatusResponse.getDefaultInstance()) {
                this.activityStatusResponse_ = ActivityStatusResponse.newBuilder(this.activityStatusResponse_).mergeFrom((ActivityStatusResponse.Builder) value).buildPartial();
            } else {
                this.activityStatusResponse_ = value;
            }
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearActivityStatusResponse() {
            this.activityStatusResponse_ = null;
            this.bitField0_ &= -17;
        }

        public static DeviceStatusService parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (DeviceStatusService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static DeviceStatusService parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (DeviceStatusService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static DeviceStatusService parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (DeviceStatusService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static DeviceStatusService parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (DeviceStatusService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static DeviceStatusService parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (DeviceStatusService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static DeviceStatusService parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (DeviceStatusService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static DeviceStatusService parseFrom(InputStream input) throws IOException {
            return (DeviceStatusService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static DeviceStatusService parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (DeviceStatusService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static DeviceStatusService parseDelimitedFrom(InputStream input) throws IOException {
            return (DeviceStatusService) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static DeviceStatusService parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (DeviceStatusService) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static DeviceStatusService parseFrom(CodedInputStream input) throws IOException {
            return (DeviceStatusService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static DeviceStatusService parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (DeviceStatusService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(DeviceStatusService prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<DeviceStatusService, Builder> implements DeviceStatusServiceOrBuilder {
            private Builder() {
                super(DeviceStatusService.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
            public boolean hasRemoteDeviceBatteryStatusChangedNotification() {
                return ((DeviceStatusService) this.instance).hasRemoteDeviceBatteryStatusChangedNotification();
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
            public RemoteDeviceBatteryStatusChangedNotification getRemoteDeviceBatteryStatusChangedNotification() {
                return ((DeviceStatusService) this.instance).getRemoteDeviceBatteryStatusChangedNotification();
            }

            public Builder setRemoteDeviceBatteryStatusChangedNotification(RemoteDeviceBatteryStatusChangedNotification value) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).setRemoteDeviceBatteryStatusChangedNotification(value);
                return this;
            }

            public Builder setRemoteDeviceBatteryStatusChangedNotification(RemoteDeviceBatteryStatusChangedNotification.Builder builderForValue) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).setRemoteDeviceBatteryStatusChangedNotification(builderForValue.build());
                return this;
            }

            public Builder mergeRemoteDeviceBatteryStatusChangedNotification(RemoteDeviceBatteryStatusChangedNotification value) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).mergeRemoteDeviceBatteryStatusChangedNotification(value);
                return this;
            }

            public Builder clearRemoteDeviceBatteryStatusChangedNotification() {
                copyOnWrite();
                ((DeviceStatusService) this.instance).clearRemoteDeviceBatteryStatusChangedNotification();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
            public boolean hasRemoteDeviceBatteryStatusRequest() {
                return ((DeviceStatusService) this.instance).hasRemoteDeviceBatteryStatusRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
            public RemoteDeviceBatteryStatusRequest getRemoteDeviceBatteryStatusRequest() {
                return ((DeviceStatusService) this.instance).getRemoteDeviceBatteryStatusRequest();
            }

            public Builder setRemoteDeviceBatteryStatusRequest(RemoteDeviceBatteryStatusRequest value) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).setRemoteDeviceBatteryStatusRequest(value);
                return this;
            }

            public Builder setRemoteDeviceBatteryStatusRequest(RemoteDeviceBatteryStatusRequest.Builder builderForValue) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).setRemoteDeviceBatteryStatusRequest(builderForValue.build());
                return this;
            }

            public Builder mergeRemoteDeviceBatteryStatusRequest(RemoteDeviceBatteryStatusRequest value) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).mergeRemoteDeviceBatteryStatusRequest(value);
                return this;
            }

            public Builder clearRemoteDeviceBatteryStatusRequest() {
                copyOnWrite();
                ((DeviceStatusService) this.instance).clearRemoteDeviceBatteryStatusRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
            public boolean hasRemoteDeviceBatteryStatusResponse() {
                return ((DeviceStatusService) this.instance).hasRemoteDeviceBatteryStatusResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
            public RemoteDeviceBatteryStatusResponse getRemoteDeviceBatteryStatusResponse() {
                return ((DeviceStatusService) this.instance).getRemoteDeviceBatteryStatusResponse();
            }

            public Builder setRemoteDeviceBatteryStatusResponse(RemoteDeviceBatteryStatusResponse value) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).setRemoteDeviceBatteryStatusResponse(value);
                return this;
            }

            public Builder setRemoteDeviceBatteryStatusResponse(RemoteDeviceBatteryStatusResponse.Builder builderForValue) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).setRemoteDeviceBatteryStatusResponse(builderForValue.build());
                return this;
            }

            public Builder mergeRemoteDeviceBatteryStatusResponse(RemoteDeviceBatteryStatusResponse value) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).mergeRemoteDeviceBatteryStatusResponse(value);
                return this;
            }

            public Builder clearRemoteDeviceBatteryStatusResponse() {
                copyOnWrite();
                ((DeviceStatusService) this.instance).clearRemoteDeviceBatteryStatusResponse();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
            public boolean hasActivityStatusRequest() {
                return ((DeviceStatusService) this.instance).hasActivityStatusRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
            public ActivityStatusRequest getActivityStatusRequest() {
                return ((DeviceStatusService) this.instance).getActivityStatusRequest();
            }

            public Builder setActivityStatusRequest(ActivityStatusRequest value) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).setActivityStatusRequest(value);
                return this;
            }

            public Builder setActivityStatusRequest(ActivityStatusRequest.Builder builderForValue) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).setActivityStatusRequest(builderForValue.build());
                return this;
            }

            public Builder mergeActivityStatusRequest(ActivityStatusRequest value) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).mergeActivityStatusRequest(value);
                return this;
            }

            public Builder clearActivityStatusRequest() {
                copyOnWrite();
                ((DeviceStatusService) this.instance).clearActivityStatusRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
            public boolean hasActivityStatusResponse() {
                return ((DeviceStatusService) this.instance).hasActivityStatusResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiDeviceStatus.DeviceStatusServiceOrBuilder
            public ActivityStatusResponse getActivityStatusResponse() {
                return ((DeviceStatusService) this.instance).getActivityStatusResponse();
            }

            public Builder setActivityStatusResponse(ActivityStatusResponse value) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).setActivityStatusResponse(value);
                return this;
            }

            public Builder setActivityStatusResponse(ActivityStatusResponse.Builder builderForValue) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).setActivityStatusResponse(builderForValue.build());
                return this;
            }

            public Builder mergeActivityStatusResponse(ActivityStatusResponse value) {
                copyOnWrite();
                ((DeviceStatusService) this.instance).mergeActivityStatusResponse(value);
                return this;
            }

            public Builder clearActivityStatusResponse() {
                copyOnWrite();
                ((DeviceStatusService) this.instance).clearActivityStatusResponse();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new DeviceStatusService();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "remoteDeviceBatteryStatusChangedNotification_", "remoteDeviceBatteryStatusRequest_", "remoteDeviceBatteryStatusResponse_", "activityStatusRequest_", "activityStatusResponse_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0005\u0000\u0001\u0001\u0005\u0005\u0000\u0000\u0000\u0001ဉ\u0000\u0002ဉ\u0001\u0003ဉ\u0002\u0004ဉ\u0003\u0005ဉ\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<DeviceStatusService> parser = PARSER;
                    if (parser == null) {
                        synchronized (DeviceStatusService.class) {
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
            DeviceStatusService defaultInstance = new DeviceStatusService();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(DeviceStatusService.class, defaultInstance);
        }

        public static DeviceStatusService getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<DeviceStatusService> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

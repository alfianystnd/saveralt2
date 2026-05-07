package id.icapps.savera.proto.garmin;

import com.google.protobuf.ByteString;
import com.google.protobuf.CodedInputStream;
import com.google.protobuf.ExtensionRegistryLite;
import com.google.protobuf.GeneratedMessageLite;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.MessageLiteOrBuilder;
import com.google.protobuf.Parser;
import id.icapps.savera.proto.garmin.GdiCalendarService;
import id.icapps.savera.proto.garmin.GdiCore;
import id.icapps.savera.proto.garmin.GdiDataTransferService;
import id.icapps.savera.proto.garmin.GdiDeviceStatus;
import id.icapps.savera.proto.garmin.GdiFindMyWatch;
import id.icapps.savera.proto.garmin.GdiHttpService;
import id.icapps.savera.proto.garmin.GdiSettingsService;
import id.icapps.savera.proto.garmin.GdiSmsNotification;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

/* loaded from: classes7.dex */
public final class GdiSmartProto {

    /* loaded from: classes7.dex */
    public interface SmartOrBuilder extends MessageLiteOrBuilder {
        GdiCalendarService.CalendarService getCalendarService();

        GdiCore.CoreService getCoreService();

        GdiDataTransferService.DataTransferService getDataTransferService();

        GdiDeviceStatus.DeviceStatusService getDeviceStatusService();

        GdiFindMyWatch.FindMyWatchService getFindMyWatchService();

        GdiHttpService.HttpService getHttpService();

        GdiSettingsService.SettingsService getSettingsService();

        GdiSmsNotification.SmsNotificationService getSmsNotificationService();

        boolean hasCalendarService();

        boolean hasCoreService();

        boolean hasDataTransferService();

        boolean hasDeviceStatusService();

        boolean hasFindMyWatchService();

        boolean hasHttpService();

        boolean hasSettingsService();

        boolean hasSmsNotificationService();
    }

    private GdiSmartProto() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes7.dex */
    public static final class Smart extends GeneratedMessageLite<Smart, Builder> implements SmartOrBuilder {
        public static final int CALENDAR_SERVICE_FIELD_NUMBER = 1;
        public static final int CORE_SERVICE_FIELD_NUMBER = 13;
        public static final int DATA_TRANSFER_SERVICE_FIELD_NUMBER = 7;
        private static final Smart DEFAULT_INSTANCE;
        public static final int DEVICE_STATUS_SERVICE_FIELD_NUMBER = 8;
        public static final int FIND_MY_WATCH_SERVICE_FIELD_NUMBER = 12;
        public static final int HTTP_SERVICE_FIELD_NUMBER = 2;
        private static volatile Parser<Smart> PARSER = null;
        public static final int SETTINGS_SERVICE_FIELD_NUMBER = 42;
        public static final int SMS_NOTIFICATION_SERVICE_FIELD_NUMBER = 16;
        private int bitField0_;
        private GdiCalendarService.CalendarService calendarService_;
        private GdiCore.CoreService coreService_;
        private GdiDataTransferService.DataTransferService dataTransferService_;
        private GdiDeviceStatus.DeviceStatusService deviceStatusService_;
        private GdiFindMyWatch.FindMyWatchService findMyWatchService_;
        private GdiHttpService.HttpService httpService_;
        private byte memoizedIsInitialized = 2;
        private GdiSettingsService.SettingsService settingsService_;
        private GdiSmsNotification.SmsNotificationService smsNotificationService_;

        private Smart() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public boolean hasCalendarService() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public GdiCalendarService.CalendarService getCalendarService() {
            return this.calendarService_ == null ? GdiCalendarService.CalendarService.getDefaultInstance() : this.calendarService_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCalendarService(GdiCalendarService.CalendarService value) {
            value.getClass();
            this.calendarService_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeCalendarService(GdiCalendarService.CalendarService value) {
            value.getClass();
            if (this.calendarService_ != null && this.calendarService_ != GdiCalendarService.CalendarService.getDefaultInstance()) {
                this.calendarService_ = GdiCalendarService.CalendarService.newBuilder(this.calendarService_).mergeFrom((GdiCalendarService.CalendarService.Builder) value).buildPartial();
            } else {
                this.calendarService_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCalendarService() {
            this.calendarService_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public boolean hasHttpService() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public GdiHttpService.HttpService getHttpService() {
            return this.httpService_ == null ? GdiHttpService.HttpService.getDefaultInstance() : this.httpService_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setHttpService(GdiHttpService.HttpService value) {
            value.getClass();
            this.httpService_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeHttpService(GdiHttpService.HttpService value) {
            value.getClass();
            if (this.httpService_ != null && this.httpService_ != GdiHttpService.HttpService.getDefaultInstance()) {
                this.httpService_ = GdiHttpService.HttpService.newBuilder(this.httpService_).mergeFrom((GdiHttpService.HttpService.Builder) value).buildPartial();
            } else {
                this.httpService_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearHttpService() {
            this.httpService_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public boolean hasDataTransferService() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public GdiDataTransferService.DataTransferService getDataTransferService() {
            return this.dataTransferService_ == null ? GdiDataTransferService.DataTransferService.getDefaultInstance() : this.dataTransferService_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setDataTransferService(GdiDataTransferService.DataTransferService value) {
            value.getClass();
            this.dataTransferService_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeDataTransferService(GdiDataTransferService.DataTransferService value) {
            value.getClass();
            if (this.dataTransferService_ != null && this.dataTransferService_ != GdiDataTransferService.DataTransferService.getDefaultInstance()) {
                this.dataTransferService_ = GdiDataTransferService.DataTransferService.newBuilder(this.dataTransferService_).mergeFrom((GdiDataTransferService.DataTransferService.Builder) value).buildPartial();
            } else {
                this.dataTransferService_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearDataTransferService() {
            this.dataTransferService_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public boolean hasDeviceStatusService() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public GdiDeviceStatus.DeviceStatusService getDeviceStatusService() {
            return this.deviceStatusService_ == null ? GdiDeviceStatus.DeviceStatusService.getDefaultInstance() : this.deviceStatusService_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setDeviceStatusService(GdiDeviceStatus.DeviceStatusService value) {
            value.getClass();
            this.deviceStatusService_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeDeviceStatusService(GdiDeviceStatus.DeviceStatusService value) {
            value.getClass();
            if (this.deviceStatusService_ != null && this.deviceStatusService_ != GdiDeviceStatus.DeviceStatusService.getDefaultInstance()) {
                this.deviceStatusService_ = GdiDeviceStatus.DeviceStatusService.newBuilder(this.deviceStatusService_).mergeFrom((GdiDeviceStatus.DeviceStatusService.Builder) value).buildPartial();
            } else {
                this.deviceStatusService_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearDeviceStatusService() {
            this.deviceStatusService_ = null;
            this.bitField0_ &= -9;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public boolean hasFindMyWatchService() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public GdiFindMyWatch.FindMyWatchService getFindMyWatchService() {
            return this.findMyWatchService_ == null ? GdiFindMyWatch.FindMyWatchService.getDefaultInstance() : this.findMyWatchService_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setFindMyWatchService(GdiFindMyWatch.FindMyWatchService value) {
            value.getClass();
            this.findMyWatchService_ = value;
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeFindMyWatchService(GdiFindMyWatch.FindMyWatchService value) {
            value.getClass();
            if (this.findMyWatchService_ != null && this.findMyWatchService_ != GdiFindMyWatch.FindMyWatchService.getDefaultInstance()) {
                this.findMyWatchService_ = GdiFindMyWatch.FindMyWatchService.newBuilder(this.findMyWatchService_).mergeFrom((GdiFindMyWatch.FindMyWatchService.Builder) value).buildPartial();
            } else {
                this.findMyWatchService_ = value;
            }
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearFindMyWatchService() {
            this.findMyWatchService_ = null;
            this.bitField0_ &= -17;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public boolean hasCoreService() {
            return (this.bitField0_ & 32) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public GdiCore.CoreService getCoreService() {
            return this.coreService_ == null ? GdiCore.CoreService.getDefaultInstance() : this.coreService_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCoreService(GdiCore.CoreService value) {
            value.getClass();
            this.coreService_ = value;
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeCoreService(GdiCore.CoreService value) {
            value.getClass();
            if (this.coreService_ != null && this.coreService_ != GdiCore.CoreService.getDefaultInstance()) {
                this.coreService_ = GdiCore.CoreService.newBuilder(this.coreService_).mergeFrom((GdiCore.CoreService.Builder) value).buildPartial();
            } else {
                this.coreService_ = value;
            }
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCoreService() {
            this.coreService_ = null;
            this.bitField0_ &= -33;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public boolean hasSmsNotificationService() {
            return (this.bitField0_ & 64) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public GdiSmsNotification.SmsNotificationService getSmsNotificationService() {
            return this.smsNotificationService_ == null ? GdiSmsNotification.SmsNotificationService.getDefaultInstance() : this.smsNotificationService_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSmsNotificationService(GdiSmsNotification.SmsNotificationService value) {
            value.getClass();
            this.smsNotificationService_ = value;
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSmsNotificationService(GdiSmsNotification.SmsNotificationService value) {
            value.getClass();
            if (this.smsNotificationService_ != null && this.smsNotificationService_ != GdiSmsNotification.SmsNotificationService.getDefaultInstance()) {
                this.smsNotificationService_ = GdiSmsNotification.SmsNotificationService.newBuilder(this.smsNotificationService_).mergeFrom((GdiSmsNotification.SmsNotificationService.Builder) value).buildPartial();
            } else {
                this.smsNotificationService_ = value;
            }
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSmsNotificationService() {
            this.smsNotificationService_ = null;
            this.bitField0_ &= -65;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public boolean hasSettingsService() {
            return (this.bitField0_ & 128) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
        public GdiSettingsService.SettingsService getSettingsService() {
            return this.settingsService_ == null ? GdiSettingsService.SettingsService.getDefaultInstance() : this.settingsService_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSettingsService(GdiSettingsService.SettingsService value) {
            value.getClass();
            this.settingsService_ = value;
            this.bitField0_ |= 128;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSettingsService(GdiSettingsService.SettingsService value) {
            value.getClass();
            if (this.settingsService_ != null && this.settingsService_ != GdiSettingsService.SettingsService.getDefaultInstance()) {
                this.settingsService_ = GdiSettingsService.SettingsService.newBuilder(this.settingsService_).mergeFrom((GdiSettingsService.SettingsService.Builder) value).buildPartial();
            } else {
                this.settingsService_ = value;
            }
            this.bitField0_ |= 128;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSettingsService() {
            this.settingsService_ = null;
            this.bitField0_ &= -129;
        }

        public static Smart parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Smart) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Smart parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Smart) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Smart parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Smart) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Smart parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Smart) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Smart parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Smart) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Smart parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Smart) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Smart parseFrom(InputStream input) throws IOException {
            return (Smart) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Smart parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Smart) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Smart parseDelimitedFrom(InputStream input) throws IOException {
            return (Smart) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Smart parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Smart) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Smart parseFrom(CodedInputStream input) throws IOException {
            return (Smart) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Smart parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Smart) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Smart prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Smart, Builder> implements SmartOrBuilder {
            private Builder() {
                super(Smart.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public boolean hasCalendarService() {
                return ((Smart) this.instance).hasCalendarService();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public GdiCalendarService.CalendarService getCalendarService() {
                return ((Smart) this.instance).getCalendarService();
            }

            public Builder setCalendarService(GdiCalendarService.CalendarService value) {
                copyOnWrite();
                ((Smart) this.instance).setCalendarService(value);
                return this;
            }

            public Builder setCalendarService(GdiCalendarService.CalendarService.Builder builderForValue) {
                copyOnWrite();
                ((Smart) this.instance).setCalendarService(builderForValue.build());
                return this;
            }

            public Builder mergeCalendarService(GdiCalendarService.CalendarService value) {
                copyOnWrite();
                ((Smart) this.instance).mergeCalendarService(value);
                return this;
            }

            public Builder clearCalendarService() {
                copyOnWrite();
                ((Smart) this.instance).clearCalendarService();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public boolean hasHttpService() {
                return ((Smart) this.instance).hasHttpService();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public GdiHttpService.HttpService getHttpService() {
                return ((Smart) this.instance).getHttpService();
            }

            public Builder setHttpService(GdiHttpService.HttpService value) {
                copyOnWrite();
                ((Smart) this.instance).setHttpService(value);
                return this;
            }

            public Builder setHttpService(GdiHttpService.HttpService.Builder builderForValue) {
                copyOnWrite();
                ((Smart) this.instance).setHttpService(builderForValue.build());
                return this;
            }

            public Builder mergeHttpService(GdiHttpService.HttpService value) {
                copyOnWrite();
                ((Smart) this.instance).mergeHttpService(value);
                return this;
            }

            public Builder clearHttpService() {
                copyOnWrite();
                ((Smart) this.instance).clearHttpService();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public boolean hasDataTransferService() {
                return ((Smart) this.instance).hasDataTransferService();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public GdiDataTransferService.DataTransferService getDataTransferService() {
                return ((Smart) this.instance).getDataTransferService();
            }

            public Builder setDataTransferService(GdiDataTransferService.DataTransferService value) {
                copyOnWrite();
                ((Smart) this.instance).setDataTransferService(value);
                return this;
            }

            public Builder setDataTransferService(GdiDataTransferService.DataTransferService.Builder builderForValue) {
                copyOnWrite();
                ((Smart) this.instance).setDataTransferService(builderForValue.build());
                return this;
            }

            public Builder mergeDataTransferService(GdiDataTransferService.DataTransferService value) {
                copyOnWrite();
                ((Smart) this.instance).mergeDataTransferService(value);
                return this;
            }

            public Builder clearDataTransferService() {
                copyOnWrite();
                ((Smart) this.instance).clearDataTransferService();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public boolean hasDeviceStatusService() {
                return ((Smart) this.instance).hasDeviceStatusService();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public GdiDeviceStatus.DeviceStatusService getDeviceStatusService() {
                return ((Smart) this.instance).getDeviceStatusService();
            }

            public Builder setDeviceStatusService(GdiDeviceStatus.DeviceStatusService value) {
                copyOnWrite();
                ((Smart) this.instance).setDeviceStatusService(value);
                return this;
            }

            public Builder setDeviceStatusService(GdiDeviceStatus.DeviceStatusService.Builder builderForValue) {
                copyOnWrite();
                ((Smart) this.instance).setDeviceStatusService(builderForValue.build());
                return this;
            }

            public Builder mergeDeviceStatusService(GdiDeviceStatus.DeviceStatusService value) {
                copyOnWrite();
                ((Smart) this.instance).mergeDeviceStatusService(value);
                return this;
            }

            public Builder clearDeviceStatusService() {
                copyOnWrite();
                ((Smart) this.instance).clearDeviceStatusService();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public boolean hasFindMyWatchService() {
                return ((Smart) this.instance).hasFindMyWatchService();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public GdiFindMyWatch.FindMyWatchService getFindMyWatchService() {
                return ((Smart) this.instance).getFindMyWatchService();
            }

            public Builder setFindMyWatchService(GdiFindMyWatch.FindMyWatchService value) {
                copyOnWrite();
                ((Smart) this.instance).setFindMyWatchService(value);
                return this;
            }

            public Builder setFindMyWatchService(GdiFindMyWatch.FindMyWatchService.Builder builderForValue) {
                copyOnWrite();
                ((Smart) this.instance).setFindMyWatchService(builderForValue.build());
                return this;
            }

            public Builder mergeFindMyWatchService(GdiFindMyWatch.FindMyWatchService value) {
                copyOnWrite();
                ((Smart) this.instance).mergeFindMyWatchService(value);
                return this;
            }

            public Builder clearFindMyWatchService() {
                copyOnWrite();
                ((Smart) this.instance).clearFindMyWatchService();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public boolean hasCoreService() {
                return ((Smart) this.instance).hasCoreService();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public GdiCore.CoreService getCoreService() {
                return ((Smart) this.instance).getCoreService();
            }

            public Builder setCoreService(GdiCore.CoreService value) {
                copyOnWrite();
                ((Smart) this.instance).setCoreService(value);
                return this;
            }

            public Builder setCoreService(GdiCore.CoreService.Builder builderForValue) {
                copyOnWrite();
                ((Smart) this.instance).setCoreService(builderForValue.build());
                return this;
            }

            public Builder mergeCoreService(GdiCore.CoreService value) {
                copyOnWrite();
                ((Smart) this.instance).mergeCoreService(value);
                return this;
            }

            public Builder clearCoreService() {
                copyOnWrite();
                ((Smart) this.instance).clearCoreService();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public boolean hasSmsNotificationService() {
                return ((Smart) this.instance).hasSmsNotificationService();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public GdiSmsNotification.SmsNotificationService getSmsNotificationService() {
                return ((Smart) this.instance).getSmsNotificationService();
            }

            public Builder setSmsNotificationService(GdiSmsNotification.SmsNotificationService value) {
                copyOnWrite();
                ((Smart) this.instance).setSmsNotificationService(value);
                return this;
            }

            public Builder setSmsNotificationService(GdiSmsNotification.SmsNotificationService.Builder builderForValue) {
                copyOnWrite();
                ((Smart) this.instance).setSmsNotificationService(builderForValue.build());
                return this;
            }

            public Builder mergeSmsNotificationService(GdiSmsNotification.SmsNotificationService value) {
                copyOnWrite();
                ((Smart) this.instance).mergeSmsNotificationService(value);
                return this;
            }

            public Builder clearSmsNotificationService() {
                copyOnWrite();
                ((Smart) this.instance).clearSmsNotificationService();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public boolean hasSettingsService() {
                return ((Smart) this.instance).hasSettingsService();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSmartProto.SmartOrBuilder
            public GdiSettingsService.SettingsService getSettingsService() {
                return ((Smart) this.instance).getSettingsService();
            }

            public Builder setSettingsService(GdiSettingsService.SettingsService value) {
                copyOnWrite();
                ((Smart) this.instance).setSettingsService(value);
                return this;
            }

            public Builder setSettingsService(GdiSettingsService.SettingsService.Builder builderForValue) {
                copyOnWrite();
                ((Smart) this.instance).setSettingsService(builderForValue.build());
                return this;
            }

            public Builder mergeSettingsService(GdiSettingsService.SettingsService value) {
                copyOnWrite();
                ((Smart) this.instance).mergeSettingsService(value);
                return this;
            }

            public Builder clearSettingsService() {
                copyOnWrite();
                ((Smart) this.instance).clearSettingsService();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Smart();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "calendarService_", "httpService_", "dataTransferService_", "deviceStatusService_", "findMyWatchService_", "coreService_", "smsNotificationService_", "settingsService_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\b\u0000\u0001\u0001*\b\u0000\u0000\u0005\u0001ဉ\u0000\u0002ᐉ\u0001\u0007ᐉ\u0002\bဉ\u0003\fᐉ\u0004\rᐉ\u0005\u0010ဉ\u0006*ᐉ\u0007", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Smart> parser = PARSER;
                    if (parser == null) {
                        synchronized (Smart.class) {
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
            Smart defaultInstance = new Smart();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Smart.class, defaultInstance);
        }

        public static Smart getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Smart> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

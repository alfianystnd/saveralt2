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
public final class GdiSettingsService {

    /* loaded from: classes7.dex */
    public interface ChangeRequestOrBuilder extends MessageLiteOrBuilder {
        int getEntryId();

        ChangeRequest.Height getHeight();

        ChangeRequest.NewDate getNewDate();

        ChangeRequest.Number getNumber();

        ChangeRequest.Option getOption();

        ChangeRequest.Position getPosition();

        int getScreenId();

        ChangeRequest.Switch getSwitch();

        ChangeRequest.Text getText();

        ChangeRequest.Time getTime();

        boolean hasEntryId();

        boolean hasHeight();

        boolean hasNewDate();

        boolean hasNumber();

        boolean hasOption();

        boolean hasPosition();

        boolean hasScreenId();

        boolean hasSwitch();

        boolean hasText();

        boolean hasTime();
    }

    /* loaded from: classes7.dex */
    public interface ChangeResponseOrBuilder extends MessageLiteOrBuilder {
        boolean getShouldReturn();

        ScreenState getState();

        ResponseStatus getStatus();

        boolean hasShouldReturn();

        boolean hasState();

        boolean hasStatus();
    }

    /* loaded from: classes7.dex */
    public interface DateOrBuilder extends MessageLiteOrBuilder {
        int getDay();

        int getMonth();

        int getYear();

        boolean hasDay();

        boolean hasMonth();

        boolean hasYear();
    }

    /* loaded from: classes7.dex */
    public interface EntryStateOrBuilder extends MessageLiteOrBuilder {
        int getId();

        int getState();

        Summary getSummary();

        Switch getSwitch();

        boolean hasId();

        boolean hasState();

        boolean hasSummary();

        boolean hasSwitch();
    }

    /* loaded from: classes7.dex */
    public interface InitRequestOrBuilder extends MessageLiteOrBuilder {
        String getLanguage();

        ByteString getLanguageBytes();

        String getRegion();

        ByteString getRegionBytes();

        boolean hasLanguage();

        boolean hasRegion();
    }

    /* loaded from: classes7.dex */
    public interface InitResponseOrBuilder extends MessageLiteOrBuilder {
        String getUnk1();

        ByteString getUnk1Bytes();

        String getUnk2();

        ByteString getUnk2Bytes();

        boolean hasUnk1();

        boolean hasUnk2();
    }

    /* loaded from: classes7.dex */
    public interface LabelOrBuilder extends MessageLiteOrBuilder {
        String getId();

        ByteString getIdBytes();

        String getText();

        ByteString getTextBytes();

        boolean hasId();

        boolean hasText();
    }

    /* loaded from: classes7.dex */
    public interface ScreenDefinitionOrBuilder extends MessageLiteOrBuilder {
        ScreenEntry getEntry(int i);

        int getEntryCount();

        List<ScreenEntry> getEntryList();

        int getScreenId();

        Label getTitle();

        int getUnk2();

        int getUnk3();

        boolean hasScreenId();

        boolean hasTitle();

        boolean hasUnk2();

        boolean hasUnk3();
    }

    /* loaded from: classes7.dex */
    public interface ScreenDefinitionRequestOrBuilder extends MessageLiteOrBuilder {
        String getLanguage();

        ByteString getLanguageBytes();

        int getScreenId();

        int getUnk2();

        boolean hasLanguage();

        boolean hasScreenId();

        boolean hasUnk2();
    }

    /* loaded from: classes7.dex */
    public interface ScreenDefinitionResponseOrBuilder extends MessageLiteOrBuilder {
        ScreenDefinition getDefinition();

        int getUnk1();

        boolean hasDefinition();

        boolean hasUnk1();
    }

    /* loaded from: classes7.dex */
    public interface ScreenEntryOrBuilder extends MessageLiteOrBuilder {
        int getIcon();

        int getId();

        SortOptions getSortOptions();

        Target getTarget();

        TextOption getTextOption();

        Label getTitle();

        int getType();

        boolean hasIcon();

        boolean hasId();

        boolean hasSortOptions();

        boolean hasTarget();

        boolean hasTextOption();

        boolean hasTitle();

        boolean hasType();
    }

    /* loaded from: classes7.dex */
    public interface ScreenStateOrBuilder extends MessageLiteOrBuilder {
        int getScreenId();

        EntryState getState(int i);

        int getStateCount();

        List<EntryState> getStateList();

        int getUnk2();

        int getUnk3();

        boolean hasScreenId();

        boolean hasUnk2();

        boolean hasUnk3();
    }

    /* loaded from: classes7.dex */
    public interface ScreenStateRequestOrBuilder extends MessageLiteOrBuilder {
        int getScreenId();

        boolean hasScreenId();
    }

    /* loaded from: classes7.dex */
    public interface ScreenStateResponseOrBuilder extends MessageLiteOrBuilder {
        ScreenState getState();

        int getUnk1();

        boolean hasState();

        boolean hasUnk1();
    }

    /* loaded from: classes7.dex */
    public interface SettingsServiceOrBuilder extends MessageLiteOrBuilder {
        ChangeRequest getChangeRequest();

        ChangeResponse getChangeResponse();

        ScreenDefinitionRequest getDefinitionRequest();

        ScreenDefinitionResponse getDefinitionResponse();

        InitRequest getInitRequest();

        InitResponse getInitResponse();

        ScreenStateRequest getStateRequest();

        ScreenStateResponse getStateResponse();

        boolean hasChangeRequest();

        boolean hasChangeResponse();

        boolean hasDefinitionRequest();

        boolean hasDefinitionResponse();

        boolean hasInitRequest();

        boolean hasInitResponse();

        boolean hasStateRequest();

        boolean hasStateResponse();
    }

    /* loaded from: classes7.dex */
    public interface SortEntryOrBuilder extends MessageLiteOrBuilder {
        int getId();

        Label getTitle();

        int getUnk5();

        boolean hasId();

        boolean hasTitle();

        boolean hasUnk5();
    }

    /* loaded from: classes7.dex */
    public interface SortOptionsOrBuilder extends MessageLiteOrBuilder {
        SortEntry getEntries(int i);

        int getEntriesCount();

        List<SortEntry> getEntriesList();

        int getUnk3();

        boolean hasUnk3();
    }

    /* loaded from: classes7.dex */
    public interface SummaryOrBuilder extends MessageLiteOrBuilder {
        Label getTitle();

        ValueDate getValueDate();

        ValueHeight getValueHeight();

        ValueList getValueList();

        ValueNumber getValueNumber();

        ValueTime getValueTime();

        boolean hasTitle();

        boolean hasValueDate();

        boolean hasValueHeight();

        boolean hasValueList();

        boolean hasValueNumber();

        boolean hasValueTime();
    }

    /* loaded from: classes7.dex */
    public interface SwitchOrBuilder extends MessageLiteOrBuilder {
        boolean getEnabled();

        Label getTitle();

        boolean hasEnabled();

        boolean hasTitle();
    }

    /* loaded from: classes7.dex */
    public interface TargetNumberPickerOrBuilder extends MessageLiteOrBuilder {
        int getMax();

        int getMin();

        int getStep();

        boolean hasMax();

        boolean hasMin();

        boolean hasStep();
    }

    /* loaded from: classes7.dex */
    public interface TargetOptionEntryOrBuilder extends MessageLiteOrBuilder {
        Label getTitle();

        boolean hasTitle();
    }

    /* loaded from: classes7.dex */
    public interface TargetOptionsOrBuilder extends MessageLiteOrBuilder {
        TargetOptionEntry getOption(int i);

        int getOptionCount();

        List<TargetOptionEntry> getOptionList();
    }

    /* loaded from: classes7.dex */
    public interface TargetOrBuilder extends MessageLiteOrBuilder {
        int getActivity();

        TargetNumberPicker getNumberPicker();

        TargetOptions getOptions();

        int getSubscreen();

        int getType();

        boolean hasActivity();

        boolean hasNumberPicker();

        boolean hasOptions();

        boolean hasSubscreen();

        boolean hasType();
    }

    /* loaded from: classes7.dex */
    public interface TextLimitsOrBuilder extends MessageLiteOrBuilder {
        int getMaxLength();

        boolean hasMaxLength();
    }

    /* loaded from: classes7.dex */
    public interface TextOptionOrBuilder extends MessageLiteOrBuilder {
        TextLimits getLimits();

        int getUnk2();

        boolean hasLimits();

        boolean hasUnk2();
    }

    /* loaded from: classes7.dex */
    public interface ValueDateOrBuilder extends MessageLiteOrBuilder {
        Date getCurrentDate();

        Date getMaxDate();

        Date getMinDate();

        Label getSubtitle();

        boolean hasCurrentDate();

        boolean hasMaxDate();

        boolean hasMinDate();

        boolean hasSubtitle();
    }

    /* loaded from: classes7.dex */
    public interface ValueHeightOrBuilder extends MessageLiteOrBuilder {
        Label getSubtitle();

        int getUnit();

        int getValue();

        boolean hasSubtitle();

        boolean hasUnit();

        boolean hasValue();
    }

    /* loaded from: classes7.dex */
    public interface ValueListOrBuilder extends MessageLiteOrBuilder {
        int getIndex();

        boolean hasIndex();
    }

    /* loaded from: classes7.dex */
    public interface ValueNumberOrBuilder extends MessageLiteOrBuilder {
        Label getSubtitle();

        Label getTitle();

        Label getUnit();

        int getValue();

        boolean hasSubtitle();

        boolean hasTitle();

        boolean hasUnit();

        boolean hasValue();
    }

    /* loaded from: classes7.dex */
    public interface ValueTimeOrBuilder extends MessageLiteOrBuilder {
        int getSeconds();

        int getTimeFormat();

        boolean hasSeconds();

        boolean hasTimeFormat();
    }

    private GdiSettingsService() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes7.dex */
    public enum ResponseStatus implements Internal.EnumLite {
        SUCCESS(0),
        GENERIC_ERROR(1);

        public static final int GENERIC_ERROR_VALUE = 1;
        public static final int SUCCESS_VALUE = 0;
        private static final Internal.EnumLiteMap<ResponseStatus> internalValueMap = new Internal.EnumLiteMap<ResponseStatus>() { // from class: id.icapps.savera.proto.garmin.GdiSettingsService.ResponseStatus.1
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
    public static final class SettingsService extends GeneratedMessageLite<SettingsService, Builder> implements SettingsServiceOrBuilder {
        public static final int CHANGEREQUEST_FIELD_NUMBER = 5;
        public static final int CHANGERESPONSE_FIELD_NUMBER = 6;
        private static final SettingsService DEFAULT_INSTANCE;
        public static final int DEFINITIONREQUEST_FIELD_NUMBER = 1;
        public static final int DEFINITIONRESPONSE_FIELD_NUMBER = 2;
        public static final int INITREQUEST_FIELD_NUMBER = 8;
        public static final int INITRESPONSE_FIELD_NUMBER = 9;
        private static volatile Parser<SettingsService> PARSER = null;
        public static final int STATEREQUEST_FIELD_NUMBER = 3;
        public static final int STATERESPONSE_FIELD_NUMBER = 4;
        private int bitField0_;
        private ChangeRequest changeRequest_;
        private ChangeResponse changeResponse_;
        private ScreenDefinitionRequest definitionRequest_;
        private ScreenDefinitionResponse definitionResponse_;
        private InitRequest initRequest_;
        private InitResponse initResponse_;
        private byte memoizedIsInitialized = 2;
        private ScreenStateRequest stateRequest_;
        private ScreenStateResponse stateResponse_;

        private SettingsService() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public boolean hasDefinitionRequest() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public ScreenDefinitionRequest getDefinitionRequest() {
            return this.definitionRequest_ == null ? ScreenDefinitionRequest.getDefaultInstance() : this.definitionRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setDefinitionRequest(ScreenDefinitionRequest value) {
            value.getClass();
            this.definitionRequest_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeDefinitionRequest(ScreenDefinitionRequest value) {
            value.getClass();
            if (this.definitionRequest_ != null && this.definitionRequest_ != ScreenDefinitionRequest.getDefaultInstance()) {
                this.definitionRequest_ = ScreenDefinitionRequest.newBuilder(this.definitionRequest_).mergeFrom((ScreenDefinitionRequest.Builder) value).buildPartial();
            } else {
                this.definitionRequest_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearDefinitionRequest() {
            this.definitionRequest_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public boolean hasDefinitionResponse() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public ScreenDefinitionResponse getDefinitionResponse() {
            return this.definitionResponse_ == null ? ScreenDefinitionResponse.getDefaultInstance() : this.definitionResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setDefinitionResponse(ScreenDefinitionResponse value) {
            value.getClass();
            this.definitionResponse_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeDefinitionResponse(ScreenDefinitionResponse value) {
            value.getClass();
            if (this.definitionResponse_ != null && this.definitionResponse_ != ScreenDefinitionResponse.getDefaultInstance()) {
                this.definitionResponse_ = ScreenDefinitionResponse.newBuilder(this.definitionResponse_).mergeFrom((ScreenDefinitionResponse.Builder) value).buildPartial();
            } else {
                this.definitionResponse_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearDefinitionResponse() {
            this.definitionResponse_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public boolean hasStateRequest() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public ScreenStateRequest getStateRequest() {
            return this.stateRequest_ == null ? ScreenStateRequest.getDefaultInstance() : this.stateRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setStateRequest(ScreenStateRequest value) {
            value.getClass();
            this.stateRequest_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeStateRequest(ScreenStateRequest value) {
            value.getClass();
            if (this.stateRequest_ != null && this.stateRequest_ != ScreenStateRequest.getDefaultInstance()) {
                this.stateRequest_ = ScreenStateRequest.newBuilder(this.stateRequest_).mergeFrom((ScreenStateRequest.Builder) value).buildPartial();
            } else {
                this.stateRequest_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearStateRequest() {
            this.stateRequest_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public boolean hasStateResponse() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public ScreenStateResponse getStateResponse() {
            return this.stateResponse_ == null ? ScreenStateResponse.getDefaultInstance() : this.stateResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setStateResponse(ScreenStateResponse value) {
            value.getClass();
            this.stateResponse_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeStateResponse(ScreenStateResponse value) {
            value.getClass();
            if (this.stateResponse_ != null && this.stateResponse_ != ScreenStateResponse.getDefaultInstance()) {
                this.stateResponse_ = ScreenStateResponse.newBuilder(this.stateResponse_).mergeFrom((ScreenStateResponse.Builder) value).buildPartial();
            } else {
                this.stateResponse_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearStateResponse() {
            this.stateResponse_ = null;
            this.bitField0_ &= -9;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public boolean hasChangeRequest() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public ChangeRequest getChangeRequest() {
            return this.changeRequest_ == null ? ChangeRequest.getDefaultInstance() : this.changeRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setChangeRequest(ChangeRequest value) {
            value.getClass();
            this.changeRequest_ = value;
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeChangeRequest(ChangeRequest value) {
            value.getClass();
            if (this.changeRequest_ != null && this.changeRequest_ != ChangeRequest.getDefaultInstance()) {
                this.changeRequest_ = ChangeRequest.newBuilder(this.changeRequest_).mergeFrom((ChangeRequest.Builder) value).buildPartial();
            } else {
                this.changeRequest_ = value;
            }
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearChangeRequest() {
            this.changeRequest_ = null;
            this.bitField0_ &= -17;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public boolean hasChangeResponse() {
            return (this.bitField0_ & 32) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public ChangeResponse getChangeResponse() {
            return this.changeResponse_ == null ? ChangeResponse.getDefaultInstance() : this.changeResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setChangeResponse(ChangeResponse value) {
            value.getClass();
            this.changeResponse_ = value;
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeChangeResponse(ChangeResponse value) {
            value.getClass();
            if (this.changeResponse_ != null && this.changeResponse_ != ChangeResponse.getDefaultInstance()) {
                this.changeResponse_ = ChangeResponse.newBuilder(this.changeResponse_).mergeFrom((ChangeResponse.Builder) value).buildPartial();
            } else {
                this.changeResponse_ = value;
            }
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearChangeResponse() {
            this.changeResponse_ = null;
            this.bitField0_ &= -33;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public boolean hasInitRequest() {
            return (this.bitField0_ & 64) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public InitRequest getInitRequest() {
            return this.initRequest_ == null ? InitRequest.getDefaultInstance() : this.initRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setInitRequest(InitRequest value) {
            value.getClass();
            this.initRequest_ = value;
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeInitRequest(InitRequest value) {
            value.getClass();
            if (this.initRequest_ != null && this.initRequest_ != InitRequest.getDefaultInstance()) {
                this.initRequest_ = InitRequest.newBuilder(this.initRequest_).mergeFrom((InitRequest.Builder) value).buildPartial();
            } else {
                this.initRequest_ = value;
            }
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearInitRequest() {
            this.initRequest_ = null;
            this.bitField0_ &= -65;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public boolean hasInitResponse() {
            return (this.bitField0_ & 128) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
        public InitResponse getInitResponse() {
            return this.initResponse_ == null ? InitResponse.getDefaultInstance() : this.initResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setInitResponse(InitResponse value) {
            value.getClass();
            this.initResponse_ = value;
            this.bitField0_ |= 128;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeInitResponse(InitResponse value) {
            value.getClass();
            if (this.initResponse_ != null && this.initResponse_ != InitResponse.getDefaultInstance()) {
                this.initResponse_ = InitResponse.newBuilder(this.initResponse_).mergeFrom((InitResponse.Builder) value).buildPartial();
            } else {
                this.initResponse_ = value;
            }
            this.bitField0_ |= 128;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearInitResponse() {
            this.initResponse_ = null;
            this.bitField0_ &= -129;
        }

        public static SettingsService parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (SettingsService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SettingsService parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SettingsService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SettingsService parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (SettingsService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SettingsService parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SettingsService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SettingsService parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (SettingsService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SettingsService parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SettingsService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SettingsService parseFrom(InputStream input) throws IOException {
            return (SettingsService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SettingsService parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SettingsService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SettingsService parseDelimitedFrom(InputStream input) throws IOException {
            return (SettingsService) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static SettingsService parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SettingsService) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SettingsService parseFrom(CodedInputStream input) throws IOException {
            return (SettingsService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SettingsService parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SettingsService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(SettingsService prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<SettingsService, Builder> implements SettingsServiceOrBuilder {
            private Builder() {
                super(SettingsService.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public boolean hasDefinitionRequest() {
                return ((SettingsService) this.instance).hasDefinitionRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public ScreenDefinitionRequest getDefinitionRequest() {
                return ((SettingsService) this.instance).getDefinitionRequest();
            }

            public Builder setDefinitionRequest(ScreenDefinitionRequest value) {
                copyOnWrite();
                ((SettingsService) this.instance).setDefinitionRequest(value);
                return this;
            }

            public Builder setDefinitionRequest(ScreenDefinitionRequest.Builder builderForValue) {
                copyOnWrite();
                ((SettingsService) this.instance).setDefinitionRequest(builderForValue.build());
                return this;
            }

            public Builder mergeDefinitionRequest(ScreenDefinitionRequest value) {
                copyOnWrite();
                ((SettingsService) this.instance).mergeDefinitionRequest(value);
                return this;
            }

            public Builder clearDefinitionRequest() {
                copyOnWrite();
                ((SettingsService) this.instance).clearDefinitionRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public boolean hasDefinitionResponse() {
                return ((SettingsService) this.instance).hasDefinitionResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public ScreenDefinitionResponse getDefinitionResponse() {
                return ((SettingsService) this.instance).getDefinitionResponse();
            }

            public Builder setDefinitionResponse(ScreenDefinitionResponse value) {
                copyOnWrite();
                ((SettingsService) this.instance).setDefinitionResponse(value);
                return this;
            }

            public Builder setDefinitionResponse(ScreenDefinitionResponse.Builder builderForValue) {
                copyOnWrite();
                ((SettingsService) this.instance).setDefinitionResponse(builderForValue.build());
                return this;
            }

            public Builder mergeDefinitionResponse(ScreenDefinitionResponse value) {
                copyOnWrite();
                ((SettingsService) this.instance).mergeDefinitionResponse(value);
                return this;
            }

            public Builder clearDefinitionResponse() {
                copyOnWrite();
                ((SettingsService) this.instance).clearDefinitionResponse();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public boolean hasStateRequest() {
                return ((SettingsService) this.instance).hasStateRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public ScreenStateRequest getStateRequest() {
                return ((SettingsService) this.instance).getStateRequest();
            }

            public Builder setStateRequest(ScreenStateRequest value) {
                copyOnWrite();
                ((SettingsService) this.instance).setStateRequest(value);
                return this;
            }

            public Builder setStateRequest(ScreenStateRequest.Builder builderForValue) {
                copyOnWrite();
                ((SettingsService) this.instance).setStateRequest(builderForValue.build());
                return this;
            }

            public Builder mergeStateRequest(ScreenStateRequest value) {
                copyOnWrite();
                ((SettingsService) this.instance).mergeStateRequest(value);
                return this;
            }

            public Builder clearStateRequest() {
                copyOnWrite();
                ((SettingsService) this.instance).clearStateRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public boolean hasStateResponse() {
                return ((SettingsService) this.instance).hasStateResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public ScreenStateResponse getStateResponse() {
                return ((SettingsService) this.instance).getStateResponse();
            }

            public Builder setStateResponse(ScreenStateResponse value) {
                copyOnWrite();
                ((SettingsService) this.instance).setStateResponse(value);
                return this;
            }

            public Builder setStateResponse(ScreenStateResponse.Builder builderForValue) {
                copyOnWrite();
                ((SettingsService) this.instance).setStateResponse(builderForValue.build());
                return this;
            }

            public Builder mergeStateResponse(ScreenStateResponse value) {
                copyOnWrite();
                ((SettingsService) this.instance).mergeStateResponse(value);
                return this;
            }

            public Builder clearStateResponse() {
                copyOnWrite();
                ((SettingsService) this.instance).clearStateResponse();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public boolean hasChangeRequest() {
                return ((SettingsService) this.instance).hasChangeRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public ChangeRequest getChangeRequest() {
                return ((SettingsService) this.instance).getChangeRequest();
            }

            public Builder setChangeRequest(ChangeRequest value) {
                copyOnWrite();
                ((SettingsService) this.instance).setChangeRequest(value);
                return this;
            }

            public Builder setChangeRequest(ChangeRequest.Builder builderForValue) {
                copyOnWrite();
                ((SettingsService) this.instance).setChangeRequest(builderForValue.build());
                return this;
            }

            public Builder mergeChangeRequest(ChangeRequest value) {
                copyOnWrite();
                ((SettingsService) this.instance).mergeChangeRequest(value);
                return this;
            }

            public Builder clearChangeRequest() {
                copyOnWrite();
                ((SettingsService) this.instance).clearChangeRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public boolean hasChangeResponse() {
                return ((SettingsService) this.instance).hasChangeResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public ChangeResponse getChangeResponse() {
                return ((SettingsService) this.instance).getChangeResponse();
            }

            public Builder setChangeResponse(ChangeResponse value) {
                copyOnWrite();
                ((SettingsService) this.instance).setChangeResponse(value);
                return this;
            }

            public Builder setChangeResponse(ChangeResponse.Builder builderForValue) {
                copyOnWrite();
                ((SettingsService) this.instance).setChangeResponse(builderForValue.build());
                return this;
            }

            public Builder mergeChangeResponse(ChangeResponse value) {
                copyOnWrite();
                ((SettingsService) this.instance).mergeChangeResponse(value);
                return this;
            }

            public Builder clearChangeResponse() {
                copyOnWrite();
                ((SettingsService) this.instance).clearChangeResponse();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public boolean hasInitRequest() {
                return ((SettingsService) this.instance).hasInitRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public InitRequest getInitRequest() {
                return ((SettingsService) this.instance).getInitRequest();
            }

            public Builder setInitRequest(InitRequest value) {
                copyOnWrite();
                ((SettingsService) this.instance).setInitRequest(value);
                return this;
            }

            public Builder setInitRequest(InitRequest.Builder builderForValue) {
                copyOnWrite();
                ((SettingsService) this.instance).setInitRequest(builderForValue.build());
                return this;
            }

            public Builder mergeInitRequest(InitRequest value) {
                copyOnWrite();
                ((SettingsService) this.instance).mergeInitRequest(value);
                return this;
            }

            public Builder clearInitRequest() {
                copyOnWrite();
                ((SettingsService) this.instance).clearInitRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public boolean hasInitResponse() {
                return ((SettingsService) this.instance).hasInitResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SettingsServiceOrBuilder
            public InitResponse getInitResponse() {
                return ((SettingsService) this.instance).getInitResponse();
            }

            public Builder setInitResponse(InitResponse value) {
                copyOnWrite();
                ((SettingsService) this.instance).setInitResponse(value);
                return this;
            }

            public Builder setInitResponse(InitResponse.Builder builderForValue) {
                copyOnWrite();
                ((SettingsService) this.instance).setInitResponse(builderForValue.build());
                return this;
            }

            public Builder mergeInitResponse(InitResponse value) {
                copyOnWrite();
                ((SettingsService) this.instance).mergeInitResponse(value);
                return this;
            }

            public Builder clearInitResponse() {
                copyOnWrite();
                ((SettingsService) this.instance).clearInitResponse();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new SettingsService();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "definitionRequest_", "definitionResponse_", "stateRequest_", "stateResponse_", "changeRequest_", "changeResponse_", "initRequest_", "initResponse_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\b\u0000\u0001\u0001\t\b\u0000\u0000\u0001\u0001ဉ\u0000\u0002ဉ\u0001\u0003ဉ\u0002\u0004ဉ\u0003\u0005ᐉ\u0004\u0006ဉ\u0005\bဉ\u0006\tဉ\u0007", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<SettingsService> parser = PARSER;
                    if (parser == null) {
                        synchronized (SettingsService.class) {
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
            SettingsService defaultInstance = new SettingsService();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(SettingsService.class, defaultInstance);
        }

        public static SettingsService getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<SettingsService> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ScreenDefinitionRequest extends GeneratedMessageLite<ScreenDefinitionRequest, Builder> implements ScreenDefinitionRequestOrBuilder {
        private static final ScreenDefinitionRequest DEFAULT_INSTANCE;
        public static final int LANGUAGE_FIELD_NUMBER = 3;
        private static volatile Parser<ScreenDefinitionRequest> PARSER = null;
        public static final int SCREENID_FIELD_NUMBER = 1;
        public static final int UNK2_FIELD_NUMBER = 2;
        private int bitField0_;
        private String language_ = "";
        private int screenId_;
        private int unk2_;

        private ScreenDefinitionRequest() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
        public boolean hasScreenId() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
        public int getScreenId() {
            return this.screenId_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setScreenId(int value) {
            this.bitField0_ |= 1;
            this.screenId_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearScreenId() {
            this.bitField0_ &= -2;
            this.screenId_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
        public boolean hasUnk2() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
        public int getUnk2() {
            return this.unk2_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk2(int value) {
            this.bitField0_ |= 2;
            this.unk2_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk2() {
            this.bitField0_ &= -3;
            this.unk2_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
        public boolean hasLanguage() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
        public String getLanguage() {
            return this.language_;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
        public ByteString getLanguageBytes() {
            return ByteString.copyFromUtf8(this.language_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLanguage(String value) {
            value.getClass();
            this.bitField0_ |= 4;
            this.language_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearLanguage() {
            this.bitField0_ &= -5;
            this.language_ = getDefaultInstance().getLanguage();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLanguageBytes(ByteString value) {
            this.language_ = value.toStringUtf8();
            this.bitField0_ |= 4;
        }

        public static ScreenDefinitionRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ScreenDefinitionRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenDefinitionRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenDefinitionRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenDefinitionRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ScreenDefinitionRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenDefinitionRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenDefinitionRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenDefinitionRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ScreenDefinitionRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenDefinitionRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenDefinitionRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenDefinitionRequest parseFrom(InputStream input) throws IOException {
            return (ScreenDefinitionRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenDefinitionRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenDefinitionRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenDefinitionRequest parseDelimitedFrom(InputStream input) throws IOException {
            return (ScreenDefinitionRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenDefinitionRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenDefinitionRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenDefinitionRequest parseFrom(CodedInputStream input) throws IOException {
            return (ScreenDefinitionRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenDefinitionRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenDefinitionRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ScreenDefinitionRequest prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ScreenDefinitionRequest, Builder> implements ScreenDefinitionRequestOrBuilder {
            private Builder() {
                super(ScreenDefinitionRequest.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
            public boolean hasScreenId() {
                return ((ScreenDefinitionRequest) this.instance).hasScreenId();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
            public int getScreenId() {
                return ((ScreenDefinitionRequest) this.instance).getScreenId();
            }

            public Builder setScreenId(int value) {
                copyOnWrite();
                ((ScreenDefinitionRequest) this.instance).setScreenId(value);
                return this;
            }

            public Builder clearScreenId() {
                copyOnWrite();
                ((ScreenDefinitionRequest) this.instance).clearScreenId();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
            public boolean hasUnk2() {
                return ((ScreenDefinitionRequest) this.instance).hasUnk2();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
            public int getUnk2() {
                return ((ScreenDefinitionRequest) this.instance).getUnk2();
            }

            public Builder setUnk2(int value) {
                copyOnWrite();
                ((ScreenDefinitionRequest) this.instance).setUnk2(value);
                return this;
            }

            public Builder clearUnk2() {
                copyOnWrite();
                ((ScreenDefinitionRequest) this.instance).clearUnk2();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
            public boolean hasLanguage() {
                return ((ScreenDefinitionRequest) this.instance).hasLanguage();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
            public String getLanguage() {
                return ((ScreenDefinitionRequest) this.instance).getLanguage();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionRequestOrBuilder
            public ByteString getLanguageBytes() {
                return ((ScreenDefinitionRequest) this.instance).getLanguageBytes();
            }

            public Builder setLanguage(String value) {
                copyOnWrite();
                ((ScreenDefinitionRequest) this.instance).setLanguage(value);
                return this;
            }

            public Builder clearLanguage() {
                copyOnWrite();
                ((ScreenDefinitionRequest) this.instance).clearLanguage();
                return this;
            }

            public Builder setLanguageBytes(ByteString value) {
                copyOnWrite();
                ((ScreenDefinitionRequest) this.instance).setLanguageBytes(value);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ScreenDefinitionRequest();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "screenId_", "unk2_", "language_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0003\u0000\u0001\u0001\u0003\u0003\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဋ\u0001\u0003ဈ\u0002", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ScreenDefinitionRequest> parser = PARSER;
                    if (parser == null) {
                        synchronized (ScreenDefinitionRequest.class) {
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
            ScreenDefinitionRequest defaultInstance = new ScreenDefinitionRequest();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ScreenDefinitionRequest.class, defaultInstance);
        }

        public static ScreenDefinitionRequest getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ScreenDefinitionRequest> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ScreenDefinitionResponse extends GeneratedMessageLite<ScreenDefinitionResponse, Builder> implements ScreenDefinitionResponseOrBuilder {
        private static final ScreenDefinitionResponse DEFAULT_INSTANCE;
        public static final int DEFINITION_FIELD_NUMBER = 2;
        private static volatile Parser<ScreenDefinitionResponse> PARSER = null;
        public static final int UNK1_FIELD_NUMBER = 1;
        private int bitField0_;
        private ScreenDefinition definition_;
        private int unk1_;

        private ScreenDefinitionResponse() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionResponseOrBuilder
        public boolean hasUnk1() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionResponseOrBuilder
        public int getUnk1() {
            return this.unk1_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk1(int value) {
            this.bitField0_ |= 1;
            this.unk1_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk1() {
            this.bitField0_ &= -2;
            this.unk1_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionResponseOrBuilder
        public boolean hasDefinition() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionResponseOrBuilder
        public ScreenDefinition getDefinition() {
            return this.definition_ == null ? ScreenDefinition.getDefaultInstance() : this.definition_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setDefinition(ScreenDefinition value) {
            value.getClass();
            this.definition_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeDefinition(ScreenDefinition value) {
            value.getClass();
            if (this.definition_ != null && this.definition_ != ScreenDefinition.getDefaultInstance()) {
                this.definition_ = ScreenDefinition.newBuilder(this.definition_).mergeFrom((ScreenDefinition.Builder) value).buildPartial();
            } else {
                this.definition_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearDefinition() {
            this.definition_ = null;
            this.bitField0_ &= -3;
        }

        public static ScreenDefinitionResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ScreenDefinitionResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenDefinitionResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenDefinitionResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenDefinitionResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ScreenDefinitionResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenDefinitionResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenDefinitionResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenDefinitionResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ScreenDefinitionResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenDefinitionResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenDefinitionResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenDefinitionResponse parseFrom(InputStream input) throws IOException {
            return (ScreenDefinitionResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenDefinitionResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenDefinitionResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenDefinitionResponse parseDelimitedFrom(InputStream input) throws IOException {
            return (ScreenDefinitionResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenDefinitionResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenDefinitionResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenDefinitionResponse parseFrom(CodedInputStream input) throws IOException {
            return (ScreenDefinitionResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenDefinitionResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenDefinitionResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ScreenDefinitionResponse prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ScreenDefinitionResponse, Builder> implements ScreenDefinitionResponseOrBuilder {
            private Builder() {
                super(ScreenDefinitionResponse.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionResponseOrBuilder
            public boolean hasUnk1() {
                return ((ScreenDefinitionResponse) this.instance).hasUnk1();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionResponseOrBuilder
            public int getUnk1() {
                return ((ScreenDefinitionResponse) this.instance).getUnk1();
            }

            public Builder setUnk1(int value) {
                copyOnWrite();
                ((ScreenDefinitionResponse) this.instance).setUnk1(value);
                return this;
            }

            public Builder clearUnk1() {
                copyOnWrite();
                ((ScreenDefinitionResponse) this.instance).clearUnk1();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionResponseOrBuilder
            public boolean hasDefinition() {
                return ((ScreenDefinitionResponse) this.instance).hasDefinition();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionResponseOrBuilder
            public ScreenDefinition getDefinition() {
                return ((ScreenDefinitionResponse) this.instance).getDefinition();
            }

            public Builder setDefinition(ScreenDefinition value) {
                copyOnWrite();
                ((ScreenDefinitionResponse) this.instance).setDefinition(value);
                return this;
            }

            public Builder setDefinition(ScreenDefinition.Builder builderForValue) {
                copyOnWrite();
                ((ScreenDefinitionResponse) this.instance).setDefinition(builderForValue.build());
                return this;
            }

            public Builder mergeDefinition(ScreenDefinition value) {
                copyOnWrite();
                ((ScreenDefinitionResponse) this.instance).mergeDefinition(value);
                return this;
            }

            public Builder clearDefinition() {
                copyOnWrite();
                ((ScreenDefinitionResponse) this.instance).clearDefinition();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ScreenDefinitionResponse();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "unk1_", "definition_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဉ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ScreenDefinitionResponse> parser = PARSER;
                    if (parser == null) {
                        synchronized (ScreenDefinitionResponse.class) {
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
            ScreenDefinitionResponse defaultInstance = new ScreenDefinitionResponse();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ScreenDefinitionResponse.class, defaultInstance);
        }

        public static ScreenDefinitionResponse getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ScreenDefinitionResponse> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ScreenDefinition extends GeneratedMessageLite<ScreenDefinition, Builder> implements ScreenDefinitionOrBuilder {
        private static final ScreenDefinition DEFAULT_INSTANCE;
        public static final int ENTRY_FIELD_NUMBER = 5;
        private static volatile Parser<ScreenDefinition> PARSER = null;
        public static final int SCREENID_FIELD_NUMBER = 1;
        public static final int TITLE_FIELD_NUMBER = 4;
        public static final int UNK2_FIELD_NUMBER = 2;
        public static final int UNK3_FIELD_NUMBER = 3;
        private int bitField0_;
        private Internal.ProtobufList<ScreenEntry> entry_ = emptyProtobufList();
        private int screenId_;
        private Label title_;
        private int unk2_;
        private int unk3_;

        private ScreenDefinition() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
        public boolean hasScreenId() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
        public int getScreenId() {
            return this.screenId_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setScreenId(int value) {
            this.bitField0_ |= 1;
            this.screenId_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearScreenId() {
            this.bitField0_ &= -2;
            this.screenId_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
        public boolean hasUnk2() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
        public int getUnk2() {
            return this.unk2_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk2(int value) {
            this.bitField0_ |= 2;
            this.unk2_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk2() {
            this.bitField0_ &= -3;
            this.unk2_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
        public boolean hasUnk3() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
        public int getUnk3() {
            return this.unk3_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk3(int value) {
            this.bitField0_ |= 4;
            this.unk3_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk3() {
            this.bitField0_ &= -5;
            this.unk3_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
        public boolean hasTitle() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
        public Label getTitle() {
            return this.title_ == null ? Label.getDefaultInstance() : this.title_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTitle(Label value) {
            value.getClass();
            this.title_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeTitle(Label value) {
            value.getClass();
            if (this.title_ != null && this.title_ != Label.getDefaultInstance()) {
                this.title_ = Label.newBuilder(this.title_).mergeFrom((Label.Builder) value).buildPartial();
            } else {
                this.title_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTitle() {
            this.title_ = null;
            this.bitField0_ &= -9;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
        public List<ScreenEntry> getEntryList() {
            return this.entry_;
        }

        public List<? extends ScreenEntryOrBuilder> getEntryOrBuilderList() {
            return this.entry_;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
        public int getEntryCount() {
            return this.entry_.size();
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
        public ScreenEntry getEntry(int index) {
            return this.entry_.get(index);
        }

        public ScreenEntryOrBuilder getEntryOrBuilder(int index) {
            return this.entry_.get(index);
        }

        private void ensureEntryIsMutable() {
            Internal.ProtobufList<ScreenEntry> tmp = this.entry_;
            if (!tmp.isModifiable()) {
                this.entry_ = GeneratedMessageLite.mutableCopy(tmp);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setEntry(int index, ScreenEntry value) {
            value.getClass();
            ensureEntryIsMutable();
            this.entry_.set(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addEntry(ScreenEntry value) {
            value.getClass();
            ensureEntryIsMutable();
            this.entry_.add(value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addEntry(int index, ScreenEntry value) {
            value.getClass();
            ensureEntryIsMutable();
            this.entry_.add(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addAllEntry(Iterable<? extends ScreenEntry> values) {
            ensureEntryIsMutable();
            AbstractMessageLite.addAll(values, this.entry_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearEntry() {
            this.entry_ = emptyProtobufList();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void removeEntry(int index) {
            ensureEntryIsMutable();
            this.entry_.remove(index);
        }

        public static ScreenDefinition parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ScreenDefinition) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenDefinition parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenDefinition) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenDefinition parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ScreenDefinition) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenDefinition parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenDefinition) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenDefinition parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ScreenDefinition) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenDefinition parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenDefinition) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenDefinition parseFrom(InputStream input) throws IOException {
            return (ScreenDefinition) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenDefinition parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenDefinition) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenDefinition parseDelimitedFrom(InputStream input) throws IOException {
            return (ScreenDefinition) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenDefinition parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenDefinition) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenDefinition parseFrom(CodedInputStream input) throws IOException {
            return (ScreenDefinition) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenDefinition parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenDefinition) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ScreenDefinition prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ScreenDefinition, Builder> implements ScreenDefinitionOrBuilder {
            private Builder() {
                super(ScreenDefinition.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
            public boolean hasScreenId() {
                return ((ScreenDefinition) this.instance).hasScreenId();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
            public int getScreenId() {
                return ((ScreenDefinition) this.instance).getScreenId();
            }

            public Builder setScreenId(int value) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).setScreenId(value);
                return this;
            }

            public Builder clearScreenId() {
                copyOnWrite();
                ((ScreenDefinition) this.instance).clearScreenId();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
            public boolean hasUnk2() {
                return ((ScreenDefinition) this.instance).hasUnk2();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
            public int getUnk2() {
                return ((ScreenDefinition) this.instance).getUnk2();
            }

            public Builder setUnk2(int value) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).setUnk2(value);
                return this;
            }

            public Builder clearUnk2() {
                copyOnWrite();
                ((ScreenDefinition) this.instance).clearUnk2();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
            public boolean hasUnk3() {
                return ((ScreenDefinition) this.instance).hasUnk3();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
            public int getUnk3() {
                return ((ScreenDefinition) this.instance).getUnk3();
            }

            public Builder setUnk3(int value) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).setUnk3(value);
                return this;
            }

            public Builder clearUnk3() {
                copyOnWrite();
                ((ScreenDefinition) this.instance).clearUnk3();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
            public boolean hasTitle() {
                return ((ScreenDefinition) this.instance).hasTitle();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
            public Label getTitle() {
                return ((ScreenDefinition) this.instance).getTitle();
            }

            public Builder setTitle(Label value) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).setTitle(value);
                return this;
            }

            public Builder setTitle(Label.Builder builderForValue) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).setTitle(builderForValue.build());
                return this;
            }

            public Builder mergeTitle(Label value) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).mergeTitle(value);
                return this;
            }

            public Builder clearTitle() {
                copyOnWrite();
                ((ScreenDefinition) this.instance).clearTitle();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
            public List<ScreenEntry> getEntryList() {
                return DesugarCollections.unmodifiableList(((ScreenDefinition) this.instance).getEntryList());
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
            public int getEntryCount() {
                return ((ScreenDefinition) this.instance).getEntryCount();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenDefinitionOrBuilder
            public ScreenEntry getEntry(int index) {
                return ((ScreenDefinition) this.instance).getEntry(index);
            }

            public Builder setEntry(int index, ScreenEntry value) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).setEntry(index, value);
                return this;
            }

            public Builder setEntry(int index, ScreenEntry.Builder builderForValue) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).setEntry(index, builderForValue.build());
                return this;
            }

            public Builder addEntry(ScreenEntry value) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).addEntry(value);
                return this;
            }

            public Builder addEntry(int index, ScreenEntry value) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).addEntry(index, value);
                return this;
            }

            public Builder addEntry(ScreenEntry.Builder builderForValue) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).addEntry(builderForValue.build());
                return this;
            }

            public Builder addEntry(int index, ScreenEntry.Builder builderForValue) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).addEntry(index, builderForValue.build());
                return this;
            }

            public Builder addAllEntry(Iterable<? extends ScreenEntry> values) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).addAllEntry(values);
                return this;
            }

            public Builder clearEntry() {
                copyOnWrite();
                ((ScreenDefinition) this.instance).clearEntry();
                return this;
            }

            public Builder removeEntry(int index) {
                copyOnWrite();
                ((ScreenDefinition) this.instance).removeEntry(index);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ScreenDefinition();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "screenId_", "unk2_", "unk3_", "title_", "entry_", ScreenEntry.class};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0005\u0000\u0001\u0001\u0005\u0005\u0000\u0001\u0000\u0001ဋ\u0000\u0002ဋ\u0001\u0003ဋ\u0002\u0004ဉ\u0003\u0005\u001b", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ScreenDefinition> parser = PARSER;
                    if (parser == null) {
                        synchronized (ScreenDefinition.class) {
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
            ScreenDefinition defaultInstance = new ScreenDefinition();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ScreenDefinition.class, defaultInstance);
        }

        public static ScreenDefinition getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ScreenDefinition> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class Label extends GeneratedMessageLite<Label, Builder> implements LabelOrBuilder {
        private static final Label DEFAULT_INSTANCE;
        public static final int ID_FIELD_NUMBER = 1;
        private static volatile Parser<Label> PARSER = null;
        public static final int TEXT_FIELD_NUMBER = 2;
        private int bitField0_;
        private String id_ = "";
        private String text_ = "";

        private Label() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
        public boolean hasId() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
        public String getId() {
            return this.id_;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
        public ByteString getIdBytes() {
            return ByteString.copyFromUtf8(this.id_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setId(String value) {
            value.getClass();
            this.bitField0_ |= 1;
            this.id_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearId() {
            this.bitField0_ &= -2;
            this.id_ = getDefaultInstance().getId();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setIdBytes(ByteString value) {
            this.id_ = value.toStringUtf8();
            this.bitField0_ |= 1;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
        public boolean hasText() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
        public String getText() {
            return this.text_;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
        public ByteString getTextBytes() {
            return ByteString.copyFromUtf8(this.text_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setText(String value) {
            value.getClass();
            this.bitField0_ |= 2;
            this.text_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearText() {
            this.bitField0_ &= -3;
            this.text_ = getDefaultInstance().getText();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTextBytes(ByteString value) {
            this.text_ = value.toStringUtf8();
            this.bitField0_ |= 2;
        }

        public static Label parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Label) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Label parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Label) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Label parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Label) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Label parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Label) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Label parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Label) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Label parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Label) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Label parseFrom(InputStream input) throws IOException {
            return (Label) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Label parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Label) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Label parseDelimitedFrom(InputStream input) throws IOException {
            return (Label) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Label parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Label) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Label parseFrom(CodedInputStream input) throws IOException {
            return (Label) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Label parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Label) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Label prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Label, Builder> implements LabelOrBuilder {
            private Builder() {
                super(Label.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
            public boolean hasId() {
                return ((Label) this.instance).hasId();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
            public String getId() {
                return ((Label) this.instance).getId();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
            public ByteString getIdBytes() {
                return ((Label) this.instance).getIdBytes();
            }

            public Builder setId(String value) {
                copyOnWrite();
                ((Label) this.instance).setId(value);
                return this;
            }

            public Builder clearId() {
                copyOnWrite();
                ((Label) this.instance).clearId();
                return this;
            }

            public Builder setIdBytes(ByteString value) {
                copyOnWrite();
                ((Label) this.instance).setIdBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
            public boolean hasText() {
                return ((Label) this.instance).hasText();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
            public String getText() {
                return ((Label) this.instance).getText();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.LabelOrBuilder
            public ByteString getTextBytes() {
                return ((Label) this.instance).getTextBytes();
            }

            public Builder setText(String value) {
                copyOnWrite();
                ((Label) this.instance).setText(value);
                return this;
            }

            public Builder clearText() {
                copyOnWrite();
                ((Label) this.instance).clearText();
                return this;
            }

            public Builder setTextBytes(ByteString value) {
                copyOnWrite();
                ((Label) this.instance).setTextBytes(value);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Label();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "id_", "text_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဈ\u0000\u0002ဈ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Label> parser = PARSER;
                    if (parser == null) {
                        synchronized (Label.class) {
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
            Label defaultInstance = new Label();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Label.class, defaultInstance);
        }

        public static Label getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Label> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ScreenEntry extends GeneratedMessageLite<ScreenEntry, Builder> implements ScreenEntryOrBuilder {
        private static final ScreenEntry DEFAULT_INSTANCE;
        public static final int ICON_FIELD_NUMBER = 5;
        public static final int ID_FIELD_NUMBER = 1;
        private static volatile Parser<ScreenEntry> PARSER = null;
        public static final int SORTOPTIONS_FIELD_NUMBER = 12;
        public static final int TARGET_FIELD_NUMBER = 9;
        public static final int TEXTOPTION_FIELD_NUMBER = 13;
        public static final int TITLE_FIELD_NUMBER = 3;
        public static final int TYPE_FIELD_NUMBER = 2;
        private int bitField0_;
        private int icon_;
        private int id_;
        private SortOptions sortOptions_;
        private Target target_;
        private TextOption textOption_;
        private Label title_;
        private int type_;

        private ScreenEntry() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public boolean hasId() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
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

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public boolean hasType() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public int getType() {
            return this.type_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setType(int value) {
            this.bitField0_ |= 2;
            this.type_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearType() {
            this.bitField0_ &= -3;
            this.type_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public boolean hasTitle() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public Label getTitle() {
            return this.title_ == null ? Label.getDefaultInstance() : this.title_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTitle(Label value) {
            value.getClass();
            this.title_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeTitle(Label value) {
            value.getClass();
            if (this.title_ != null && this.title_ != Label.getDefaultInstance()) {
                this.title_ = Label.newBuilder(this.title_).mergeFrom((Label.Builder) value).buildPartial();
            } else {
                this.title_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTitle() {
            this.title_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public boolean hasIcon() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public int getIcon() {
            return this.icon_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setIcon(int value) {
            this.bitField0_ |= 8;
            this.icon_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearIcon() {
            this.bitField0_ &= -9;
            this.icon_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public boolean hasTarget() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public Target getTarget() {
            return this.target_ == null ? Target.getDefaultInstance() : this.target_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTarget(Target value) {
            value.getClass();
            this.target_ = value;
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeTarget(Target value) {
            value.getClass();
            if (this.target_ != null && this.target_ != Target.getDefaultInstance()) {
                this.target_ = Target.newBuilder(this.target_).mergeFrom((Target.Builder) value).buildPartial();
            } else {
                this.target_ = value;
            }
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTarget() {
            this.target_ = null;
            this.bitField0_ &= -17;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public boolean hasSortOptions() {
            return (this.bitField0_ & 32) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public SortOptions getSortOptions() {
            return this.sortOptions_ == null ? SortOptions.getDefaultInstance() : this.sortOptions_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSortOptions(SortOptions value) {
            value.getClass();
            this.sortOptions_ = value;
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSortOptions(SortOptions value) {
            value.getClass();
            if (this.sortOptions_ != null && this.sortOptions_ != SortOptions.getDefaultInstance()) {
                this.sortOptions_ = SortOptions.newBuilder(this.sortOptions_).mergeFrom((SortOptions.Builder) value).buildPartial();
            } else {
                this.sortOptions_ = value;
            }
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSortOptions() {
            this.sortOptions_ = null;
            this.bitField0_ &= -33;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public boolean hasTextOption() {
            return (this.bitField0_ & 64) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
        public TextOption getTextOption() {
            return this.textOption_ == null ? TextOption.getDefaultInstance() : this.textOption_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTextOption(TextOption value) {
            value.getClass();
            this.textOption_ = value;
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeTextOption(TextOption value) {
            value.getClass();
            if (this.textOption_ != null && this.textOption_ != TextOption.getDefaultInstance()) {
                this.textOption_ = TextOption.newBuilder(this.textOption_).mergeFrom((TextOption.Builder) value).buildPartial();
            } else {
                this.textOption_ = value;
            }
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTextOption() {
            this.textOption_ = null;
            this.bitField0_ &= -65;
        }

        public static ScreenEntry parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ScreenEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenEntry parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenEntry parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ScreenEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenEntry parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenEntry parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ScreenEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenEntry parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenEntry parseFrom(InputStream input) throws IOException {
            return (ScreenEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenEntry parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenEntry parseDelimitedFrom(InputStream input) throws IOException {
            return (ScreenEntry) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenEntry parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenEntry) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenEntry parseFrom(CodedInputStream input) throws IOException {
            return (ScreenEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenEntry parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ScreenEntry prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ScreenEntry, Builder> implements ScreenEntryOrBuilder {
            private Builder() {
                super(ScreenEntry.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public boolean hasId() {
                return ((ScreenEntry) this.instance).hasId();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public int getId() {
                return ((ScreenEntry) this.instance).getId();
            }

            public Builder setId(int value) {
                copyOnWrite();
                ((ScreenEntry) this.instance).setId(value);
                return this;
            }

            public Builder clearId() {
                copyOnWrite();
                ((ScreenEntry) this.instance).clearId();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public boolean hasType() {
                return ((ScreenEntry) this.instance).hasType();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public int getType() {
                return ((ScreenEntry) this.instance).getType();
            }

            public Builder setType(int value) {
                copyOnWrite();
                ((ScreenEntry) this.instance).setType(value);
                return this;
            }

            public Builder clearType() {
                copyOnWrite();
                ((ScreenEntry) this.instance).clearType();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public boolean hasTitle() {
                return ((ScreenEntry) this.instance).hasTitle();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public Label getTitle() {
                return ((ScreenEntry) this.instance).getTitle();
            }

            public Builder setTitle(Label value) {
                copyOnWrite();
                ((ScreenEntry) this.instance).setTitle(value);
                return this;
            }

            public Builder setTitle(Label.Builder builderForValue) {
                copyOnWrite();
                ((ScreenEntry) this.instance).setTitle(builderForValue.build());
                return this;
            }

            public Builder mergeTitle(Label value) {
                copyOnWrite();
                ((ScreenEntry) this.instance).mergeTitle(value);
                return this;
            }

            public Builder clearTitle() {
                copyOnWrite();
                ((ScreenEntry) this.instance).clearTitle();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public boolean hasIcon() {
                return ((ScreenEntry) this.instance).hasIcon();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public int getIcon() {
                return ((ScreenEntry) this.instance).getIcon();
            }

            public Builder setIcon(int value) {
                copyOnWrite();
                ((ScreenEntry) this.instance).setIcon(value);
                return this;
            }

            public Builder clearIcon() {
                copyOnWrite();
                ((ScreenEntry) this.instance).clearIcon();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public boolean hasTarget() {
                return ((ScreenEntry) this.instance).hasTarget();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public Target getTarget() {
                return ((ScreenEntry) this.instance).getTarget();
            }

            public Builder setTarget(Target value) {
                copyOnWrite();
                ((ScreenEntry) this.instance).setTarget(value);
                return this;
            }

            public Builder setTarget(Target.Builder builderForValue) {
                copyOnWrite();
                ((ScreenEntry) this.instance).setTarget(builderForValue.build());
                return this;
            }

            public Builder mergeTarget(Target value) {
                copyOnWrite();
                ((ScreenEntry) this.instance).mergeTarget(value);
                return this;
            }

            public Builder clearTarget() {
                copyOnWrite();
                ((ScreenEntry) this.instance).clearTarget();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public boolean hasSortOptions() {
                return ((ScreenEntry) this.instance).hasSortOptions();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public SortOptions getSortOptions() {
                return ((ScreenEntry) this.instance).getSortOptions();
            }

            public Builder setSortOptions(SortOptions value) {
                copyOnWrite();
                ((ScreenEntry) this.instance).setSortOptions(value);
                return this;
            }

            public Builder setSortOptions(SortOptions.Builder builderForValue) {
                copyOnWrite();
                ((ScreenEntry) this.instance).setSortOptions(builderForValue.build());
                return this;
            }

            public Builder mergeSortOptions(SortOptions value) {
                copyOnWrite();
                ((ScreenEntry) this.instance).mergeSortOptions(value);
                return this;
            }

            public Builder clearSortOptions() {
                copyOnWrite();
                ((ScreenEntry) this.instance).clearSortOptions();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public boolean hasTextOption() {
                return ((ScreenEntry) this.instance).hasTextOption();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenEntryOrBuilder
            public TextOption getTextOption() {
                return ((ScreenEntry) this.instance).getTextOption();
            }

            public Builder setTextOption(TextOption value) {
                copyOnWrite();
                ((ScreenEntry) this.instance).setTextOption(value);
                return this;
            }

            public Builder setTextOption(TextOption.Builder builderForValue) {
                copyOnWrite();
                ((ScreenEntry) this.instance).setTextOption(builderForValue.build());
                return this;
            }

            public Builder mergeTextOption(TextOption value) {
                copyOnWrite();
                ((ScreenEntry) this.instance).mergeTextOption(value);
                return this;
            }

            public Builder clearTextOption() {
                copyOnWrite();
                ((ScreenEntry) this.instance).clearTextOption();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ScreenEntry();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "id_", "type_", "title_", "icon_", "target_", "sortOptions_", "textOption_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0007\u0000\u0001\u0001\r\u0007\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဋ\u0001\u0003ဉ\u0002\u0005ဋ\u0003\tဉ\u0004\fဉ\u0005\rဉ\u0006", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ScreenEntry> parser = PARSER;
                    if (parser == null) {
                        synchronized (ScreenEntry.class) {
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
            ScreenEntry defaultInstance = new ScreenEntry();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ScreenEntry.class, defaultInstance);
        }

        public static ScreenEntry getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ScreenEntry> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class SortOptions extends GeneratedMessageLite<SortOptions, Builder> implements SortOptionsOrBuilder {
        private static final SortOptions DEFAULT_INSTANCE;
        public static final int ENTRIES_FIELD_NUMBER = 5;
        private static volatile Parser<SortOptions> PARSER = null;
        public static final int UNK3_FIELD_NUMBER = 3;
        private int bitField0_;
        private Internal.ProtobufList<SortEntry> entries_ = emptyProtobufList();
        private int unk3_;

        private SortOptions() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortOptionsOrBuilder
        public boolean hasUnk3() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortOptionsOrBuilder
        public int getUnk3() {
            return this.unk3_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk3(int value) {
            this.bitField0_ |= 1;
            this.unk3_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk3() {
            this.bitField0_ &= -2;
            this.unk3_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortOptionsOrBuilder
        public List<SortEntry> getEntriesList() {
            return this.entries_;
        }

        public List<? extends SortEntryOrBuilder> getEntriesOrBuilderList() {
            return this.entries_;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortOptionsOrBuilder
        public int getEntriesCount() {
            return this.entries_.size();
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortOptionsOrBuilder
        public SortEntry getEntries(int index) {
            return this.entries_.get(index);
        }

        public SortEntryOrBuilder getEntriesOrBuilder(int index) {
            return this.entries_.get(index);
        }

        private void ensureEntriesIsMutable() {
            Internal.ProtobufList<SortEntry> tmp = this.entries_;
            if (!tmp.isModifiable()) {
                this.entries_ = GeneratedMessageLite.mutableCopy(tmp);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setEntries(int index, SortEntry value) {
            value.getClass();
            ensureEntriesIsMutable();
            this.entries_.set(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addEntries(SortEntry value) {
            value.getClass();
            ensureEntriesIsMutable();
            this.entries_.add(value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addEntries(int index, SortEntry value) {
            value.getClass();
            ensureEntriesIsMutable();
            this.entries_.add(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addAllEntries(Iterable<? extends SortEntry> values) {
            ensureEntriesIsMutable();
            AbstractMessageLite.addAll(values, this.entries_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearEntries() {
            this.entries_ = emptyProtobufList();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void removeEntries(int index) {
            ensureEntriesIsMutable();
            this.entries_.remove(index);
        }

        public static SortOptions parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (SortOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SortOptions parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SortOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SortOptions parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (SortOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SortOptions parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SortOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SortOptions parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (SortOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SortOptions parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SortOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SortOptions parseFrom(InputStream input) throws IOException {
            return (SortOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SortOptions parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SortOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SortOptions parseDelimitedFrom(InputStream input) throws IOException {
            return (SortOptions) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static SortOptions parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SortOptions) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SortOptions parseFrom(CodedInputStream input) throws IOException {
            return (SortOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SortOptions parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SortOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(SortOptions prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<SortOptions, Builder> implements SortOptionsOrBuilder {
            private Builder() {
                super(SortOptions.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortOptionsOrBuilder
            public boolean hasUnk3() {
                return ((SortOptions) this.instance).hasUnk3();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortOptionsOrBuilder
            public int getUnk3() {
                return ((SortOptions) this.instance).getUnk3();
            }

            public Builder setUnk3(int value) {
                copyOnWrite();
                ((SortOptions) this.instance).setUnk3(value);
                return this;
            }

            public Builder clearUnk3() {
                copyOnWrite();
                ((SortOptions) this.instance).clearUnk3();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortOptionsOrBuilder
            public List<SortEntry> getEntriesList() {
                return DesugarCollections.unmodifiableList(((SortOptions) this.instance).getEntriesList());
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortOptionsOrBuilder
            public int getEntriesCount() {
                return ((SortOptions) this.instance).getEntriesCount();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortOptionsOrBuilder
            public SortEntry getEntries(int index) {
                return ((SortOptions) this.instance).getEntries(index);
            }

            public Builder setEntries(int index, SortEntry value) {
                copyOnWrite();
                ((SortOptions) this.instance).setEntries(index, value);
                return this;
            }

            public Builder setEntries(int index, SortEntry.Builder builderForValue) {
                copyOnWrite();
                ((SortOptions) this.instance).setEntries(index, builderForValue.build());
                return this;
            }

            public Builder addEntries(SortEntry value) {
                copyOnWrite();
                ((SortOptions) this.instance).addEntries(value);
                return this;
            }

            public Builder addEntries(int index, SortEntry value) {
                copyOnWrite();
                ((SortOptions) this.instance).addEntries(index, value);
                return this;
            }

            public Builder addEntries(SortEntry.Builder builderForValue) {
                copyOnWrite();
                ((SortOptions) this.instance).addEntries(builderForValue.build());
                return this;
            }

            public Builder addEntries(int index, SortEntry.Builder builderForValue) {
                copyOnWrite();
                ((SortOptions) this.instance).addEntries(index, builderForValue.build());
                return this;
            }

            public Builder addAllEntries(Iterable<? extends SortEntry> values) {
                copyOnWrite();
                ((SortOptions) this.instance).addAllEntries(values);
                return this;
            }

            public Builder clearEntries() {
                copyOnWrite();
                ((SortOptions) this.instance).clearEntries();
                return this;
            }

            public Builder removeEntries(int index) {
                copyOnWrite();
                ((SortOptions) this.instance).removeEntries(index);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new SortOptions();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "unk3_", "entries_", SortEntry.class};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0003\u0005\u0002\u0000\u0001\u0000\u0003ဋ\u0000\u0005\u001b", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<SortOptions> parser = PARSER;
                    if (parser == null) {
                        synchronized (SortOptions.class) {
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
            SortOptions defaultInstance = new SortOptions();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(SortOptions.class, defaultInstance);
        }

        public static SortOptions getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<SortOptions> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class SortEntry extends GeneratedMessageLite<SortEntry, Builder> implements SortEntryOrBuilder {
        private static final SortEntry DEFAULT_INSTANCE;
        public static final int ID_FIELD_NUMBER = 1;
        private static volatile Parser<SortEntry> PARSER = null;
        public static final int TITLE_FIELD_NUMBER = 2;
        public static final int UNK5_FIELD_NUMBER = 5;
        private int bitField0_;
        private int id_;
        private Label title_;
        private int unk5_;

        private SortEntry() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
        public boolean hasId() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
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

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
        public boolean hasTitle() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
        public Label getTitle() {
            return this.title_ == null ? Label.getDefaultInstance() : this.title_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTitle(Label value) {
            value.getClass();
            this.title_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeTitle(Label value) {
            value.getClass();
            if (this.title_ != null && this.title_ != Label.getDefaultInstance()) {
                this.title_ = Label.newBuilder(this.title_).mergeFrom((Label.Builder) value).buildPartial();
            } else {
                this.title_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTitle() {
            this.title_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
        public boolean hasUnk5() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
        public int getUnk5() {
            return this.unk5_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk5(int value) {
            this.bitField0_ |= 4;
            this.unk5_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk5() {
            this.bitField0_ &= -5;
            this.unk5_ = 0;
        }

        public static SortEntry parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (SortEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SortEntry parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SortEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SortEntry parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (SortEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SortEntry parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SortEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SortEntry parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (SortEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SortEntry parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SortEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SortEntry parseFrom(InputStream input) throws IOException {
            return (SortEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SortEntry parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SortEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SortEntry parseDelimitedFrom(InputStream input) throws IOException {
            return (SortEntry) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static SortEntry parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SortEntry) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SortEntry parseFrom(CodedInputStream input) throws IOException {
            return (SortEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SortEntry parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SortEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(SortEntry prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<SortEntry, Builder> implements SortEntryOrBuilder {
            private Builder() {
                super(SortEntry.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
            public boolean hasId() {
                return ((SortEntry) this.instance).hasId();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
            public int getId() {
                return ((SortEntry) this.instance).getId();
            }

            public Builder setId(int value) {
                copyOnWrite();
                ((SortEntry) this.instance).setId(value);
                return this;
            }

            public Builder clearId() {
                copyOnWrite();
                ((SortEntry) this.instance).clearId();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
            public boolean hasTitle() {
                return ((SortEntry) this.instance).hasTitle();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
            public Label getTitle() {
                return ((SortEntry) this.instance).getTitle();
            }

            public Builder setTitle(Label value) {
                copyOnWrite();
                ((SortEntry) this.instance).setTitle(value);
                return this;
            }

            public Builder setTitle(Label.Builder builderForValue) {
                copyOnWrite();
                ((SortEntry) this.instance).setTitle(builderForValue.build());
                return this;
            }

            public Builder mergeTitle(Label value) {
                copyOnWrite();
                ((SortEntry) this.instance).mergeTitle(value);
                return this;
            }

            public Builder clearTitle() {
                copyOnWrite();
                ((SortEntry) this.instance).clearTitle();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
            public boolean hasUnk5() {
                return ((SortEntry) this.instance).hasUnk5();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SortEntryOrBuilder
            public int getUnk5() {
                return ((SortEntry) this.instance).getUnk5();
            }

            public Builder setUnk5(int value) {
                copyOnWrite();
                ((SortEntry) this.instance).setUnk5(value);
                return this;
            }

            public Builder clearUnk5() {
                copyOnWrite();
                ((SortEntry) this.instance).clearUnk5();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new SortEntry();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "id_", "title_", "unk5_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0003\u0000\u0001\u0001\u0005\u0003\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဉ\u0001\u0005ဋ\u0002", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<SortEntry> parser = PARSER;
                    if (parser == null) {
                        synchronized (SortEntry.class) {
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
            SortEntry defaultInstance = new SortEntry();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(SortEntry.class, defaultInstance);
        }

        public static SortEntry getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<SortEntry> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class TextOption extends GeneratedMessageLite<TextOption, Builder> implements TextOptionOrBuilder {
        private static final TextOption DEFAULT_INSTANCE;
        public static final int LIMITS_FIELD_NUMBER = 1;
        private static volatile Parser<TextOption> PARSER = null;
        public static final int UNK2_FIELD_NUMBER = 2;
        private int bitField0_;
        private TextLimits limits_;
        private int unk2_;

        private TextOption() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextOptionOrBuilder
        public boolean hasLimits() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextOptionOrBuilder
        public TextLimits getLimits() {
            return this.limits_ == null ? TextLimits.getDefaultInstance() : this.limits_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLimits(TextLimits value) {
            value.getClass();
            this.limits_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeLimits(TextLimits value) {
            value.getClass();
            if (this.limits_ != null && this.limits_ != TextLimits.getDefaultInstance()) {
                this.limits_ = TextLimits.newBuilder(this.limits_).mergeFrom((TextLimits.Builder) value).buildPartial();
            } else {
                this.limits_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearLimits() {
            this.limits_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextOptionOrBuilder
        public boolean hasUnk2() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextOptionOrBuilder
        public int getUnk2() {
            return this.unk2_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk2(int value) {
            this.bitField0_ |= 2;
            this.unk2_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk2() {
            this.bitField0_ &= -3;
            this.unk2_ = 0;
        }

        public static TextOption parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (TextOption) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TextOption parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TextOption) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TextOption parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (TextOption) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TextOption parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TextOption) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TextOption parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (TextOption) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TextOption parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TextOption) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TextOption parseFrom(InputStream input) throws IOException {
            return (TextOption) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TextOption parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TextOption) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TextOption parseDelimitedFrom(InputStream input) throws IOException {
            return (TextOption) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static TextOption parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TextOption) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TextOption parseFrom(CodedInputStream input) throws IOException {
            return (TextOption) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TextOption parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TextOption) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(TextOption prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<TextOption, Builder> implements TextOptionOrBuilder {
            private Builder() {
                super(TextOption.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextOptionOrBuilder
            public boolean hasLimits() {
                return ((TextOption) this.instance).hasLimits();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextOptionOrBuilder
            public TextLimits getLimits() {
                return ((TextOption) this.instance).getLimits();
            }

            public Builder setLimits(TextLimits value) {
                copyOnWrite();
                ((TextOption) this.instance).setLimits(value);
                return this;
            }

            public Builder setLimits(TextLimits.Builder builderForValue) {
                copyOnWrite();
                ((TextOption) this.instance).setLimits(builderForValue.build());
                return this;
            }

            public Builder mergeLimits(TextLimits value) {
                copyOnWrite();
                ((TextOption) this.instance).mergeLimits(value);
                return this;
            }

            public Builder clearLimits() {
                copyOnWrite();
                ((TextOption) this.instance).clearLimits();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextOptionOrBuilder
            public boolean hasUnk2() {
                return ((TextOption) this.instance).hasUnk2();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextOptionOrBuilder
            public int getUnk2() {
                return ((TextOption) this.instance).getUnk2();
            }

            public Builder setUnk2(int value) {
                copyOnWrite();
                ((TextOption) this.instance).setUnk2(value);
                return this;
            }

            public Builder clearUnk2() {
                copyOnWrite();
                ((TextOption) this.instance).clearUnk2();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new TextOption();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "limits_", "unk2_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဉ\u0000\u0002ဋ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<TextOption> parser = PARSER;
                    if (parser == null) {
                        synchronized (TextOption.class) {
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
            TextOption defaultInstance = new TextOption();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(TextOption.class, defaultInstance);
        }

        public static TextOption getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<TextOption> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class TextLimits extends GeneratedMessageLite<TextLimits, Builder> implements TextLimitsOrBuilder {
        private static final TextLimits DEFAULT_INSTANCE;
        public static final int MAXLENGTH_FIELD_NUMBER = 1;
        private static volatile Parser<TextLimits> PARSER;
        private int bitField0_;
        private int maxLength_;

        private TextLimits() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextLimitsOrBuilder
        public boolean hasMaxLength() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextLimitsOrBuilder
        public int getMaxLength() {
            return this.maxLength_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMaxLength(int value) {
            this.bitField0_ |= 1;
            this.maxLength_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMaxLength() {
            this.bitField0_ &= -2;
            this.maxLength_ = 0;
        }

        public static TextLimits parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (TextLimits) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TextLimits parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TextLimits) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TextLimits parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (TextLimits) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TextLimits parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TextLimits) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TextLimits parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (TextLimits) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TextLimits parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TextLimits) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TextLimits parseFrom(InputStream input) throws IOException {
            return (TextLimits) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TextLimits parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TextLimits) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TextLimits parseDelimitedFrom(InputStream input) throws IOException {
            return (TextLimits) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static TextLimits parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TextLimits) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TextLimits parseFrom(CodedInputStream input) throws IOException {
            return (TextLimits) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TextLimits parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TextLimits) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(TextLimits prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<TextLimits, Builder> implements TextLimitsOrBuilder {
            private Builder() {
                super(TextLimits.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextLimitsOrBuilder
            public boolean hasMaxLength() {
                return ((TextLimits) this.instance).hasMaxLength();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TextLimitsOrBuilder
            public int getMaxLength() {
                return ((TextLimits) this.instance).getMaxLength();
            }

            public Builder setMaxLength(int value) {
                copyOnWrite();
                ((TextLimits) this.instance).setMaxLength(value);
                return this;
            }

            public Builder clearMaxLength() {
                copyOnWrite();
                ((TextLimits) this.instance).clearMaxLength();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new TextLimits();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "maxLength_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001ဋ\u0000", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<TextLimits> parser = PARSER;
                    if (parser == null) {
                        synchronized (TextLimits.class) {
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
            TextLimits defaultInstance = new TextLimits();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(TextLimits.class, defaultInstance);
        }

        public static TextLimits getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<TextLimits> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class Target extends GeneratedMessageLite<Target, Builder> implements TargetOrBuilder {
        public static final int ACTIVITY_FIELD_NUMBER = 3;
        private static final Target DEFAULT_INSTANCE;
        public static final int NUMBERPICKER_FIELD_NUMBER = 8;
        public static final int OPTIONS_FIELD_NUMBER = 4;
        private static volatile Parser<Target> PARSER = null;
        public static final int SUBSCREEN_FIELD_NUMBER = 2;
        public static final int TYPE_FIELD_NUMBER = 1;
        private int activity_;
        private int bitField0_;
        private TargetNumberPicker numberPicker_;
        private TargetOptions options_;
        private int subscreen_;
        private int type_;

        private Target() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
        public boolean hasType() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
        public int getType() {
            return this.type_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setType(int value) {
            this.bitField0_ |= 1;
            this.type_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearType() {
            this.bitField0_ &= -2;
            this.type_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
        public boolean hasSubscreen() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
        public int getSubscreen() {
            return this.subscreen_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSubscreen(int value) {
            this.bitField0_ |= 2;
            this.subscreen_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSubscreen() {
            this.bitField0_ &= -3;
            this.subscreen_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
        public boolean hasActivity() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
        public int getActivity() {
            return this.activity_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setActivity(int value) {
            this.bitField0_ |= 4;
            this.activity_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearActivity() {
            this.bitField0_ &= -5;
            this.activity_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
        public boolean hasOptions() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
        public TargetOptions getOptions() {
            return this.options_ == null ? TargetOptions.getDefaultInstance() : this.options_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setOptions(TargetOptions value) {
            value.getClass();
            this.options_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeOptions(TargetOptions value) {
            value.getClass();
            if (this.options_ != null && this.options_ != TargetOptions.getDefaultInstance()) {
                this.options_ = TargetOptions.newBuilder(this.options_).mergeFrom((TargetOptions.Builder) value).buildPartial();
            } else {
                this.options_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearOptions() {
            this.options_ = null;
            this.bitField0_ &= -9;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
        public boolean hasNumberPicker() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
        public TargetNumberPicker getNumberPicker() {
            return this.numberPicker_ == null ? TargetNumberPicker.getDefaultInstance() : this.numberPicker_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setNumberPicker(TargetNumberPicker value) {
            value.getClass();
            this.numberPicker_ = value;
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeNumberPicker(TargetNumberPicker value) {
            value.getClass();
            if (this.numberPicker_ != null && this.numberPicker_ != TargetNumberPicker.getDefaultInstance()) {
                this.numberPicker_ = TargetNumberPicker.newBuilder(this.numberPicker_).mergeFrom((TargetNumberPicker.Builder) value).buildPartial();
            } else {
                this.numberPicker_ = value;
            }
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearNumberPicker() {
            this.numberPicker_ = null;
            this.bitField0_ &= -17;
        }

        public static Target parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Target) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Target parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Target) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Target parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Target) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Target parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Target) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Target parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Target) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Target parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Target) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Target parseFrom(InputStream input) throws IOException {
            return (Target) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Target parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Target) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Target parseDelimitedFrom(InputStream input) throws IOException {
            return (Target) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Target parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Target) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Target parseFrom(CodedInputStream input) throws IOException {
            return (Target) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Target parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Target) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Target prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Target, Builder> implements TargetOrBuilder {
            private Builder() {
                super(Target.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
            public boolean hasType() {
                return ((Target) this.instance).hasType();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
            public int getType() {
                return ((Target) this.instance).getType();
            }

            public Builder setType(int value) {
                copyOnWrite();
                ((Target) this.instance).setType(value);
                return this;
            }

            public Builder clearType() {
                copyOnWrite();
                ((Target) this.instance).clearType();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
            public boolean hasSubscreen() {
                return ((Target) this.instance).hasSubscreen();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
            public int getSubscreen() {
                return ((Target) this.instance).getSubscreen();
            }

            public Builder setSubscreen(int value) {
                copyOnWrite();
                ((Target) this.instance).setSubscreen(value);
                return this;
            }

            public Builder clearSubscreen() {
                copyOnWrite();
                ((Target) this.instance).clearSubscreen();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
            public boolean hasActivity() {
                return ((Target) this.instance).hasActivity();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
            public int getActivity() {
                return ((Target) this.instance).getActivity();
            }

            public Builder setActivity(int value) {
                copyOnWrite();
                ((Target) this.instance).setActivity(value);
                return this;
            }

            public Builder clearActivity() {
                copyOnWrite();
                ((Target) this.instance).clearActivity();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
            public boolean hasOptions() {
                return ((Target) this.instance).hasOptions();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
            public TargetOptions getOptions() {
                return ((Target) this.instance).getOptions();
            }

            public Builder setOptions(TargetOptions value) {
                copyOnWrite();
                ((Target) this.instance).setOptions(value);
                return this;
            }

            public Builder setOptions(TargetOptions.Builder builderForValue) {
                copyOnWrite();
                ((Target) this.instance).setOptions(builderForValue.build());
                return this;
            }

            public Builder mergeOptions(TargetOptions value) {
                copyOnWrite();
                ((Target) this.instance).mergeOptions(value);
                return this;
            }

            public Builder clearOptions() {
                copyOnWrite();
                ((Target) this.instance).clearOptions();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
            public boolean hasNumberPicker() {
                return ((Target) this.instance).hasNumberPicker();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOrBuilder
            public TargetNumberPicker getNumberPicker() {
                return ((Target) this.instance).getNumberPicker();
            }

            public Builder setNumberPicker(TargetNumberPicker value) {
                copyOnWrite();
                ((Target) this.instance).setNumberPicker(value);
                return this;
            }

            public Builder setNumberPicker(TargetNumberPicker.Builder builderForValue) {
                copyOnWrite();
                ((Target) this.instance).setNumberPicker(builderForValue.build());
                return this;
            }

            public Builder mergeNumberPicker(TargetNumberPicker value) {
                copyOnWrite();
                ((Target) this.instance).mergeNumberPicker(value);
                return this;
            }

            public Builder clearNumberPicker() {
                copyOnWrite();
                ((Target) this.instance).clearNumberPicker();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Target();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "type_", "subscreen_", "activity_", "options_", "numberPicker_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0005\u0000\u0001\u0001\b\u0005\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဋ\u0001\u0003ဋ\u0002\u0004ဉ\u0003\bဉ\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Target> parser = PARSER;
                    if (parser == null) {
                        synchronized (Target.class) {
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
            Target defaultInstance = new Target();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Target.class, defaultInstance);
        }

        public static Target getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Target> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ScreenStateRequest extends GeneratedMessageLite<ScreenStateRequest, Builder> implements ScreenStateRequestOrBuilder {
        private static final ScreenStateRequest DEFAULT_INSTANCE;
        private static volatile Parser<ScreenStateRequest> PARSER = null;
        public static final int SCREENID_FIELD_NUMBER = 1;
        private int bitField0_;
        private int screenId_;

        private ScreenStateRequest() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateRequestOrBuilder
        public boolean hasScreenId() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateRequestOrBuilder
        public int getScreenId() {
            return this.screenId_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setScreenId(int value) {
            this.bitField0_ |= 1;
            this.screenId_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearScreenId() {
            this.bitField0_ &= -2;
            this.screenId_ = 0;
        }

        public static ScreenStateRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ScreenStateRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenStateRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenStateRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenStateRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ScreenStateRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenStateRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenStateRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenStateRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ScreenStateRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenStateRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenStateRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenStateRequest parseFrom(InputStream input) throws IOException {
            return (ScreenStateRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenStateRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenStateRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenStateRequest parseDelimitedFrom(InputStream input) throws IOException {
            return (ScreenStateRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenStateRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenStateRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenStateRequest parseFrom(CodedInputStream input) throws IOException {
            return (ScreenStateRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenStateRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenStateRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ScreenStateRequest prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ScreenStateRequest, Builder> implements ScreenStateRequestOrBuilder {
            private Builder() {
                super(ScreenStateRequest.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateRequestOrBuilder
            public boolean hasScreenId() {
                return ((ScreenStateRequest) this.instance).hasScreenId();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateRequestOrBuilder
            public int getScreenId() {
                return ((ScreenStateRequest) this.instance).getScreenId();
            }

            public Builder setScreenId(int value) {
                copyOnWrite();
                ((ScreenStateRequest) this.instance).setScreenId(value);
                return this;
            }

            public Builder clearScreenId() {
                copyOnWrite();
                ((ScreenStateRequest) this.instance).clearScreenId();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ScreenStateRequest();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "screenId_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001ဋ\u0000", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ScreenStateRequest> parser = PARSER;
                    if (parser == null) {
                        synchronized (ScreenStateRequest.class) {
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
            ScreenStateRequest defaultInstance = new ScreenStateRequest();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ScreenStateRequest.class, defaultInstance);
        }

        public static ScreenStateRequest getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ScreenStateRequest> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class TargetOptions extends GeneratedMessageLite<TargetOptions, Builder> implements TargetOptionsOrBuilder {
        private static final TargetOptions DEFAULT_INSTANCE;
        public static final int OPTION_FIELD_NUMBER = 1;
        private static volatile Parser<TargetOptions> PARSER;
        private Internal.ProtobufList<TargetOptionEntry> option_ = emptyProtobufList();

        private TargetOptions() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOptionsOrBuilder
        public List<TargetOptionEntry> getOptionList() {
            return this.option_;
        }

        public List<? extends TargetOptionEntryOrBuilder> getOptionOrBuilderList() {
            return this.option_;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOptionsOrBuilder
        public int getOptionCount() {
            return this.option_.size();
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOptionsOrBuilder
        public TargetOptionEntry getOption(int index) {
            return this.option_.get(index);
        }

        public TargetOptionEntryOrBuilder getOptionOrBuilder(int index) {
            return this.option_.get(index);
        }

        private void ensureOptionIsMutable() {
            Internal.ProtobufList<TargetOptionEntry> tmp = this.option_;
            if (!tmp.isModifiable()) {
                this.option_ = GeneratedMessageLite.mutableCopy(tmp);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setOption(int index, TargetOptionEntry value) {
            value.getClass();
            ensureOptionIsMutable();
            this.option_.set(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addOption(TargetOptionEntry value) {
            value.getClass();
            ensureOptionIsMutable();
            this.option_.add(value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addOption(int index, TargetOptionEntry value) {
            value.getClass();
            ensureOptionIsMutable();
            this.option_.add(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addAllOption(Iterable<? extends TargetOptionEntry> values) {
            ensureOptionIsMutable();
            AbstractMessageLite.addAll(values, this.option_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearOption() {
            this.option_ = emptyProtobufList();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void removeOption(int index) {
            ensureOptionIsMutable();
            this.option_.remove(index);
        }

        public static TargetOptions parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (TargetOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TargetOptions parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TargetOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TargetOptions parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (TargetOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TargetOptions parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TargetOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TargetOptions parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (TargetOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TargetOptions parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TargetOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TargetOptions parseFrom(InputStream input) throws IOException {
            return (TargetOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TargetOptions parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TargetOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TargetOptions parseDelimitedFrom(InputStream input) throws IOException {
            return (TargetOptions) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static TargetOptions parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TargetOptions) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TargetOptions parseFrom(CodedInputStream input) throws IOException {
            return (TargetOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TargetOptions parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TargetOptions) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(TargetOptions prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<TargetOptions, Builder> implements TargetOptionsOrBuilder {
            private Builder() {
                super(TargetOptions.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOptionsOrBuilder
            public List<TargetOptionEntry> getOptionList() {
                return DesugarCollections.unmodifiableList(((TargetOptions) this.instance).getOptionList());
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOptionsOrBuilder
            public int getOptionCount() {
                return ((TargetOptions) this.instance).getOptionCount();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOptionsOrBuilder
            public TargetOptionEntry getOption(int index) {
                return ((TargetOptions) this.instance).getOption(index);
            }

            public Builder setOption(int index, TargetOptionEntry value) {
                copyOnWrite();
                ((TargetOptions) this.instance).setOption(index, value);
                return this;
            }

            public Builder setOption(int index, TargetOptionEntry.Builder builderForValue) {
                copyOnWrite();
                ((TargetOptions) this.instance).setOption(index, builderForValue.build());
                return this;
            }

            public Builder addOption(TargetOptionEntry value) {
                copyOnWrite();
                ((TargetOptions) this.instance).addOption(value);
                return this;
            }

            public Builder addOption(int index, TargetOptionEntry value) {
                copyOnWrite();
                ((TargetOptions) this.instance).addOption(index, value);
                return this;
            }

            public Builder addOption(TargetOptionEntry.Builder builderForValue) {
                copyOnWrite();
                ((TargetOptions) this.instance).addOption(builderForValue.build());
                return this;
            }

            public Builder addOption(int index, TargetOptionEntry.Builder builderForValue) {
                copyOnWrite();
                ((TargetOptions) this.instance).addOption(index, builderForValue.build());
                return this;
            }

            public Builder addAllOption(Iterable<? extends TargetOptionEntry> values) {
                copyOnWrite();
                ((TargetOptions) this.instance).addAllOption(values);
                return this;
            }

            public Builder clearOption() {
                copyOnWrite();
                ((TargetOptions) this.instance).clearOption();
                return this;
            }

            public Builder removeOption(int index) {
                copyOnWrite();
                ((TargetOptions) this.instance).removeOption(index);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new TargetOptions();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"option_", TargetOptionEntry.class};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0000\u0001\u0001\u0001\u0000\u0001\u0000\u0001\u001b", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<TargetOptions> parser = PARSER;
                    if (parser == null) {
                        synchronized (TargetOptions.class) {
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
            TargetOptions defaultInstance = new TargetOptions();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(TargetOptions.class, defaultInstance);
        }

        public static TargetOptions getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<TargetOptions> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class TargetOptionEntry extends GeneratedMessageLite<TargetOptionEntry, Builder> implements TargetOptionEntryOrBuilder {
        private static final TargetOptionEntry DEFAULT_INSTANCE;
        private static volatile Parser<TargetOptionEntry> PARSER = null;
        public static final int TITLE_FIELD_NUMBER = 3;
        private int bitField0_;
        private Label title_;

        private TargetOptionEntry() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOptionEntryOrBuilder
        public boolean hasTitle() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOptionEntryOrBuilder
        public Label getTitle() {
            return this.title_ == null ? Label.getDefaultInstance() : this.title_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTitle(Label value) {
            value.getClass();
            this.title_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeTitle(Label value) {
            value.getClass();
            if (this.title_ != null && this.title_ != Label.getDefaultInstance()) {
                this.title_ = Label.newBuilder(this.title_).mergeFrom((Label.Builder) value).buildPartial();
            } else {
                this.title_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTitle() {
            this.title_ = null;
            this.bitField0_ &= -2;
        }

        public static TargetOptionEntry parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (TargetOptionEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TargetOptionEntry parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TargetOptionEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TargetOptionEntry parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (TargetOptionEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TargetOptionEntry parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TargetOptionEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TargetOptionEntry parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (TargetOptionEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TargetOptionEntry parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TargetOptionEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TargetOptionEntry parseFrom(InputStream input) throws IOException {
            return (TargetOptionEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TargetOptionEntry parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TargetOptionEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TargetOptionEntry parseDelimitedFrom(InputStream input) throws IOException {
            return (TargetOptionEntry) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static TargetOptionEntry parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TargetOptionEntry) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TargetOptionEntry parseFrom(CodedInputStream input) throws IOException {
            return (TargetOptionEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TargetOptionEntry parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TargetOptionEntry) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(TargetOptionEntry prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<TargetOptionEntry, Builder> implements TargetOptionEntryOrBuilder {
            private Builder() {
                super(TargetOptionEntry.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOptionEntryOrBuilder
            public boolean hasTitle() {
                return ((TargetOptionEntry) this.instance).hasTitle();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetOptionEntryOrBuilder
            public Label getTitle() {
                return ((TargetOptionEntry) this.instance).getTitle();
            }

            public Builder setTitle(Label value) {
                copyOnWrite();
                ((TargetOptionEntry) this.instance).setTitle(value);
                return this;
            }

            public Builder setTitle(Label.Builder builderForValue) {
                copyOnWrite();
                ((TargetOptionEntry) this.instance).setTitle(builderForValue.build());
                return this;
            }

            public Builder mergeTitle(Label value) {
                copyOnWrite();
                ((TargetOptionEntry) this.instance).mergeTitle(value);
                return this;
            }

            public Builder clearTitle() {
                copyOnWrite();
                ((TargetOptionEntry) this.instance).clearTitle();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new TargetOptionEntry();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "title_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0003\u0003\u0001\u0000\u0000\u0000\u0003ဉ\u0000", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<TargetOptionEntry> parser = PARSER;
                    if (parser == null) {
                        synchronized (TargetOptionEntry.class) {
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
            TargetOptionEntry defaultInstance = new TargetOptionEntry();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(TargetOptionEntry.class, defaultInstance);
        }

        public static TargetOptionEntry getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<TargetOptionEntry> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class TargetNumberPicker extends GeneratedMessageLite<TargetNumberPicker, Builder> implements TargetNumberPickerOrBuilder {
        private static final TargetNumberPicker DEFAULT_INSTANCE;
        public static final int MAX_FIELD_NUMBER = 2;
        public static final int MIN_FIELD_NUMBER = 1;
        private static volatile Parser<TargetNumberPicker> PARSER = null;
        public static final int STEP_FIELD_NUMBER = 3;
        private int bitField0_;
        private int max_;
        private int min_;
        private int step_;

        private TargetNumberPicker() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
        public boolean hasMin() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
        public int getMin() {
            return this.min_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMin(int value) {
            this.bitField0_ |= 1;
            this.min_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMin() {
            this.bitField0_ &= -2;
            this.min_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
        public boolean hasMax() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
        public int getMax() {
            return this.max_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMax(int value) {
            this.bitField0_ |= 2;
            this.max_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMax() {
            this.bitField0_ &= -3;
            this.max_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
        public boolean hasStep() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
        public int getStep() {
            return this.step_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setStep(int value) {
            this.bitField0_ |= 4;
            this.step_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearStep() {
            this.bitField0_ &= -5;
            this.step_ = 0;
        }

        public static TargetNumberPicker parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (TargetNumberPicker) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TargetNumberPicker parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TargetNumberPicker) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TargetNumberPicker parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (TargetNumberPicker) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TargetNumberPicker parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TargetNumberPicker) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TargetNumberPicker parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (TargetNumberPicker) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TargetNumberPicker parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TargetNumberPicker) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TargetNumberPicker parseFrom(InputStream input) throws IOException {
            return (TargetNumberPicker) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TargetNumberPicker parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TargetNumberPicker) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TargetNumberPicker parseDelimitedFrom(InputStream input) throws IOException {
            return (TargetNumberPicker) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static TargetNumberPicker parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TargetNumberPicker) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TargetNumberPicker parseFrom(CodedInputStream input) throws IOException {
            return (TargetNumberPicker) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TargetNumberPicker parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TargetNumberPicker) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(TargetNumberPicker prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<TargetNumberPicker, Builder> implements TargetNumberPickerOrBuilder {
            private Builder() {
                super(TargetNumberPicker.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
            public boolean hasMin() {
                return ((TargetNumberPicker) this.instance).hasMin();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
            public int getMin() {
                return ((TargetNumberPicker) this.instance).getMin();
            }

            public Builder setMin(int value) {
                copyOnWrite();
                ((TargetNumberPicker) this.instance).setMin(value);
                return this;
            }

            public Builder clearMin() {
                copyOnWrite();
                ((TargetNumberPicker) this.instance).clearMin();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
            public boolean hasMax() {
                return ((TargetNumberPicker) this.instance).hasMax();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
            public int getMax() {
                return ((TargetNumberPicker) this.instance).getMax();
            }

            public Builder setMax(int value) {
                copyOnWrite();
                ((TargetNumberPicker) this.instance).setMax(value);
                return this;
            }

            public Builder clearMax() {
                copyOnWrite();
                ((TargetNumberPicker) this.instance).clearMax();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
            public boolean hasStep() {
                return ((TargetNumberPicker) this.instance).hasStep();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.TargetNumberPickerOrBuilder
            public int getStep() {
                return ((TargetNumberPicker) this.instance).getStep();
            }

            public Builder setStep(int value) {
                copyOnWrite();
                ((TargetNumberPicker) this.instance).setStep(value);
                return this;
            }

            public Builder clearStep() {
                copyOnWrite();
                ((TargetNumberPicker) this.instance).clearStep();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new TargetNumberPicker();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "min_", "max_", "step_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0003\u0000\u0001\u0001\u0003\u0003\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဋ\u0001\u0003ဋ\u0002", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<TargetNumberPicker> parser = PARSER;
                    if (parser == null) {
                        synchronized (TargetNumberPicker.class) {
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
            TargetNumberPicker defaultInstance = new TargetNumberPicker();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(TargetNumberPicker.class, defaultInstance);
        }

        public static TargetNumberPicker getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<TargetNumberPicker> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ScreenStateResponse extends GeneratedMessageLite<ScreenStateResponse, Builder> implements ScreenStateResponseOrBuilder {
        private static final ScreenStateResponse DEFAULT_INSTANCE;
        private static volatile Parser<ScreenStateResponse> PARSER = null;
        public static final int STATE_FIELD_NUMBER = 2;
        public static final int UNK1_FIELD_NUMBER = 1;
        private int bitField0_;
        private ScreenState state_;
        private int unk1_;

        private ScreenStateResponse() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateResponseOrBuilder
        public boolean hasUnk1() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateResponseOrBuilder
        public int getUnk1() {
            return this.unk1_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk1(int value) {
            this.bitField0_ |= 1;
            this.unk1_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk1() {
            this.bitField0_ &= -2;
            this.unk1_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateResponseOrBuilder
        public boolean hasState() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateResponseOrBuilder
        public ScreenState getState() {
            return this.state_ == null ? ScreenState.getDefaultInstance() : this.state_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setState(ScreenState value) {
            value.getClass();
            this.state_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeState(ScreenState value) {
            value.getClass();
            if (this.state_ != null && this.state_ != ScreenState.getDefaultInstance()) {
                this.state_ = ScreenState.newBuilder(this.state_).mergeFrom((ScreenState.Builder) value).buildPartial();
            } else {
                this.state_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearState() {
            this.state_ = null;
            this.bitField0_ &= -3;
        }

        public static ScreenStateResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ScreenStateResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenStateResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenStateResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenStateResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ScreenStateResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenStateResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenStateResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenStateResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ScreenStateResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenStateResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenStateResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenStateResponse parseFrom(InputStream input) throws IOException {
            return (ScreenStateResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenStateResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenStateResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenStateResponse parseDelimitedFrom(InputStream input) throws IOException {
            return (ScreenStateResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenStateResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenStateResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenStateResponse parseFrom(CodedInputStream input) throws IOException {
            return (ScreenStateResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenStateResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenStateResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ScreenStateResponse prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ScreenStateResponse, Builder> implements ScreenStateResponseOrBuilder {
            private Builder() {
                super(ScreenStateResponse.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateResponseOrBuilder
            public boolean hasUnk1() {
                return ((ScreenStateResponse) this.instance).hasUnk1();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateResponseOrBuilder
            public int getUnk1() {
                return ((ScreenStateResponse) this.instance).getUnk1();
            }

            public Builder setUnk1(int value) {
                copyOnWrite();
                ((ScreenStateResponse) this.instance).setUnk1(value);
                return this;
            }

            public Builder clearUnk1() {
                copyOnWrite();
                ((ScreenStateResponse) this.instance).clearUnk1();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateResponseOrBuilder
            public boolean hasState() {
                return ((ScreenStateResponse) this.instance).hasState();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateResponseOrBuilder
            public ScreenState getState() {
                return ((ScreenStateResponse) this.instance).getState();
            }

            public Builder setState(ScreenState value) {
                copyOnWrite();
                ((ScreenStateResponse) this.instance).setState(value);
                return this;
            }

            public Builder setState(ScreenState.Builder builderForValue) {
                copyOnWrite();
                ((ScreenStateResponse) this.instance).setState(builderForValue.build());
                return this;
            }

            public Builder mergeState(ScreenState value) {
                copyOnWrite();
                ((ScreenStateResponse) this.instance).mergeState(value);
                return this;
            }

            public Builder clearState() {
                copyOnWrite();
                ((ScreenStateResponse) this.instance).clearState();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ScreenStateResponse();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "unk1_", "state_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဉ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ScreenStateResponse> parser = PARSER;
                    if (parser == null) {
                        synchronized (ScreenStateResponse.class) {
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
            ScreenStateResponse defaultInstance = new ScreenStateResponse();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ScreenStateResponse.class, defaultInstance);
        }

        public static ScreenStateResponse getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ScreenStateResponse> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ScreenState extends GeneratedMessageLite<ScreenState, Builder> implements ScreenStateOrBuilder {
        private static final ScreenState DEFAULT_INSTANCE;
        private static volatile Parser<ScreenState> PARSER = null;
        public static final int SCREENID_FIELD_NUMBER = 1;
        public static final int STATE_FIELD_NUMBER = 4;
        public static final int UNK2_FIELD_NUMBER = 2;
        public static final int UNK3_FIELD_NUMBER = 3;
        private int bitField0_;
        private int screenId_;
        private Internal.ProtobufList<EntryState> state_ = emptyProtobufList();
        private int unk2_;
        private int unk3_;

        private ScreenState() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
        public boolean hasScreenId() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
        public int getScreenId() {
            return this.screenId_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setScreenId(int value) {
            this.bitField0_ |= 1;
            this.screenId_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearScreenId() {
            this.bitField0_ &= -2;
            this.screenId_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
        public boolean hasUnk2() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
        public int getUnk2() {
            return this.unk2_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk2(int value) {
            this.bitField0_ |= 2;
            this.unk2_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk2() {
            this.bitField0_ &= -3;
            this.unk2_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
        public boolean hasUnk3() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
        public int getUnk3() {
            return this.unk3_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk3(int value) {
            this.bitField0_ |= 4;
            this.unk3_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk3() {
            this.bitField0_ &= -5;
            this.unk3_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
        public List<EntryState> getStateList() {
            return this.state_;
        }

        public List<? extends EntryStateOrBuilder> getStateOrBuilderList() {
            return this.state_;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
        public int getStateCount() {
            return this.state_.size();
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
        public EntryState getState(int index) {
            return this.state_.get(index);
        }

        public EntryStateOrBuilder getStateOrBuilder(int index) {
            return this.state_.get(index);
        }

        private void ensureStateIsMutable() {
            Internal.ProtobufList<EntryState> tmp = this.state_;
            if (!tmp.isModifiable()) {
                this.state_ = GeneratedMessageLite.mutableCopy(tmp);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setState(int index, EntryState value) {
            value.getClass();
            ensureStateIsMutable();
            this.state_.set(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addState(EntryState value) {
            value.getClass();
            ensureStateIsMutable();
            this.state_.add(value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addState(int index, EntryState value) {
            value.getClass();
            ensureStateIsMutable();
            this.state_.add(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addAllState(Iterable<? extends EntryState> values) {
            ensureStateIsMutable();
            AbstractMessageLite.addAll(values, this.state_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearState() {
            this.state_ = emptyProtobufList();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void removeState(int index) {
            ensureStateIsMutable();
            this.state_.remove(index);
        }

        public static ScreenState parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ScreenState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenState parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenState parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ScreenState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenState parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenState parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ScreenState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ScreenState parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ScreenState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ScreenState parseFrom(InputStream input) throws IOException {
            return (ScreenState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenState parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenState parseDelimitedFrom(InputStream input) throws IOException {
            return (ScreenState) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenState parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenState) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ScreenState parseFrom(CodedInputStream input) throws IOException {
            return (ScreenState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ScreenState parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ScreenState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ScreenState prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ScreenState, Builder> implements ScreenStateOrBuilder {
            private Builder() {
                super(ScreenState.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
            public boolean hasScreenId() {
                return ((ScreenState) this.instance).hasScreenId();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
            public int getScreenId() {
                return ((ScreenState) this.instance).getScreenId();
            }

            public Builder setScreenId(int value) {
                copyOnWrite();
                ((ScreenState) this.instance).setScreenId(value);
                return this;
            }

            public Builder clearScreenId() {
                copyOnWrite();
                ((ScreenState) this.instance).clearScreenId();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
            public boolean hasUnk2() {
                return ((ScreenState) this.instance).hasUnk2();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
            public int getUnk2() {
                return ((ScreenState) this.instance).getUnk2();
            }

            public Builder setUnk2(int value) {
                copyOnWrite();
                ((ScreenState) this.instance).setUnk2(value);
                return this;
            }

            public Builder clearUnk2() {
                copyOnWrite();
                ((ScreenState) this.instance).clearUnk2();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
            public boolean hasUnk3() {
                return ((ScreenState) this.instance).hasUnk3();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
            public int getUnk3() {
                return ((ScreenState) this.instance).getUnk3();
            }

            public Builder setUnk3(int value) {
                copyOnWrite();
                ((ScreenState) this.instance).setUnk3(value);
                return this;
            }

            public Builder clearUnk3() {
                copyOnWrite();
                ((ScreenState) this.instance).clearUnk3();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
            public List<EntryState> getStateList() {
                return DesugarCollections.unmodifiableList(((ScreenState) this.instance).getStateList());
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
            public int getStateCount() {
                return ((ScreenState) this.instance).getStateCount();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ScreenStateOrBuilder
            public EntryState getState(int index) {
                return ((ScreenState) this.instance).getState(index);
            }

            public Builder setState(int index, EntryState value) {
                copyOnWrite();
                ((ScreenState) this.instance).setState(index, value);
                return this;
            }

            public Builder setState(int index, EntryState.Builder builderForValue) {
                copyOnWrite();
                ((ScreenState) this.instance).setState(index, builderForValue.build());
                return this;
            }

            public Builder addState(EntryState value) {
                copyOnWrite();
                ((ScreenState) this.instance).addState(value);
                return this;
            }

            public Builder addState(int index, EntryState value) {
                copyOnWrite();
                ((ScreenState) this.instance).addState(index, value);
                return this;
            }

            public Builder addState(EntryState.Builder builderForValue) {
                copyOnWrite();
                ((ScreenState) this.instance).addState(builderForValue.build());
                return this;
            }

            public Builder addState(int index, EntryState.Builder builderForValue) {
                copyOnWrite();
                ((ScreenState) this.instance).addState(index, builderForValue.build());
                return this;
            }

            public Builder addAllState(Iterable<? extends EntryState> values) {
                copyOnWrite();
                ((ScreenState) this.instance).addAllState(values);
                return this;
            }

            public Builder clearState() {
                copyOnWrite();
                ((ScreenState) this.instance).clearState();
                return this;
            }

            public Builder removeState(int index) {
                copyOnWrite();
                ((ScreenState) this.instance).removeState(index);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ScreenState();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "screenId_", "unk2_", "unk3_", "state_", EntryState.class};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0004\u0000\u0001\u0001\u0004\u0004\u0000\u0001\u0000\u0001ဋ\u0000\u0002ဋ\u0001\u0003ဋ\u0002\u0004\u001b", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ScreenState> parser = PARSER;
                    if (parser == null) {
                        synchronized (ScreenState.class) {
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
            ScreenState defaultInstance = new ScreenState();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ScreenState.class, defaultInstance);
        }

        public static ScreenState getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ScreenState> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class EntryState extends GeneratedMessageLite<EntryState, Builder> implements EntryStateOrBuilder {
        private static final EntryState DEFAULT_INSTANCE;
        public static final int ID_FIELD_NUMBER = 1;
        private static volatile Parser<EntryState> PARSER = null;
        public static final int STATE_FIELD_NUMBER = 2;
        public static final int SUMMARY_FIELD_NUMBER = 4;
        public static final int SWITCH_FIELD_NUMBER = 3;
        private int bitField0_;
        private int id_;
        private int state_;
        private Summary summary_;
        private Switch switch_;

        private EntryState() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
        public boolean hasId() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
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

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
        public boolean hasState() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
        public int getState() {
            return this.state_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setState(int value) {
            this.bitField0_ |= 2;
            this.state_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearState() {
            this.bitField0_ &= -3;
            this.state_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
        public boolean hasSwitch() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
        public Switch getSwitch() {
            return this.switch_ == null ? Switch.getDefaultInstance() : this.switch_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSwitch(Switch value) {
            value.getClass();
            this.switch_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSwitch(Switch value) {
            value.getClass();
            if (this.switch_ != null && this.switch_ != Switch.getDefaultInstance()) {
                this.switch_ = Switch.newBuilder(this.switch_).mergeFrom((Switch.Builder) value).buildPartial();
            } else {
                this.switch_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSwitch() {
            this.switch_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
        public boolean hasSummary() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
        public Summary getSummary() {
            return this.summary_ == null ? Summary.getDefaultInstance() : this.summary_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSummary(Summary value) {
            value.getClass();
            this.summary_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSummary(Summary value) {
            value.getClass();
            if (this.summary_ != null && this.summary_ != Summary.getDefaultInstance()) {
                this.summary_ = Summary.newBuilder(this.summary_).mergeFrom((Summary.Builder) value).buildPartial();
            } else {
                this.summary_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSummary() {
            this.summary_ = null;
            this.bitField0_ &= -9;
        }

        public static EntryState parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (EntryState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static EntryState parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (EntryState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static EntryState parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (EntryState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static EntryState parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (EntryState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static EntryState parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (EntryState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static EntryState parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (EntryState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static EntryState parseFrom(InputStream input) throws IOException {
            return (EntryState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static EntryState parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (EntryState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static EntryState parseDelimitedFrom(InputStream input) throws IOException {
            return (EntryState) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static EntryState parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (EntryState) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static EntryState parseFrom(CodedInputStream input) throws IOException {
            return (EntryState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static EntryState parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (EntryState) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(EntryState prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<EntryState, Builder> implements EntryStateOrBuilder {
            private Builder() {
                super(EntryState.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
            public boolean hasId() {
                return ((EntryState) this.instance).hasId();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
            public int getId() {
                return ((EntryState) this.instance).getId();
            }

            public Builder setId(int value) {
                copyOnWrite();
                ((EntryState) this.instance).setId(value);
                return this;
            }

            public Builder clearId() {
                copyOnWrite();
                ((EntryState) this.instance).clearId();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
            public boolean hasState() {
                return ((EntryState) this.instance).hasState();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
            public int getState() {
                return ((EntryState) this.instance).getState();
            }

            public Builder setState(int value) {
                copyOnWrite();
                ((EntryState) this.instance).setState(value);
                return this;
            }

            public Builder clearState() {
                copyOnWrite();
                ((EntryState) this.instance).clearState();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
            public boolean hasSwitch() {
                return ((EntryState) this.instance).hasSwitch();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
            public Switch getSwitch() {
                return ((EntryState) this.instance).getSwitch();
            }

            public Builder setSwitch(Switch value) {
                copyOnWrite();
                ((EntryState) this.instance).setSwitch(value);
                return this;
            }

            public Builder setSwitch(Switch.Builder builderForValue) {
                copyOnWrite();
                ((EntryState) this.instance).setSwitch(builderForValue.build());
                return this;
            }

            public Builder mergeSwitch(Switch value) {
                copyOnWrite();
                ((EntryState) this.instance).mergeSwitch(value);
                return this;
            }

            public Builder clearSwitch() {
                copyOnWrite();
                ((EntryState) this.instance).clearSwitch();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
            public boolean hasSummary() {
                return ((EntryState) this.instance).hasSummary();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.EntryStateOrBuilder
            public Summary getSummary() {
                return ((EntryState) this.instance).getSummary();
            }

            public Builder setSummary(Summary value) {
                copyOnWrite();
                ((EntryState) this.instance).setSummary(value);
                return this;
            }

            public Builder setSummary(Summary.Builder builderForValue) {
                copyOnWrite();
                ((EntryState) this.instance).setSummary(builderForValue.build());
                return this;
            }

            public Builder mergeSummary(Summary value) {
                copyOnWrite();
                ((EntryState) this.instance).mergeSummary(value);
                return this;
            }

            public Builder clearSummary() {
                copyOnWrite();
                ((EntryState) this.instance).clearSummary();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new EntryState();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "id_", "state_", "switch_", "summary_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0004\u0000\u0001\u0001\u0004\u0004\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဋ\u0001\u0003ဉ\u0002\u0004ဉ\u0003", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<EntryState> parser = PARSER;
                    if (parser == null) {
                        synchronized (EntryState.class) {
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
            EntryState defaultInstance = new EntryState();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(EntryState.class, defaultInstance);
        }

        public static EntryState getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<EntryState> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class Switch extends GeneratedMessageLite<Switch, Builder> implements SwitchOrBuilder {
        private static final Switch DEFAULT_INSTANCE;
        public static final int ENABLED_FIELD_NUMBER = 1;
        private static volatile Parser<Switch> PARSER = null;
        public static final int TITLE_FIELD_NUMBER = 2;
        private int bitField0_;
        private boolean enabled_;
        private Label title_;

        private Switch() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SwitchOrBuilder
        public boolean hasEnabled() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SwitchOrBuilder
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

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SwitchOrBuilder
        public boolean hasTitle() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SwitchOrBuilder
        public Label getTitle() {
            return this.title_ == null ? Label.getDefaultInstance() : this.title_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTitle(Label value) {
            value.getClass();
            this.title_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeTitle(Label value) {
            value.getClass();
            if (this.title_ != null && this.title_ != Label.getDefaultInstance()) {
                this.title_ = Label.newBuilder(this.title_).mergeFrom((Label.Builder) value).buildPartial();
            } else {
                this.title_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTitle() {
            this.title_ = null;
            this.bitField0_ &= -3;
        }

        public static Switch parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Switch parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Switch parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Switch parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Switch parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Switch parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Switch parseFrom(InputStream input) throws IOException {
            return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Switch parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Switch parseDelimitedFrom(InputStream input) throws IOException {
            return (Switch) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Switch parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Switch) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Switch parseFrom(CodedInputStream input) throws IOException {
            return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Switch parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Switch prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Switch, Builder> implements SwitchOrBuilder {
            private Builder() {
                super(Switch.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SwitchOrBuilder
            public boolean hasEnabled() {
                return ((Switch) this.instance).hasEnabled();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SwitchOrBuilder
            public boolean getEnabled() {
                return ((Switch) this.instance).getEnabled();
            }

            public Builder setEnabled(boolean value) {
                copyOnWrite();
                ((Switch) this.instance).setEnabled(value);
                return this;
            }

            public Builder clearEnabled() {
                copyOnWrite();
                ((Switch) this.instance).clearEnabled();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SwitchOrBuilder
            public boolean hasTitle() {
                return ((Switch) this.instance).hasTitle();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SwitchOrBuilder
            public Label getTitle() {
                return ((Switch) this.instance).getTitle();
            }

            public Builder setTitle(Label value) {
                copyOnWrite();
                ((Switch) this.instance).setTitle(value);
                return this;
            }

            public Builder setTitle(Label.Builder builderForValue) {
                copyOnWrite();
                ((Switch) this.instance).setTitle(builderForValue.build());
                return this;
            }

            public Builder mergeTitle(Label value) {
                copyOnWrite();
                ((Switch) this.instance).mergeTitle(value);
                return this;
            }

            public Builder clearTitle() {
                copyOnWrite();
                ((Switch) this.instance).clearTitle();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Switch();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "enabled_", "title_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဇ\u0000\u0002ဉ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Switch> parser = PARSER;
                    if (parser == null) {
                        synchronized (Switch.class) {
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
            Switch defaultInstance = new Switch();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Switch.class, defaultInstance);
        }

        public static Switch getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Switch> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class Summary extends GeneratedMessageLite<Summary, Builder> implements SummaryOrBuilder {
        private static final Summary DEFAULT_INSTANCE;
        private static volatile Parser<Summary> PARSER = null;
        public static final int TITLE_FIELD_NUMBER = 1;
        public static final int VALUEDATE_FIELD_NUMBER = 8;
        public static final int VALUEHEIGHT_FIELD_NUMBER = 10;
        public static final int VALUELIST_FIELD_NUMBER = 2;
        public static final int VALUENUMBER_FIELD_NUMBER = 6;
        public static final int VALUETIME_FIELD_NUMBER = 4;
        private int bitField0_;
        private Label title_;
        private ValueDate valueDate_;
        private ValueHeight valueHeight_;
        private ValueList valueList_;
        private ValueNumber valueNumber_;
        private ValueTime valueTime_;

        private Summary() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public boolean hasTitle() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public Label getTitle() {
            return this.title_ == null ? Label.getDefaultInstance() : this.title_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTitle(Label value) {
            value.getClass();
            this.title_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeTitle(Label value) {
            value.getClass();
            if (this.title_ != null && this.title_ != Label.getDefaultInstance()) {
                this.title_ = Label.newBuilder(this.title_).mergeFrom((Label.Builder) value).buildPartial();
            } else {
                this.title_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTitle() {
            this.title_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public boolean hasValueList() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public ValueList getValueList() {
            return this.valueList_ == null ? ValueList.getDefaultInstance() : this.valueList_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setValueList(ValueList value) {
            value.getClass();
            this.valueList_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeValueList(ValueList value) {
            value.getClass();
            if (this.valueList_ != null && this.valueList_ != ValueList.getDefaultInstance()) {
                this.valueList_ = ValueList.newBuilder(this.valueList_).mergeFrom((ValueList.Builder) value).buildPartial();
            } else {
                this.valueList_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearValueList() {
            this.valueList_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public boolean hasValueTime() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public ValueTime getValueTime() {
            return this.valueTime_ == null ? ValueTime.getDefaultInstance() : this.valueTime_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setValueTime(ValueTime value) {
            value.getClass();
            this.valueTime_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeValueTime(ValueTime value) {
            value.getClass();
            if (this.valueTime_ != null && this.valueTime_ != ValueTime.getDefaultInstance()) {
                this.valueTime_ = ValueTime.newBuilder(this.valueTime_).mergeFrom((ValueTime.Builder) value).buildPartial();
            } else {
                this.valueTime_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearValueTime() {
            this.valueTime_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public boolean hasValueNumber() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public ValueNumber getValueNumber() {
            return this.valueNumber_ == null ? ValueNumber.getDefaultInstance() : this.valueNumber_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setValueNumber(ValueNumber value) {
            value.getClass();
            this.valueNumber_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeValueNumber(ValueNumber value) {
            value.getClass();
            if (this.valueNumber_ != null && this.valueNumber_ != ValueNumber.getDefaultInstance()) {
                this.valueNumber_ = ValueNumber.newBuilder(this.valueNumber_).mergeFrom((ValueNumber.Builder) value).buildPartial();
            } else {
                this.valueNumber_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearValueNumber() {
            this.valueNumber_ = null;
            this.bitField0_ &= -9;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public boolean hasValueDate() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public ValueDate getValueDate() {
            return this.valueDate_ == null ? ValueDate.getDefaultInstance() : this.valueDate_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setValueDate(ValueDate value) {
            value.getClass();
            this.valueDate_ = value;
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeValueDate(ValueDate value) {
            value.getClass();
            if (this.valueDate_ != null && this.valueDate_ != ValueDate.getDefaultInstance()) {
                this.valueDate_ = ValueDate.newBuilder(this.valueDate_).mergeFrom((ValueDate.Builder) value).buildPartial();
            } else {
                this.valueDate_ = value;
            }
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearValueDate() {
            this.valueDate_ = null;
            this.bitField0_ &= -17;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public boolean hasValueHeight() {
            return (this.bitField0_ & 32) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
        public ValueHeight getValueHeight() {
            return this.valueHeight_ == null ? ValueHeight.getDefaultInstance() : this.valueHeight_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setValueHeight(ValueHeight value) {
            value.getClass();
            this.valueHeight_ = value;
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeValueHeight(ValueHeight value) {
            value.getClass();
            if (this.valueHeight_ != null && this.valueHeight_ != ValueHeight.getDefaultInstance()) {
                this.valueHeight_ = ValueHeight.newBuilder(this.valueHeight_).mergeFrom((ValueHeight.Builder) value).buildPartial();
            } else {
                this.valueHeight_ = value;
            }
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearValueHeight() {
            this.valueHeight_ = null;
            this.bitField0_ &= -33;
        }

        public static Summary parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Summary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Summary parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Summary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Summary parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Summary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Summary parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Summary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Summary parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Summary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Summary parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Summary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Summary parseFrom(InputStream input) throws IOException {
            return (Summary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Summary parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Summary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Summary parseDelimitedFrom(InputStream input) throws IOException {
            return (Summary) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Summary parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Summary) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Summary parseFrom(CodedInputStream input) throws IOException {
            return (Summary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Summary parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Summary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Summary prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Summary, Builder> implements SummaryOrBuilder {
            private Builder() {
                super(Summary.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public boolean hasTitle() {
                return ((Summary) this.instance).hasTitle();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public Label getTitle() {
                return ((Summary) this.instance).getTitle();
            }

            public Builder setTitle(Label value) {
                copyOnWrite();
                ((Summary) this.instance).setTitle(value);
                return this;
            }

            public Builder setTitle(Label.Builder builderForValue) {
                copyOnWrite();
                ((Summary) this.instance).setTitle(builderForValue.build());
                return this;
            }

            public Builder mergeTitle(Label value) {
                copyOnWrite();
                ((Summary) this.instance).mergeTitle(value);
                return this;
            }

            public Builder clearTitle() {
                copyOnWrite();
                ((Summary) this.instance).clearTitle();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public boolean hasValueList() {
                return ((Summary) this.instance).hasValueList();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public ValueList getValueList() {
                return ((Summary) this.instance).getValueList();
            }

            public Builder setValueList(ValueList value) {
                copyOnWrite();
                ((Summary) this.instance).setValueList(value);
                return this;
            }

            public Builder setValueList(ValueList.Builder builderForValue) {
                copyOnWrite();
                ((Summary) this.instance).setValueList(builderForValue.build());
                return this;
            }

            public Builder mergeValueList(ValueList value) {
                copyOnWrite();
                ((Summary) this.instance).mergeValueList(value);
                return this;
            }

            public Builder clearValueList() {
                copyOnWrite();
                ((Summary) this.instance).clearValueList();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public boolean hasValueTime() {
                return ((Summary) this.instance).hasValueTime();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public ValueTime getValueTime() {
                return ((Summary) this.instance).getValueTime();
            }

            public Builder setValueTime(ValueTime value) {
                copyOnWrite();
                ((Summary) this.instance).setValueTime(value);
                return this;
            }

            public Builder setValueTime(ValueTime.Builder builderForValue) {
                copyOnWrite();
                ((Summary) this.instance).setValueTime(builderForValue.build());
                return this;
            }

            public Builder mergeValueTime(ValueTime value) {
                copyOnWrite();
                ((Summary) this.instance).mergeValueTime(value);
                return this;
            }

            public Builder clearValueTime() {
                copyOnWrite();
                ((Summary) this.instance).clearValueTime();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public boolean hasValueNumber() {
                return ((Summary) this.instance).hasValueNumber();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public ValueNumber getValueNumber() {
                return ((Summary) this.instance).getValueNumber();
            }

            public Builder setValueNumber(ValueNumber value) {
                copyOnWrite();
                ((Summary) this.instance).setValueNumber(value);
                return this;
            }

            public Builder setValueNumber(ValueNumber.Builder builderForValue) {
                copyOnWrite();
                ((Summary) this.instance).setValueNumber(builderForValue.build());
                return this;
            }

            public Builder mergeValueNumber(ValueNumber value) {
                copyOnWrite();
                ((Summary) this.instance).mergeValueNumber(value);
                return this;
            }

            public Builder clearValueNumber() {
                copyOnWrite();
                ((Summary) this.instance).clearValueNumber();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public boolean hasValueDate() {
                return ((Summary) this.instance).hasValueDate();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public ValueDate getValueDate() {
                return ((Summary) this.instance).getValueDate();
            }

            public Builder setValueDate(ValueDate value) {
                copyOnWrite();
                ((Summary) this.instance).setValueDate(value);
                return this;
            }

            public Builder setValueDate(ValueDate.Builder builderForValue) {
                copyOnWrite();
                ((Summary) this.instance).setValueDate(builderForValue.build());
                return this;
            }

            public Builder mergeValueDate(ValueDate value) {
                copyOnWrite();
                ((Summary) this.instance).mergeValueDate(value);
                return this;
            }

            public Builder clearValueDate() {
                copyOnWrite();
                ((Summary) this.instance).clearValueDate();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public boolean hasValueHeight() {
                return ((Summary) this.instance).hasValueHeight();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.SummaryOrBuilder
            public ValueHeight getValueHeight() {
                return ((Summary) this.instance).getValueHeight();
            }

            public Builder setValueHeight(ValueHeight value) {
                copyOnWrite();
                ((Summary) this.instance).setValueHeight(value);
                return this;
            }

            public Builder setValueHeight(ValueHeight.Builder builderForValue) {
                copyOnWrite();
                ((Summary) this.instance).setValueHeight(builderForValue.build());
                return this;
            }

            public Builder mergeValueHeight(ValueHeight value) {
                copyOnWrite();
                ((Summary) this.instance).mergeValueHeight(value);
                return this;
            }

            public Builder clearValueHeight() {
                copyOnWrite();
                ((Summary) this.instance).clearValueHeight();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Summary();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "title_", "valueList_", "valueTime_", "valueNumber_", "valueDate_", "valueHeight_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0006\u0000\u0001\u0001\n\u0006\u0000\u0000\u0000\u0001ဉ\u0000\u0002ဉ\u0001\u0004ဉ\u0002\u0006ဉ\u0003\bဉ\u0004\nဉ\u0005", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Summary> parser = PARSER;
                    if (parser == null) {
                        synchronized (Summary.class) {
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
            Summary defaultInstance = new Summary();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Summary.class, defaultInstance);
        }

        public static Summary getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Summary> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ValueList extends GeneratedMessageLite<ValueList, Builder> implements ValueListOrBuilder {
        private static final ValueList DEFAULT_INSTANCE;
        public static final int INDEX_FIELD_NUMBER = 1;
        private static volatile Parser<ValueList> PARSER;
        private int bitField0_;
        private int index_;

        private ValueList() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueListOrBuilder
        public boolean hasIndex() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueListOrBuilder
        public int getIndex() {
            return this.index_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setIndex(int value) {
            this.bitField0_ |= 1;
            this.index_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearIndex() {
            this.bitField0_ &= -2;
            this.index_ = 0;
        }

        public static ValueList parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ValueList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueList parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueList parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ValueList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueList parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueList parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ValueList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueList parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueList parseFrom(InputStream input) throws IOException {
            return (ValueList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueList parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ValueList parseDelimitedFrom(InputStream input) throws IOException {
            return (ValueList) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueList parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueList) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ValueList parseFrom(CodedInputStream input) throws IOException {
            return (ValueList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueList parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueList) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ValueList prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ValueList, Builder> implements ValueListOrBuilder {
            private Builder() {
                super(ValueList.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueListOrBuilder
            public boolean hasIndex() {
                return ((ValueList) this.instance).hasIndex();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueListOrBuilder
            public int getIndex() {
                return ((ValueList) this.instance).getIndex();
            }

            public Builder setIndex(int value) {
                copyOnWrite();
                ((ValueList) this.instance).setIndex(value);
                return this;
            }

            public Builder clearIndex() {
                copyOnWrite();
                ((ValueList) this.instance).clearIndex();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ValueList();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "index_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001ဋ\u0000", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ValueList> parser = PARSER;
                    if (parser == null) {
                        synchronized (ValueList.class) {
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
            ValueList defaultInstance = new ValueList();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ValueList.class, defaultInstance);
        }

        public static ValueList getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ValueList> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ValueTime extends GeneratedMessageLite<ValueTime, Builder> implements ValueTimeOrBuilder {
        private static final ValueTime DEFAULT_INSTANCE;
        private static volatile Parser<ValueTime> PARSER = null;
        public static final int SECONDS_FIELD_NUMBER = 1;
        public static final int TIMEFORMAT_FIELD_NUMBER = 3;
        private int bitField0_;
        private int seconds_;
        private int timeFormat_;

        private ValueTime() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueTimeOrBuilder
        public boolean hasSeconds() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueTimeOrBuilder
        public int getSeconds() {
            return this.seconds_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSeconds(int value) {
            this.bitField0_ |= 1;
            this.seconds_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSeconds() {
            this.bitField0_ &= -2;
            this.seconds_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueTimeOrBuilder
        public boolean hasTimeFormat() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueTimeOrBuilder
        public int getTimeFormat() {
            return this.timeFormat_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTimeFormat(int value) {
            this.bitField0_ |= 2;
            this.timeFormat_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTimeFormat() {
            this.bitField0_ &= -3;
            this.timeFormat_ = 0;
        }

        public static ValueTime parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ValueTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueTime parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueTime parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ValueTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueTime parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueTime parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ValueTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueTime parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueTime parseFrom(InputStream input) throws IOException {
            return (ValueTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueTime parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ValueTime parseDelimitedFrom(InputStream input) throws IOException {
            return (ValueTime) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueTime parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueTime) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ValueTime parseFrom(CodedInputStream input) throws IOException {
            return (ValueTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueTime parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ValueTime prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ValueTime, Builder> implements ValueTimeOrBuilder {
            private Builder() {
                super(ValueTime.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueTimeOrBuilder
            public boolean hasSeconds() {
                return ((ValueTime) this.instance).hasSeconds();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueTimeOrBuilder
            public int getSeconds() {
                return ((ValueTime) this.instance).getSeconds();
            }

            public Builder setSeconds(int value) {
                copyOnWrite();
                ((ValueTime) this.instance).setSeconds(value);
                return this;
            }

            public Builder clearSeconds() {
                copyOnWrite();
                ((ValueTime) this.instance).clearSeconds();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueTimeOrBuilder
            public boolean hasTimeFormat() {
                return ((ValueTime) this.instance).hasTimeFormat();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueTimeOrBuilder
            public int getTimeFormat() {
                return ((ValueTime) this.instance).getTimeFormat();
            }

            public Builder setTimeFormat(int value) {
                copyOnWrite();
                ((ValueTime) this.instance).setTimeFormat(value);
                return this;
            }

            public Builder clearTimeFormat() {
                copyOnWrite();
                ((ValueTime) this.instance).clearTimeFormat();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ValueTime();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "seconds_", "timeFormat_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0003\u0002\u0000\u0000\u0000\u0001ဋ\u0000\u0003ဋ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ValueTime> parser = PARSER;
                    if (parser == null) {
                        synchronized (ValueTime.class) {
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
            ValueTime defaultInstance = new ValueTime();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ValueTime.class, defaultInstance);
        }

        public static ValueTime getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ValueTime> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ValueNumber extends GeneratedMessageLite<ValueNumber, Builder> implements ValueNumberOrBuilder {
        private static final ValueNumber DEFAULT_INSTANCE;
        private static volatile Parser<ValueNumber> PARSER = null;
        public static final int SUBTITLE_FIELD_NUMBER = 2;
        public static final int TITLE_FIELD_NUMBER = 3;
        public static final int UNIT_FIELD_NUMBER = 4;
        public static final int VALUE_FIELD_NUMBER = 1;
        private int bitField0_;
        private Label subtitle_;
        private Label title_;
        private Label unit_;
        private int value_;

        private ValueNumber() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
        public boolean hasValue() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
        public int getValue() {
            return this.value_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setValue(int value) {
            this.bitField0_ |= 1;
            this.value_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearValue() {
            this.bitField0_ &= -2;
            this.value_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
        public boolean hasSubtitle() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
        public Label getSubtitle() {
            return this.subtitle_ == null ? Label.getDefaultInstance() : this.subtitle_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSubtitle(Label value) {
            value.getClass();
            this.subtitle_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSubtitle(Label value) {
            value.getClass();
            if (this.subtitle_ != null && this.subtitle_ != Label.getDefaultInstance()) {
                this.subtitle_ = Label.newBuilder(this.subtitle_).mergeFrom((Label.Builder) value).buildPartial();
            } else {
                this.subtitle_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSubtitle() {
            this.subtitle_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
        public boolean hasTitle() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
        public Label getTitle() {
            return this.title_ == null ? Label.getDefaultInstance() : this.title_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTitle(Label value) {
            value.getClass();
            this.title_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeTitle(Label value) {
            value.getClass();
            if (this.title_ != null && this.title_ != Label.getDefaultInstance()) {
                this.title_ = Label.newBuilder(this.title_).mergeFrom((Label.Builder) value).buildPartial();
            } else {
                this.title_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTitle() {
            this.title_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
        public boolean hasUnit() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
        public Label getUnit() {
            return this.unit_ == null ? Label.getDefaultInstance() : this.unit_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnit(Label value) {
            value.getClass();
            this.unit_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeUnit(Label value) {
            value.getClass();
            if (this.unit_ != null && this.unit_ != Label.getDefaultInstance()) {
                this.unit_ = Label.newBuilder(this.unit_).mergeFrom((Label.Builder) value).buildPartial();
            } else {
                this.unit_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnit() {
            this.unit_ = null;
            this.bitField0_ &= -9;
        }

        public static ValueNumber parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ValueNumber) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueNumber parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueNumber) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueNumber parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ValueNumber) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueNumber parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueNumber) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueNumber parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ValueNumber) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueNumber parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueNumber) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueNumber parseFrom(InputStream input) throws IOException {
            return (ValueNumber) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueNumber parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueNumber) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ValueNumber parseDelimitedFrom(InputStream input) throws IOException {
            return (ValueNumber) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueNumber parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueNumber) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ValueNumber parseFrom(CodedInputStream input) throws IOException {
            return (ValueNumber) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueNumber parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueNumber) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ValueNumber prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ValueNumber, Builder> implements ValueNumberOrBuilder {
            private Builder() {
                super(ValueNumber.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
            public boolean hasValue() {
                return ((ValueNumber) this.instance).hasValue();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
            public int getValue() {
                return ((ValueNumber) this.instance).getValue();
            }

            public Builder setValue(int value) {
                copyOnWrite();
                ((ValueNumber) this.instance).setValue(value);
                return this;
            }

            public Builder clearValue() {
                copyOnWrite();
                ((ValueNumber) this.instance).clearValue();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
            public boolean hasSubtitle() {
                return ((ValueNumber) this.instance).hasSubtitle();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
            public Label getSubtitle() {
                return ((ValueNumber) this.instance).getSubtitle();
            }

            public Builder setSubtitle(Label value) {
                copyOnWrite();
                ((ValueNumber) this.instance).setSubtitle(value);
                return this;
            }

            public Builder setSubtitle(Label.Builder builderForValue) {
                copyOnWrite();
                ((ValueNumber) this.instance).setSubtitle(builderForValue.build());
                return this;
            }

            public Builder mergeSubtitle(Label value) {
                copyOnWrite();
                ((ValueNumber) this.instance).mergeSubtitle(value);
                return this;
            }

            public Builder clearSubtitle() {
                copyOnWrite();
                ((ValueNumber) this.instance).clearSubtitle();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
            public boolean hasTitle() {
                return ((ValueNumber) this.instance).hasTitle();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
            public Label getTitle() {
                return ((ValueNumber) this.instance).getTitle();
            }

            public Builder setTitle(Label value) {
                copyOnWrite();
                ((ValueNumber) this.instance).setTitle(value);
                return this;
            }

            public Builder setTitle(Label.Builder builderForValue) {
                copyOnWrite();
                ((ValueNumber) this.instance).setTitle(builderForValue.build());
                return this;
            }

            public Builder mergeTitle(Label value) {
                copyOnWrite();
                ((ValueNumber) this.instance).mergeTitle(value);
                return this;
            }

            public Builder clearTitle() {
                copyOnWrite();
                ((ValueNumber) this.instance).clearTitle();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
            public boolean hasUnit() {
                return ((ValueNumber) this.instance).hasUnit();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueNumberOrBuilder
            public Label getUnit() {
                return ((ValueNumber) this.instance).getUnit();
            }

            public Builder setUnit(Label value) {
                copyOnWrite();
                ((ValueNumber) this.instance).setUnit(value);
                return this;
            }

            public Builder setUnit(Label.Builder builderForValue) {
                copyOnWrite();
                ((ValueNumber) this.instance).setUnit(builderForValue.build());
                return this;
            }

            public Builder mergeUnit(Label value) {
                copyOnWrite();
                ((ValueNumber) this.instance).mergeUnit(value);
                return this;
            }

            public Builder clearUnit() {
                copyOnWrite();
                ((ValueNumber) this.instance).clearUnit();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ValueNumber();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "value_", "subtitle_", "title_", "unit_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0004\u0000\u0001\u0001\u0004\u0004\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဉ\u0001\u0003ဉ\u0002\u0004ဉ\u0003", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ValueNumber> parser = PARSER;
                    if (parser == null) {
                        synchronized (ValueNumber.class) {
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
            ValueNumber defaultInstance = new ValueNumber();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ValueNumber.class, defaultInstance);
        }

        public static ValueNumber getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ValueNumber> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ValueDate extends GeneratedMessageLite<ValueDate, Builder> implements ValueDateOrBuilder {
        public static final int CURRENTDATE_FIELD_NUMBER = 2;
        private static final ValueDate DEFAULT_INSTANCE;
        public static final int MAXDATE_FIELD_NUMBER = 4;
        public static final int MINDATE_FIELD_NUMBER = 3;
        private static volatile Parser<ValueDate> PARSER = null;
        public static final int SUBTITLE_FIELD_NUMBER = 1;
        private int bitField0_;
        private Date currentDate_;
        private Date maxDate_;
        private Date minDate_;
        private Label subtitle_;

        private ValueDate() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
        public boolean hasSubtitle() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
        public Label getSubtitle() {
            return this.subtitle_ == null ? Label.getDefaultInstance() : this.subtitle_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSubtitle(Label value) {
            value.getClass();
            this.subtitle_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSubtitle(Label value) {
            value.getClass();
            if (this.subtitle_ != null && this.subtitle_ != Label.getDefaultInstance()) {
                this.subtitle_ = Label.newBuilder(this.subtitle_).mergeFrom((Label.Builder) value).buildPartial();
            } else {
                this.subtitle_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSubtitle() {
            this.subtitle_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
        public boolean hasCurrentDate() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
        public Date getCurrentDate() {
            return this.currentDate_ == null ? Date.getDefaultInstance() : this.currentDate_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCurrentDate(Date value) {
            value.getClass();
            this.currentDate_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeCurrentDate(Date value) {
            value.getClass();
            if (this.currentDate_ != null && this.currentDate_ != Date.getDefaultInstance()) {
                this.currentDate_ = Date.newBuilder(this.currentDate_).mergeFrom((Date.Builder) value).buildPartial();
            } else {
                this.currentDate_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCurrentDate() {
            this.currentDate_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
        public boolean hasMinDate() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
        public Date getMinDate() {
            return this.minDate_ == null ? Date.getDefaultInstance() : this.minDate_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMinDate(Date value) {
            value.getClass();
            this.minDate_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeMinDate(Date value) {
            value.getClass();
            if (this.minDate_ != null && this.minDate_ != Date.getDefaultInstance()) {
                this.minDate_ = Date.newBuilder(this.minDate_).mergeFrom((Date.Builder) value).buildPartial();
            } else {
                this.minDate_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMinDate() {
            this.minDate_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
        public boolean hasMaxDate() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
        public Date getMaxDate() {
            return this.maxDate_ == null ? Date.getDefaultInstance() : this.maxDate_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMaxDate(Date value) {
            value.getClass();
            this.maxDate_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeMaxDate(Date value) {
            value.getClass();
            if (this.maxDate_ != null && this.maxDate_ != Date.getDefaultInstance()) {
                this.maxDate_ = Date.newBuilder(this.maxDate_).mergeFrom((Date.Builder) value).buildPartial();
            } else {
                this.maxDate_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMaxDate() {
            this.maxDate_ = null;
            this.bitField0_ &= -9;
        }

        public static ValueDate parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ValueDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueDate parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueDate parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ValueDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueDate parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueDate parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ValueDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueDate parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueDate parseFrom(InputStream input) throws IOException {
            return (ValueDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueDate parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ValueDate parseDelimitedFrom(InputStream input) throws IOException {
            return (ValueDate) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueDate parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueDate) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ValueDate parseFrom(CodedInputStream input) throws IOException {
            return (ValueDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueDate parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ValueDate prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ValueDate, Builder> implements ValueDateOrBuilder {
            private Builder() {
                super(ValueDate.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
            public boolean hasSubtitle() {
                return ((ValueDate) this.instance).hasSubtitle();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
            public Label getSubtitle() {
                return ((ValueDate) this.instance).getSubtitle();
            }

            public Builder setSubtitle(Label value) {
                copyOnWrite();
                ((ValueDate) this.instance).setSubtitle(value);
                return this;
            }

            public Builder setSubtitle(Label.Builder builderForValue) {
                copyOnWrite();
                ((ValueDate) this.instance).setSubtitle(builderForValue.build());
                return this;
            }

            public Builder mergeSubtitle(Label value) {
                copyOnWrite();
                ((ValueDate) this.instance).mergeSubtitle(value);
                return this;
            }

            public Builder clearSubtitle() {
                copyOnWrite();
                ((ValueDate) this.instance).clearSubtitle();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
            public boolean hasCurrentDate() {
                return ((ValueDate) this.instance).hasCurrentDate();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
            public Date getCurrentDate() {
                return ((ValueDate) this.instance).getCurrentDate();
            }

            public Builder setCurrentDate(Date value) {
                copyOnWrite();
                ((ValueDate) this.instance).setCurrentDate(value);
                return this;
            }

            public Builder setCurrentDate(Date.Builder builderForValue) {
                copyOnWrite();
                ((ValueDate) this.instance).setCurrentDate(builderForValue.build());
                return this;
            }

            public Builder mergeCurrentDate(Date value) {
                copyOnWrite();
                ((ValueDate) this.instance).mergeCurrentDate(value);
                return this;
            }

            public Builder clearCurrentDate() {
                copyOnWrite();
                ((ValueDate) this.instance).clearCurrentDate();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
            public boolean hasMinDate() {
                return ((ValueDate) this.instance).hasMinDate();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
            public Date getMinDate() {
                return ((ValueDate) this.instance).getMinDate();
            }

            public Builder setMinDate(Date value) {
                copyOnWrite();
                ((ValueDate) this.instance).setMinDate(value);
                return this;
            }

            public Builder setMinDate(Date.Builder builderForValue) {
                copyOnWrite();
                ((ValueDate) this.instance).setMinDate(builderForValue.build());
                return this;
            }

            public Builder mergeMinDate(Date value) {
                copyOnWrite();
                ((ValueDate) this.instance).mergeMinDate(value);
                return this;
            }

            public Builder clearMinDate() {
                copyOnWrite();
                ((ValueDate) this.instance).clearMinDate();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
            public boolean hasMaxDate() {
                return ((ValueDate) this.instance).hasMaxDate();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueDateOrBuilder
            public Date getMaxDate() {
                return ((ValueDate) this.instance).getMaxDate();
            }

            public Builder setMaxDate(Date value) {
                copyOnWrite();
                ((ValueDate) this.instance).setMaxDate(value);
                return this;
            }

            public Builder setMaxDate(Date.Builder builderForValue) {
                copyOnWrite();
                ((ValueDate) this.instance).setMaxDate(builderForValue.build());
                return this;
            }

            public Builder mergeMaxDate(Date value) {
                copyOnWrite();
                ((ValueDate) this.instance).mergeMaxDate(value);
                return this;
            }

            public Builder clearMaxDate() {
                copyOnWrite();
                ((ValueDate) this.instance).clearMaxDate();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ValueDate();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "subtitle_", "currentDate_", "minDate_", "maxDate_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0004\u0000\u0001\u0001\u0004\u0004\u0000\u0000\u0000\u0001ဉ\u0000\u0002ဉ\u0001\u0003ဉ\u0002\u0004ဉ\u0003", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ValueDate> parser = PARSER;
                    if (parser == null) {
                        synchronized (ValueDate.class) {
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
            ValueDate defaultInstance = new ValueDate();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ValueDate.class, defaultInstance);
        }

        public static ValueDate getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ValueDate> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ValueHeight extends GeneratedMessageLite<ValueHeight, Builder> implements ValueHeightOrBuilder {
        private static final ValueHeight DEFAULT_INSTANCE;
        private static volatile Parser<ValueHeight> PARSER = null;
        public static final int SUBTITLE_FIELD_NUMBER = 1;
        public static final int UNIT_FIELD_NUMBER = 3;
        public static final int VALUE_FIELD_NUMBER = 2;
        private int bitField0_;
        private Label subtitle_;
        private int unit_;
        private int value_;

        private ValueHeight() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
        public boolean hasSubtitle() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
        public Label getSubtitle() {
            return this.subtitle_ == null ? Label.getDefaultInstance() : this.subtitle_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSubtitle(Label value) {
            value.getClass();
            this.subtitle_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSubtitle(Label value) {
            value.getClass();
            if (this.subtitle_ != null && this.subtitle_ != Label.getDefaultInstance()) {
                this.subtitle_ = Label.newBuilder(this.subtitle_).mergeFrom((Label.Builder) value).buildPartial();
            } else {
                this.subtitle_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSubtitle() {
            this.subtitle_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
        public boolean hasValue() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
        public int getValue() {
            return this.value_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setValue(int value) {
            this.bitField0_ |= 2;
            this.value_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearValue() {
            this.bitField0_ &= -3;
            this.value_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
        public boolean hasUnit() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
        public int getUnit() {
            return this.unit_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnit(int value) {
            this.bitField0_ |= 4;
            this.unit_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnit() {
            this.bitField0_ &= -5;
            this.unit_ = 0;
        }

        public static ValueHeight parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ValueHeight) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueHeight parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueHeight) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueHeight parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ValueHeight) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueHeight parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueHeight) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueHeight parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ValueHeight) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ValueHeight parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ValueHeight) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ValueHeight parseFrom(InputStream input) throws IOException {
            return (ValueHeight) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueHeight parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueHeight) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ValueHeight parseDelimitedFrom(InputStream input) throws IOException {
            return (ValueHeight) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueHeight parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueHeight) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ValueHeight parseFrom(CodedInputStream input) throws IOException {
            return (ValueHeight) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ValueHeight parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ValueHeight) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ValueHeight prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ValueHeight, Builder> implements ValueHeightOrBuilder {
            private Builder() {
                super(ValueHeight.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
            public boolean hasSubtitle() {
                return ((ValueHeight) this.instance).hasSubtitle();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
            public Label getSubtitle() {
                return ((ValueHeight) this.instance).getSubtitle();
            }

            public Builder setSubtitle(Label value) {
                copyOnWrite();
                ((ValueHeight) this.instance).setSubtitle(value);
                return this;
            }

            public Builder setSubtitle(Label.Builder builderForValue) {
                copyOnWrite();
                ((ValueHeight) this.instance).setSubtitle(builderForValue.build());
                return this;
            }

            public Builder mergeSubtitle(Label value) {
                copyOnWrite();
                ((ValueHeight) this.instance).mergeSubtitle(value);
                return this;
            }

            public Builder clearSubtitle() {
                copyOnWrite();
                ((ValueHeight) this.instance).clearSubtitle();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
            public boolean hasValue() {
                return ((ValueHeight) this.instance).hasValue();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
            public int getValue() {
                return ((ValueHeight) this.instance).getValue();
            }

            public Builder setValue(int value) {
                copyOnWrite();
                ((ValueHeight) this.instance).setValue(value);
                return this;
            }

            public Builder clearValue() {
                copyOnWrite();
                ((ValueHeight) this.instance).clearValue();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
            public boolean hasUnit() {
                return ((ValueHeight) this.instance).hasUnit();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ValueHeightOrBuilder
            public int getUnit() {
                return ((ValueHeight) this.instance).getUnit();
            }

            public Builder setUnit(int value) {
                copyOnWrite();
                ((ValueHeight) this.instance).setUnit(value);
                return this;
            }

            public Builder clearUnit() {
                copyOnWrite();
                ((ValueHeight) this.instance).clearUnit();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ValueHeight();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "subtitle_", "value_", "unit_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0003\u0000\u0001\u0001\u0003\u0003\u0000\u0000\u0000\u0001ဉ\u0000\u0002ဋ\u0001\u0003ဋ\u0002", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ValueHeight> parser = PARSER;
                    if (parser == null) {
                        synchronized (ValueHeight.class) {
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
            ValueHeight defaultInstance = new ValueHeight();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ValueHeight.class, defaultInstance);
        }

        public static ValueHeight getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ValueHeight> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class Date extends GeneratedMessageLite<Date, Builder> implements DateOrBuilder {
        public static final int DAY_FIELD_NUMBER = 2;
        private static final Date DEFAULT_INSTANCE;
        public static final int MONTH_FIELD_NUMBER = 1;
        private static volatile Parser<Date> PARSER = null;
        public static final int YEAR_FIELD_NUMBER = 3;
        private int bitField0_;
        private int day_;
        private int month_;
        private int year_;

        private Date() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
        public boolean hasMonth() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
        public int getMonth() {
            return this.month_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMonth(int value) {
            this.bitField0_ |= 1;
            this.month_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMonth() {
            this.bitField0_ &= -2;
            this.month_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
        public boolean hasDay() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
        public int getDay() {
            return this.day_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setDay(int value) {
            this.bitField0_ |= 2;
            this.day_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearDay() {
            this.bitField0_ &= -3;
            this.day_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
        public boolean hasYear() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
        public int getYear() {
            return this.year_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setYear(int value) {
            this.bitField0_ |= 4;
            this.year_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearYear() {
            this.bitField0_ &= -5;
            this.year_ = 0;
        }

        public static Date parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Date) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Date parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Date) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Date parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Date) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Date parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Date) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Date parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Date) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Date parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Date) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Date parseFrom(InputStream input) throws IOException {
            return (Date) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Date parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Date) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Date parseDelimitedFrom(InputStream input) throws IOException {
            return (Date) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Date parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Date) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Date parseFrom(CodedInputStream input) throws IOException {
            return (Date) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Date parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Date) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Date prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Date, Builder> implements DateOrBuilder {
            private Builder() {
                super(Date.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
            public boolean hasMonth() {
                return ((Date) this.instance).hasMonth();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
            public int getMonth() {
                return ((Date) this.instance).getMonth();
            }

            public Builder setMonth(int value) {
                copyOnWrite();
                ((Date) this.instance).setMonth(value);
                return this;
            }

            public Builder clearMonth() {
                copyOnWrite();
                ((Date) this.instance).clearMonth();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
            public boolean hasDay() {
                return ((Date) this.instance).hasDay();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
            public int getDay() {
                return ((Date) this.instance).getDay();
            }

            public Builder setDay(int value) {
                copyOnWrite();
                ((Date) this.instance).setDay(value);
                return this;
            }

            public Builder clearDay() {
                copyOnWrite();
                ((Date) this.instance).clearDay();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
            public boolean hasYear() {
                return ((Date) this.instance).hasYear();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.DateOrBuilder
            public int getYear() {
                return ((Date) this.instance).getYear();
            }

            public Builder setYear(int value) {
                copyOnWrite();
                ((Date) this.instance).setYear(value);
                return this;
            }

            public Builder clearYear() {
                copyOnWrite();
                ((Date) this.instance).clearYear();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Date();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "month_", "day_", "year_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0003\u0000\u0001\u0001\u0003\u0003\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဋ\u0001\u0003ဋ\u0002", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Date> parser = PARSER;
                    if (parser == null) {
                        synchronized (Date.class) {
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
            Date defaultInstance = new Date();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Date.class, defaultInstance);
        }

        public static Date getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Date> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ChangeRequest extends GeneratedMessageLite<ChangeRequest, Builder> implements ChangeRequestOrBuilder {
        private static final ChangeRequest DEFAULT_INSTANCE;
        public static final int ENTRYID_FIELD_NUMBER = 2;
        public static final int HEIGHT_FIELD_NUMBER = 15;
        public static final int NEWDATE_FIELD_NUMBER = 12;
        public static final int NUMBER_FIELD_NUMBER = 8;
        public static final int OPTION_FIELD_NUMBER = 4;
        private static volatile Parser<ChangeRequest> PARSER = null;
        public static final int POSITION_FIELD_NUMBER = 11;
        public static final int SCREENID_FIELD_NUMBER = 1;
        public static final int SWITCH_FIELD_NUMBER = 3;
        public static final int TEXT_FIELD_NUMBER = 14;
        public static final int TIME_FIELD_NUMBER = 6;
        private int bitField0_;
        private int entryId_;
        private Height height_;
        private byte memoizedIsInitialized = 2;
        private NewDate newDate_;
        private Number number_;
        private Option option_;
        private Position position_;
        private int screenId_;
        private Switch switch_;
        private Text text_;
        private Time time_;

        /* loaded from: classes7.dex */
        public interface HeightOrBuilder extends MessageLiteOrBuilder {
            int getUnit();

            int getValue();

            boolean hasUnit();

            boolean hasValue();
        }

        /* loaded from: classes7.dex */
        public interface NewDateOrBuilder extends MessageLiteOrBuilder {
            Date getValue();

            boolean hasValue();
        }

        /* loaded from: classes7.dex */
        public interface NumberOrBuilder extends MessageLiteOrBuilder {
            int getValue();

            boolean hasValue();
        }

        /* loaded from: classes7.dex */
        public interface OptionOrBuilder extends MessageLiteOrBuilder {
            int getIndex();

            boolean hasIndex();
        }

        /* loaded from: classes7.dex */
        public interface PositionOrBuilder extends MessageLiteOrBuilder {
            boolean getDelete();

            int getIndex();

            boolean hasDelete();

            boolean hasIndex();
        }

        /* loaded from: classes7.dex */
        public interface SwitchOrBuilder extends MessageLiteOrBuilder {
            boolean getValue();

            boolean hasValue();
        }

        /* loaded from: classes7.dex */
        public interface TextOrBuilder extends MessageLiteOrBuilder {
            String getValue();

            ByteString getValueBytes();

            boolean hasValue();
        }

        /* loaded from: classes7.dex */
        public interface TimeOrBuilder extends MessageLiteOrBuilder {
            int getSeconds();

            boolean hasSeconds();
        }

        private ChangeRequest() {
        }

        /* loaded from: classes7.dex */
        public static final class Switch extends GeneratedMessageLite<Switch, Builder> implements SwitchOrBuilder {
            private static final Switch DEFAULT_INSTANCE;
            private static volatile Parser<Switch> PARSER = null;
            public static final int VALUE_FIELD_NUMBER = 1;
            private int bitField0_;
            private byte memoizedIsInitialized = 2;
            private boolean value_;

            private Switch() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.SwitchOrBuilder
            public boolean hasValue() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.SwitchOrBuilder
            public boolean getValue() {
                return this.value_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setValue(boolean value) {
                this.bitField0_ |= 1;
                this.value_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearValue() {
                this.bitField0_ &= -2;
                this.value_ = false;
            }

            public static Switch parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Switch parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Switch parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Switch parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Switch parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Switch parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Switch parseFrom(InputStream input) throws IOException {
                return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Switch parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Switch parseDelimitedFrom(InputStream input) throws IOException {
                return (Switch) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static Switch parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Switch) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Switch parseFrom(CodedInputStream input) throws IOException {
                return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Switch parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Switch) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(Switch prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<Switch, Builder> implements SwitchOrBuilder {
                private Builder() {
                    super(Switch.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.SwitchOrBuilder
                public boolean hasValue() {
                    return ((Switch) this.instance).hasValue();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.SwitchOrBuilder
                public boolean getValue() {
                    return ((Switch) this.instance).getValue();
                }

                public Builder setValue(boolean value) {
                    copyOnWrite();
                    ((Switch) this.instance).setValue(value);
                    return this;
                }

                public Builder clearValue() {
                    copyOnWrite();
                    ((Switch) this.instance).clearValue();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new Switch();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "value_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0001\u0001ᔇ\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<Switch> parser = PARSER;
                        if (parser == null) {
                            synchronized (Switch.class) {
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
                Switch defaultInstance = new Switch();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(Switch.class, defaultInstance);
            }

            public static Switch getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<Switch> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class Option extends GeneratedMessageLite<Option, Builder> implements OptionOrBuilder {
            private static final Option DEFAULT_INSTANCE;
            public static final int INDEX_FIELD_NUMBER = 1;
            private static volatile Parser<Option> PARSER;
            private int bitField0_;
            private int index_;

            private Option() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.OptionOrBuilder
            public boolean hasIndex() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.OptionOrBuilder
            public int getIndex() {
                return this.index_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setIndex(int value) {
                this.bitField0_ |= 1;
                this.index_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearIndex() {
                this.bitField0_ &= -2;
                this.index_ = 0;
            }

            public static Option parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (Option) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Option parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Option) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Option parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (Option) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Option parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Option) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Option parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (Option) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Option parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Option) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Option parseFrom(InputStream input) throws IOException {
                return (Option) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Option parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Option) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Option parseDelimitedFrom(InputStream input) throws IOException {
                return (Option) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static Option parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Option) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Option parseFrom(CodedInputStream input) throws IOException {
                return (Option) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Option parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Option) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(Option prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<Option, Builder> implements OptionOrBuilder {
                private Builder() {
                    super(Option.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.OptionOrBuilder
                public boolean hasIndex() {
                    return ((Option) this.instance).hasIndex();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.OptionOrBuilder
                public int getIndex() {
                    return ((Option) this.instance).getIndex();
                }

                public Builder setIndex(int value) {
                    copyOnWrite();
                    ((Option) this.instance).setIndex(value);
                    return this;
                }

                public Builder clearIndex() {
                    copyOnWrite();
                    ((Option) this.instance).clearIndex();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new Option();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "index_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001ဋ\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<Option> parser = PARSER;
                        if (parser == null) {
                            synchronized (Option.class) {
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
                Option defaultInstance = new Option();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(Option.class, defaultInstance);
            }

            public static Option getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<Option> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class Time extends GeneratedMessageLite<Time, Builder> implements TimeOrBuilder {
            private static final Time DEFAULT_INSTANCE;
            private static volatile Parser<Time> PARSER = null;
            public static final int SECONDS_FIELD_NUMBER = 1;
            private int bitField0_;
            private int seconds_;

            private Time() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.TimeOrBuilder
            public boolean hasSeconds() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.TimeOrBuilder
            public int getSeconds() {
                return this.seconds_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setSeconds(int value) {
                this.bitField0_ |= 1;
                this.seconds_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearSeconds() {
                this.bitField0_ &= -2;
                this.seconds_ = 0;
            }

            public static Time parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (Time) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Time parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Time) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Time parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (Time) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Time parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Time) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Time parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (Time) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Time parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Time) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Time parseFrom(InputStream input) throws IOException {
                return (Time) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Time parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Time) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Time parseDelimitedFrom(InputStream input) throws IOException {
                return (Time) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static Time parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Time) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Time parseFrom(CodedInputStream input) throws IOException {
                return (Time) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Time parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Time) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(Time prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<Time, Builder> implements TimeOrBuilder {
                private Builder() {
                    super(Time.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.TimeOrBuilder
                public boolean hasSeconds() {
                    return ((Time) this.instance).hasSeconds();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.TimeOrBuilder
                public int getSeconds() {
                    return ((Time) this.instance).getSeconds();
                }

                public Builder setSeconds(int value) {
                    copyOnWrite();
                    ((Time) this.instance).setSeconds(value);
                    return this;
                }

                public Builder clearSeconds() {
                    copyOnWrite();
                    ((Time) this.instance).clearSeconds();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new Time();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "seconds_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001ဋ\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<Time> parser = PARSER;
                        if (parser == null) {
                            synchronized (Time.class) {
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
                Time defaultInstance = new Time();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(Time.class, defaultInstance);
            }

            public static Time getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<Time> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class Number extends GeneratedMessageLite<Number, Builder> implements NumberOrBuilder {
            private static final Number DEFAULT_INSTANCE;
            private static volatile Parser<Number> PARSER = null;
            public static final int VALUE_FIELD_NUMBER = 1;
            private int bitField0_;
            private int value_;

            private Number() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.NumberOrBuilder
            public boolean hasValue() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.NumberOrBuilder
            public int getValue() {
                return this.value_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setValue(int value) {
                this.bitField0_ |= 1;
                this.value_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearValue() {
                this.bitField0_ &= -2;
                this.value_ = 0;
            }

            public static Number parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (Number) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Number parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Number) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Number parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (Number) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Number parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Number) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Number parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (Number) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Number parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Number) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Number parseFrom(InputStream input) throws IOException {
                return (Number) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Number parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Number) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Number parseDelimitedFrom(InputStream input) throws IOException {
                return (Number) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static Number parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Number) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Number parseFrom(CodedInputStream input) throws IOException {
                return (Number) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Number parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Number) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(Number prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<Number, Builder> implements NumberOrBuilder {
                private Builder() {
                    super(Number.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.NumberOrBuilder
                public boolean hasValue() {
                    return ((Number) this.instance).hasValue();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.NumberOrBuilder
                public int getValue() {
                    return ((Number) this.instance).getValue();
                }

                public Builder setValue(int value) {
                    copyOnWrite();
                    ((Number) this.instance).setValue(value);
                    return this;
                }

                public Builder clearValue() {
                    copyOnWrite();
                    ((Number) this.instance).clearValue();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new Number();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "value_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001ဋ\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<Number> parser = PARSER;
                        if (parser == null) {
                            synchronized (Number.class) {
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
                Number defaultInstance = new Number();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(Number.class, defaultInstance);
            }

            public static Number getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<Number> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class Position extends GeneratedMessageLite<Position, Builder> implements PositionOrBuilder {
            private static final Position DEFAULT_INSTANCE;
            public static final int DELETE_FIELD_NUMBER = 2;
            public static final int INDEX_FIELD_NUMBER = 1;
            private static volatile Parser<Position> PARSER;
            private int bitField0_;
            private boolean delete_;
            private int index_;

            private Position() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.PositionOrBuilder
            public boolean hasIndex() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.PositionOrBuilder
            public int getIndex() {
                return this.index_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setIndex(int value) {
                this.bitField0_ |= 1;
                this.index_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearIndex() {
                this.bitField0_ &= -2;
                this.index_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.PositionOrBuilder
            public boolean hasDelete() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.PositionOrBuilder
            public boolean getDelete() {
                return this.delete_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setDelete(boolean value) {
                this.bitField0_ |= 2;
                this.delete_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearDelete() {
                this.bitField0_ &= -3;
                this.delete_ = false;
            }

            public static Position parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (Position) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Position parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Position) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Position parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (Position) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Position parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Position) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Position parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (Position) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Position parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Position) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Position parseFrom(InputStream input) throws IOException {
                return (Position) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Position parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Position) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Position parseDelimitedFrom(InputStream input) throws IOException {
                return (Position) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static Position parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Position) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Position parseFrom(CodedInputStream input) throws IOException {
                return (Position) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Position parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Position) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(Position prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<Position, Builder> implements PositionOrBuilder {
                private Builder() {
                    super(Position.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.PositionOrBuilder
                public boolean hasIndex() {
                    return ((Position) this.instance).hasIndex();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.PositionOrBuilder
                public int getIndex() {
                    return ((Position) this.instance).getIndex();
                }

                public Builder setIndex(int value) {
                    copyOnWrite();
                    ((Position) this.instance).setIndex(value);
                    return this;
                }

                public Builder clearIndex() {
                    copyOnWrite();
                    ((Position) this.instance).clearIndex();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.PositionOrBuilder
                public boolean hasDelete() {
                    return ((Position) this.instance).hasDelete();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.PositionOrBuilder
                public boolean getDelete() {
                    return ((Position) this.instance).getDelete();
                }

                public Builder setDelete(boolean value) {
                    copyOnWrite();
                    ((Position) this.instance).setDelete(value);
                    return this;
                }

                public Builder clearDelete() {
                    copyOnWrite();
                    ((Position) this.instance).clearDelete();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new Position();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "index_", "delete_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဇ\u0001", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<Position> parser = PARSER;
                        if (parser == null) {
                            synchronized (Position.class) {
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
                Position defaultInstance = new Position();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(Position.class, defaultInstance);
            }

            public static Position getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<Position> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class NewDate extends GeneratedMessageLite<NewDate, Builder> implements NewDateOrBuilder {
            private static final NewDate DEFAULT_INSTANCE;
            private static volatile Parser<NewDate> PARSER = null;
            public static final int VALUE_FIELD_NUMBER = 1;
            private int bitField0_;
            private Date value_;

            private NewDate() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.NewDateOrBuilder
            public boolean hasValue() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.NewDateOrBuilder
            public Date getValue() {
                return this.value_ == null ? Date.getDefaultInstance() : this.value_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setValue(Date value) {
                value.getClass();
                this.value_ = value;
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void mergeValue(Date value) {
                value.getClass();
                if (this.value_ != null && this.value_ != Date.getDefaultInstance()) {
                    this.value_ = Date.newBuilder(this.value_).mergeFrom((Date.Builder) value).buildPartial();
                } else {
                    this.value_ = value;
                }
                this.bitField0_ |= 1;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearValue() {
                this.value_ = null;
                this.bitField0_ &= -2;
            }

            public static NewDate parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (NewDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static NewDate parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (NewDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static NewDate parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (NewDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static NewDate parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (NewDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static NewDate parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (NewDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static NewDate parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (NewDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static NewDate parseFrom(InputStream input) throws IOException {
                return (NewDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static NewDate parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (NewDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static NewDate parseDelimitedFrom(InputStream input) throws IOException {
                return (NewDate) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static NewDate parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (NewDate) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static NewDate parseFrom(CodedInputStream input) throws IOException {
                return (NewDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static NewDate parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (NewDate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(NewDate prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<NewDate, Builder> implements NewDateOrBuilder {
                private Builder() {
                    super(NewDate.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.NewDateOrBuilder
                public boolean hasValue() {
                    return ((NewDate) this.instance).hasValue();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.NewDateOrBuilder
                public Date getValue() {
                    return ((NewDate) this.instance).getValue();
                }

                public Builder setValue(Date value) {
                    copyOnWrite();
                    ((NewDate) this.instance).setValue(value);
                    return this;
                }

                public Builder setValue(Date.Builder builderForValue) {
                    copyOnWrite();
                    ((NewDate) this.instance).setValue(builderForValue.build());
                    return this;
                }

                public Builder mergeValue(Date value) {
                    copyOnWrite();
                    ((NewDate) this.instance).mergeValue(value);
                    return this;
                }

                public Builder clearValue() {
                    copyOnWrite();
                    ((NewDate) this.instance).clearValue();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new NewDate();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "value_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001ဉ\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<NewDate> parser = PARSER;
                        if (parser == null) {
                            synchronized (NewDate.class) {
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
                NewDate defaultInstance = new NewDate();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(NewDate.class, defaultInstance);
            }

            public static NewDate getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<NewDate> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class Text extends GeneratedMessageLite<Text, Builder> implements TextOrBuilder {
            private static final Text DEFAULT_INSTANCE;
            private static volatile Parser<Text> PARSER = null;
            public static final int VALUE_FIELD_NUMBER = 1;
            private int bitField0_;
            private String value_ = "";

            private Text() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.TextOrBuilder
            public boolean hasValue() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.TextOrBuilder
            public String getValue() {
                return this.value_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.TextOrBuilder
            public ByteString getValueBytes() {
                return ByteString.copyFromUtf8(this.value_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setValue(String value) {
                value.getClass();
                this.bitField0_ |= 1;
                this.value_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearValue() {
                this.bitField0_ &= -2;
                this.value_ = getDefaultInstance().getValue();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setValueBytes(ByteString value) {
                this.value_ = value.toStringUtf8();
                this.bitField0_ |= 1;
            }

            public static Text parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (Text) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Text parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Text) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Text parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (Text) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Text parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Text) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Text parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (Text) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Text parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Text) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Text parseFrom(InputStream input) throws IOException {
                return (Text) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Text parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Text) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Text parseDelimitedFrom(InputStream input) throws IOException {
                return (Text) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static Text parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Text) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Text parseFrom(CodedInputStream input) throws IOException {
                return (Text) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Text parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Text) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(Text prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<Text, Builder> implements TextOrBuilder {
                private Builder() {
                    super(Text.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.TextOrBuilder
                public boolean hasValue() {
                    return ((Text) this.instance).hasValue();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.TextOrBuilder
                public String getValue() {
                    return ((Text) this.instance).getValue();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.TextOrBuilder
                public ByteString getValueBytes() {
                    return ((Text) this.instance).getValueBytes();
                }

                public Builder setValue(String value) {
                    copyOnWrite();
                    ((Text) this.instance).setValue(value);
                    return this;
                }

                public Builder clearValue() {
                    copyOnWrite();
                    ((Text) this.instance).clearValue();
                    return this;
                }

                public Builder setValueBytes(ByteString value) {
                    copyOnWrite();
                    ((Text) this.instance).setValueBytes(value);
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new Text();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "value_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0001\u0000\u0001\u0001\u0001\u0001\u0000\u0000\u0000\u0001ဈ\u0000", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<Text> parser = PARSER;
                        if (parser == null) {
                            synchronized (Text.class) {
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
                Text defaultInstance = new Text();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(Text.class, defaultInstance);
            }

            public static Text getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<Text> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class Height extends GeneratedMessageLite<Height, Builder> implements HeightOrBuilder {
            private static final Height DEFAULT_INSTANCE;
            private static volatile Parser<Height> PARSER = null;
            public static final int UNIT_FIELD_NUMBER = 2;
            public static final int VALUE_FIELD_NUMBER = 1;
            private int bitField0_;
            private int unit_;
            private int value_;

            private Height() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.HeightOrBuilder
            public boolean hasValue() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.HeightOrBuilder
            public int getValue() {
                return this.value_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setValue(int value) {
                this.bitField0_ |= 1;
                this.value_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearValue() {
                this.bitField0_ &= -2;
                this.value_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.HeightOrBuilder
            public boolean hasUnit() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.HeightOrBuilder
            public int getUnit() {
                return this.unit_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setUnit(int value) {
                this.bitField0_ |= 2;
                this.unit_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearUnit() {
                this.bitField0_ &= -3;
                this.unit_ = 0;
            }

            public static Height parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (Height) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Height parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Height) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Height parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (Height) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Height parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Height) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Height parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (Height) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static Height parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (Height) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static Height parseFrom(InputStream input) throws IOException {
                return (Height) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Height parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Height) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Height parseDelimitedFrom(InputStream input) throws IOException {
                return (Height) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static Height parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Height) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Height parseFrom(CodedInputStream input) throws IOException {
                return (Height) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static Height parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (Height) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(Height prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<Height, Builder> implements HeightOrBuilder {
                private Builder() {
                    super(Height.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.HeightOrBuilder
                public boolean hasValue() {
                    return ((Height) this.instance).hasValue();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.HeightOrBuilder
                public int getValue() {
                    return ((Height) this.instance).getValue();
                }

                public Builder setValue(int value) {
                    copyOnWrite();
                    ((Height) this.instance).setValue(value);
                    return this;
                }

                public Builder clearValue() {
                    copyOnWrite();
                    ((Height) this.instance).clearValue();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.HeightOrBuilder
                public boolean hasUnit() {
                    return ((Height) this.instance).hasUnit();
                }

                @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequest.HeightOrBuilder
                public int getUnit() {
                    return ((Height) this.instance).getUnit();
                }

                public Builder setUnit(int value) {
                    copyOnWrite();
                    ((Height) this.instance).setUnit(value);
                    return this;
                }

                public Builder clearUnit() {
                    copyOnWrite();
                    ((Height) this.instance).clearUnit();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new Height();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "value_", "unit_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဋ\u0001", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<Height> parser = PARSER;
                        if (parser == null) {
                            synchronized (Height.class) {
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
                Height defaultInstance = new Height();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(Height.class, defaultInstance);
            }

            public static Height getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<Height> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public boolean hasScreenId() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public int getScreenId() {
            return this.screenId_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setScreenId(int value) {
            this.bitField0_ |= 1;
            this.screenId_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearScreenId() {
            this.bitField0_ &= -2;
            this.screenId_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public boolean hasEntryId() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public int getEntryId() {
            return this.entryId_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setEntryId(int value) {
            this.bitField0_ |= 2;
            this.entryId_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearEntryId() {
            this.bitField0_ &= -3;
            this.entryId_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public boolean hasSwitch() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public Switch getSwitch() {
            return this.switch_ == null ? Switch.getDefaultInstance() : this.switch_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSwitch(Switch value) {
            value.getClass();
            this.switch_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSwitch(Switch value) {
            value.getClass();
            if (this.switch_ != null && this.switch_ != Switch.getDefaultInstance()) {
                this.switch_ = Switch.newBuilder(this.switch_).mergeFrom((Switch.Builder) value).buildPartial();
            } else {
                this.switch_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSwitch() {
            this.switch_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public boolean hasOption() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public Option getOption() {
            return this.option_ == null ? Option.getDefaultInstance() : this.option_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setOption(Option value) {
            value.getClass();
            this.option_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeOption(Option value) {
            value.getClass();
            if (this.option_ != null && this.option_ != Option.getDefaultInstance()) {
                this.option_ = Option.newBuilder(this.option_).mergeFrom((Option.Builder) value).buildPartial();
            } else {
                this.option_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearOption() {
            this.option_ = null;
            this.bitField0_ &= -9;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public boolean hasTime() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public Time getTime() {
            return this.time_ == null ? Time.getDefaultInstance() : this.time_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTime(Time value) {
            value.getClass();
            this.time_ = value;
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeTime(Time value) {
            value.getClass();
            if (this.time_ != null && this.time_ != Time.getDefaultInstance()) {
                this.time_ = Time.newBuilder(this.time_).mergeFrom((Time.Builder) value).buildPartial();
            } else {
                this.time_ = value;
            }
            this.bitField0_ |= 16;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTime() {
            this.time_ = null;
            this.bitField0_ &= -17;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public boolean hasNumber() {
            return (this.bitField0_ & 32) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public Number getNumber() {
            return this.number_ == null ? Number.getDefaultInstance() : this.number_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setNumber(Number value) {
            value.getClass();
            this.number_ = value;
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeNumber(Number value) {
            value.getClass();
            if (this.number_ != null && this.number_ != Number.getDefaultInstance()) {
                this.number_ = Number.newBuilder(this.number_).mergeFrom((Number.Builder) value).buildPartial();
            } else {
                this.number_ = value;
            }
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearNumber() {
            this.number_ = null;
            this.bitField0_ &= -33;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public boolean hasPosition() {
            return (this.bitField0_ & 64) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public Position getPosition() {
            return this.position_ == null ? Position.getDefaultInstance() : this.position_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setPosition(Position value) {
            value.getClass();
            this.position_ = value;
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergePosition(Position value) {
            value.getClass();
            if (this.position_ != null && this.position_ != Position.getDefaultInstance()) {
                this.position_ = Position.newBuilder(this.position_).mergeFrom((Position.Builder) value).buildPartial();
            } else {
                this.position_ = value;
            }
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearPosition() {
            this.position_ = null;
            this.bitField0_ &= -65;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public boolean hasNewDate() {
            return (this.bitField0_ & 128) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public NewDate getNewDate() {
            return this.newDate_ == null ? NewDate.getDefaultInstance() : this.newDate_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setNewDate(NewDate value) {
            value.getClass();
            this.newDate_ = value;
            this.bitField0_ |= 128;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeNewDate(NewDate value) {
            value.getClass();
            if (this.newDate_ != null && this.newDate_ != NewDate.getDefaultInstance()) {
                this.newDate_ = NewDate.newBuilder(this.newDate_).mergeFrom((NewDate.Builder) value).buildPartial();
            } else {
                this.newDate_ = value;
            }
            this.bitField0_ |= 128;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearNewDate() {
            this.newDate_ = null;
            this.bitField0_ &= -129;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public boolean hasText() {
            return (this.bitField0_ & 256) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public Text getText() {
            return this.text_ == null ? Text.getDefaultInstance() : this.text_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setText(Text value) {
            value.getClass();
            this.text_ = value;
            this.bitField0_ |= 256;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeText(Text value) {
            value.getClass();
            if (this.text_ != null && this.text_ != Text.getDefaultInstance()) {
                this.text_ = Text.newBuilder(this.text_).mergeFrom((Text.Builder) value).buildPartial();
            } else {
                this.text_ = value;
            }
            this.bitField0_ |= 256;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearText() {
            this.text_ = null;
            this.bitField0_ &= -257;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public boolean hasHeight() {
            return (this.bitField0_ & 512) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
        public Height getHeight() {
            return this.height_ == null ? Height.getDefaultInstance() : this.height_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setHeight(Height value) {
            value.getClass();
            this.height_ = value;
            this.bitField0_ |= 512;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeHeight(Height value) {
            value.getClass();
            if (this.height_ != null && this.height_ != Height.getDefaultInstance()) {
                this.height_ = Height.newBuilder(this.height_).mergeFrom((Height.Builder) value).buildPartial();
            } else {
                this.height_ = value;
            }
            this.bitField0_ |= 512;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearHeight() {
            this.height_ = null;
            this.bitField0_ &= -513;
        }

        public static ChangeRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ChangeRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ChangeRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ChangeRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ChangeRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ChangeRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ChangeRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ChangeRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ChangeRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ChangeRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ChangeRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ChangeRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ChangeRequest parseFrom(InputStream input) throws IOException {
            return (ChangeRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ChangeRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ChangeRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ChangeRequest parseDelimitedFrom(InputStream input) throws IOException {
            return (ChangeRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ChangeRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ChangeRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ChangeRequest parseFrom(CodedInputStream input) throws IOException {
            return (ChangeRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ChangeRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ChangeRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ChangeRequest prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ChangeRequest, Builder> implements ChangeRequestOrBuilder {
            private Builder() {
                super(ChangeRequest.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public boolean hasScreenId() {
                return ((ChangeRequest) this.instance).hasScreenId();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public int getScreenId() {
                return ((ChangeRequest) this.instance).getScreenId();
            }

            public Builder setScreenId(int value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setScreenId(value);
                return this;
            }

            public Builder clearScreenId() {
                copyOnWrite();
                ((ChangeRequest) this.instance).clearScreenId();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public boolean hasEntryId() {
                return ((ChangeRequest) this.instance).hasEntryId();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public int getEntryId() {
                return ((ChangeRequest) this.instance).getEntryId();
            }

            public Builder setEntryId(int value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setEntryId(value);
                return this;
            }

            public Builder clearEntryId() {
                copyOnWrite();
                ((ChangeRequest) this.instance).clearEntryId();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public boolean hasSwitch() {
                return ((ChangeRequest) this.instance).hasSwitch();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public Switch getSwitch() {
                return ((ChangeRequest) this.instance).getSwitch();
            }

            public Builder setSwitch(Switch value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setSwitch(value);
                return this;
            }

            public Builder setSwitch(Switch.Builder builderForValue) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setSwitch(builderForValue.build());
                return this;
            }

            public Builder mergeSwitch(Switch value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).mergeSwitch(value);
                return this;
            }

            public Builder clearSwitch() {
                copyOnWrite();
                ((ChangeRequest) this.instance).clearSwitch();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public boolean hasOption() {
                return ((ChangeRequest) this.instance).hasOption();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public Option getOption() {
                return ((ChangeRequest) this.instance).getOption();
            }

            public Builder setOption(Option value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setOption(value);
                return this;
            }

            public Builder setOption(Option.Builder builderForValue) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setOption(builderForValue.build());
                return this;
            }

            public Builder mergeOption(Option value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).mergeOption(value);
                return this;
            }

            public Builder clearOption() {
                copyOnWrite();
                ((ChangeRequest) this.instance).clearOption();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public boolean hasTime() {
                return ((ChangeRequest) this.instance).hasTime();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public Time getTime() {
                return ((ChangeRequest) this.instance).getTime();
            }

            public Builder setTime(Time value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setTime(value);
                return this;
            }

            public Builder setTime(Time.Builder builderForValue) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setTime(builderForValue.build());
                return this;
            }

            public Builder mergeTime(Time value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).mergeTime(value);
                return this;
            }

            public Builder clearTime() {
                copyOnWrite();
                ((ChangeRequest) this.instance).clearTime();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public boolean hasNumber() {
                return ((ChangeRequest) this.instance).hasNumber();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public Number getNumber() {
                return ((ChangeRequest) this.instance).getNumber();
            }

            public Builder setNumber(Number value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setNumber(value);
                return this;
            }

            public Builder setNumber(Number.Builder builderForValue) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setNumber(builderForValue.build());
                return this;
            }

            public Builder mergeNumber(Number value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).mergeNumber(value);
                return this;
            }

            public Builder clearNumber() {
                copyOnWrite();
                ((ChangeRequest) this.instance).clearNumber();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public boolean hasPosition() {
                return ((ChangeRequest) this.instance).hasPosition();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public Position getPosition() {
                return ((ChangeRequest) this.instance).getPosition();
            }

            public Builder setPosition(Position value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setPosition(value);
                return this;
            }

            public Builder setPosition(Position.Builder builderForValue) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setPosition(builderForValue.build());
                return this;
            }

            public Builder mergePosition(Position value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).mergePosition(value);
                return this;
            }

            public Builder clearPosition() {
                copyOnWrite();
                ((ChangeRequest) this.instance).clearPosition();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public boolean hasNewDate() {
                return ((ChangeRequest) this.instance).hasNewDate();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public NewDate getNewDate() {
                return ((ChangeRequest) this.instance).getNewDate();
            }

            public Builder setNewDate(NewDate value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setNewDate(value);
                return this;
            }

            public Builder setNewDate(NewDate.Builder builderForValue) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setNewDate(builderForValue.build());
                return this;
            }

            public Builder mergeNewDate(NewDate value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).mergeNewDate(value);
                return this;
            }

            public Builder clearNewDate() {
                copyOnWrite();
                ((ChangeRequest) this.instance).clearNewDate();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public boolean hasText() {
                return ((ChangeRequest) this.instance).hasText();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public Text getText() {
                return ((ChangeRequest) this.instance).getText();
            }

            public Builder setText(Text value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setText(value);
                return this;
            }

            public Builder setText(Text.Builder builderForValue) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setText(builderForValue.build());
                return this;
            }

            public Builder mergeText(Text value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).mergeText(value);
                return this;
            }

            public Builder clearText() {
                copyOnWrite();
                ((ChangeRequest) this.instance).clearText();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public boolean hasHeight() {
                return ((ChangeRequest) this.instance).hasHeight();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeRequestOrBuilder
            public Height getHeight() {
                return ((ChangeRequest) this.instance).getHeight();
            }

            public Builder setHeight(Height value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setHeight(value);
                return this;
            }

            public Builder setHeight(Height.Builder builderForValue) {
                copyOnWrite();
                ((ChangeRequest) this.instance).setHeight(builderForValue.build());
                return this;
            }

            public Builder mergeHeight(Height value) {
                copyOnWrite();
                ((ChangeRequest) this.instance).mergeHeight(value);
                return this;
            }

            public Builder clearHeight() {
                copyOnWrite();
                ((ChangeRequest) this.instance).clearHeight();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ChangeRequest();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "screenId_", "entryId_", "switch_", "option_", "time_", "number_", "position_", "newDate_", "text_", "height_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\n\u0000\u0001\u0001\u000f\n\u0000\u0000\u0001\u0001ဋ\u0000\u0002ဋ\u0001\u0003ᐉ\u0002\u0004ဉ\u0003\u0006ဉ\u0004\bဉ\u0005\u000bဉ\u0006\fဉ\u0007\u000eဉ\b\u000fဉ\t", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ChangeRequest> parser = PARSER;
                    if (parser == null) {
                        synchronized (ChangeRequest.class) {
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
            ChangeRequest defaultInstance = new ChangeRequest();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ChangeRequest.class, defaultInstance);
        }

        public static ChangeRequest getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ChangeRequest> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class ChangeResponse extends GeneratedMessageLite<ChangeResponse, Builder> implements ChangeResponseOrBuilder {
        private static final ChangeResponse DEFAULT_INSTANCE;
        private static volatile Parser<ChangeResponse> PARSER = null;
        public static final int SHOULDRETURN_FIELD_NUMBER = 5;
        public static final int STATE_FIELD_NUMBER = 3;
        public static final int STATUS_FIELD_NUMBER = 1;
        private int bitField0_;
        private boolean shouldReturn_;
        private ScreenState state_;
        private int status_;

        private ChangeResponse() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
        public boolean hasStatus() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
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

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
        public boolean hasState() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
        public ScreenState getState() {
            return this.state_ == null ? ScreenState.getDefaultInstance() : this.state_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setState(ScreenState value) {
            value.getClass();
            this.state_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeState(ScreenState value) {
            value.getClass();
            if (this.state_ != null && this.state_ != ScreenState.getDefaultInstance()) {
                this.state_ = ScreenState.newBuilder(this.state_).mergeFrom((ScreenState.Builder) value).buildPartial();
            } else {
                this.state_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearState() {
            this.state_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
        public boolean hasShouldReturn() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
        public boolean getShouldReturn() {
            return this.shouldReturn_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setShouldReturn(boolean value) {
            this.bitField0_ |= 4;
            this.shouldReturn_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearShouldReturn() {
            this.bitField0_ &= -5;
            this.shouldReturn_ = false;
        }

        public static ChangeResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (ChangeResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ChangeResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ChangeResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ChangeResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (ChangeResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ChangeResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ChangeResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ChangeResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (ChangeResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static ChangeResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (ChangeResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static ChangeResponse parseFrom(InputStream input) throws IOException {
            return (ChangeResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ChangeResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ChangeResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ChangeResponse parseDelimitedFrom(InputStream input) throws IOException {
            return (ChangeResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static ChangeResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ChangeResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static ChangeResponse parseFrom(CodedInputStream input) throws IOException {
            return (ChangeResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static ChangeResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (ChangeResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(ChangeResponse prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<ChangeResponse, Builder> implements ChangeResponseOrBuilder {
            private Builder() {
                super(ChangeResponse.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
            public boolean hasStatus() {
                return ((ChangeResponse) this.instance).hasStatus();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
            public ResponseStatus getStatus() {
                return ((ChangeResponse) this.instance).getStatus();
            }

            public Builder setStatus(ResponseStatus value) {
                copyOnWrite();
                ((ChangeResponse) this.instance).setStatus(value);
                return this;
            }

            public Builder clearStatus() {
                copyOnWrite();
                ((ChangeResponse) this.instance).clearStatus();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
            public boolean hasState() {
                return ((ChangeResponse) this.instance).hasState();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
            public ScreenState getState() {
                return ((ChangeResponse) this.instance).getState();
            }

            public Builder setState(ScreenState value) {
                copyOnWrite();
                ((ChangeResponse) this.instance).setState(value);
                return this;
            }

            public Builder setState(ScreenState.Builder builderForValue) {
                copyOnWrite();
                ((ChangeResponse) this.instance).setState(builderForValue.build());
                return this;
            }

            public Builder mergeState(ScreenState value) {
                copyOnWrite();
                ((ChangeResponse) this.instance).mergeState(value);
                return this;
            }

            public Builder clearState() {
                copyOnWrite();
                ((ChangeResponse) this.instance).clearState();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
            public boolean hasShouldReturn() {
                return ((ChangeResponse) this.instance).hasShouldReturn();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.ChangeResponseOrBuilder
            public boolean getShouldReturn() {
                return ((ChangeResponse) this.instance).getShouldReturn();
            }

            public Builder setShouldReturn(boolean value) {
                copyOnWrite();
                ((ChangeResponse) this.instance).setShouldReturn(value);
                return this;
            }

            public Builder clearShouldReturn() {
                copyOnWrite();
                ((ChangeResponse) this.instance).clearShouldReturn();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new ChangeResponse();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "status_", ResponseStatus.internalGetVerifier(), "state_", "shouldReturn_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0003\u0000\u0001\u0001\u0005\u0003\u0000\u0000\u0000\u0001᠌\u0000\u0003ဉ\u0001\u0005ဇ\u0002", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<ChangeResponse> parser = PARSER;
                    if (parser == null) {
                        synchronized (ChangeResponse.class) {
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
            ChangeResponse defaultInstance = new ChangeResponse();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(ChangeResponse.class, defaultInstance);
        }

        public static ChangeResponse getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<ChangeResponse> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class InitRequest extends GeneratedMessageLite<InitRequest, Builder> implements InitRequestOrBuilder {
        private static final InitRequest DEFAULT_INSTANCE;
        public static final int LANGUAGE_FIELD_NUMBER = 1;
        private static volatile Parser<InitRequest> PARSER = null;
        public static final int REGION_FIELD_NUMBER = 2;
        private int bitField0_;
        private String language_ = "";
        private String region_ = "";

        private InitRequest() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
        public boolean hasLanguage() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
        public String getLanguage() {
            return this.language_;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
        public ByteString getLanguageBytes() {
            return ByteString.copyFromUtf8(this.language_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLanguage(String value) {
            value.getClass();
            this.bitField0_ |= 1;
            this.language_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearLanguage() {
            this.bitField0_ &= -2;
            this.language_ = getDefaultInstance().getLanguage();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLanguageBytes(ByteString value) {
            this.language_ = value.toStringUtf8();
            this.bitField0_ |= 1;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
        public boolean hasRegion() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
        public String getRegion() {
            return this.region_;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
        public ByteString getRegionBytes() {
            return ByteString.copyFromUtf8(this.region_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setRegion(String value) {
            value.getClass();
            this.bitField0_ |= 2;
            this.region_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearRegion() {
            this.bitField0_ &= -3;
            this.region_ = getDefaultInstance().getRegion();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setRegionBytes(ByteString value) {
            this.region_ = value.toStringUtf8();
            this.bitField0_ |= 2;
        }

        public static InitRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (InitRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static InitRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (InitRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static InitRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (InitRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static InitRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (InitRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static InitRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (InitRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static InitRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (InitRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static InitRequest parseFrom(InputStream input) throws IOException {
            return (InitRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static InitRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (InitRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static InitRequest parseDelimitedFrom(InputStream input) throws IOException {
            return (InitRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static InitRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (InitRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static InitRequest parseFrom(CodedInputStream input) throws IOException {
            return (InitRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static InitRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (InitRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(InitRequest prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<InitRequest, Builder> implements InitRequestOrBuilder {
            private Builder() {
                super(InitRequest.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
            public boolean hasLanguage() {
                return ((InitRequest) this.instance).hasLanguage();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
            public String getLanguage() {
                return ((InitRequest) this.instance).getLanguage();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
            public ByteString getLanguageBytes() {
                return ((InitRequest) this.instance).getLanguageBytes();
            }

            public Builder setLanguage(String value) {
                copyOnWrite();
                ((InitRequest) this.instance).setLanguage(value);
                return this;
            }

            public Builder clearLanguage() {
                copyOnWrite();
                ((InitRequest) this.instance).clearLanguage();
                return this;
            }

            public Builder setLanguageBytes(ByteString value) {
                copyOnWrite();
                ((InitRequest) this.instance).setLanguageBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
            public boolean hasRegion() {
                return ((InitRequest) this.instance).hasRegion();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
            public String getRegion() {
                return ((InitRequest) this.instance).getRegion();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitRequestOrBuilder
            public ByteString getRegionBytes() {
                return ((InitRequest) this.instance).getRegionBytes();
            }

            public Builder setRegion(String value) {
                copyOnWrite();
                ((InitRequest) this.instance).setRegion(value);
                return this;
            }

            public Builder clearRegion() {
                copyOnWrite();
                ((InitRequest) this.instance).clearRegion();
                return this;
            }

            public Builder setRegionBytes(ByteString value) {
                copyOnWrite();
                ((InitRequest) this.instance).setRegionBytes(value);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new InitRequest();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "language_", "region_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဈ\u0000\u0002ဈ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<InitRequest> parser = PARSER;
                    if (parser == null) {
                        synchronized (InitRequest.class) {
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
            InitRequest defaultInstance = new InitRequest();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(InitRequest.class, defaultInstance);
        }

        public static InitRequest getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<InitRequest> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class InitResponse extends GeneratedMessageLite<InitResponse, Builder> implements InitResponseOrBuilder {
        private static final InitResponse DEFAULT_INSTANCE;
        private static volatile Parser<InitResponse> PARSER = null;
        public static final int UNK1_FIELD_NUMBER = 1;
        public static final int UNK2_FIELD_NUMBER = 2;
        private int bitField0_;
        private String unk1_ = "";
        private String unk2_ = "";

        private InitResponse() {
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
        public boolean hasUnk1() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
        public String getUnk1() {
            return this.unk1_;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
        public ByteString getUnk1Bytes() {
            return ByteString.copyFromUtf8(this.unk1_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk1(String value) {
            value.getClass();
            this.bitField0_ |= 1;
            this.unk1_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk1() {
            this.bitField0_ &= -2;
            this.unk1_ = getDefaultInstance().getUnk1();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk1Bytes(ByteString value) {
            this.unk1_ = value.toStringUtf8();
            this.bitField0_ |= 1;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
        public boolean hasUnk2() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
        public String getUnk2() {
            return this.unk2_;
        }

        @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
        public ByteString getUnk2Bytes() {
            return ByteString.copyFromUtf8(this.unk2_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk2(String value) {
            value.getClass();
            this.bitField0_ |= 2;
            this.unk2_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk2() {
            this.bitField0_ &= -3;
            this.unk2_ = getDefaultInstance().getUnk2();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk2Bytes(ByteString value) {
            this.unk2_ = value.toStringUtf8();
            this.bitField0_ |= 2;
        }

        public static InitResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (InitResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static InitResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (InitResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static InitResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (InitResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static InitResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (InitResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static InitResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (InitResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static InitResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (InitResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static InitResponse parseFrom(InputStream input) throws IOException {
            return (InitResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static InitResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (InitResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static InitResponse parseDelimitedFrom(InputStream input) throws IOException {
            return (InitResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static InitResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (InitResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static InitResponse parseFrom(CodedInputStream input) throws IOException {
            return (InitResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static InitResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (InitResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(InitResponse prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<InitResponse, Builder> implements InitResponseOrBuilder {
            private Builder() {
                super(InitResponse.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
            public boolean hasUnk1() {
                return ((InitResponse) this.instance).hasUnk1();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
            public String getUnk1() {
                return ((InitResponse) this.instance).getUnk1();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
            public ByteString getUnk1Bytes() {
                return ((InitResponse) this.instance).getUnk1Bytes();
            }

            public Builder setUnk1(String value) {
                copyOnWrite();
                ((InitResponse) this.instance).setUnk1(value);
                return this;
            }

            public Builder clearUnk1() {
                copyOnWrite();
                ((InitResponse) this.instance).clearUnk1();
                return this;
            }

            public Builder setUnk1Bytes(ByteString value) {
                copyOnWrite();
                ((InitResponse) this.instance).setUnk1Bytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
            public boolean hasUnk2() {
                return ((InitResponse) this.instance).hasUnk2();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
            public String getUnk2() {
                return ((InitResponse) this.instance).getUnk2();
            }

            @Override // id.icapps.savera.proto.garmin.GdiSettingsService.InitResponseOrBuilder
            public ByteString getUnk2Bytes() {
                return ((InitResponse) this.instance).getUnk2Bytes();
            }

            public Builder setUnk2(String value) {
                copyOnWrite();
                ((InitResponse) this.instance).setUnk2(value);
                return this;
            }

            public Builder clearUnk2() {
                copyOnWrite();
                ((InitResponse) this.instance).clearUnk2();
                return this;
            }

            public Builder setUnk2Bytes(ByteString value) {
                copyOnWrite();
                ((InitResponse) this.instance).setUnk2Bytes(value);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new InitResponse();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "unk1_", "unk2_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဈ\u0000\u0002ဈ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<InitResponse> parser = PARSER;
                    if (parser == null) {
                        synchronized (InitResponse.class) {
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
            InitResponse defaultInstance = new InitResponse();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(InitResponse.class, defaultInstance);
        }

        public static InitResponse getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<InitResponse> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

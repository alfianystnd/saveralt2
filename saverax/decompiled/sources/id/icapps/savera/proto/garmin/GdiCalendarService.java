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
public final class GdiCalendarService {

    /* loaded from: classes7.dex */
    public interface CalendarServiceOrBuilder extends MessageLiteOrBuilder {
        CalendarService.CalendarServiceRequest getCalendarRequest();

        CalendarService.CalendarServiceResponse getCalendarResponse();

        boolean hasCalendarRequest();

        boolean hasCalendarResponse();
    }

    private GdiCalendarService() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes7.dex */
    public static final class CalendarService extends GeneratedMessageLite<CalendarService, Builder> implements CalendarServiceOrBuilder {
        public static final int CALENDAR_REQUEST_FIELD_NUMBER = 1;
        public static final int CALENDAR_RESPONSE_FIELD_NUMBER = 2;
        private static final CalendarService DEFAULT_INSTANCE;
        private static volatile Parser<CalendarService> PARSER;
        private int bitField0_;
        private CalendarServiceRequest calendarRequest_;
        private CalendarServiceResponse calendarResponse_;

        /* loaded from: classes7.dex */
        public interface CalendarEventOrBuilder extends MessageLiteOrBuilder {
            boolean getAllDay();

            String getDescription();

            ByteString getDescriptionBytes();

            int getEndDate();

            String getLocation();

            ByteString getLocationBytes();

            String getOrganizer();

            ByteString getOrganizerBytes();

            int getReminderTimeInSecs(int i);

            int getReminderTimeInSecsCount();

            List<Integer> getReminderTimeInSecsList();

            int getStartDate();

            String getTitle();

            ByteString getTitleBytes();

            boolean hasAllDay();

            boolean hasDescription();

            boolean hasEndDate();

            boolean hasLocation();

            boolean hasOrganizer();

            boolean hasStartDate();

            boolean hasTitle();
        }

        /* loaded from: classes7.dex */
        public interface CalendarServiceRequestOrBuilder extends MessageLiteOrBuilder {
            int getBegin();

            int getEnd();

            boolean getIncludeAllDay();

            boolean getIncludeDescription();

            boolean getIncludeEndDate();

            boolean getIncludeLocation();

            boolean getIncludeOrganizer();

            boolean getIncludeStartDate();

            boolean getIncludeTitle();

            int getMaxDescriptionLength();

            int getMaxEvents();

            int getMaxLocationLength();

            int getMaxOrganizerLength();

            int getMaxTitleLength();

            boolean hasBegin();

            boolean hasEnd();

            boolean hasIncludeAllDay();

            boolean hasIncludeDescription();

            boolean hasIncludeEndDate();

            boolean hasIncludeLocation();

            boolean hasIncludeOrganizer();

            boolean hasIncludeStartDate();

            boolean hasIncludeTitle();

            boolean hasMaxDescriptionLength();

            boolean hasMaxEvents();

            boolean hasMaxLocationLength();

            boolean hasMaxOrganizerLength();

            boolean hasMaxTitleLength();
        }

        /* loaded from: classes7.dex */
        public interface CalendarServiceResponseOrBuilder extends MessageLiteOrBuilder {
            CalendarEvent getCalendarEvent(int i);

            int getCalendarEventCount();

            List<CalendarEvent> getCalendarEventList();

            CalendarServiceResponse.ResponseStatus getStatus();

            boolean hasStatus();
        }

        private CalendarService() {
        }

        /* loaded from: classes7.dex */
        public static final class CalendarServiceRequest extends GeneratedMessageLite<CalendarServiceRequest, Builder> implements CalendarServiceRequestOrBuilder {
            public static final int BEGIN_FIELD_NUMBER = 1;
            private static final CalendarServiceRequest DEFAULT_INSTANCE;
            public static final int END_FIELD_NUMBER = 2;
            public static final int INCLUDE_ALL_DAY_FIELD_NUMBER = 9;
            public static final int INCLUDE_DESCRIPTION_FIELD_NUMBER = 6;
            public static final int INCLUDE_END_DATE_FIELD_NUMBER = 8;
            public static final int INCLUDE_LOCATION_FIELD_NUMBER = 5;
            public static final int INCLUDE_ORGANIZER_FIELD_NUMBER = 3;
            public static final int INCLUDE_START_DATE_FIELD_NUMBER = 7;
            public static final int INCLUDE_TITLE_FIELD_NUMBER = 4;
            public static final int MAX_DESCRIPTION_LENGTH_FIELD_NUMBER = 13;
            public static final int MAX_EVENTS_FIELD_NUMBER = 14;
            public static final int MAX_LOCATION_LENGTH_FIELD_NUMBER = 12;
            public static final int MAX_ORGANIZER_LENGTH_FIELD_NUMBER = 10;
            public static final int MAX_TITLE_LENGTH_FIELD_NUMBER = 11;
            private static volatile Parser<CalendarServiceRequest> PARSER;
            private int begin_;
            private int bitField0_;
            private int end_;
            private boolean includeAllDay_;
            private boolean includeDescription_;
            private boolean includeEndDate_;
            private boolean includeOrganizer_;
            private int maxDescriptionLength_;
            private int maxEvents_;
            private int maxLocationLength_;
            private int maxOrganizerLength_;
            private int maxTitleLength_;
            private boolean includeTitle_ = true;
            private boolean includeLocation_ = true;
            private boolean includeStartDate_ = true;

            private CalendarServiceRequest() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasBegin() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public int getBegin() {
                return this.begin_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setBegin(int value) {
                this.bitField0_ |= 1;
                this.begin_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearBegin() {
                this.bitField0_ &= -2;
                this.begin_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasEnd() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public int getEnd() {
                return this.end_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setEnd(int value) {
                this.bitField0_ |= 2;
                this.end_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearEnd() {
                this.bitField0_ &= -3;
                this.end_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasIncludeOrganizer() {
                return (this.bitField0_ & 4) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean getIncludeOrganizer() {
                return this.includeOrganizer_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setIncludeOrganizer(boolean value) {
                this.bitField0_ |= 4;
                this.includeOrganizer_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearIncludeOrganizer() {
                this.bitField0_ &= -5;
                this.includeOrganizer_ = false;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasIncludeTitle() {
                return (this.bitField0_ & 8) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean getIncludeTitle() {
                return this.includeTitle_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setIncludeTitle(boolean value) {
                this.bitField0_ |= 8;
                this.includeTitle_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearIncludeTitle() {
                this.bitField0_ &= -9;
                this.includeTitle_ = true;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasIncludeLocation() {
                return (this.bitField0_ & 16) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean getIncludeLocation() {
                return this.includeLocation_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setIncludeLocation(boolean value) {
                this.bitField0_ |= 16;
                this.includeLocation_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearIncludeLocation() {
                this.bitField0_ &= -17;
                this.includeLocation_ = true;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasIncludeDescription() {
                return (this.bitField0_ & 32) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean getIncludeDescription() {
                return this.includeDescription_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setIncludeDescription(boolean value) {
                this.bitField0_ |= 32;
                this.includeDescription_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearIncludeDescription() {
                this.bitField0_ &= -33;
                this.includeDescription_ = false;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasIncludeStartDate() {
                return (this.bitField0_ & 64) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean getIncludeStartDate() {
                return this.includeStartDate_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setIncludeStartDate(boolean value) {
                this.bitField0_ |= 64;
                this.includeStartDate_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearIncludeStartDate() {
                this.bitField0_ &= -65;
                this.includeStartDate_ = true;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasIncludeEndDate() {
                return (this.bitField0_ & 128) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean getIncludeEndDate() {
                return this.includeEndDate_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setIncludeEndDate(boolean value) {
                this.bitField0_ |= 128;
                this.includeEndDate_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearIncludeEndDate() {
                this.bitField0_ &= -129;
                this.includeEndDate_ = false;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasIncludeAllDay() {
                return (this.bitField0_ & 256) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean getIncludeAllDay() {
                return this.includeAllDay_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setIncludeAllDay(boolean value) {
                this.bitField0_ |= 256;
                this.includeAllDay_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearIncludeAllDay() {
                this.bitField0_ &= -257;
                this.includeAllDay_ = false;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasMaxOrganizerLength() {
                return (this.bitField0_ & 512) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public int getMaxOrganizerLength() {
                return this.maxOrganizerLength_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setMaxOrganizerLength(int value) {
                this.bitField0_ |= 512;
                this.maxOrganizerLength_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearMaxOrganizerLength() {
                this.bitField0_ &= -513;
                this.maxOrganizerLength_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasMaxTitleLength() {
                return (this.bitField0_ & 1024) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public int getMaxTitleLength() {
                return this.maxTitleLength_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setMaxTitleLength(int value) {
                this.bitField0_ |= 1024;
                this.maxTitleLength_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearMaxTitleLength() {
                this.bitField0_ &= -1025;
                this.maxTitleLength_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasMaxLocationLength() {
                return (this.bitField0_ & 2048) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public int getMaxLocationLength() {
                return this.maxLocationLength_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setMaxLocationLength(int value) {
                this.bitField0_ |= 2048;
                this.maxLocationLength_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearMaxLocationLength() {
                this.bitField0_ &= -2049;
                this.maxLocationLength_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasMaxDescriptionLength() {
                return (this.bitField0_ & 4096) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public int getMaxDescriptionLength() {
                return this.maxDescriptionLength_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setMaxDescriptionLength(int value) {
                this.bitField0_ |= 4096;
                this.maxDescriptionLength_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearMaxDescriptionLength() {
                this.bitField0_ &= -4097;
                this.maxDescriptionLength_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public boolean hasMaxEvents() {
                return (this.bitField0_ & 8192) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
            public int getMaxEvents() {
                return this.maxEvents_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setMaxEvents(int value) {
                this.bitField0_ |= 8192;
                this.maxEvents_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearMaxEvents() {
                this.bitField0_ &= -8193;
                this.maxEvents_ = 0;
            }

            public static CalendarServiceRequest parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (CalendarServiceRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static CalendarServiceRequest parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (CalendarServiceRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static CalendarServiceRequest parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (CalendarServiceRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static CalendarServiceRequest parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (CalendarServiceRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static CalendarServiceRequest parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (CalendarServiceRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static CalendarServiceRequest parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (CalendarServiceRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static CalendarServiceRequest parseFrom(InputStream input) throws IOException {
                return (CalendarServiceRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static CalendarServiceRequest parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (CalendarServiceRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static CalendarServiceRequest parseDelimitedFrom(InputStream input) throws IOException {
                return (CalendarServiceRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static CalendarServiceRequest parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (CalendarServiceRequest) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static CalendarServiceRequest parseFrom(CodedInputStream input) throws IOException {
                return (CalendarServiceRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static CalendarServiceRequest parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (CalendarServiceRequest) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(CalendarServiceRequest prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<CalendarServiceRequest, Builder> implements CalendarServiceRequestOrBuilder {
                private Builder() {
                    super(CalendarServiceRequest.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasBegin() {
                    return ((CalendarServiceRequest) this.instance).hasBegin();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public int getBegin() {
                    return ((CalendarServiceRequest) this.instance).getBegin();
                }

                public Builder setBegin(int value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setBegin(value);
                    return this;
                }

                public Builder clearBegin() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearBegin();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasEnd() {
                    return ((CalendarServiceRequest) this.instance).hasEnd();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public int getEnd() {
                    return ((CalendarServiceRequest) this.instance).getEnd();
                }

                public Builder setEnd(int value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setEnd(value);
                    return this;
                }

                public Builder clearEnd() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearEnd();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasIncludeOrganizer() {
                    return ((CalendarServiceRequest) this.instance).hasIncludeOrganizer();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean getIncludeOrganizer() {
                    return ((CalendarServiceRequest) this.instance).getIncludeOrganizer();
                }

                public Builder setIncludeOrganizer(boolean value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setIncludeOrganizer(value);
                    return this;
                }

                public Builder clearIncludeOrganizer() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearIncludeOrganizer();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasIncludeTitle() {
                    return ((CalendarServiceRequest) this.instance).hasIncludeTitle();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean getIncludeTitle() {
                    return ((CalendarServiceRequest) this.instance).getIncludeTitle();
                }

                public Builder setIncludeTitle(boolean value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setIncludeTitle(value);
                    return this;
                }

                public Builder clearIncludeTitle() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearIncludeTitle();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasIncludeLocation() {
                    return ((CalendarServiceRequest) this.instance).hasIncludeLocation();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean getIncludeLocation() {
                    return ((CalendarServiceRequest) this.instance).getIncludeLocation();
                }

                public Builder setIncludeLocation(boolean value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setIncludeLocation(value);
                    return this;
                }

                public Builder clearIncludeLocation() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearIncludeLocation();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasIncludeDescription() {
                    return ((CalendarServiceRequest) this.instance).hasIncludeDescription();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean getIncludeDescription() {
                    return ((CalendarServiceRequest) this.instance).getIncludeDescription();
                }

                public Builder setIncludeDescription(boolean value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setIncludeDescription(value);
                    return this;
                }

                public Builder clearIncludeDescription() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearIncludeDescription();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasIncludeStartDate() {
                    return ((CalendarServiceRequest) this.instance).hasIncludeStartDate();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean getIncludeStartDate() {
                    return ((CalendarServiceRequest) this.instance).getIncludeStartDate();
                }

                public Builder setIncludeStartDate(boolean value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setIncludeStartDate(value);
                    return this;
                }

                public Builder clearIncludeStartDate() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearIncludeStartDate();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasIncludeEndDate() {
                    return ((CalendarServiceRequest) this.instance).hasIncludeEndDate();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean getIncludeEndDate() {
                    return ((CalendarServiceRequest) this.instance).getIncludeEndDate();
                }

                public Builder setIncludeEndDate(boolean value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setIncludeEndDate(value);
                    return this;
                }

                public Builder clearIncludeEndDate() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearIncludeEndDate();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasIncludeAllDay() {
                    return ((CalendarServiceRequest) this.instance).hasIncludeAllDay();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean getIncludeAllDay() {
                    return ((CalendarServiceRequest) this.instance).getIncludeAllDay();
                }

                public Builder setIncludeAllDay(boolean value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setIncludeAllDay(value);
                    return this;
                }

                public Builder clearIncludeAllDay() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearIncludeAllDay();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasMaxOrganizerLength() {
                    return ((CalendarServiceRequest) this.instance).hasMaxOrganizerLength();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public int getMaxOrganizerLength() {
                    return ((CalendarServiceRequest) this.instance).getMaxOrganizerLength();
                }

                public Builder setMaxOrganizerLength(int value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setMaxOrganizerLength(value);
                    return this;
                }

                public Builder clearMaxOrganizerLength() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearMaxOrganizerLength();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasMaxTitleLength() {
                    return ((CalendarServiceRequest) this.instance).hasMaxTitleLength();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public int getMaxTitleLength() {
                    return ((CalendarServiceRequest) this.instance).getMaxTitleLength();
                }

                public Builder setMaxTitleLength(int value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setMaxTitleLength(value);
                    return this;
                }

                public Builder clearMaxTitleLength() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearMaxTitleLength();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasMaxLocationLength() {
                    return ((CalendarServiceRequest) this.instance).hasMaxLocationLength();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public int getMaxLocationLength() {
                    return ((CalendarServiceRequest) this.instance).getMaxLocationLength();
                }

                public Builder setMaxLocationLength(int value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setMaxLocationLength(value);
                    return this;
                }

                public Builder clearMaxLocationLength() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearMaxLocationLength();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasMaxDescriptionLength() {
                    return ((CalendarServiceRequest) this.instance).hasMaxDescriptionLength();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public int getMaxDescriptionLength() {
                    return ((CalendarServiceRequest) this.instance).getMaxDescriptionLength();
                }

                public Builder setMaxDescriptionLength(int value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setMaxDescriptionLength(value);
                    return this;
                }

                public Builder clearMaxDescriptionLength() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearMaxDescriptionLength();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public boolean hasMaxEvents() {
                    return ((CalendarServiceRequest) this.instance).hasMaxEvents();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceRequestOrBuilder
                public int getMaxEvents() {
                    return ((CalendarServiceRequest) this.instance).getMaxEvents();
                }

                public Builder setMaxEvents(int value) {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).setMaxEvents(value);
                    return this;
                }

                public Builder clearMaxEvents() {
                    copyOnWrite();
                    ((CalendarServiceRequest) this.instance).clearMaxEvents();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new CalendarServiceRequest();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "begin_", "end_", "includeOrganizer_", "includeTitle_", "includeLocation_", "includeDescription_", "includeStartDate_", "includeEndDate_", "includeAllDay_", "maxOrganizerLength_", "maxTitleLength_", "maxLocationLength_", "maxDescriptionLength_", "maxEvents_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u000e\u0000\u0001\u0001\u000e\u000e\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဋ\u0001\u0003ဇ\u0002\u0004ဇ\u0003\u0005ဇ\u0004\u0006ဇ\u0005\u0007ဇ\u0006\bဇ\u0007\tဇ\b\nဋ\t\u000bဋ\n\fဋ\u000b\rဋ\f\u000eဋ\r", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<CalendarServiceRequest> parser = PARSER;
                        if (parser == null) {
                            synchronized (CalendarServiceRequest.class) {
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
                CalendarServiceRequest defaultInstance = new CalendarServiceRequest();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(CalendarServiceRequest.class, defaultInstance);
            }

            public static CalendarServiceRequest getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<CalendarServiceRequest> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class CalendarServiceResponse extends GeneratedMessageLite<CalendarServiceResponse, Builder> implements CalendarServiceResponseOrBuilder {
            public static final int CALENDAR_EVENT_FIELD_NUMBER = 2;
            private static final CalendarServiceResponse DEFAULT_INSTANCE;
            private static volatile Parser<CalendarServiceResponse> PARSER = null;
            public static final int STATUS_FIELD_NUMBER = 1;
            private int bitField0_;
            private Internal.ProtobufList<CalendarEvent> calendarEvent_ = emptyProtobufList();
            private int status_;

            private CalendarServiceResponse() {
            }

            /* loaded from: classes7.dex */
            public enum ResponseStatus implements Internal.EnumLite {
                UNKNOWN_RESPONSE_STATUS(0),
                OK(1),
                INVALID_DATE_RANGE(2);

                public static final int INVALID_DATE_RANGE_VALUE = 2;
                public static final int OK_VALUE = 1;
                public static final int UNKNOWN_RESPONSE_STATUS_VALUE = 0;
                private static final Internal.EnumLiteMap<ResponseStatus> internalValueMap = new Internal.EnumLiteMap<ResponseStatus>() { // from class: id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceResponse.ResponseStatus.1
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
                            return INVALID_DATE_RANGE;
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

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceResponseOrBuilder
            public boolean hasStatus() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceResponseOrBuilder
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

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceResponseOrBuilder
            public List<CalendarEvent> getCalendarEventList() {
                return this.calendarEvent_;
            }

            public List<? extends CalendarEventOrBuilder> getCalendarEventOrBuilderList() {
                return this.calendarEvent_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceResponseOrBuilder
            public int getCalendarEventCount() {
                return this.calendarEvent_.size();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceResponseOrBuilder
            public CalendarEvent getCalendarEvent(int index) {
                return this.calendarEvent_.get(index);
            }

            public CalendarEventOrBuilder getCalendarEventOrBuilder(int index) {
                return this.calendarEvent_.get(index);
            }

            private void ensureCalendarEventIsMutable() {
                Internal.ProtobufList<CalendarEvent> tmp = this.calendarEvent_;
                if (!tmp.isModifiable()) {
                    this.calendarEvent_ = GeneratedMessageLite.mutableCopy(tmp);
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setCalendarEvent(int index, CalendarEvent value) {
                value.getClass();
                ensureCalendarEventIsMutable();
                this.calendarEvent_.set(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addCalendarEvent(CalendarEvent value) {
                value.getClass();
                ensureCalendarEventIsMutable();
                this.calendarEvent_.add(value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addCalendarEvent(int index, CalendarEvent value) {
                value.getClass();
                ensureCalendarEventIsMutable();
                this.calendarEvent_.add(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addAllCalendarEvent(Iterable<? extends CalendarEvent> values) {
                ensureCalendarEventIsMutable();
                AbstractMessageLite.addAll(values, this.calendarEvent_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearCalendarEvent() {
                this.calendarEvent_ = emptyProtobufList();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void removeCalendarEvent(int index) {
                ensureCalendarEventIsMutable();
                this.calendarEvent_.remove(index);
            }

            public static CalendarServiceResponse parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (CalendarServiceResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static CalendarServiceResponse parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (CalendarServiceResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static CalendarServiceResponse parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (CalendarServiceResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static CalendarServiceResponse parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (CalendarServiceResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static CalendarServiceResponse parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (CalendarServiceResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static CalendarServiceResponse parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (CalendarServiceResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static CalendarServiceResponse parseFrom(InputStream input) throws IOException {
                return (CalendarServiceResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static CalendarServiceResponse parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (CalendarServiceResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static CalendarServiceResponse parseDelimitedFrom(InputStream input) throws IOException {
                return (CalendarServiceResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static CalendarServiceResponse parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (CalendarServiceResponse) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static CalendarServiceResponse parseFrom(CodedInputStream input) throws IOException {
                return (CalendarServiceResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static CalendarServiceResponse parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (CalendarServiceResponse) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(CalendarServiceResponse prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<CalendarServiceResponse, Builder> implements CalendarServiceResponseOrBuilder {
                private Builder() {
                    super(CalendarServiceResponse.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceResponseOrBuilder
                public boolean hasStatus() {
                    return ((CalendarServiceResponse) this.instance).hasStatus();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceResponseOrBuilder
                public ResponseStatus getStatus() {
                    return ((CalendarServiceResponse) this.instance).getStatus();
                }

                public Builder setStatus(ResponseStatus value) {
                    copyOnWrite();
                    ((CalendarServiceResponse) this.instance).setStatus(value);
                    return this;
                }

                public Builder clearStatus() {
                    copyOnWrite();
                    ((CalendarServiceResponse) this.instance).clearStatus();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceResponseOrBuilder
                public List<CalendarEvent> getCalendarEventList() {
                    return DesugarCollections.unmodifiableList(((CalendarServiceResponse) this.instance).getCalendarEventList());
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceResponseOrBuilder
                public int getCalendarEventCount() {
                    return ((CalendarServiceResponse) this.instance).getCalendarEventCount();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarServiceResponseOrBuilder
                public CalendarEvent getCalendarEvent(int index) {
                    return ((CalendarServiceResponse) this.instance).getCalendarEvent(index);
                }

                public Builder setCalendarEvent(int index, CalendarEvent value) {
                    copyOnWrite();
                    ((CalendarServiceResponse) this.instance).setCalendarEvent(index, value);
                    return this;
                }

                public Builder setCalendarEvent(int index, CalendarEvent.Builder builderForValue) {
                    copyOnWrite();
                    ((CalendarServiceResponse) this.instance).setCalendarEvent(index, builderForValue.build());
                    return this;
                }

                public Builder addCalendarEvent(CalendarEvent value) {
                    copyOnWrite();
                    ((CalendarServiceResponse) this.instance).addCalendarEvent(value);
                    return this;
                }

                public Builder addCalendarEvent(int index, CalendarEvent value) {
                    copyOnWrite();
                    ((CalendarServiceResponse) this.instance).addCalendarEvent(index, value);
                    return this;
                }

                public Builder addCalendarEvent(CalendarEvent.Builder builderForValue) {
                    copyOnWrite();
                    ((CalendarServiceResponse) this.instance).addCalendarEvent(builderForValue.build());
                    return this;
                }

                public Builder addCalendarEvent(int index, CalendarEvent.Builder builderForValue) {
                    copyOnWrite();
                    ((CalendarServiceResponse) this.instance).addCalendarEvent(index, builderForValue.build());
                    return this;
                }

                public Builder addAllCalendarEvent(Iterable<? extends CalendarEvent> values) {
                    copyOnWrite();
                    ((CalendarServiceResponse) this.instance).addAllCalendarEvent(values);
                    return this;
                }

                public Builder clearCalendarEvent() {
                    copyOnWrite();
                    ((CalendarServiceResponse) this.instance).clearCalendarEvent();
                    return this;
                }

                public Builder removeCalendarEvent(int index) {
                    copyOnWrite();
                    ((CalendarServiceResponse) this.instance).removeCalendarEvent(index);
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new CalendarServiceResponse();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "status_", ResponseStatus.internalGetVerifier(), "calendarEvent_", CalendarEvent.class};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0001\u0000\u0001᠌\u0000\u0002\u001b", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<CalendarServiceResponse> parser = PARSER;
                        if (parser == null) {
                            synchronized (CalendarServiceResponse.class) {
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
                CalendarServiceResponse defaultInstance = new CalendarServiceResponse();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(CalendarServiceResponse.class, defaultInstance);
            }

            public static CalendarServiceResponse getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<CalendarServiceResponse> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        /* loaded from: classes7.dex */
        public static final class CalendarEvent extends GeneratedMessageLite<CalendarEvent, Builder> implements CalendarEventOrBuilder {
            public static final int ALL_DAY_FIELD_NUMBER = 7;
            private static final CalendarEvent DEFAULT_INSTANCE;
            public static final int DESCRIPTION_FIELD_NUMBER = 4;
            public static final int END_DATE_FIELD_NUMBER = 6;
            public static final int LOCATION_FIELD_NUMBER = 3;
            public static final int ORGANIZER_FIELD_NUMBER = 1;
            private static volatile Parser<CalendarEvent> PARSER = null;
            public static final int REMINDER_TIME_IN_SECS_FIELD_NUMBER = 8;
            public static final int START_DATE_FIELD_NUMBER = 5;
            public static final int TITLE_FIELD_NUMBER = 2;
            private boolean allDay_;
            private int bitField0_;
            private int endDate_;
            private int startDate_;
            private String organizer_ = "";
            private String title_ = "";
            private String location_ = "";
            private String description_ = "";
            private Internal.IntList reminderTimeInSecs_ = emptyIntList();

            private CalendarEvent() {
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public boolean hasOrganizer() {
                return (this.bitField0_ & 1) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public String getOrganizer() {
                return this.organizer_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public ByteString getOrganizerBytes() {
                return ByteString.copyFromUtf8(this.organizer_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setOrganizer(String value) {
                value.getClass();
                this.bitField0_ |= 1;
                this.organizer_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearOrganizer() {
                this.bitField0_ &= -2;
                this.organizer_ = getDefaultInstance().getOrganizer();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setOrganizerBytes(ByteString value) {
                this.organizer_ = value.toStringUtf8();
                this.bitField0_ |= 1;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public boolean hasTitle() {
                return (this.bitField0_ & 2) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public String getTitle() {
                return this.title_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public ByteString getTitleBytes() {
                return ByteString.copyFromUtf8(this.title_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setTitle(String value) {
                value.getClass();
                this.bitField0_ |= 2;
                this.title_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearTitle() {
                this.bitField0_ &= -3;
                this.title_ = getDefaultInstance().getTitle();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setTitleBytes(ByteString value) {
                this.title_ = value.toStringUtf8();
                this.bitField0_ |= 2;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public boolean hasLocation() {
                return (this.bitField0_ & 4) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public String getLocation() {
                return this.location_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public ByteString getLocationBytes() {
                return ByteString.copyFromUtf8(this.location_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setLocation(String value) {
                value.getClass();
                this.bitField0_ |= 4;
                this.location_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearLocation() {
                this.bitField0_ &= -5;
                this.location_ = getDefaultInstance().getLocation();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setLocationBytes(ByteString value) {
                this.location_ = value.toStringUtf8();
                this.bitField0_ |= 4;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public boolean hasDescription() {
                return (this.bitField0_ & 8) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public String getDescription() {
                return this.description_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public ByteString getDescriptionBytes() {
                return ByteString.copyFromUtf8(this.description_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setDescription(String value) {
                value.getClass();
                this.bitField0_ |= 8;
                this.description_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearDescription() {
                this.bitField0_ &= -9;
                this.description_ = getDefaultInstance().getDescription();
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setDescriptionBytes(ByteString value) {
                this.description_ = value.toStringUtf8();
                this.bitField0_ |= 8;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public boolean hasStartDate() {
                return (this.bitField0_ & 16) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public int getStartDate() {
                return this.startDate_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setStartDate(int value) {
                this.bitField0_ |= 16;
                this.startDate_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearStartDate() {
                this.bitField0_ &= -17;
                this.startDate_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public boolean hasEndDate() {
                return (this.bitField0_ & 32) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public int getEndDate() {
                return this.endDate_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setEndDate(int value) {
                this.bitField0_ |= 32;
                this.endDate_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearEndDate() {
                this.bitField0_ &= -33;
                this.endDate_ = 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public boolean hasAllDay() {
                return (this.bitField0_ & 64) != 0;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public boolean getAllDay() {
                return this.allDay_;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setAllDay(boolean value) {
                this.bitField0_ |= 64;
                this.allDay_ = value;
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearAllDay() {
                this.bitField0_ &= -65;
                this.allDay_ = false;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public List<Integer> getReminderTimeInSecsList() {
                return this.reminderTimeInSecs_;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public int getReminderTimeInSecsCount() {
                return this.reminderTimeInSecs_.size();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
            public int getReminderTimeInSecs(int index) {
                return this.reminderTimeInSecs_.getInt(index);
            }

            private void ensureReminderTimeInSecsIsMutable() {
                Internal.IntList tmp = this.reminderTimeInSecs_;
                if (!tmp.isModifiable()) {
                    this.reminderTimeInSecs_ = GeneratedMessageLite.mutableCopy(tmp);
                }
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void setReminderTimeInSecs(int index, int value) {
                ensureReminderTimeInSecsIsMutable();
                this.reminderTimeInSecs_.setInt(index, value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addReminderTimeInSecs(int value) {
                ensureReminderTimeInSecsIsMutable();
                this.reminderTimeInSecs_.addInt(value);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void addAllReminderTimeInSecs(Iterable<? extends Integer> values) {
                ensureReminderTimeInSecsIsMutable();
                AbstractMessageLite.addAll(values, this.reminderTimeInSecs_);
            }

            /* JADX INFO: Access modifiers changed from: private */
            public void clearReminderTimeInSecs() {
                this.reminderTimeInSecs_ = emptyIntList();
            }

            public static CalendarEvent parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
                return (CalendarEvent) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static CalendarEvent parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (CalendarEvent) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static CalendarEvent parseFrom(ByteString data) throws InvalidProtocolBufferException {
                return (CalendarEvent) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static CalendarEvent parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (CalendarEvent) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static CalendarEvent parseFrom(byte[] data) throws InvalidProtocolBufferException {
                return (CalendarEvent) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
            }

            public static CalendarEvent parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
                return (CalendarEvent) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
            }

            public static CalendarEvent parseFrom(InputStream input) throws IOException {
                return (CalendarEvent) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static CalendarEvent parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (CalendarEvent) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static CalendarEvent parseDelimitedFrom(InputStream input) throws IOException {
                return (CalendarEvent) parseDelimitedFrom(DEFAULT_INSTANCE, input);
            }

            public static CalendarEvent parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (CalendarEvent) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static CalendarEvent parseFrom(CodedInputStream input) throws IOException {
                return (CalendarEvent) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
            }

            public static CalendarEvent parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
                return (CalendarEvent) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
            }

            public static Builder newBuilder() {
                return DEFAULT_INSTANCE.createBuilder();
            }

            public static Builder newBuilder(CalendarEvent prototype) {
                return DEFAULT_INSTANCE.createBuilder(prototype);
            }

            /* loaded from: classes7.dex */
            public static final class Builder extends GeneratedMessageLite.Builder<CalendarEvent, Builder> implements CalendarEventOrBuilder {
                private Builder() {
                    super(CalendarEvent.DEFAULT_INSTANCE);
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public boolean hasOrganizer() {
                    return ((CalendarEvent) this.instance).hasOrganizer();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public String getOrganizer() {
                    return ((CalendarEvent) this.instance).getOrganizer();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public ByteString getOrganizerBytes() {
                    return ((CalendarEvent) this.instance).getOrganizerBytes();
                }

                public Builder setOrganizer(String value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setOrganizer(value);
                    return this;
                }

                public Builder clearOrganizer() {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).clearOrganizer();
                    return this;
                }

                public Builder setOrganizerBytes(ByteString value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setOrganizerBytes(value);
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public boolean hasTitle() {
                    return ((CalendarEvent) this.instance).hasTitle();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public String getTitle() {
                    return ((CalendarEvent) this.instance).getTitle();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public ByteString getTitleBytes() {
                    return ((CalendarEvent) this.instance).getTitleBytes();
                }

                public Builder setTitle(String value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setTitle(value);
                    return this;
                }

                public Builder clearTitle() {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).clearTitle();
                    return this;
                }

                public Builder setTitleBytes(ByteString value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setTitleBytes(value);
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public boolean hasLocation() {
                    return ((CalendarEvent) this.instance).hasLocation();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public String getLocation() {
                    return ((CalendarEvent) this.instance).getLocation();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public ByteString getLocationBytes() {
                    return ((CalendarEvent) this.instance).getLocationBytes();
                }

                public Builder setLocation(String value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setLocation(value);
                    return this;
                }

                public Builder clearLocation() {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).clearLocation();
                    return this;
                }

                public Builder setLocationBytes(ByteString value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setLocationBytes(value);
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public boolean hasDescription() {
                    return ((CalendarEvent) this.instance).hasDescription();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public String getDescription() {
                    return ((CalendarEvent) this.instance).getDescription();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public ByteString getDescriptionBytes() {
                    return ((CalendarEvent) this.instance).getDescriptionBytes();
                }

                public Builder setDescription(String value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setDescription(value);
                    return this;
                }

                public Builder clearDescription() {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).clearDescription();
                    return this;
                }

                public Builder setDescriptionBytes(ByteString value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setDescriptionBytes(value);
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public boolean hasStartDate() {
                    return ((CalendarEvent) this.instance).hasStartDate();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public int getStartDate() {
                    return ((CalendarEvent) this.instance).getStartDate();
                }

                public Builder setStartDate(int value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setStartDate(value);
                    return this;
                }

                public Builder clearStartDate() {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).clearStartDate();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public boolean hasEndDate() {
                    return ((CalendarEvent) this.instance).hasEndDate();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public int getEndDate() {
                    return ((CalendarEvent) this.instance).getEndDate();
                }

                public Builder setEndDate(int value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setEndDate(value);
                    return this;
                }

                public Builder clearEndDate() {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).clearEndDate();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public boolean hasAllDay() {
                    return ((CalendarEvent) this.instance).hasAllDay();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public boolean getAllDay() {
                    return ((CalendarEvent) this.instance).getAllDay();
                }

                public Builder setAllDay(boolean value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setAllDay(value);
                    return this;
                }

                public Builder clearAllDay() {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).clearAllDay();
                    return this;
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public List<Integer> getReminderTimeInSecsList() {
                    return DesugarCollections.unmodifiableList(((CalendarEvent) this.instance).getReminderTimeInSecsList());
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public int getReminderTimeInSecsCount() {
                    return ((CalendarEvent) this.instance).getReminderTimeInSecsCount();
                }

                @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarService.CalendarEventOrBuilder
                public int getReminderTimeInSecs(int index) {
                    return ((CalendarEvent) this.instance).getReminderTimeInSecs(index);
                }

                public Builder setReminderTimeInSecs(int index, int value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).setReminderTimeInSecs(index, value);
                    return this;
                }

                public Builder addReminderTimeInSecs(int value) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).addReminderTimeInSecs(value);
                    return this;
                }

                public Builder addAllReminderTimeInSecs(Iterable<? extends Integer> values) {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).addAllReminderTimeInSecs(values);
                    return this;
                }

                public Builder clearReminderTimeInSecs() {
                    copyOnWrite();
                    ((CalendarEvent) this.instance).clearReminderTimeInSecs();
                    return this;
                }
            }

            @Override // com.google.protobuf.GeneratedMessageLite
            protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
                switch (method) {
                    case NEW_MUTABLE_INSTANCE:
                        return new CalendarEvent();
                    case NEW_BUILDER:
                        return new Builder();
                    case BUILD_MESSAGE_INFO:
                        Object[] objects = {"bitField0_", "organizer_", "title_", "location_", "description_", "startDate_", "endDate_", "allDay_", "reminderTimeInSecs_"};
                        return newMessageInfo(DEFAULT_INSTANCE, "\u0001\b\u0000\u0001\u0001\b\b\u0000\u0001\u0000\u0001ဈ\u0000\u0002ဈ\u0001\u0003ဈ\u0002\u0004ဈ\u0003\u0005ဋ\u0004\u0006ဋ\u0005\u0007ဇ\u0006\b\u001d", objects);
                    case GET_DEFAULT_INSTANCE:
                        return DEFAULT_INSTANCE;
                    case GET_PARSER:
                        Parser<CalendarEvent> parser = PARSER;
                        if (parser == null) {
                            synchronized (CalendarEvent.class) {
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
                CalendarEvent defaultInstance = new CalendarEvent();
                DEFAULT_INSTANCE = defaultInstance;
                GeneratedMessageLite.registerDefaultInstance(CalendarEvent.class, defaultInstance);
            }

            public static CalendarEvent getDefaultInstance() {
                return DEFAULT_INSTANCE;
            }

            public static Parser<CalendarEvent> parser() {
                return DEFAULT_INSTANCE.getParserForType();
            }
        }

        @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarServiceOrBuilder
        public boolean hasCalendarRequest() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarServiceOrBuilder
        public CalendarServiceRequest getCalendarRequest() {
            return this.calendarRequest_ == null ? CalendarServiceRequest.getDefaultInstance() : this.calendarRequest_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCalendarRequest(CalendarServiceRequest value) {
            value.getClass();
            this.calendarRequest_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeCalendarRequest(CalendarServiceRequest value) {
            value.getClass();
            if (this.calendarRequest_ != null && this.calendarRequest_ != CalendarServiceRequest.getDefaultInstance()) {
                this.calendarRequest_ = CalendarServiceRequest.newBuilder(this.calendarRequest_).mergeFrom((CalendarServiceRequest.Builder) value).buildPartial();
            } else {
                this.calendarRequest_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCalendarRequest() {
            this.calendarRequest_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarServiceOrBuilder
        public boolean hasCalendarResponse() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarServiceOrBuilder
        public CalendarServiceResponse getCalendarResponse() {
            return this.calendarResponse_ == null ? CalendarServiceResponse.getDefaultInstance() : this.calendarResponse_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCalendarResponse(CalendarServiceResponse value) {
            value.getClass();
            this.calendarResponse_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeCalendarResponse(CalendarServiceResponse value) {
            value.getClass();
            if (this.calendarResponse_ != null && this.calendarResponse_ != CalendarServiceResponse.getDefaultInstance()) {
                this.calendarResponse_ = CalendarServiceResponse.newBuilder(this.calendarResponse_).mergeFrom((CalendarServiceResponse.Builder) value).buildPartial();
            } else {
                this.calendarResponse_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCalendarResponse() {
            this.calendarResponse_ = null;
            this.bitField0_ &= -3;
        }

        public static CalendarService parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (CalendarService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CalendarService parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CalendarService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CalendarService parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (CalendarService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CalendarService parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CalendarService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CalendarService parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (CalendarService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CalendarService parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CalendarService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CalendarService parseFrom(InputStream input) throws IOException {
            return (CalendarService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static CalendarService parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CalendarService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static CalendarService parseDelimitedFrom(InputStream input) throws IOException {
            return (CalendarService) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static CalendarService parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CalendarService) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static CalendarService parseFrom(CodedInputStream input) throws IOException {
            return (CalendarService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static CalendarService parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CalendarService) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(CalendarService prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<CalendarService, Builder> implements CalendarServiceOrBuilder {
            private Builder() {
                super(CalendarService.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarServiceOrBuilder
            public boolean hasCalendarRequest() {
                return ((CalendarService) this.instance).hasCalendarRequest();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarServiceOrBuilder
            public CalendarServiceRequest getCalendarRequest() {
                return ((CalendarService) this.instance).getCalendarRequest();
            }

            public Builder setCalendarRequest(CalendarServiceRequest value) {
                copyOnWrite();
                ((CalendarService) this.instance).setCalendarRequest(value);
                return this;
            }

            public Builder setCalendarRequest(CalendarServiceRequest.Builder builderForValue) {
                copyOnWrite();
                ((CalendarService) this.instance).setCalendarRequest(builderForValue.build());
                return this;
            }

            public Builder mergeCalendarRequest(CalendarServiceRequest value) {
                copyOnWrite();
                ((CalendarService) this.instance).mergeCalendarRequest(value);
                return this;
            }

            public Builder clearCalendarRequest() {
                copyOnWrite();
                ((CalendarService) this.instance).clearCalendarRequest();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarServiceOrBuilder
            public boolean hasCalendarResponse() {
                return ((CalendarService) this.instance).hasCalendarResponse();
            }

            @Override // id.icapps.savera.proto.garmin.GdiCalendarService.CalendarServiceOrBuilder
            public CalendarServiceResponse getCalendarResponse() {
                return ((CalendarService) this.instance).getCalendarResponse();
            }

            public Builder setCalendarResponse(CalendarServiceResponse value) {
                copyOnWrite();
                ((CalendarService) this.instance).setCalendarResponse(value);
                return this;
            }

            public Builder setCalendarResponse(CalendarServiceResponse.Builder builderForValue) {
                copyOnWrite();
                ((CalendarService) this.instance).setCalendarResponse(builderForValue.build());
                return this;
            }

            public Builder mergeCalendarResponse(CalendarServiceResponse value) {
                copyOnWrite();
                ((CalendarService) this.instance).mergeCalendarResponse(value);
                return this;
            }

            public Builder clearCalendarResponse() {
                copyOnWrite();
                ((CalendarService) this.instance).clearCalendarResponse();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new CalendarService();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "calendarRequest_", "calendarResponse_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဉ\u0000\u0002ဉ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<CalendarService> parser = PARSER;
                    if (parser == null) {
                        synchronized (CalendarService.class) {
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
            CalendarService defaultInstance = new CalendarService();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(CalendarService.class, defaultInstance);
        }

        public static CalendarService getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<CalendarService> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

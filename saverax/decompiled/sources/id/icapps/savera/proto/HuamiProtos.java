package id.icapps.savera.proto;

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

/* loaded from: classes5.dex */
public final class HuamiProtos {

    /* loaded from: classes5.dex */
    public interface AltitudeOrBuilder extends MessageLiteOrBuilder {
        int getAvgAltitude();

        int getElevationGain();

        int getElevationLoss();

        int getMaxAltitude();

        int getMinAltitude();

        int getTotalClimbing();
    }

    /* loaded from: classes5.dex */
    public interface CaloriesOrBuilder extends MessageLiteOrBuilder {
        int getCalories();
    }

    /* loaded from: classes5.dex */
    public interface DistanceOrBuilder extends MessageLiteOrBuilder {
        float getDistance();
    }

    /* loaded from: classes5.dex */
    public interface ElevationOrBuilder extends MessageLiteOrBuilder {
        int getDownhillTime();

        int getUphillTime();
    }

    /* loaded from: classes5.dex */
    public interface HeartRateOrBuilder extends MessageLiteOrBuilder {
        int getAvg();

        int getMax();

        int getMin();
    }

    /* loaded from: classes5.dex */
    public interface HeartRateZonesOrBuilder extends MessageLiteOrBuilder {
        int getZoneMax(int i);

        int getZoneMaxCount();

        List<Integer> getZoneMaxList();

        int getZoneTime(int i);

        int getZoneTimeCount();

        List<Integer> getZoneTimeList();
    }

    /* loaded from: classes5.dex */
    public interface LocationOrBuilder extends MessageLiteOrBuilder {
        int getBaseAltitude();

        int getBaseLatitude();

        int getBaseLongitude();

        int getMaxLatitude();

        int getMaxLongitude();

        int getMinLatitude();

        int getMinLongitude();

        int getStartTimestamp();
    }

    /* loaded from: classes5.dex */
    public interface PaceOrBuilder extends MessageLiteOrBuilder {
        float getAvg();

        float getBest();
    }

    /* loaded from: classes5.dex */
    public interface StepsOrBuilder extends MessageLiteOrBuilder {
        float getAvgCadence();

        int getAvgStride();

        float getMaxCadence();

        int getSteps();
    }

    /* loaded from: classes5.dex */
    public interface SwimmingDataOrBuilder extends MessageLiteOrBuilder {
        int getAvgDps();

        int getAvgStrokeRate();

        int getLaneLength();

        int getLaneLengthUnit();

        int getLaps();

        int getMaxStrokeRate();

        int getStrokes();

        int getStyle();

        int getSwolf();
    }

    /* loaded from: classes5.dex */
    public interface TimeOrBuilder extends MessageLiteOrBuilder {
        int getPauseDuration();

        int getTotalDuration();

        int getWorkoutDuration();
    }

    /* loaded from: classes5.dex */
    public interface TrainingEffectOrBuilder extends MessageLiteOrBuilder {
        float getAerobicTrainingEffect();

        float getAnaerobicTrainingEffect();

        int getCurrentWorkoutLoad();

        int getMaximumOxygenUptake();
    }

    /* loaded from: classes5.dex */
    public interface TypeOrBuilder extends MessageLiteOrBuilder {
        int getAi();

        int getType();
    }

    /* loaded from: classes5.dex */
    public interface WorkoutSummaryOrBuilder extends MessageLiteOrBuilder {
        Altitude getAltitude();

        Calories getCalories();

        Distance getDistance();

        Elevation getElevation();

        HeartRate getHeartRate();

        HeartRateZones getHeartRateZones();

        Location getLocation();

        Pace getPace();

        Steps getSteps();

        SwimmingData getSwimmingData();

        Time getTime();

        TrainingEffect getTrainingEffect();

        Type getType();

        String getVersion();

        ByteString getVersionBytes();

        boolean hasAltitude();

        boolean hasCalories();

        boolean hasDistance();

        boolean hasElevation();

        boolean hasHeartRate();

        boolean hasHeartRateZones();

        boolean hasLocation();

        boolean hasPace();

        boolean hasSteps();

        boolean hasSwimmingData();

        boolean hasTime();

        boolean hasTrainingEffect();

        boolean hasType();
    }

    private HuamiProtos() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes5.dex */
    public static final class WorkoutSummary extends GeneratedMessageLite<WorkoutSummary, Builder> implements WorkoutSummaryOrBuilder {
        public static final int ALTITUDE_FIELD_NUMBER = 13;
        public static final int CALORIES_FIELD_NUMBER = 16;
        private static final WorkoutSummary DEFAULT_INSTANCE;
        public static final int DISTANCE_FIELD_NUMBER = 4;
        public static final int ELEVATION_FIELD_NUMBER = 23;
        public static final int HEARTRATEZONES_FIELD_NUMBER = 22;
        public static final int HEARTRATE_FIELD_NUMBER = 19;
        public static final int LOCATION_FIELD_NUMBER = 2;
        public static final int PACE_FIELD_NUMBER = 10;
        private static volatile Parser<WorkoutSummary> PARSER = null;
        public static final int STEPS_FIELD_NUMBER = 11;
        public static final int SWIMMINGDATA_FIELD_NUMBER = 9;
        public static final int TIME_FIELD_NUMBER = 7;
        public static final int TRAININGEFFECT_FIELD_NUMBER = 21;
        public static final int TYPE_FIELD_NUMBER = 3;
        public static final int VERSION_FIELD_NUMBER = 1;
        private Altitude altitude_;
        private int bitField0_;
        private Calories calories_;
        private Distance distance_;
        private Elevation elevation_;
        private HeartRateZones heartRateZones_;
        private HeartRate heartRate_;
        private Location location_;
        private Pace pace_;
        private Steps steps_;
        private SwimmingData swimmingData_;
        private Time time_;
        private TrainingEffect trainingEffect_;
        private Type type_;
        private String version_ = "";

        private WorkoutSummary() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public String getVersion() {
            return this.version_;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public ByteString getVersionBytes() {
            return ByteString.copyFromUtf8(this.version_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setVersion(String value) {
            value.getClass();
            this.version_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearVersion() {
            this.version_ = getDefaultInstance().getVersion();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setVersionBytes(ByteString value) {
            checkByteStringIsUtf8(value);
            this.version_ = value.toStringUtf8();
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasLocation() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public Location getLocation() {
            return this.location_ == null ? Location.getDefaultInstance() : this.location_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLocation(Location value) {
            value.getClass();
            this.location_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeLocation(Location value) {
            value.getClass();
            if (this.location_ != null && this.location_ != Location.getDefaultInstance()) {
                this.location_ = Location.newBuilder(this.location_).mergeFrom((Location.Builder) value).buildPartial();
            } else {
                this.location_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearLocation() {
            this.location_ = null;
            this.bitField0_ &= -2;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasType() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public Type getType() {
            return this.type_ == null ? Type.getDefaultInstance() : this.type_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setType(Type value) {
            value.getClass();
            this.type_ = value;
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeType(Type value) {
            value.getClass();
            if (this.type_ != null && this.type_ != Type.getDefaultInstance()) {
                this.type_ = Type.newBuilder(this.type_).mergeFrom((Type.Builder) value).buildPartial();
            } else {
                this.type_ = value;
            }
            this.bitField0_ |= 2;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearType() {
            this.type_ = null;
            this.bitField0_ &= -3;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasDistance() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public Distance getDistance() {
            return this.distance_ == null ? Distance.getDefaultInstance() : this.distance_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setDistance(Distance value) {
            value.getClass();
            this.distance_ = value;
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeDistance(Distance value) {
            value.getClass();
            if (this.distance_ != null && this.distance_ != Distance.getDefaultInstance()) {
                this.distance_ = Distance.newBuilder(this.distance_).mergeFrom((Distance.Builder) value).buildPartial();
            } else {
                this.distance_ = value;
            }
            this.bitField0_ |= 4;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearDistance() {
            this.distance_ = null;
            this.bitField0_ &= -5;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasSteps() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public Steps getSteps() {
            return this.steps_ == null ? Steps.getDefaultInstance() : this.steps_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSteps(Steps value) {
            value.getClass();
            this.steps_ = value;
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSteps(Steps value) {
            value.getClass();
            if (this.steps_ != null && this.steps_ != Steps.getDefaultInstance()) {
                this.steps_ = Steps.newBuilder(this.steps_).mergeFrom((Steps.Builder) value).buildPartial();
            } else {
                this.steps_ = value;
            }
            this.bitField0_ |= 8;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSteps() {
            this.steps_ = null;
            this.bitField0_ &= -9;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasTime() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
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

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasSwimmingData() {
            return (this.bitField0_ & 32) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public SwimmingData getSwimmingData() {
            return this.swimmingData_ == null ? SwimmingData.getDefaultInstance() : this.swimmingData_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSwimmingData(SwimmingData value) {
            value.getClass();
            this.swimmingData_ = value;
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSwimmingData(SwimmingData value) {
            value.getClass();
            if (this.swimmingData_ != null && this.swimmingData_ != SwimmingData.getDefaultInstance()) {
                this.swimmingData_ = SwimmingData.newBuilder(this.swimmingData_).mergeFrom((SwimmingData.Builder) value).buildPartial();
            } else {
                this.swimmingData_ = value;
            }
            this.bitField0_ |= 32;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSwimmingData() {
            this.swimmingData_ = null;
            this.bitField0_ &= -33;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasPace() {
            return (this.bitField0_ & 64) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public Pace getPace() {
            return this.pace_ == null ? Pace.getDefaultInstance() : this.pace_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setPace(Pace value) {
            value.getClass();
            this.pace_ = value;
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergePace(Pace value) {
            value.getClass();
            if (this.pace_ != null && this.pace_ != Pace.getDefaultInstance()) {
                this.pace_ = Pace.newBuilder(this.pace_).mergeFrom((Pace.Builder) value).buildPartial();
            } else {
                this.pace_ = value;
            }
            this.bitField0_ |= 64;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearPace() {
            this.pace_ = null;
            this.bitField0_ &= -65;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasAltitude() {
            return (this.bitField0_ & 128) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public Altitude getAltitude() {
            return this.altitude_ == null ? Altitude.getDefaultInstance() : this.altitude_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAltitude(Altitude value) {
            value.getClass();
            this.altitude_ = value;
            this.bitField0_ |= 128;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeAltitude(Altitude value) {
            value.getClass();
            if (this.altitude_ != null && this.altitude_ != Altitude.getDefaultInstance()) {
                this.altitude_ = Altitude.newBuilder(this.altitude_).mergeFrom((Altitude.Builder) value).buildPartial();
            } else {
                this.altitude_ = value;
            }
            this.bitField0_ |= 128;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAltitude() {
            this.altitude_ = null;
            this.bitField0_ &= -129;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasHeartRate() {
            return (this.bitField0_ & 256) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public HeartRate getHeartRate() {
            return this.heartRate_ == null ? HeartRate.getDefaultInstance() : this.heartRate_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setHeartRate(HeartRate value) {
            value.getClass();
            this.heartRate_ = value;
            this.bitField0_ |= 256;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeHeartRate(HeartRate value) {
            value.getClass();
            if (this.heartRate_ != null && this.heartRate_ != HeartRate.getDefaultInstance()) {
                this.heartRate_ = HeartRate.newBuilder(this.heartRate_).mergeFrom((HeartRate.Builder) value).buildPartial();
            } else {
                this.heartRate_ = value;
            }
            this.bitField0_ |= 256;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearHeartRate() {
            this.heartRate_ = null;
            this.bitField0_ &= -257;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasCalories() {
            return (this.bitField0_ & 512) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public Calories getCalories() {
            return this.calories_ == null ? Calories.getDefaultInstance() : this.calories_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCalories(Calories value) {
            value.getClass();
            this.calories_ = value;
            this.bitField0_ |= 512;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeCalories(Calories value) {
            value.getClass();
            if (this.calories_ != null && this.calories_ != Calories.getDefaultInstance()) {
                this.calories_ = Calories.newBuilder(this.calories_).mergeFrom((Calories.Builder) value).buildPartial();
            } else {
                this.calories_ = value;
            }
            this.bitField0_ |= 512;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCalories() {
            this.calories_ = null;
            this.bitField0_ &= -513;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasTrainingEffect() {
            return (this.bitField0_ & 1024) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public TrainingEffect getTrainingEffect() {
            return this.trainingEffect_ == null ? TrainingEffect.getDefaultInstance() : this.trainingEffect_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTrainingEffect(TrainingEffect value) {
            value.getClass();
            this.trainingEffect_ = value;
            this.bitField0_ |= 1024;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeTrainingEffect(TrainingEffect value) {
            value.getClass();
            if (this.trainingEffect_ != null && this.trainingEffect_ != TrainingEffect.getDefaultInstance()) {
                this.trainingEffect_ = TrainingEffect.newBuilder(this.trainingEffect_).mergeFrom((TrainingEffect.Builder) value).buildPartial();
            } else {
                this.trainingEffect_ = value;
            }
            this.bitField0_ |= 1024;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTrainingEffect() {
            this.trainingEffect_ = null;
            this.bitField0_ &= -1025;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasHeartRateZones() {
            return (this.bitField0_ & 2048) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public HeartRateZones getHeartRateZones() {
            return this.heartRateZones_ == null ? HeartRateZones.getDefaultInstance() : this.heartRateZones_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setHeartRateZones(HeartRateZones value) {
            value.getClass();
            this.heartRateZones_ = value;
            this.bitField0_ |= 2048;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeHeartRateZones(HeartRateZones value) {
            value.getClass();
            if (this.heartRateZones_ != null && this.heartRateZones_ != HeartRateZones.getDefaultInstance()) {
                this.heartRateZones_ = HeartRateZones.newBuilder(this.heartRateZones_).mergeFrom((HeartRateZones.Builder) value).buildPartial();
            } else {
                this.heartRateZones_ = value;
            }
            this.bitField0_ |= 2048;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearHeartRateZones() {
            this.heartRateZones_ = null;
            this.bitField0_ &= -2049;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public boolean hasElevation() {
            return (this.bitField0_ & 4096) != 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
        public Elevation getElevation() {
            return this.elevation_ == null ? Elevation.getDefaultInstance() : this.elevation_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setElevation(Elevation value) {
            value.getClass();
            this.elevation_ = value;
            this.bitField0_ |= 4096;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeElevation(Elevation value) {
            value.getClass();
            if (this.elevation_ != null && this.elevation_ != Elevation.getDefaultInstance()) {
                this.elevation_ = Elevation.newBuilder(this.elevation_).mergeFrom((Elevation.Builder) value).buildPartial();
            } else {
                this.elevation_ = value;
            }
            this.bitField0_ |= 4096;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearElevation() {
            this.elevation_ = null;
            this.bitField0_ &= -4097;
        }

        public static WorkoutSummary parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (WorkoutSummary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static WorkoutSummary parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (WorkoutSummary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static WorkoutSummary parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (WorkoutSummary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static WorkoutSummary parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (WorkoutSummary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static WorkoutSummary parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (WorkoutSummary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static WorkoutSummary parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (WorkoutSummary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static WorkoutSummary parseFrom(InputStream input) throws IOException {
            return (WorkoutSummary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static WorkoutSummary parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (WorkoutSummary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static WorkoutSummary parseDelimitedFrom(InputStream input) throws IOException {
            return (WorkoutSummary) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static WorkoutSummary parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (WorkoutSummary) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static WorkoutSummary parseFrom(CodedInputStream input) throws IOException {
            return (WorkoutSummary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static WorkoutSummary parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (WorkoutSummary) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(WorkoutSummary prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<WorkoutSummary, Builder> implements WorkoutSummaryOrBuilder {
            private Builder() {
                super(WorkoutSummary.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public String getVersion() {
                return ((WorkoutSummary) this.instance).getVersion();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public ByteString getVersionBytes() {
                return ((WorkoutSummary) this.instance).getVersionBytes();
            }

            public Builder setVersion(String value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setVersion(value);
                return this;
            }

            public Builder clearVersion() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearVersion();
                return this;
            }

            public Builder setVersionBytes(ByteString value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setVersionBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasLocation() {
                return ((WorkoutSummary) this.instance).hasLocation();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public Location getLocation() {
                return ((WorkoutSummary) this.instance).getLocation();
            }

            public Builder setLocation(Location value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setLocation(value);
                return this;
            }

            public Builder setLocation(Location.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setLocation(builderForValue.build());
                return this;
            }

            public Builder mergeLocation(Location value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeLocation(value);
                return this;
            }

            public Builder clearLocation() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearLocation();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasType() {
                return ((WorkoutSummary) this.instance).hasType();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public Type getType() {
                return ((WorkoutSummary) this.instance).getType();
            }

            public Builder setType(Type value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setType(value);
                return this;
            }

            public Builder setType(Type.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setType(builderForValue.build());
                return this;
            }

            public Builder mergeType(Type value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeType(value);
                return this;
            }

            public Builder clearType() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearType();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasDistance() {
                return ((WorkoutSummary) this.instance).hasDistance();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public Distance getDistance() {
                return ((WorkoutSummary) this.instance).getDistance();
            }

            public Builder setDistance(Distance value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setDistance(value);
                return this;
            }

            public Builder setDistance(Distance.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setDistance(builderForValue.build());
                return this;
            }

            public Builder mergeDistance(Distance value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeDistance(value);
                return this;
            }

            public Builder clearDistance() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearDistance();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasSteps() {
                return ((WorkoutSummary) this.instance).hasSteps();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public Steps getSteps() {
                return ((WorkoutSummary) this.instance).getSteps();
            }

            public Builder setSteps(Steps value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setSteps(value);
                return this;
            }

            public Builder setSteps(Steps.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setSteps(builderForValue.build());
                return this;
            }

            public Builder mergeSteps(Steps value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeSteps(value);
                return this;
            }

            public Builder clearSteps() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearSteps();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasTime() {
                return ((WorkoutSummary) this.instance).hasTime();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public Time getTime() {
                return ((WorkoutSummary) this.instance).getTime();
            }

            public Builder setTime(Time value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setTime(value);
                return this;
            }

            public Builder setTime(Time.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setTime(builderForValue.build());
                return this;
            }

            public Builder mergeTime(Time value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeTime(value);
                return this;
            }

            public Builder clearTime() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearTime();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasSwimmingData() {
                return ((WorkoutSummary) this.instance).hasSwimmingData();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public SwimmingData getSwimmingData() {
                return ((WorkoutSummary) this.instance).getSwimmingData();
            }

            public Builder setSwimmingData(SwimmingData value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setSwimmingData(value);
                return this;
            }

            public Builder setSwimmingData(SwimmingData.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setSwimmingData(builderForValue.build());
                return this;
            }

            public Builder mergeSwimmingData(SwimmingData value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeSwimmingData(value);
                return this;
            }

            public Builder clearSwimmingData() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearSwimmingData();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasPace() {
                return ((WorkoutSummary) this.instance).hasPace();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public Pace getPace() {
                return ((WorkoutSummary) this.instance).getPace();
            }

            public Builder setPace(Pace value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setPace(value);
                return this;
            }

            public Builder setPace(Pace.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setPace(builderForValue.build());
                return this;
            }

            public Builder mergePace(Pace value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergePace(value);
                return this;
            }

            public Builder clearPace() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearPace();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasAltitude() {
                return ((WorkoutSummary) this.instance).hasAltitude();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public Altitude getAltitude() {
                return ((WorkoutSummary) this.instance).getAltitude();
            }

            public Builder setAltitude(Altitude value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setAltitude(value);
                return this;
            }

            public Builder setAltitude(Altitude.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setAltitude(builderForValue.build());
                return this;
            }

            public Builder mergeAltitude(Altitude value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeAltitude(value);
                return this;
            }

            public Builder clearAltitude() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearAltitude();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasHeartRate() {
                return ((WorkoutSummary) this.instance).hasHeartRate();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public HeartRate getHeartRate() {
                return ((WorkoutSummary) this.instance).getHeartRate();
            }

            public Builder setHeartRate(HeartRate value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setHeartRate(value);
                return this;
            }

            public Builder setHeartRate(HeartRate.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setHeartRate(builderForValue.build());
                return this;
            }

            public Builder mergeHeartRate(HeartRate value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeHeartRate(value);
                return this;
            }

            public Builder clearHeartRate() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearHeartRate();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasCalories() {
                return ((WorkoutSummary) this.instance).hasCalories();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public Calories getCalories() {
                return ((WorkoutSummary) this.instance).getCalories();
            }

            public Builder setCalories(Calories value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setCalories(value);
                return this;
            }

            public Builder setCalories(Calories.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setCalories(builderForValue.build());
                return this;
            }

            public Builder mergeCalories(Calories value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeCalories(value);
                return this;
            }

            public Builder clearCalories() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearCalories();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasTrainingEffect() {
                return ((WorkoutSummary) this.instance).hasTrainingEffect();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public TrainingEffect getTrainingEffect() {
                return ((WorkoutSummary) this.instance).getTrainingEffect();
            }

            public Builder setTrainingEffect(TrainingEffect value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setTrainingEffect(value);
                return this;
            }

            public Builder setTrainingEffect(TrainingEffect.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setTrainingEffect(builderForValue.build());
                return this;
            }

            public Builder mergeTrainingEffect(TrainingEffect value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeTrainingEffect(value);
                return this;
            }

            public Builder clearTrainingEffect() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearTrainingEffect();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasHeartRateZones() {
                return ((WorkoutSummary) this.instance).hasHeartRateZones();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public HeartRateZones getHeartRateZones() {
                return ((WorkoutSummary) this.instance).getHeartRateZones();
            }

            public Builder setHeartRateZones(HeartRateZones value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setHeartRateZones(value);
                return this;
            }

            public Builder setHeartRateZones(HeartRateZones.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setHeartRateZones(builderForValue.build());
                return this;
            }

            public Builder mergeHeartRateZones(HeartRateZones value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeHeartRateZones(value);
                return this;
            }

            public Builder clearHeartRateZones() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearHeartRateZones();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public boolean hasElevation() {
                return ((WorkoutSummary) this.instance).hasElevation();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.WorkoutSummaryOrBuilder
            public Elevation getElevation() {
                return ((WorkoutSummary) this.instance).getElevation();
            }

            public Builder setElevation(Elevation value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setElevation(value);
                return this;
            }

            public Builder setElevation(Elevation.Builder builderForValue) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).setElevation(builderForValue.build());
                return this;
            }

            public Builder mergeElevation(Elevation value) {
                copyOnWrite();
                ((WorkoutSummary) this.instance).mergeElevation(value);
                return this;
            }

            public Builder clearElevation() {
                copyOnWrite();
                ((WorkoutSummary) this.instance).clearElevation();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new WorkoutSummary();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "version_", "location_", "type_", "distance_", "time_", "swimmingData_", "pace_", "steps_", "altitude_", "calories_", "heartRate_", "trainingEffect_", "heartRateZones_", "elevation_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u000e\u0000\u0001\u0001\u0017\u000e\u0000\u0000\u0000\u0001Ȉ\u0002ဉ\u0000\u0003ဉ\u0001\u0004ဉ\u0002\u0007ဉ\u0004\tဉ\u0005\nဉ\u0006\u000bဉ\u0003\rဉ\u0007\u0010ဉ\t\u0013ဉ\b\u0015ဉ\n\u0016ဉ\u000b\u0017ဉ\f", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<WorkoutSummary> parser = PARSER;
                    if (parser == null) {
                        synchronized (WorkoutSummary.class) {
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
            WorkoutSummary defaultInstance = new WorkoutSummary();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(WorkoutSummary.class, defaultInstance);
        }

        public static WorkoutSummary getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<WorkoutSummary> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class Location extends GeneratedMessageLite<Location, Builder> implements LocationOrBuilder {
        public static final int BASEALTITUDE_FIELD_NUMBER = 7;
        public static final int BASELATITUDE_FIELD_NUMBER = 5;
        public static final int BASELONGITUDE_FIELD_NUMBER = 6;
        private static final Location DEFAULT_INSTANCE;
        public static final int MAXLATITUDE_FIELD_NUMBER = 8;
        public static final int MAXLONGITUDE_FIELD_NUMBER = 10;
        public static final int MINLATITUDE_FIELD_NUMBER = 9;
        public static final int MINLONGITUDE_FIELD_NUMBER = 11;
        private static volatile Parser<Location> PARSER = null;
        public static final int STARTTIMESTAMP_FIELD_NUMBER = 1;
        private int baseAltitude_;
        private int baseLatitude_;
        private int baseLongitude_;
        private int maxLatitude_;
        private int maxLongitude_;
        private int minLatitude_;
        private int minLongitude_;
        private int startTimestamp_;

        private Location() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
        public int getStartTimestamp() {
            return this.startTimestamp_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setStartTimestamp(int value) {
            this.startTimestamp_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearStartTimestamp() {
            this.startTimestamp_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
        public int getBaseLatitude() {
            return this.baseLatitude_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setBaseLatitude(int value) {
            this.baseLatitude_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearBaseLatitude() {
            this.baseLatitude_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
        public int getBaseLongitude() {
            return this.baseLongitude_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setBaseLongitude(int value) {
            this.baseLongitude_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearBaseLongitude() {
            this.baseLongitude_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
        public int getBaseAltitude() {
            return this.baseAltitude_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setBaseAltitude(int value) {
            this.baseAltitude_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearBaseAltitude() {
            this.baseAltitude_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
        public int getMaxLatitude() {
            return this.maxLatitude_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMaxLatitude(int value) {
            this.maxLatitude_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMaxLatitude() {
            this.maxLatitude_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
        public int getMinLatitude() {
            return this.minLatitude_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMinLatitude(int value) {
            this.minLatitude_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMinLatitude() {
            this.minLatitude_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
        public int getMaxLongitude() {
            return this.maxLongitude_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMaxLongitude(int value) {
            this.maxLongitude_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMaxLongitude() {
            this.maxLongitude_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
        public int getMinLongitude() {
            return this.minLongitude_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMinLongitude(int value) {
            this.minLongitude_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMinLongitude() {
            this.minLongitude_ = 0;
        }

        public static Location parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Location) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Location parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Location) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Location parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Location) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Location parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Location) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Location parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Location) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Location parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Location) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Location parseFrom(InputStream input) throws IOException {
            return (Location) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Location parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Location) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Location parseDelimitedFrom(InputStream input) throws IOException {
            return (Location) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Location parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Location) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Location parseFrom(CodedInputStream input) throws IOException {
            return (Location) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Location parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Location) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Location prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Location, Builder> implements LocationOrBuilder {
            private Builder() {
                super(Location.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
            public int getStartTimestamp() {
                return ((Location) this.instance).getStartTimestamp();
            }

            public Builder setStartTimestamp(int value) {
                copyOnWrite();
                ((Location) this.instance).setStartTimestamp(value);
                return this;
            }

            public Builder clearStartTimestamp() {
                copyOnWrite();
                ((Location) this.instance).clearStartTimestamp();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
            public int getBaseLatitude() {
                return ((Location) this.instance).getBaseLatitude();
            }

            public Builder setBaseLatitude(int value) {
                copyOnWrite();
                ((Location) this.instance).setBaseLatitude(value);
                return this;
            }

            public Builder clearBaseLatitude() {
                copyOnWrite();
                ((Location) this.instance).clearBaseLatitude();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
            public int getBaseLongitude() {
                return ((Location) this.instance).getBaseLongitude();
            }

            public Builder setBaseLongitude(int value) {
                copyOnWrite();
                ((Location) this.instance).setBaseLongitude(value);
                return this;
            }

            public Builder clearBaseLongitude() {
                copyOnWrite();
                ((Location) this.instance).clearBaseLongitude();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
            public int getBaseAltitude() {
                return ((Location) this.instance).getBaseAltitude();
            }

            public Builder setBaseAltitude(int value) {
                copyOnWrite();
                ((Location) this.instance).setBaseAltitude(value);
                return this;
            }

            public Builder clearBaseAltitude() {
                copyOnWrite();
                ((Location) this.instance).clearBaseAltitude();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
            public int getMaxLatitude() {
                return ((Location) this.instance).getMaxLatitude();
            }

            public Builder setMaxLatitude(int value) {
                copyOnWrite();
                ((Location) this.instance).setMaxLatitude(value);
                return this;
            }

            public Builder clearMaxLatitude() {
                copyOnWrite();
                ((Location) this.instance).clearMaxLatitude();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
            public int getMinLatitude() {
                return ((Location) this.instance).getMinLatitude();
            }

            public Builder setMinLatitude(int value) {
                copyOnWrite();
                ((Location) this.instance).setMinLatitude(value);
                return this;
            }

            public Builder clearMinLatitude() {
                copyOnWrite();
                ((Location) this.instance).clearMinLatitude();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
            public int getMaxLongitude() {
                return ((Location) this.instance).getMaxLongitude();
            }

            public Builder setMaxLongitude(int value) {
                copyOnWrite();
                ((Location) this.instance).setMaxLongitude(value);
                return this;
            }

            public Builder clearMaxLongitude() {
                copyOnWrite();
                ((Location) this.instance).clearMaxLongitude();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.LocationOrBuilder
            public int getMinLongitude() {
                return ((Location) this.instance).getMinLongitude();
            }

            public Builder setMinLongitude(int value) {
                copyOnWrite();
                ((Location) this.instance).setMinLongitude(value);
                return this;
            }

            public Builder clearMinLongitude() {
                copyOnWrite();
                ((Location) this.instance).clearMinLongitude();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Location();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"startTimestamp_", "baseLatitude_", "baseLongitude_", "baseAltitude_", "maxLatitude_", "minLatitude_", "maxLongitude_", "minLongitude_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\b\u0000\u0000\u0001\u000b\b\u0000\u0000\u0000\u0001\u000b\u0005\u0004\u0006\u0004\u0007\u0004\b\u0004\t\u0004\n\u0004\u000b\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Location> parser = PARSER;
                    if (parser == null) {
                        synchronized (Location.class) {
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
            Location defaultInstance = new Location();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Location.class, defaultInstance);
        }

        public static Location getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Location> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class HeartRate extends GeneratedMessageLite<HeartRate, Builder> implements HeartRateOrBuilder {
        public static final int AVG_FIELD_NUMBER = 1;
        private static final HeartRate DEFAULT_INSTANCE;
        public static final int MAX_FIELD_NUMBER = 2;
        public static final int MIN_FIELD_NUMBER = 3;
        private static volatile Parser<HeartRate> PARSER;
        private int avg_;
        private int max_;
        private int min_;

        private HeartRate() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.HeartRateOrBuilder
        public int getAvg() {
            return this.avg_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAvg(int value) {
            this.avg_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAvg() {
            this.avg_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.HeartRateOrBuilder
        public int getMax() {
            return this.max_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMax(int value) {
            this.max_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMax() {
            this.max_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.HeartRateOrBuilder
        public int getMin() {
            return this.min_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMin(int value) {
            this.min_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMin() {
            this.min_ = 0;
        }

        public static HeartRate parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (HeartRate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static HeartRate parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (HeartRate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static HeartRate parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (HeartRate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static HeartRate parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (HeartRate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static HeartRate parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (HeartRate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static HeartRate parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (HeartRate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static HeartRate parseFrom(InputStream input) throws IOException {
            return (HeartRate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static HeartRate parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (HeartRate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static HeartRate parseDelimitedFrom(InputStream input) throws IOException {
            return (HeartRate) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static HeartRate parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (HeartRate) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static HeartRate parseFrom(CodedInputStream input) throws IOException {
            return (HeartRate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static HeartRate parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (HeartRate) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(HeartRate prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<HeartRate, Builder> implements HeartRateOrBuilder {
            private Builder() {
                super(HeartRate.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.HeartRateOrBuilder
            public int getAvg() {
                return ((HeartRate) this.instance).getAvg();
            }

            public Builder setAvg(int value) {
                copyOnWrite();
                ((HeartRate) this.instance).setAvg(value);
                return this;
            }

            public Builder clearAvg() {
                copyOnWrite();
                ((HeartRate) this.instance).clearAvg();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.HeartRateOrBuilder
            public int getMax() {
                return ((HeartRate) this.instance).getMax();
            }

            public Builder setMax(int value) {
                copyOnWrite();
                ((HeartRate) this.instance).setMax(value);
                return this;
            }

            public Builder clearMax() {
                copyOnWrite();
                ((HeartRate) this.instance).clearMax();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.HeartRateOrBuilder
            public int getMin() {
                return ((HeartRate) this.instance).getMin();
            }

            public Builder setMin(int value) {
                copyOnWrite();
                ((HeartRate) this.instance).setMin(value);
                return this;
            }

            public Builder clearMin() {
                copyOnWrite();
                ((HeartRate) this.instance).clearMin();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new HeartRate();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"avg_", "max_", "min_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0003\u0000\u0000\u0001\u0003\u0003\u0000\u0000\u0000\u0001\u0004\u0002\u0004\u0003\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<HeartRate> parser = PARSER;
                    if (parser == null) {
                        synchronized (HeartRate.class) {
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
            HeartRate defaultInstance = new HeartRate();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(HeartRate.class, defaultInstance);
        }

        public static HeartRate getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<HeartRate> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class Steps extends GeneratedMessageLite<Steps, Builder> implements StepsOrBuilder {
        public static final int AVGCADENCE_FIELD_NUMBER = 1;
        public static final int AVGSTRIDE_FIELD_NUMBER = 3;
        private static final Steps DEFAULT_INSTANCE;
        public static final int MAXCADENCE_FIELD_NUMBER = 2;
        private static volatile Parser<Steps> PARSER = null;
        public static final int STEPS_FIELD_NUMBER = 4;
        private float avgCadence_;
        private int avgStride_;
        private float maxCadence_;
        private int steps_;

        private Steps() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.StepsOrBuilder
        public float getAvgCadence() {
            return this.avgCadence_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAvgCadence(float value) {
            this.avgCadence_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAvgCadence() {
            this.avgCadence_ = 0.0f;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.StepsOrBuilder
        public float getMaxCadence() {
            return this.maxCadence_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMaxCadence(float value) {
            this.maxCadence_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMaxCadence() {
            this.maxCadence_ = 0.0f;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.StepsOrBuilder
        public int getAvgStride() {
            return this.avgStride_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAvgStride(int value) {
            this.avgStride_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAvgStride() {
            this.avgStride_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.StepsOrBuilder
        public int getSteps() {
            return this.steps_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSteps(int value) {
            this.steps_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSteps() {
            this.steps_ = 0;
        }

        public static Steps parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Steps) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Steps parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Steps) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Steps parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Steps) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Steps parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Steps) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Steps parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Steps) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Steps parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Steps) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Steps parseFrom(InputStream input) throws IOException {
            return (Steps) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Steps parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Steps) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Steps parseDelimitedFrom(InputStream input) throws IOException {
            return (Steps) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Steps parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Steps) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Steps parseFrom(CodedInputStream input) throws IOException {
            return (Steps) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Steps parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Steps) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Steps prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Steps, Builder> implements StepsOrBuilder {
            private Builder() {
                super(Steps.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.StepsOrBuilder
            public float getAvgCadence() {
                return ((Steps) this.instance).getAvgCadence();
            }

            public Builder setAvgCadence(float value) {
                copyOnWrite();
                ((Steps) this.instance).setAvgCadence(value);
                return this;
            }

            public Builder clearAvgCadence() {
                copyOnWrite();
                ((Steps) this.instance).clearAvgCadence();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.StepsOrBuilder
            public float getMaxCadence() {
                return ((Steps) this.instance).getMaxCadence();
            }

            public Builder setMaxCadence(float value) {
                copyOnWrite();
                ((Steps) this.instance).setMaxCadence(value);
                return this;
            }

            public Builder clearMaxCadence() {
                copyOnWrite();
                ((Steps) this.instance).clearMaxCadence();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.StepsOrBuilder
            public int getAvgStride() {
                return ((Steps) this.instance).getAvgStride();
            }

            public Builder setAvgStride(int value) {
                copyOnWrite();
                ((Steps) this.instance).setAvgStride(value);
                return this;
            }

            public Builder clearAvgStride() {
                copyOnWrite();
                ((Steps) this.instance).clearAvgStride();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.StepsOrBuilder
            public int getSteps() {
                return ((Steps) this.instance).getSteps();
            }

            public Builder setSteps(int value) {
                copyOnWrite();
                ((Steps) this.instance).setSteps(value);
                return this;
            }

            public Builder clearSteps() {
                copyOnWrite();
                ((Steps) this.instance).clearSteps();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Steps();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"avgCadence_", "maxCadence_", "avgStride_", "steps_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0004\u0000\u0000\u0001\u0004\u0004\u0000\u0000\u0000\u0001\u0001\u0002\u0001\u0003\u0004\u0004\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Steps> parser = PARSER;
                    if (parser == null) {
                        synchronized (Steps.class) {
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
            Steps defaultInstance = new Steps();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Steps.class, defaultInstance);
        }

        public static Steps getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Steps> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class Type extends GeneratedMessageLite<Type, Builder> implements TypeOrBuilder {
        public static final int AI_FIELD_NUMBER = 2;
        private static final Type DEFAULT_INSTANCE;
        private static volatile Parser<Type> PARSER = null;
        public static final int TYPE_FIELD_NUMBER = 1;
        private int ai_;
        private int type_;

        private Type() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.TypeOrBuilder
        public int getType() {
            return this.type_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setType(int value) {
            this.type_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearType() {
            this.type_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.TypeOrBuilder
        public int getAi() {
            return this.ai_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAi(int value) {
            this.ai_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAi() {
            this.ai_ = 0;
        }

        public static Type parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Type) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Type parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Type) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Type parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Type) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Type parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Type) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Type parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Type) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Type parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Type) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Type parseFrom(InputStream input) throws IOException {
            return (Type) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Type parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Type) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Type parseDelimitedFrom(InputStream input) throws IOException {
            return (Type) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Type parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Type) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Type parseFrom(CodedInputStream input) throws IOException {
            return (Type) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Type parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Type) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Type prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Type, Builder> implements TypeOrBuilder {
            private Builder() {
                super(Type.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.TypeOrBuilder
            public int getType() {
                return ((Type) this.instance).getType();
            }

            public Builder setType(int value) {
                copyOnWrite();
                ((Type) this.instance).setType(value);
                return this;
            }

            public Builder clearType() {
                copyOnWrite();
                ((Type) this.instance).clearType();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.TypeOrBuilder
            public int getAi() {
                return ((Type) this.instance).getAi();
            }

            public Builder setAi(int value) {
                copyOnWrite();
                ((Type) this.instance).setAi(value);
                return this;
            }

            public Builder clearAi() {
                copyOnWrite();
                ((Type) this.instance).clearAi();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Type();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"type_", "ai_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0002\u0000\u0000\u0001\u0002\u0002\u0000\u0000\u0000\u0001\u0004\u0002\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Type> parser = PARSER;
                    if (parser == null) {
                        synchronized (Type.class) {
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
            Type defaultInstance = new Type();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Type.class, defaultInstance);
        }

        public static Type getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Type> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class Distance extends GeneratedMessageLite<Distance, Builder> implements DistanceOrBuilder {
        private static final Distance DEFAULT_INSTANCE;
        public static final int DISTANCE_FIELD_NUMBER = 1;
        private static volatile Parser<Distance> PARSER;
        private float distance_;

        private Distance() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.DistanceOrBuilder
        public float getDistance() {
            return this.distance_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setDistance(float value) {
            this.distance_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearDistance() {
            this.distance_ = 0.0f;
        }

        public static Distance parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Distance) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Distance parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Distance) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Distance parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Distance) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Distance parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Distance) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Distance parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Distance) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Distance parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Distance) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Distance parseFrom(InputStream input) throws IOException {
            return (Distance) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Distance parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Distance) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Distance parseDelimitedFrom(InputStream input) throws IOException {
            return (Distance) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Distance parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Distance) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Distance parseFrom(CodedInputStream input) throws IOException {
            return (Distance) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Distance parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Distance) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Distance prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Distance, Builder> implements DistanceOrBuilder {
            private Builder() {
                super(Distance.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.DistanceOrBuilder
            public float getDistance() {
                return ((Distance) this.instance).getDistance();
            }

            public Builder setDistance(float value) {
                copyOnWrite();
                ((Distance) this.instance).setDistance(value);
                return this;
            }

            public Builder clearDistance() {
                copyOnWrite();
                ((Distance) this.instance).clearDistance();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Distance();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"distance_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0001\u0000\u0000\u0001\u0001\u0001\u0000\u0000\u0000\u0001\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Distance> parser = PARSER;
                    if (parser == null) {
                        synchronized (Distance.class) {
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
            Distance defaultInstance = new Distance();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Distance.class, defaultInstance);
        }

        public static Distance getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Distance> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class Time extends GeneratedMessageLite<Time, Builder> implements TimeOrBuilder {
        private static final Time DEFAULT_INSTANCE;
        private static volatile Parser<Time> PARSER = null;
        public static final int PAUSEDURATION_FIELD_NUMBER = 3;
        public static final int TOTALDURATION_FIELD_NUMBER = 1;
        public static final int WORKOUTDURATION_FIELD_NUMBER = 2;
        private int pauseDuration_;
        private int totalDuration_;
        private int workoutDuration_;

        private Time() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.TimeOrBuilder
        public int getTotalDuration() {
            return this.totalDuration_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTotalDuration(int value) {
            this.totalDuration_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTotalDuration() {
            this.totalDuration_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.TimeOrBuilder
        public int getWorkoutDuration() {
            return this.workoutDuration_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setWorkoutDuration(int value) {
            this.workoutDuration_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearWorkoutDuration() {
            this.workoutDuration_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.TimeOrBuilder
        public int getPauseDuration() {
            return this.pauseDuration_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setPauseDuration(int value) {
            this.pauseDuration_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearPauseDuration() {
            this.pauseDuration_ = 0;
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

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Time, Builder> implements TimeOrBuilder {
            private Builder() {
                super(Time.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.TimeOrBuilder
            public int getTotalDuration() {
                return ((Time) this.instance).getTotalDuration();
            }

            public Builder setTotalDuration(int value) {
                copyOnWrite();
                ((Time) this.instance).setTotalDuration(value);
                return this;
            }

            public Builder clearTotalDuration() {
                copyOnWrite();
                ((Time) this.instance).clearTotalDuration();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.TimeOrBuilder
            public int getWorkoutDuration() {
                return ((Time) this.instance).getWorkoutDuration();
            }

            public Builder setWorkoutDuration(int value) {
                copyOnWrite();
                ((Time) this.instance).setWorkoutDuration(value);
                return this;
            }

            public Builder clearWorkoutDuration() {
                copyOnWrite();
                ((Time) this.instance).clearWorkoutDuration();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.TimeOrBuilder
            public int getPauseDuration() {
                return ((Time) this.instance).getPauseDuration();
            }

            public Builder setPauseDuration(int value) {
                copyOnWrite();
                ((Time) this.instance).setPauseDuration(value);
                return this;
            }

            public Builder clearPauseDuration() {
                copyOnWrite();
                ((Time) this.instance).clearPauseDuration();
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
                    Object[] objects = {"totalDuration_", "workoutDuration_", "pauseDuration_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0003\u0000\u0000\u0001\u0003\u0003\u0000\u0000\u0000\u0001\u0004\u0002\u0004\u0003\u0004", objects);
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

    /* loaded from: classes5.dex */
    public static final class Pace extends GeneratedMessageLite<Pace, Builder> implements PaceOrBuilder {
        public static final int AVG_FIELD_NUMBER = 1;
        public static final int BEST_FIELD_NUMBER = 2;
        private static final Pace DEFAULT_INSTANCE;
        private static volatile Parser<Pace> PARSER;
        private float avg_;
        private float best_;

        private Pace() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.PaceOrBuilder
        public float getAvg() {
            return this.avg_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAvg(float value) {
            this.avg_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAvg() {
            this.avg_ = 0.0f;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.PaceOrBuilder
        public float getBest() {
            return this.best_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setBest(float value) {
            this.best_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearBest() {
            this.best_ = 0.0f;
        }

        public static Pace parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Pace) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Pace parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Pace) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Pace parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Pace) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Pace parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Pace) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Pace parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Pace) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Pace parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Pace) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Pace parseFrom(InputStream input) throws IOException {
            return (Pace) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Pace parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Pace) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Pace parseDelimitedFrom(InputStream input) throws IOException {
            return (Pace) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Pace parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Pace) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Pace parseFrom(CodedInputStream input) throws IOException {
            return (Pace) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Pace parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Pace) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Pace prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Pace, Builder> implements PaceOrBuilder {
            private Builder() {
                super(Pace.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.PaceOrBuilder
            public float getAvg() {
                return ((Pace) this.instance).getAvg();
            }

            public Builder setAvg(float value) {
                copyOnWrite();
                ((Pace) this.instance).setAvg(value);
                return this;
            }

            public Builder clearAvg() {
                copyOnWrite();
                ((Pace) this.instance).clearAvg();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.PaceOrBuilder
            public float getBest() {
                return ((Pace) this.instance).getBest();
            }

            public Builder setBest(float value) {
                copyOnWrite();
                ((Pace) this.instance).setBest(value);
                return this;
            }

            public Builder clearBest() {
                copyOnWrite();
                ((Pace) this.instance).clearBest();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Pace();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"avg_", "best_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0002\u0000\u0000\u0001\u0002\u0002\u0000\u0000\u0000\u0001\u0001\u0002\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Pace> parser = PARSER;
                    if (parser == null) {
                        synchronized (Pace.class) {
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
            Pace defaultInstance = new Pace();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Pace.class, defaultInstance);
        }

        public static Pace getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Pace> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class Altitude extends GeneratedMessageLite<Altitude, Builder> implements AltitudeOrBuilder {
        public static final int AVGALTITUDE_FIELD_NUMBER = 3;
        private static final Altitude DEFAULT_INSTANCE;
        public static final int ELEVATIONGAIN_FIELD_NUMBER = 5;
        public static final int ELEVATIONLOSS_FIELD_NUMBER = 6;
        public static final int MAXALTITUDE_FIELD_NUMBER = 1;
        public static final int MINALTITUDE_FIELD_NUMBER = 2;
        private static volatile Parser<Altitude> PARSER = null;
        public static final int TOTALCLIMBING_FIELD_NUMBER = 4;
        private int avgAltitude_;
        private int elevationGain_;
        private int elevationLoss_;
        private int maxAltitude_;
        private int minAltitude_;
        private int totalClimbing_;

        private Altitude() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
        public int getMaxAltitude() {
            return this.maxAltitude_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMaxAltitude(int value) {
            this.maxAltitude_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMaxAltitude() {
            this.maxAltitude_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
        public int getMinAltitude() {
            return this.minAltitude_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMinAltitude(int value) {
            this.minAltitude_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMinAltitude() {
            this.minAltitude_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
        public int getAvgAltitude() {
            return this.avgAltitude_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAvgAltitude(int value) {
            this.avgAltitude_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAvgAltitude() {
            this.avgAltitude_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
        public int getTotalClimbing() {
            return this.totalClimbing_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTotalClimbing(int value) {
            this.totalClimbing_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTotalClimbing() {
            this.totalClimbing_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
        public int getElevationGain() {
            return this.elevationGain_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setElevationGain(int value) {
            this.elevationGain_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearElevationGain() {
            this.elevationGain_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
        public int getElevationLoss() {
            return this.elevationLoss_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setElevationLoss(int value) {
            this.elevationLoss_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearElevationLoss() {
            this.elevationLoss_ = 0;
        }

        public static Altitude parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Altitude) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Altitude parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Altitude) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Altitude parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Altitude) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Altitude parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Altitude) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Altitude parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Altitude) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Altitude parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Altitude) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Altitude parseFrom(InputStream input) throws IOException {
            return (Altitude) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Altitude parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Altitude) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Altitude parseDelimitedFrom(InputStream input) throws IOException {
            return (Altitude) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Altitude parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Altitude) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Altitude parseFrom(CodedInputStream input) throws IOException {
            return (Altitude) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Altitude parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Altitude) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Altitude prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Altitude, Builder> implements AltitudeOrBuilder {
            private Builder() {
                super(Altitude.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
            public int getMaxAltitude() {
                return ((Altitude) this.instance).getMaxAltitude();
            }

            public Builder setMaxAltitude(int value) {
                copyOnWrite();
                ((Altitude) this.instance).setMaxAltitude(value);
                return this;
            }

            public Builder clearMaxAltitude() {
                copyOnWrite();
                ((Altitude) this.instance).clearMaxAltitude();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
            public int getMinAltitude() {
                return ((Altitude) this.instance).getMinAltitude();
            }

            public Builder setMinAltitude(int value) {
                copyOnWrite();
                ((Altitude) this.instance).setMinAltitude(value);
                return this;
            }

            public Builder clearMinAltitude() {
                copyOnWrite();
                ((Altitude) this.instance).clearMinAltitude();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
            public int getAvgAltitude() {
                return ((Altitude) this.instance).getAvgAltitude();
            }

            public Builder setAvgAltitude(int value) {
                copyOnWrite();
                ((Altitude) this.instance).setAvgAltitude(value);
                return this;
            }

            public Builder clearAvgAltitude() {
                copyOnWrite();
                ((Altitude) this.instance).clearAvgAltitude();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
            public int getTotalClimbing() {
                return ((Altitude) this.instance).getTotalClimbing();
            }

            public Builder setTotalClimbing(int value) {
                copyOnWrite();
                ((Altitude) this.instance).setTotalClimbing(value);
                return this;
            }

            public Builder clearTotalClimbing() {
                copyOnWrite();
                ((Altitude) this.instance).clearTotalClimbing();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
            public int getElevationGain() {
                return ((Altitude) this.instance).getElevationGain();
            }

            public Builder setElevationGain(int value) {
                copyOnWrite();
                ((Altitude) this.instance).setElevationGain(value);
                return this;
            }

            public Builder clearElevationGain() {
                copyOnWrite();
                ((Altitude) this.instance).clearElevationGain();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.AltitudeOrBuilder
            public int getElevationLoss() {
                return ((Altitude) this.instance).getElevationLoss();
            }

            public Builder setElevationLoss(int value) {
                copyOnWrite();
                ((Altitude) this.instance).setElevationLoss(value);
                return this;
            }

            public Builder clearElevationLoss() {
                copyOnWrite();
                ((Altitude) this.instance).clearElevationLoss();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Altitude();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"maxAltitude_", "minAltitude_", "avgAltitude_", "totalClimbing_", "elevationGain_", "elevationLoss_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0006\u0000\u0000\u0001\u0006\u0006\u0000\u0000\u0000\u0001\u0004\u0002\u0004\u0003\u0004\u0004\u0004\u0005\u0004\u0006\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Altitude> parser = PARSER;
                    if (parser == null) {
                        synchronized (Altitude.class) {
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
            Altitude defaultInstance = new Altitude();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Altitude.class, defaultInstance);
        }

        public static Altitude getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Altitude> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class Calories extends GeneratedMessageLite<Calories, Builder> implements CaloriesOrBuilder {
        public static final int CALORIES_FIELD_NUMBER = 1;
        private static final Calories DEFAULT_INSTANCE;
        private static volatile Parser<Calories> PARSER;
        private int calories_;

        private Calories() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.CaloriesOrBuilder
        public int getCalories() {
            return this.calories_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCalories(int value) {
            this.calories_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCalories() {
            this.calories_ = 0;
        }

        public static Calories parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Calories) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Calories parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Calories) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Calories parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Calories) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Calories parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Calories) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Calories parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Calories) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Calories parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Calories) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Calories parseFrom(InputStream input) throws IOException {
            return (Calories) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Calories parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Calories) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Calories parseDelimitedFrom(InputStream input) throws IOException {
            return (Calories) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Calories parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Calories) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Calories parseFrom(CodedInputStream input) throws IOException {
            return (Calories) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Calories parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Calories) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Calories prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Calories, Builder> implements CaloriesOrBuilder {
            private Builder() {
                super(Calories.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.CaloriesOrBuilder
            public int getCalories() {
                return ((Calories) this.instance).getCalories();
            }

            public Builder setCalories(int value) {
                copyOnWrite();
                ((Calories) this.instance).setCalories(value);
                return this;
            }

            public Builder clearCalories() {
                copyOnWrite();
                ((Calories) this.instance).clearCalories();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Calories();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"calories_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0001\u0000\u0000\u0001\u0001\u0001\u0000\u0000\u0000\u0001\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Calories> parser = PARSER;
                    if (parser == null) {
                        synchronized (Calories.class) {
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
            Calories defaultInstance = new Calories();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Calories.class, defaultInstance);
        }

        public static Calories getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Calories> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class HeartRateZones extends GeneratedMessageLite<HeartRateZones, Builder> implements HeartRateZonesOrBuilder {
        private static final HeartRateZones DEFAULT_INSTANCE;
        private static volatile Parser<HeartRateZones> PARSER = null;
        public static final int ZONEMAX_FIELD_NUMBER = 2;
        public static final int ZONETIME_FIELD_NUMBER = 3;
        private int zoneMaxMemoizedSerializedSize = -1;
        private int zoneTimeMemoizedSerializedSize = -1;
        private Internal.IntList zoneMax_ = emptyIntList();
        private Internal.IntList zoneTime_ = emptyIntList();

        private HeartRateZones() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
        public List<Integer> getZoneMaxList() {
            return this.zoneMax_;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
        public int getZoneMaxCount() {
            return this.zoneMax_.size();
        }

        @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
        public int getZoneMax(int index) {
            return this.zoneMax_.getInt(index);
        }

        private void ensureZoneMaxIsMutable() {
            Internal.IntList tmp = this.zoneMax_;
            if (!tmp.isModifiable()) {
                this.zoneMax_ = GeneratedMessageLite.mutableCopy(tmp);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setZoneMax(int index, int value) {
            ensureZoneMaxIsMutable();
            this.zoneMax_.setInt(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addZoneMax(int value) {
            ensureZoneMaxIsMutable();
            this.zoneMax_.addInt(value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addAllZoneMax(Iterable<? extends Integer> values) {
            ensureZoneMaxIsMutable();
            AbstractMessageLite.addAll(values, this.zoneMax_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearZoneMax() {
            this.zoneMax_ = emptyIntList();
        }

        @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
        public List<Integer> getZoneTimeList() {
            return this.zoneTime_;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
        public int getZoneTimeCount() {
            return this.zoneTime_.size();
        }

        @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
        public int getZoneTime(int index) {
            return this.zoneTime_.getInt(index);
        }

        private void ensureZoneTimeIsMutable() {
            Internal.IntList tmp = this.zoneTime_;
            if (!tmp.isModifiable()) {
                this.zoneTime_ = GeneratedMessageLite.mutableCopy(tmp);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setZoneTime(int index, int value) {
            ensureZoneTimeIsMutable();
            this.zoneTime_.setInt(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addZoneTime(int value) {
            ensureZoneTimeIsMutable();
            this.zoneTime_.addInt(value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addAllZoneTime(Iterable<? extends Integer> values) {
            ensureZoneTimeIsMutable();
            AbstractMessageLite.addAll(values, this.zoneTime_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearZoneTime() {
            this.zoneTime_ = emptyIntList();
        }

        public static HeartRateZones parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (HeartRateZones) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static HeartRateZones parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (HeartRateZones) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static HeartRateZones parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (HeartRateZones) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static HeartRateZones parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (HeartRateZones) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static HeartRateZones parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (HeartRateZones) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static HeartRateZones parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (HeartRateZones) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static HeartRateZones parseFrom(InputStream input) throws IOException {
            return (HeartRateZones) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static HeartRateZones parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (HeartRateZones) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static HeartRateZones parseDelimitedFrom(InputStream input) throws IOException {
            return (HeartRateZones) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static HeartRateZones parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (HeartRateZones) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static HeartRateZones parseFrom(CodedInputStream input) throws IOException {
            return (HeartRateZones) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static HeartRateZones parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (HeartRateZones) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(HeartRateZones prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<HeartRateZones, Builder> implements HeartRateZonesOrBuilder {
            private Builder() {
                super(HeartRateZones.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
            public List<Integer> getZoneMaxList() {
                return DesugarCollections.unmodifiableList(((HeartRateZones) this.instance).getZoneMaxList());
            }

            @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
            public int getZoneMaxCount() {
                return ((HeartRateZones) this.instance).getZoneMaxCount();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
            public int getZoneMax(int index) {
                return ((HeartRateZones) this.instance).getZoneMax(index);
            }

            public Builder setZoneMax(int index, int value) {
                copyOnWrite();
                ((HeartRateZones) this.instance).setZoneMax(index, value);
                return this;
            }

            public Builder addZoneMax(int value) {
                copyOnWrite();
                ((HeartRateZones) this.instance).addZoneMax(value);
                return this;
            }

            public Builder addAllZoneMax(Iterable<? extends Integer> values) {
                copyOnWrite();
                ((HeartRateZones) this.instance).addAllZoneMax(values);
                return this;
            }

            public Builder clearZoneMax() {
                copyOnWrite();
                ((HeartRateZones) this.instance).clearZoneMax();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
            public List<Integer> getZoneTimeList() {
                return DesugarCollections.unmodifiableList(((HeartRateZones) this.instance).getZoneTimeList());
            }

            @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
            public int getZoneTimeCount() {
                return ((HeartRateZones) this.instance).getZoneTimeCount();
            }

            @Override // id.icapps.savera.proto.HuamiProtos.HeartRateZonesOrBuilder
            public int getZoneTime(int index) {
                return ((HeartRateZones) this.instance).getZoneTime(index);
            }

            public Builder setZoneTime(int index, int value) {
                copyOnWrite();
                ((HeartRateZones) this.instance).setZoneTime(index, value);
                return this;
            }

            public Builder addZoneTime(int value) {
                copyOnWrite();
                ((HeartRateZones) this.instance).addZoneTime(value);
                return this;
            }

            public Builder addAllZoneTime(Iterable<? extends Integer> values) {
                copyOnWrite();
                ((HeartRateZones) this.instance).addAllZoneTime(values);
                return this;
            }

            public Builder clearZoneTime() {
                copyOnWrite();
                ((HeartRateZones) this.instance).clearZoneTime();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new HeartRateZones();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"zoneMax_", "zoneTime_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0002\u0000\u0000\u0002\u0003\u0002\u0000\u0002\u0000\u0002'\u0003'", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<HeartRateZones> parser = PARSER;
                    if (parser == null) {
                        synchronized (HeartRateZones.class) {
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
            HeartRateZones defaultInstance = new HeartRateZones();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(HeartRateZones.class, defaultInstance);
        }

        public static HeartRateZones getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<HeartRateZones> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class Elevation extends GeneratedMessageLite<Elevation, Builder> implements ElevationOrBuilder {
        private static final Elevation DEFAULT_INSTANCE;
        public static final int DOWNHILLTIME_FIELD_NUMBER = 4;
        private static volatile Parser<Elevation> PARSER = null;
        public static final int UPHILLTIME_FIELD_NUMBER = 3;
        private int downhillTime_;
        private int uphillTime_;

        private Elevation() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.ElevationOrBuilder
        public int getUphillTime() {
            return this.uphillTime_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUphillTime(int value) {
            this.uphillTime_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUphillTime() {
            this.uphillTime_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.ElevationOrBuilder
        public int getDownhillTime() {
            return this.downhillTime_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setDownhillTime(int value) {
            this.downhillTime_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearDownhillTime() {
            this.downhillTime_ = 0;
        }

        public static Elevation parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Elevation) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Elevation parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Elevation) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Elevation parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Elevation) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Elevation parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Elevation) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Elevation parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Elevation) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Elevation parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Elevation) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Elevation parseFrom(InputStream input) throws IOException {
            return (Elevation) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Elevation parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Elevation) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Elevation parseDelimitedFrom(InputStream input) throws IOException {
            return (Elevation) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Elevation parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Elevation) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Elevation parseFrom(CodedInputStream input) throws IOException {
            return (Elevation) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Elevation parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Elevation) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Elevation prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Elevation, Builder> implements ElevationOrBuilder {
            private Builder() {
                super(Elevation.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.ElevationOrBuilder
            public int getUphillTime() {
                return ((Elevation) this.instance).getUphillTime();
            }

            public Builder setUphillTime(int value) {
                copyOnWrite();
                ((Elevation) this.instance).setUphillTime(value);
                return this;
            }

            public Builder clearUphillTime() {
                copyOnWrite();
                ((Elevation) this.instance).clearUphillTime();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.ElevationOrBuilder
            public int getDownhillTime() {
                return ((Elevation) this.instance).getDownhillTime();
            }

            public Builder setDownhillTime(int value) {
                copyOnWrite();
                ((Elevation) this.instance).setDownhillTime(value);
                return this;
            }

            public Builder clearDownhillTime() {
                copyOnWrite();
                ((Elevation) this.instance).clearDownhillTime();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Elevation();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"uphillTime_", "downhillTime_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0002\u0000\u0000\u0003\u0004\u0002\u0000\u0000\u0000\u0003\u000b\u0004\u000b", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Elevation> parser = PARSER;
                    if (parser == null) {
                        synchronized (Elevation.class) {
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
            Elevation defaultInstance = new Elevation();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Elevation.class, defaultInstance);
        }

        public static Elevation getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Elevation> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class TrainingEffect extends GeneratedMessageLite<TrainingEffect, Builder> implements TrainingEffectOrBuilder {
        public static final int AEROBICTRAININGEFFECT_FIELD_NUMBER = 4;
        public static final int ANAEROBICTRAININGEFFECT_FIELD_NUMBER = 5;
        public static final int CURRENTWORKOUTLOAD_FIELD_NUMBER = 6;
        private static final TrainingEffect DEFAULT_INSTANCE;
        public static final int MAXIMUMOXYGENUPTAKE_FIELD_NUMBER = 7;
        private static volatile Parser<TrainingEffect> PARSER;
        private float aerobicTrainingEffect_;
        private float anaerobicTrainingEffect_;
        private int currentWorkoutLoad_;
        private int maximumOxygenUptake_;

        private TrainingEffect() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.TrainingEffectOrBuilder
        public float getAerobicTrainingEffect() {
            return this.aerobicTrainingEffect_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAerobicTrainingEffect(float value) {
            this.aerobicTrainingEffect_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAerobicTrainingEffect() {
            this.aerobicTrainingEffect_ = 0.0f;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.TrainingEffectOrBuilder
        public float getAnaerobicTrainingEffect() {
            return this.anaerobicTrainingEffect_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAnaerobicTrainingEffect(float value) {
            this.anaerobicTrainingEffect_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAnaerobicTrainingEffect() {
            this.anaerobicTrainingEffect_ = 0.0f;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.TrainingEffectOrBuilder
        public int getCurrentWorkoutLoad() {
            return this.currentWorkoutLoad_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCurrentWorkoutLoad(int value) {
            this.currentWorkoutLoad_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCurrentWorkoutLoad() {
            this.currentWorkoutLoad_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.TrainingEffectOrBuilder
        public int getMaximumOxygenUptake() {
            return this.maximumOxygenUptake_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMaximumOxygenUptake(int value) {
            this.maximumOxygenUptake_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMaximumOxygenUptake() {
            this.maximumOxygenUptake_ = 0;
        }

        public static TrainingEffect parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (TrainingEffect) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TrainingEffect parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TrainingEffect) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TrainingEffect parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (TrainingEffect) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TrainingEffect parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TrainingEffect) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TrainingEffect parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (TrainingEffect) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static TrainingEffect parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (TrainingEffect) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static TrainingEffect parseFrom(InputStream input) throws IOException {
            return (TrainingEffect) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TrainingEffect parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TrainingEffect) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TrainingEffect parseDelimitedFrom(InputStream input) throws IOException {
            return (TrainingEffect) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static TrainingEffect parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TrainingEffect) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static TrainingEffect parseFrom(CodedInputStream input) throws IOException {
            return (TrainingEffect) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static TrainingEffect parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (TrainingEffect) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(TrainingEffect prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<TrainingEffect, Builder> implements TrainingEffectOrBuilder {
            private Builder() {
                super(TrainingEffect.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.TrainingEffectOrBuilder
            public float getAerobicTrainingEffect() {
                return ((TrainingEffect) this.instance).getAerobicTrainingEffect();
            }

            public Builder setAerobicTrainingEffect(float value) {
                copyOnWrite();
                ((TrainingEffect) this.instance).setAerobicTrainingEffect(value);
                return this;
            }

            public Builder clearAerobicTrainingEffect() {
                copyOnWrite();
                ((TrainingEffect) this.instance).clearAerobicTrainingEffect();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.TrainingEffectOrBuilder
            public float getAnaerobicTrainingEffect() {
                return ((TrainingEffect) this.instance).getAnaerobicTrainingEffect();
            }

            public Builder setAnaerobicTrainingEffect(float value) {
                copyOnWrite();
                ((TrainingEffect) this.instance).setAnaerobicTrainingEffect(value);
                return this;
            }

            public Builder clearAnaerobicTrainingEffect() {
                copyOnWrite();
                ((TrainingEffect) this.instance).clearAnaerobicTrainingEffect();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.TrainingEffectOrBuilder
            public int getCurrentWorkoutLoad() {
                return ((TrainingEffect) this.instance).getCurrentWorkoutLoad();
            }

            public Builder setCurrentWorkoutLoad(int value) {
                copyOnWrite();
                ((TrainingEffect) this.instance).setCurrentWorkoutLoad(value);
                return this;
            }

            public Builder clearCurrentWorkoutLoad() {
                copyOnWrite();
                ((TrainingEffect) this.instance).clearCurrentWorkoutLoad();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.TrainingEffectOrBuilder
            public int getMaximumOxygenUptake() {
                return ((TrainingEffect) this.instance).getMaximumOxygenUptake();
            }

            public Builder setMaximumOxygenUptake(int value) {
                copyOnWrite();
                ((TrainingEffect) this.instance).setMaximumOxygenUptake(value);
                return this;
            }

            public Builder clearMaximumOxygenUptake() {
                copyOnWrite();
                ((TrainingEffect) this.instance).clearMaximumOxygenUptake();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new TrainingEffect();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"aerobicTrainingEffect_", "anaerobicTrainingEffect_", "currentWorkoutLoad_", "maximumOxygenUptake_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0004\u0000\u0000\u0004\u0007\u0004\u0000\u0000\u0000\u0004\u0001\u0005\u0001\u0006\u0004\u0007\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<TrainingEffect> parser = PARSER;
                    if (parser == null) {
                        synchronized (TrainingEffect.class) {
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
            TrainingEffect defaultInstance = new TrainingEffect();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(TrainingEffect.class, defaultInstance);
        }

        public static TrainingEffect getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<TrainingEffect> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class SwimmingData extends GeneratedMessageLite<SwimmingData, Builder> implements SwimmingDataOrBuilder {
        public static final int AVGDPS_FIELD_NUMBER = 4;
        public static final int AVGSTROKERATE_FIELD_NUMBER = 6;
        private static final SwimmingData DEFAULT_INSTANCE;
        public static final int LANELENGTHUNIT_FIELD_NUMBER = 9;
        public static final int LANELENGTH_FIELD_NUMBER = 8;
        public static final int LAPS_FIELD_NUMBER = 2;
        public static final int MAXSTROKERATE_FIELD_NUMBER = 7;
        private static volatile Parser<SwimmingData> PARSER = null;
        public static final int STROKES_FIELD_NUMBER = 3;
        public static final int STYLE_FIELD_NUMBER = 1;
        public static final int SWOLF_FIELD_NUMBER = 5;
        private int avgDps_;
        private int avgStrokeRate_;
        private int laneLengthUnit_;
        private int laneLength_;
        private int laps_;
        private int maxStrokeRate_;
        private int strokes_;
        private int style_;
        private int swolf_;

        private SwimmingData() {
        }

        @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
        public int getStyle() {
            return this.style_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setStyle(int value) {
            this.style_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearStyle() {
            this.style_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
        public int getLaps() {
            return this.laps_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLaps(int value) {
            this.laps_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearLaps() {
            this.laps_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
        public int getStrokes() {
            return this.strokes_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setStrokes(int value) {
            this.strokes_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearStrokes() {
            this.strokes_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
        public int getAvgDps() {
            return this.avgDps_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAvgDps(int value) {
            this.avgDps_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAvgDps() {
            this.avgDps_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
        public int getSwolf() {
            return this.swolf_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSwolf(int value) {
            this.swolf_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSwolf() {
            this.swolf_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
        public int getAvgStrokeRate() {
            return this.avgStrokeRate_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAvgStrokeRate(int value) {
            this.avgStrokeRate_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAvgStrokeRate() {
            this.avgStrokeRate_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
        public int getMaxStrokeRate() {
            return this.maxStrokeRate_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMaxStrokeRate(int value) {
            this.maxStrokeRate_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMaxStrokeRate() {
            this.maxStrokeRate_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
        public int getLaneLength() {
            return this.laneLength_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLaneLength(int value) {
            this.laneLength_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearLaneLength() {
            this.laneLength_ = 0;
        }

        @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
        public int getLaneLengthUnit() {
            return this.laneLengthUnit_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLaneLengthUnit(int value) {
            this.laneLengthUnit_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearLaneLengthUnit() {
            this.laneLengthUnit_ = 0;
        }

        public static SwimmingData parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (SwimmingData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SwimmingData parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SwimmingData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SwimmingData parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (SwimmingData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SwimmingData parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SwimmingData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SwimmingData parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (SwimmingData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SwimmingData parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SwimmingData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SwimmingData parseFrom(InputStream input) throws IOException {
            return (SwimmingData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SwimmingData parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SwimmingData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SwimmingData parseDelimitedFrom(InputStream input) throws IOException {
            return (SwimmingData) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static SwimmingData parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SwimmingData) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SwimmingData parseFrom(CodedInputStream input) throws IOException {
            return (SwimmingData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SwimmingData parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SwimmingData) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(SwimmingData prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<SwimmingData, Builder> implements SwimmingDataOrBuilder {
            private Builder() {
                super(SwimmingData.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
            public int getStyle() {
                return ((SwimmingData) this.instance).getStyle();
            }

            public Builder setStyle(int value) {
                copyOnWrite();
                ((SwimmingData) this.instance).setStyle(value);
                return this;
            }

            public Builder clearStyle() {
                copyOnWrite();
                ((SwimmingData) this.instance).clearStyle();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
            public int getLaps() {
                return ((SwimmingData) this.instance).getLaps();
            }

            public Builder setLaps(int value) {
                copyOnWrite();
                ((SwimmingData) this.instance).setLaps(value);
                return this;
            }

            public Builder clearLaps() {
                copyOnWrite();
                ((SwimmingData) this.instance).clearLaps();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
            public int getStrokes() {
                return ((SwimmingData) this.instance).getStrokes();
            }

            public Builder setStrokes(int value) {
                copyOnWrite();
                ((SwimmingData) this.instance).setStrokes(value);
                return this;
            }

            public Builder clearStrokes() {
                copyOnWrite();
                ((SwimmingData) this.instance).clearStrokes();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
            public int getAvgDps() {
                return ((SwimmingData) this.instance).getAvgDps();
            }

            public Builder setAvgDps(int value) {
                copyOnWrite();
                ((SwimmingData) this.instance).setAvgDps(value);
                return this;
            }

            public Builder clearAvgDps() {
                copyOnWrite();
                ((SwimmingData) this.instance).clearAvgDps();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
            public int getSwolf() {
                return ((SwimmingData) this.instance).getSwolf();
            }

            public Builder setSwolf(int value) {
                copyOnWrite();
                ((SwimmingData) this.instance).setSwolf(value);
                return this;
            }

            public Builder clearSwolf() {
                copyOnWrite();
                ((SwimmingData) this.instance).clearSwolf();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
            public int getAvgStrokeRate() {
                return ((SwimmingData) this.instance).getAvgStrokeRate();
            }

            public Builder setAvgStrokeRate(int value) {
                copyOnWrite();
                ((SwimmingData) this.instance).setAvgStrokeRate(value);
                return this;
            }

            public Builder clearAvgStrokeRate() {
                copyOnWrite();
                ((SwimmingData) this.instance).clearAvgStrokeRate();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
            public int getMaxStrokeRate() {
                return ((SwimmingData) this.instance).getMaxStrokeRate();
            }

            public Builder setMaxStrokeRate(int value) {
                copyOnWrite();
                ((SwimmingData) this.instance).setMaxStrokeRate(value);
                return this;
            }

            public Builder clearMaxStrokeRate() {
                copyOnWrite();
                ((SwimmingData) this.instance).clearMaxStrokeRate();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
            public int getLaneLength() {
                return ((SwimmingData) this.instance).getLaneLength();
            }

            public Builder setLaneLength(int value) {
                copyOnWrite();
                ((SwimmingData) this.instance).setLaneLength(value);
                return this;
            }

            public Builder clearLaneLength() {
                copyOnWrite();
                ((SwimmingData) this.instance).clearLaneLength();
                return this;
            }

            @Override // id.icapps.savera.proto.HuamiProtos.SwimmingDataOrBuilder
            public int getLaneLengthUnit() {
                return ((SwimmingData) this.instance).getLaneLengthUnit();
            }

            public Builder setLaneLengthUnit(int value) {
                copyOnWrite();
                ((SwimmingData) this.instance).setLaneLengthUnit(value);
                return this;
            }

            public Builder clearLaneLengthUnit() {
                copyOnWrite();
                ((SwimmingData) this.instance).clearLaneLengthUnit();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new SwimmingData();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"style_", "laps_", "strokes_", "avgDps_", "swolf_", "avgStrokeRate_", "maxStrokeRate_", "laneLength_", "laneLengthUnit_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\t\u0000\u0000\u0001\t\t\u0000\u0000\u0000\u0001\u000b\u0002\u000b\u0003\u000b\u0004\u000b\u0005\u000b\u0006\u000b\u0007\u000b\b\u000b\t\u000b", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<SwimmingData> parser = PARSER;
                    if (parser == null) {
                        synchronized (SwimmingData.class) {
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
            SwimmingData defaultInstance = new SwimmingData();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(SwimmingData.class, defaultInstance);
        }

        public static SwimmingData getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<SwimmingData> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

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
public final class SMAQ2OSSProtos {

    /* loaded from: classes5.dex */
    public interface CallControlOrBuilder extends MessageLiteOrBuilder {
        int getCallEvent();
    }

    /* loaded from: classes5.dex */
    public interface CallNotificationOrBuilder extends MessageLiteOrBuilder {
        int getCommand();

        String getName();

        ByteString getNameBytes();

        String getNumber();

        ByteString getNumberBytes();
    }

    /* loaded from: classes5.dex */
    public interface ForecastOrBuilder extends MessageLiteOrBuilder {
        int getCondition();

        int getTemperatureMax();

        int getTemperatureMin();
    }

    /* loaded from: classes5.dex */
    public interface MessageNotificationOrBuilder extends MessageLiteOrBuilder {
        String getBody();

        ByteString getBodyBytes();

        String getSender();

        ByteString getSenderBytes();

        String getSubject();

        ByteString getSubjectBytes();

        int getTimestamp();

        int getType();
    }

    /* loaded from: classes5.dex */
    public interface MusicControlOrBuilder extends MessageLiteOrBuilder {
        int getMusicEvent();
    }

    /* loaded from: classes5.dex */
    public interface MusicInfoOrBuilder extends MessageLiteOrBuilder {
        String getAlbum();

        ByteString getAlbumBytes();

        String getArtist();

        ByteString getArtistBytes();

        String getTrack();

        ByteString getTrackBytes();
    }

    /* loaded from: classes5.dex */
    public interface SetTimeOrBuilder extends MessageLiteOrBuilder {
        int getTimestamp();
    }

    /* loaded from: classes5.dex */
    public interface SetWeatherOrBuilder extends MessageLiteOrBuilder {
        int getCondition();

        Forecast getForecasts(int i);

        int getForecastsCount();

        List<Forecast> getForecastsList();

        int getHumidity();

        int getTemperature();

        int getTemperatureMax();

        int getTemperatureMin();

        int getTimestamp();
    }

    private SMAQ2OSSProtos() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes5.dex */
    public static final class SetTime extends GeneratedMessageLite<SetTime, Builder> implements SetTimeOrBuilder {
        private static final SetTime DEFAULT_INSTANCE;
        private static volatile Parser<SetTime> PARSER = null;
        public static final int TIMESTAMP_FIELD_NUMBER = 1;
        private int timestamp_;

        private SetTime() {
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetTimeOrBuilder
        public int getTimestamp() {
            return this.timestamp_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTimestamp(int value) {
            this.timestamp_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTimestamp() {
            this.timestamp_ = 0;
        }

        public static SetTime parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (SetTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SetTime parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SetTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SetTime parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (SetTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SetTime parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SetTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SetTime parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (SetTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SetTime parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SetTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SetTime parseFrom(InputStream input) throws IOException {
            return (SetTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SetTime parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SetTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SetTime parseDelimitedFrom(InputStream input) throws IOException {
            return (SetTime) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static SetTime parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SetTime) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SetTime parseFrom(CodedInputStream input) throws IOException {
            return (SetTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SetTime parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SetTime) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(SetTime prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<SetTime, Builder> implements SetTimeOrBuilder {
            private Builder() {
                super(SetTime.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetTimeOrBuilder
            public int getTimestamp() {
                return ((SetTime) this.instance).getTimestamp();
            }

            public Builder setTimestamp(int value) {
                copyOnWrite();
                ((SetTime) this.instance).setTimestamp(value);
                return this;
            }

            public Builder clearTimestamp() {
                copyOnWrite();
                ((SetTime) this.instance).clearTimestamp();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new SetTime();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"timestamp_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0001\u0000\u0000\u0001\u0001\u0001\u0000\u0000\u0000\u0001\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<SetTime> parser = PARSER;
                    if (parser == null) {
                        synchronized (SetTime.class) {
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
            SetTime defaultInstance = new SetTime();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(SetTime.class, defaultInstance);
        }

        public static SetTime getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<SetTime> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class MusicControl extends GeneratedMessageLite<MusicControl, Builder> implements MusicControlOrBuilder {
        private static final MusicControl DEFAULT_INSTANCE;
        public static final int MUSIC_EVENT_FIELD_NUMBER = 1;
        private static volatile Parser<MusicControl> PARSER;
        private int musicEvent_;

        private MusicControl() {
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicControlOrBuilder
        public int getMusicEvent() {
            return this.musicEvent_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setMusicEvent(int value) {
            this.musicEvent_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearMusicEvent() {
            this.musicEvent_ = 0;
        }

        public static MusicControl parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (MusicControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static MusicControl parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (MusicControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static MusicControl parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (MusicControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static MusicControl parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (MusicControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static MusicControl parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (MusicControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static MusicControl parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (MusicControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static MusicControl parseFrom(InputStream input) throws IOException {
            return (MusicControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static MusicControl parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (MusicControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static MusicControl parseDelimitedFrom(InputStream input) throws IOException {
            return (MusicControl) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static MusicControl parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (MusicControl) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static MusicControl parseFrom(CodedInputStream input) throws IOException {
            return (MusicControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static MusicControl parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (MusicControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(MusicControl prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<MusicControl, Builder> implements MusicControlOrBuilder {
            private Builder() {
                super(MusicControl.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicControlOrBuilder
            public int getMusicEvent() {
                return ((MusicControl) this.instance).getMusicEvent();
            }

            public Builder setMusicEvent(int value) {
                copyOnWrite();
                ((MusicControl) this.instance).setMusicEvent(value);
                return this;
            }

            public Builder clearMusicEvent() {
                copyOnWrite();
                ((MusicControl) this.instance).clearMusicEvent();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new MusicControl();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"musicEvent_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0001\u0000\u0000\u0001\u0001\u0001\u0000\u0000\u0000\u0001\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<MusicControl> parser = PARSER;
                    if (parser == null) {
                        synchronized (MusicControl.class) {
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
            MusicControl defaultInstance = new MusicControl();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(MusicControl.class, defaultInstance);
        }

        public static MusicControl getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<MusicControl> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class CallControl extends GeneratedMessageLite<CallControl, Builder> implements CallControlOrBuilder {
        public static final int CALL_EVENT_FIELD_NUMBER = 1;
        private static final CallControl DEFAULT_INSTANCE;
        private static volatile Parser<CallControl> PARSER;
        private int callEvent_;

        private CallControl() {
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallControlOrBuilder
        public int getCallEvent() {
            return this.callEvent_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCallEvent(int value) {
            this.callEvent_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCallEvent() {
            this.callEvent_ = 0;
        }

        public static CallControl parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (CallControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CallControl parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CallControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CallControl parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (CallControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CallControl parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CallControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CallControl parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (CallControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CallControl parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CallControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CallControl parseFrom(InputStream input) throws IOException {
            return (CallControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static CallControl parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CallControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static CallControl parseDelimitedFrom(InputStream input) throws IOException {
            return (CallControl) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static CallControl parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CallControl) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static CallControl parseFrom(CodedInputStream input) throws IOException {
            return (CallControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static CallControl parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CallControl) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(CallControl prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<CallControl, Builder> implements CallControlOrBuilder {
            private Builder() {
                super(CallControl.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallControlOrBuilder
            public int getCallEvent() {
                return ((CallControl) this.instance).getCallEvent();
            }

            public Builder setCallEvent(int value) {
                copyOnWrite();
                ((CallControl) this.instance).setCallEvent(value);
                return this;
            }

            public Builder clearCallEvent() {
                copyOnWrite();
                ((CallControl) this.instance).clearCallEvent();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new CallControl();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"callEvent_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0001\u0000\u0000\u0001\u0001\u0001\u0000\u0000\u0000\u0001\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<CallControl> parser = PARSER;
                    if (parser == null) {
                        synchronized (CallControl.class) {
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
            CallControl defaultInstance = new CallControl();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(CallControl.class, defaultInstance);
        }

        public static CallControl getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<CallControl> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class Forecast extends GeneratedMessageLite<Forecast, Builder> implements ForecastOrBuilder {
        public static final int CONDITION_FIELD_NUMBER = 1;
        private static final Forecast DEFAULT_INSTANCE;
        private static volatile Parser<Forecast> PARSER = null;
        public static final int TEMPERATURE_MAX_FIELD_NUMBER = 3;
        public static final int TEMPERATURE_MIN_FIELD_NUMBER = 2;
        private int condition_;
        private int temperatureMax_;
        private int temperatureMin_;

        private Forecast() {
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.ForecastOrBuilder
        public int getCondition() {
            return this.condition_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCondition(int value) {
            this.condition_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCondition() {
            this.condition_ = 0;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.ForecastOrBuilder
        public int getTemperatureMin() {
            return this.temperatureMin_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTemperatureMin(int value) {
            this.temperatureMin_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTemperatureMin() {
            this.temperatureMin_ = 0;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.ForecastOrBuilder
        public int getTemperatureMax() {
            return this.temperatureMax_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTemperatureMax(int value) {
            this.temperatureMax_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTemperatureMax() {
            this.temperatureMax_ = 0;
        }

        public static Forecast parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Forecast) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Forecast parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Forecast) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Forecast parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Forecast) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Forecast parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Forecast) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Forecast parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Forecast) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Forecast parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Forecast) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Forecast parseFrom(InputStream input) throws IOException {
            return (Forecast) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Forecast parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Forecast) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Forecast parseDelimitedFrom(InputStream input) throws IOException {
            return (Forecast) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Forecast parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Forecast) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Forecast parseFrom(CodedInputStream input) throws IOException {
            return (Forecast) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Forecast parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Forecast) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Forecast prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Forecast, Builder> implements ForecastOrBuilder {
            private Builder() {
                super(Forecast.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.ForecastOrBuilder
            public int getCondition() {
                return ((Forecast) this.instance).getCondition();
            }

            public Builder setCondition(int value) {
                copyOnWrite();
                ((Forecast) this.instance).setCondition(value);
                return this;
            }

            public Builder clearCondition() {
                copyOnWrite();
                ((Forecast) this.instance).clearCondition();
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.ForecastOrBuilder
            public int getTemperatureMin() {
                return ((Forecast) this.instance).getTemperatureMin();
            }

            public Builder setTemperatureMin(int value) {
                copyOnWrite();
                ((Forecast) this.instance).setTemperatureMin(value);
                return this;
            }

            public Builder clearTemperatureMin() {
                copyOnWrite();
                ((Forecast) this.instance).clearTemperatureMin();
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.ForecastOrBuilder
            public int getTemperatureMax() {
                return ((Forecast) this.instance).getTemperatureMax();
            }

            public Builder setTemperatureMax(int value) {
                copyOnWrite();
                ((Forecast) this.instance).setTemperatureMax(value);
                return this;
            }

            public Builder clearTemperatureMax() {
                copyOnWrite();
                ((Forecast) this.instance).clearTemperatureMax();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Forecast();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"condition_", "temperatureMin_", "temperatureMax_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0003\u0000\u0000\u0001\u0003\u0003\u0000\u0000\u0000\u0001\u0004\u0002\u0004\u0003\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Forecast> parser = PARSER;
                    if (parser == null) {
                        synchronized (Forecast.class) {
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
            Forecast defaultInstance = new Forecast();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Forecast.class, defaultInstance);
        }

        public static Forecast getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Forecast> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class SetWeather extends GeneratedMessageLite<SetWeather, Builder> implements SetWeatherOrBuilder {
        public static final int CONDITION_FIELD_NUMBER = 2;
        private static final SetWeather DEFAULT_INSTANCE;
        public static final int FORECASTS_FIELD_NUMBER = 7;
        public static final int HUMIDITY_FIELD_NUMBER = 6;
        private static volatile Parser<SetWeather> PARSER = null;
        public static final int TEMPERATURE_FIELD_NUMBER = 3;
        public static final int TEMPERATURE_MAX_FIELD_NUMBER = 5;
        public static final int TEMPERATURE_MIN_FIELD_NUMBER = 4;
        public static final int TIMESTAMP_FIELD_NUMBER = 1;
        private int condition_;
        private Internal.ProtobufList<Forecast> forecasts_ = emptyProtobufList();
        private int humidity_;
        private int temperatureMax_;
        private int temperatureMin_;
        private int temperature_;
        private int timestamp_;

        private SetWeather() {
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
        public int getTimestamp() {
            return this.timestamp_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTimestamp(int value) {
            this.timestamp_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTimestamp() {
            this.timestamp_ = 0;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
        public int getCondition() {
            return this.condition_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCondition(int value) {
            this.condition_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCondition() {
            this.condition_ = 0;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
        public int getTemperature() {
            return this.temperature_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTemperature(int value) {
            this.temperature_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTemperature() {
            this.temperature_ = 0;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
        public int getTemperatureMin() {
            return this.temperatureMin_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTemperatureMin(int value) {
            this.temperatureMin_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTemperatureMin() {
            this.temperatureMin_ = 0;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
        public int getTemperatureMax() {
            return this.temperatureMax_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTemperatureMax(int value) {
            this.temperatureMax_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTemperatureMax() {
            this.temperatureMax_ = 0;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
        public int getHumidity() {
            return this.humidity_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setHumidity(int value) {
            this.humidity_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearHumidity() {
            this.humidity_ = 0;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
        public List<Forecast> getForecastsList() {
            return this.forecasts_;
        }

        public List<? extends ForecastOrBuilder> getForecastsOrBuilderList() {
            return this.forecasts_;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
        public int getForecastsCount() {
            return this.forecasts_.size();
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
        public Forecast getForecasts(int index) {
            return this.forecasts_.get(index);
        }

        public ForecastOrBuilder getForecastsOrBuilder(int index) {
            return this.forecasts_.get(index);
        }

        private void ensureForecastsIsMutable() {
            Internal.ProtobufList<Forecast> tmp = this.forecasts_;
            if (!tmp.isModifiable()) {
                this.forecasts_ = GeneratedMessageLite.mutableCopy(tmp);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setForecasts(int index, Forecast value) {
            value.getClass();
            ensureForecastsIsMutable();
            this.forecasts_.set(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addForecasts(Forecast value) {
            value.getClass();
            ensureForecastsIsMutable();
            this.forecasts_.add(value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addForecasts(int index, Forecast value) {
            value.getClass();
            ensureForecastsIsMutable();
            this.forecasts_.add(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addAllForecasts(Iterable<? extends Forecast> values) {
            ensureForecastsIsMutable();
            AbstractMessageLite.addAll(values, this.forecasts_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearForecasts() {
            this.forecasts_ = emptyProtobufList();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void removeForecasts(int index) {
            ensureForecastsIsMutable();
            this.forecasts_.remove(index);
        }

        public static SetWeather parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (SetWeather) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SetWeather parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SetWeather) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SetWeather parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (SetWeather) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SetWeather parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SetWeather) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SetWeather parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (SetWeather) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static SetWeather parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (SetWeather) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static SetWeather parseFrom(InputStream input) throws IOException {
            return (SetWeather) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SetWeather parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SetWeather) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SetWeather parseDelimitedFrom(InputStream input) throws IOException {
            return (SetWeather) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static SetWeather parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SetWeather) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static SetWeather parseFrom(CodedInputStream input) throws IOException {
            return (SetWeather) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static SetWeather parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (SetWeather) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(SetWeather prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<SetWeather, Builder> implements SetWeatherOrBuilder {
            private Builder() {
                super(SetWeather.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
            public int getTimestamp() {
                return ((SetWeather) this.instance).getTimestamp();
            }

            public Builder setTimestamp(int value) {
                copyOnWrite();
                ((SetWeather) this.instance).setTimestamp(value);
                return this;
            }

            public Builder clearTimestamp() {
                copyOnWrite();
                ((SetWeather) this.instance).clearTimestamp();
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
            public int getCondition() {
                return ((SetWeather) this.instance).getCondition();
            }

            public Builder setCondition(int value) {
                copyOnWrite();
                ((SetWeather) this.instance).setCondition(value);
                return this;
            }

            public Builder clearCondition() {
                copyOnWrite();
                ((SetWeather) this.instance).clearCondition();
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
            public int getTemperature() {
                return ((SetWeather) this.instance).getTemperature();
            }

            public Builder setTemperature(int value) {
                copyOnWrite();
                ((SetWeather) this.instance).setTemperature(value);
                return this;
            }

            public Builder clearTemperature() {
                copyOnWrite();
                ((SetWeather) this.instance).clearTemperature();
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
            public int getTemperatureMin() {
                return ((SetWeather) this.instance).getTemperatureMin();
            }

            public Builder setTemperatureMin(int value) {
                copyOnWrite();
                ((SetWeather) this.instance).setTemperatureMin(value);
                return this;
            }

            public Builder clearTemperatureMin() {
                copyOnWrite();
                ((SetWeather) this.instance).clearTemperatureMin();
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
            public int getTemperatureMax() {
                return ((SetWeather) this.instance).getTemperatureMax();
            }

            public Builder setTemperatureMax(int value) {
                copyOnWrite();
                ((SetWeather) this.instance).setTemperatureMax(value);
                return this;
            }

            public Builder clearTemperatureMax() {
                copyOnWrite();
                ((SetWeather) this.instance).clearTemperatureMax();
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
            public int getHumidity() {
                return ((SetWeather) this.instance).getHumidity();
            }

            public Builder setHumidity(int value) {
                copyOnWrite();
                ((SetWeather) this.instance).setHumidity(value);
                return this;
            }

            public Builder clearHumidity() {
                copyOnWrite();
                ((SetWeather) this.instance).clearHumidity();
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
            public List<Forecast> getForecastsList() {
                return DesugarCollections.unmodifiableList(((SetWeather) this.instance).getForecastsList());
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
            public int getForecastsCount() {
                return ((SetWeather) this.instance).getForecastsCount();
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.SetWeatherOrBuilder
            public Forecast getForecasts(int index) {
                return ((SetWeather) this.instance).getForecasts(index);
            }

            public Builder setForecasts(int index, Forecast value) {
                copyOnWrite();
                ((SetWeather) this.instance).setForecasts(index, value);
                return this;
            }

            public Builder setForecasts(int index, Forecast.Builder builderForValue) {
                copyOnWrite();
                ((SetWeather) this.instance).setForecasts(index, builderForValue.build());
                return this;
            }

            public Builder addForecasts(Forecast value) {
                copyOnWrite();
                ((SetWeather) this.instance).addForecasts(value);
                return this;
            }

            public Builder addForecasts(int index, Forecast value) {
                copyOnWrite();
                ((SetWeather) this.instance).addForecasts(index, value);
                return this;
            }

            public Builder addForecasts(Forecast.Builder builderForValue) {
                copyOnWrite();
                ((SetWeather) this.instance).addForecasts(builderForValue.build());
                return this;
            }

            public Builder addForecasts(int index, Forecast.Builder builderForValue) {
                copyOnWrite();
                ((SetWeather) this.instance).addForecasts(index, builderForValue.build());
                return this;
            }

            public Builder addAllForecasts(Iterable<? extends Forecast> values) {
                copyOnWrite();
                ((SetWeather) this.instance).addAllForecasts(values);
                return this;
            }

            public Builder clearForecasts() {
                copyOnWrite();
                ((SetWeather) this.instance).clearForecasts();
                return this;
            }

            public Builder removeForecasts(int index) {
                copyOnWrite();
                ((SetWeather) this.instance).removeForecasts(index);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new SetWeather();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"timestamp_", "condition_", "temperature_", "temperatureMin_", "temperatureMax_", "humidity_", "forecasts_", Forecast.class};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0007\u0000\u0000\u0001\u0007\u0007\u0000\u0001\u0000\u0001\u0004\u0002\u0004\u0003\u0004\u0004\u0004\u0005\u0004\u0006\u0004\u0007\u001b", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<SetWeather> parser = PARSER;
                    if (parser == null) {
                        synchronized (SetWeather.class) {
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
            SetWeather defaultInstance = new SetWeather();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(SetWeather.class, defaultInstance);
        }

        public static SetWeather getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<SetWeather> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class MessageNotification extends GeneratedMessageLite<MessageNotification, Builder> implements MessageNotificationOrBuilder {
        public static final int BODY_FIELD_NUMBER = 5;
        private static final MessageNotification DEFAULT_INSTANCE;
        private static volatile Parser<MessageNotification> PARSER = null;
        public static final int SENDER_FIELD_NUMBER = 3;
        public static final int SUBJECT_FIELD_NUMBER = 4;
        public static final int TIMESTAMP_FIELD_NUMBER = 1;
        public static final int TYPE_FIELD_NUMBER = 2;
        private int timestamp_;
        private int type_;
        private String sender_ = "";
        private String subject_ = "";
        private String body_ = "";

        private MessageNotification() {
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
        public int getTimestamp() {
            return this.timestamp_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTimestamp(int value) {
            this.timestamp_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTimestamp() {
            this.timestamp_ = 0;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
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

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
        public String getSender() {
            return this.sender_;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
        public ByteString getSenderBytes() {
            return ByteString.copyFromUtf8(this.sender_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSender(String value) {
            value.getClass();
            this.sender_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSender() {
            this.sender_ = getDefaultInstance().getSender();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSenderBytes(ByteString value) {
            checkByteStringIsUtf8(value);
            this.sender_ = value.toStringUtf8();
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
        public String getSubject() {
            return this.subject_;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
        public ByteString getSubjectBytes() {
            return ByteString.copyFromUtf8(this.subject_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSubject(String value) {
            value.getClass();
            this.subject_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSubject() {
            this.subject_ = getDefaultInstance().getSubject();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSubjectBytes(ByteString value) {
            checkByteStringIsUtf8(value);
            this.subject_ = value.toStringUtf8();
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
        public String getBody() {
            return this.body_;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
        public ByteString getBodyBytes() {
            return ByteString.copyFromUtf8(this.body_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setBody(String value) {
            value.getClass();
            this.body_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearBody() {
            this.body_ = getDefaultInstance().getBody();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setBodyBytes(ByteString value) {
            checkByteStringIsUtf8(value);
            this.body_ = value.toStringUtf8();
        }

        public static MessageNotification parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (MessageNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static MessageNotification parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (MessageNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static MessageNotification parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (MessageNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static MessageNotification parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (MessageNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static MessageNotification parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (MessageNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static MessageNotification parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (MessageNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static MessageNotification parseFrom(InputStream input) throws IOException {
            return (MessageNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static MessageNotification parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (MessageNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static MessageNotification parseDelimitedFrom(InputStream input) throws IOException {
            return (MessageNotification) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static MessageNotification parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (MessageNotification) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static MessageNotification parseFrom(CodedInputStream input) throws IOException {
            return (MessageNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static MessageNotification parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (MessageNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(MessageNotification prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<MessageNotification, Builder> implements MessageNotificationOrBuilder {
            private Builder() {
                super(MessageNotification.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
            public int getTimestamp() {
                return ((MessageNotification) this.instance).getTimestamp();
            }

            public Builder setTimestamp(int value) {
                copyOnWrite();
                ((MessageNotification) this.instance).setTimestamp(value);
                return this;
            }

            public Builder clearTimestamp() {
                copyOnWrite();
                ((MessageNotification) this.instance).clearTimestamp();
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
            public int getType() {
                return ((MessageNotification) this.instance).getType();
            }

            public Builder setType(int value) {
                copyOnWrite();
                ((MessageNotification) this.instance).setType(value);
                return this;
            }

            public Builder clearType() {
                copyOnWrite();
                ((MessageNotification) this.instance).clearType();
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
            public String getSender() {
                return ((MessageNotification) this.instance).getSender();
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
            public ByteString getSenderBytes() {
                return ((MessageNotification) this.instance).getSenderBytes();
            }

            public Builder setSender(String value) {
                copyOnWrite();
                ((MessageNotification) this.instance).setSender(value);
                return this;
            }

            public Builder clearSender() {
                copyOnWrite();
                ((MessageNotification) this.instance).clearSender();
                return this;
            }

            public Builder setSenderBytes(ByteString value) {
                copyOnWrite();
                ((MessageNotification) this.instance).setSenderBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
            public String getSubject() {
                return ((MessageNotification) this.instance).getSubject();
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
            public ByteString getSubjectBytes() {
                return ((MessageNotification) this.instance).getSubjectBytes();
            }

            public Builder setSubject(String value) {
                copyOnWrite();
                ((MessageNotification) this.instance).setSubject(value);
                return this;
            }

            public Builder clearSubject() {
                copyOnWrite();
                ((MessageNotification) this.instance).clearSubject();
                return this;
            }

            public Builder setSubjectBytes(ByteString value) {
                copyOnWrite();
                ((MessageNotification) this.instance).setSubjectBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
            public String getBody() {
                return ((MessageNotification) this.instance).getBody();
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MessageNotificationOrBuilder
            public ByteString getBodyBytes() {
                return ((MessageNotification) this.instance).getBodyBytes();
            }

            public Builder setBody(String value) {
                copyOnWrite();
                ((MessageNotification) this.instance).setBody(value);
                return this;
            }

            public Builder clearBody() {
                copyOnWrite();
                ((MessageNotification) this.instance).clearBody();
                return this;
            }

            public Builder setBodyBytes(ByteString value) {
                copyOnWrite();
                ((MessageNotification) this.instance).setBodyBytes(value);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new MessageNotification();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"timestamp_", "type_", "sender_", "subject_", "body_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0005\u0000\u0000\u0001\u0005\u0005\u0000\u0000\u0000\u0001\u000b\u0002\u0004\u0003Ȉ\u0004Ȉ\u0005Ȉ", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<MessageNotification> parser = PARSER;
                    if (parser == null) {
                        synchronized (MessageNotification.class) {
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
            MessageNotification defaultInstance = new MessageNotification();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(MessageNotification.class, defaultInstance);
        }

        public static MessageNotification getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<MessageNotification> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class CallNotification extends GeneratedMessageLite<CallNotification, Builder> implements CallNotificationOrBuilder {
        public static final int COMMAND_FIELD_NUMBER = 3;
        private static final CallNotification DEFAULT_INSTANCE;
        public static final int NAME_FIELD_NUMBER = 2;
        public static final int NUMBER_FIELD_NUMBER = 1;
        private static volatile Parser<CallNotification> PARSER;
        private int command_;
        private String number_ = "";
        private String name_ = "";

        private CallNotification() {
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallNotificationOrBuilder
        public String getNumber() {
            return this.number_;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallNotificationOrBuilder
        public ByteString getNumberBytes() {
            return ByteString.copyFromUtf8(this.number_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setNumber(String value) {
            value.getClass();
            this.number_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearNumber() {
            this.number_ = getDefaultInstance().getNumber();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setNumberBytes(ByteString value) {
            checkByteStringIsUtf8(value);
            this.number_ = value.toStringUtf8();
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallNotificationOrBuilder
        public String getName() {
            return this.name_;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallNotificationOrBuilder
        public ByteString getNameBytes() {
            return ByteString.copyFromUtf8(this.name_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setName(String value) {
            value.getClass();
            this.name_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearName() {
            this.name_ = getDefaultInstance().getName();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setNameBytes(ByteString value) {
            checkByteStringIsUtf8(value);
            this.name_ = value.toStringUtf8();
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallNotificationOrBuilder
        public int getCommand() {
            return this.command_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setCommand(int value) {
            this.command_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearCommand() {
            this.command_ = 0;
        }

        public static CallNotification parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (CallNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CallNotification parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CallNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CallNotification parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (CallNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CallNotification parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CallNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CallNotification parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (CallNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static CallNotification parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (CallNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static CallNotification parseFrom(InputStream input) throws IOException {
            return (CallNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static CallNotification parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CallNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static CallNotification parseDelimitedFrom(InputStream input) throws IOException {
            return (CallNotification) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static CallNotification parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CallNotification) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static CallNotification parseFrom(CodedInputStream input) throws IOException {
            return (CallNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static CallNotification parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (CallNotification) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(CallNotification prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<CallNotification, Builder> implements CallNotificationOrBuilder {
            private Builder() {
                super(CallNotification.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallNotificationOrBuilder
            public String getNumber() {
                return ((CallNotification) this.instance).getNumber();
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallNotificationOrBuilder
            public ByteString getNumberBytes() {
                return ((CallNotification) this.instance).getNumberBytes();
            }

            public Builder setNumber(String value) {
                copyOnWrite();
                ((CallNotification) this.instance).setNumber(value);
                return this;
            }

            public Builder clearNumber() {
                copyOnWrite();
                ((CallNotification) this.instance).clearNumber();
                return this;
            }

            public Builder setNumberBytes(ByteString value) {
                copyOnWrite();
                ((CallNotification) this.instance).setNumberBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallNotificationOrBuilder
            public String getName() {
                return ((CallNotification) this.instance).getName();
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallNotificationOrBuilder
            public ByteString getNameBytes() {
                return ((CallNotification) this.instance).getNameBytes();
            }

            public Builder setName(String value) {
                copyOnWrite();
                ((CallNotification) this.instance).setName(value);
                return this;
            }

            public Builder clearName() {
                copyOnWrite();
                ((CallNotification) this.instance).clearName();
                return this;
            }

            public Builder setNameBytes(ByteString value) {
                copyOnWrite();
                ((CallNotification) this.instance).setNameBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.CallNotificationOrBuilder
            public int getCommand() {
                return ((CallNotification) this.instance).getCommand();
            }

            public Builder setCommand(int value) {
                copyOnWrite();
                ((CallNotification) this.instance).setCommand(value);
                return this;
            }

            public Builder clearCommand() {
                copyOnWrite();
                ((CallNotification) this.instance).clearCommand();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new CallNotification();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"number_", "name_", "command_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0003\u0000\u0000\u0001\u0003\u0003\u0000\u0000\u0000\u0001Ȉ\u0002Ȉ\u0003\u0004", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<CallNotification> parser = PARSER;
                    if (parser == null) {
                        synchronized (CallNotification.class) {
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
            CallNotification defaultInstance = new CallNotification();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(CallNotification.class, defaultInstance);
        }

        public static CallNotification getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<CallNotification> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes5.dex */
    public static final class MusicInfo extends GeneratedMessageLite<MusicInfo, Builder> implements MusicInfoOrBuilder {
        public static final int ALBUM_FIELD_NUMBER = 2;
        public static final int ARTIST_FIELD_NUMBER = 1;
        private static final MusicInfo DEFAULT_INSTANCE;
        private static volatile Parser<MusicInfo> PARSER = null;
        public static final int TRACK_FIELD_NUMBER = 3;
        private String artist_ = "";
        private String album_ = "";
        private String track_ = "";

        private MusicInfo() {
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
        public String getArtist() {
            return this.artist_;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
        public ByteString getArtistBytes() {
            return ByteString.copyFromUtf8(this.artist_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setArtist(String value) {
            value.getClass();
            this.artist_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearArtist() {
            this.artist_ = getDefaultInstance().getArtist();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setArtistBytes(ByteString value) {
            checkByteStringIsUtf8(value);
            this.artist_ = value.toStringUtf8();
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
        public String getAlbum() {
            return this.album_;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
        public ByteString getAlbumBytes() {
            return ByteString.copyFromUtf8(this.album_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAlbum(String value) {
            value.getClass();
            this.album_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearAlbum() {
            this.album_ = getDefaultInstance().getAlbum();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setAlbumBytes(ByteString value) {
            checkByteStringIsUtf8(value);
            this.album_ = value.toStringUtf8();
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
        public String getTrack() {
            return this.track_;
        }

        @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
        public ByteString getTrackBytes() {
            return ByteString.copyFromUtf8(this.track_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTrack(String value) {
            value.getClass();
            this.track_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearTrack() {
            this.track_ = getDefaultInstance().getTrack();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setTrackBytes(ByteString value) {
            checkByteStringIsUtf8(value);
            this.track_ = value.toStringUtf8();
        }

        public static MusicInfo parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (MusicInfo) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static MusicInfo parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (MusicInfo) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static MusicInfo parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (MusicInfo) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static MusicInfo parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (MusicInfo) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static MusicInfo parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (MusicInfo) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static MusicInfo parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (MusicInfo) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static MusicInfo parseFrom(InputStream input) throws IOException {
            return (MusicInfo) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static MusicInfo parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (MusicInfo) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static MusicInfo parseDelimitedFrom(InputStream input) throws IOException {
            return (MusicInfo) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static MusicInfo parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (MusicInfo) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static MusicInfo parseFrom(CodedInputStream input) throws IOException {
            return (MusicInfo) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static MusicInfo parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (MusicInfo) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(MusicInfo prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes5.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<MusicInfo, Builder> implements MusicInfoOrBuilder {
            private Builder() {
                super(MusicInfo.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
            public String getArtist() {
                return ((MusicInfo) this.instance).getArtist();
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
            public ByteString getArtistBytes() {
                return ((MusicInfo) this.instance).getArtistBytes();
            }

            public Builder setArtist(String value) {
                copyOnWrite();
                ((MusicInfo) this.instance).setArtist(value);
                return this;
            }

            public Builder clearArtist() {
                copyOnWrite();
                ((MusicInfo) this.instance).clearArtist();
                return this;
            }

            public Builder setArtistBytes(ByteString value) {
                copyOnWrite();
                ((MusicInfo) this.instance).setArtistBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
            public String getAlbum() {
                return ((MusicInfo) this.instance).getAlbum();
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
            public ByteString getAlbumBytes() {
                return ((MusicInfo) this.instance).getAlbumBytes();
            }

            public Builder setAlbum(String value) {
                copyOnWrite();
                ((MusicInfo) this.instance).setAlbum(value);
                return this;
            }

            public Builder clearAlbum() {
                copyOnWrite();
                ((MusicInfo) this.instance).clearAlbum();
                return this;
            }

            public Builder setAlbumBytes(ByteString value) {
                copyOnWrite();
                ((MusicInfo) this.instance).setAlbumBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
            public String getTrack() {
                return ((MusicInfo) this.instance).getTrack();
            }

            @Override // id.icapps.savera.proto.SMAQ2OSSProtos.MusicInfoOrBuilder
            public ByteString getTrackBytes() {
                return ((MusicInfo) this.instance).getTrackBytes();
            }

            public Builder setTrack(String value) {
                copyOnWrite();
                ((MusicInfo) this.instance).setTrack(value);
                return this;
            }

            public Builder clearTrack() {
                copyOnWrite();
                ((MusicInfo) this.instance).clearTrack();
                return this;
            }

            public Builder setTrackBytes(ByteString value) {
                copyOnWrite();
                ((MusicInfo) this.instance).setTrackBytes(value);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new MusicInfo();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"artist_", "album_", "track_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0000\u0003\u0000\u0000\u0001\u0003\u0003\u0000\u0000\u0000\u0001Ȉ\u0002Ȉ\u0003Ȉ", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<MusicInfo> parser = PARSER;
                    if (parser == null) {
                        synchronized (MusicInfo.class) {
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
            MusicInfo defaultInstance = new MusicInfo();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(MusicInfo.class, defaultInstance);
        }

        public static MusicInfo getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<MusicInfo> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

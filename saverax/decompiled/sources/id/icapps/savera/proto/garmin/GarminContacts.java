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
public final class GarminContacts {

    /* loaded from: classes7.dex */
    public interface ContactOrBuilder extends MessageLiteOrBuilder {
        String getFirstName();

        ByteString getFirstNameBytes();

        String getFullName();

        ByteString getFullNameBytes();

        String getId();

        ByteString getIdBytes();

        String getLastName();

        ByteString getLastNameBytes();

        Phone getPhone(int i);

        int getPhoneCount();

        List<Phone> getPhoneList();

        int getUnk10();

        int getUnk12();

        int getUnk21();

        String getUnk7();

        ByteString getUnk7Bytes();

        int getUnk8();

        int getUnk9();

        long getUpdateTime();

        boolean hasFirstName();

        boolean hasFullName();

        boolean hasId();

        boolean hasLastName();

        boolean hasUnk10();

        boolean hasUnk12();

        boolean hasUnk21();

        boolean hasUnk7();

        boolean hasUnk8();

        boolean hasUnk9();

        boolean hasUpdateTime();
    }

    /* loaded from: classes7.dex */
    public interface PhoneOrBuilder extends MessageLiteOrBuilder {
        String getId();

        ByteString getIdBytes();

        String getNumber();

        ByteString getNumberBytes();

        int getUnk11();

        Unk12 getUnk12(int i);

        int getUnk12Count();

        List<Unk12> getUnk12List();

        int getUnk2();

        int getUnk3();

        int getUnk4();

        int getUnk5();

        int getUnk6();

        int getUnk7();

        String getUnk8();

        ByteString getUnk8Bytes();

        int getUnk9();

        boolean hasId();

        boolean hasNumber();

        boolean hasUnk11();

        boolean hasUnk2();

        boolean hasUnk3();

        boolean hasUnk4();

        boolean hasUnk5();

        boolean hasUnk6();

        boolean hasUnk7();

        boolean hasUnk8();

        boolean hasUnk9();
    }

    /* loaded from: classes7.dex */
    public interface ResponseOrBuilder extends MessageLiteOrBuilder {
        Contact getContact(int i);

        int getContactCount();

        List<Contact> getContactList();

        Contact getSelf();

        boolean hasSelf();
    }

    /* loaded from: classes7.dex */
    public interface Unk12OrBuilder extends MessageLiteOrBuilder {
        int getUnk1();

        int getUnk2();

        boolean hasUnk1();

        boolean hasUnk2();
    }

    private GarminContacts() {
    }

    public static void registerAllExtensions(ExtensionRegistryLite registry) {
    }

    /* loaded from: classes7.dex */
    public static final class Response extends GeneratedMessageLite<Response, Builder> implements ResponseOrBuilder {
        public static final int CONTACT_FIELD_NUMBER = 1;
        private static final Response DEFAULT_INSTANCE;
        private static volatile Parser<Response> PARSER = null;
        public static final int SELF_FIELD_NUMBER = 2;
        private int bitField0_;
        private Internal.ProtobufList<Contact> contact_ = emptyProtobufList();
        private Contact self_;

        private Response() {
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ResponseOrBuilder
        public List<Contact> getContactList() {
            return this.contact_;
        }

        public List<? extends ContactOrBuilder> getContactOrBuilderList() {
            return this.contact_;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ResponseOrBuilder
        public int getContactCount() {
            return this.contact_.size();
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ResponseOrBuilder
        public Contact getContact(int index) {
            return this.contact_.get(index);
        }

        public ContactOrBuilder getContactOrBuilder(int index) {
            return this.contact_.get(index);
        }

        private void ensureContactIsMutable() {
            Internal.ProtobufList<Contact> tmp = this.contact_;
            if (!tmp.isModifiable()) {
                this.contact_ = GeneratedMessageLite.mutableCopy(tmp);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setContact(int index, Contact value) {
            value.getClass();
            ensureContactIsMutable();
            this.contact_.set(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addContact(Contact value) {
            value.getClass();
            ensureContactIsMutable();
            this.contact_.add(value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addContact(int index, Contact value) {
            value.getClass();
            ensureContactIsMutable();
            this.contact_.add(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addAllContact(Iterable<? extends Contact> values) {
            ensureContactIsMutable();
            AbstractMessageLite.addAll(values, this.contact_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearContact() {
            this.contact_ = emptyProtobufList();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void removeContact(int index) {
            ensureContactIsMutable();
            this.contact_.remove(index);
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ResponseOrBuilder
        public boolean hasSelf() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ResponseOrBuilder
        public Contact getSelf() {
            return this.self_ == null ? Contact.getDefaultInstance() : this.self_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setSelf(Contact value) {
            value.getClass();
            this.self_ = value;
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void mergeSelf(Contact value) {
            value.getClass();
            if (this.self_ != null && this.self_ != Contact.getDefaultInstance()) {
                this.self_ = Contact.newBuilder(this.self_).mergeFrom((Contact.Builder) value).buildPartial();
            } else {
                this.self_ = value;
            }
            this.bitField0_ |= 1;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearSelf() {
            this.self_ = null;
            this.bitField0_ &= -2;
        }

        public static Response parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Response) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Response parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Response) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Response parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Response) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Response parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Response) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Response parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Response) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Response parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Response) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Response parseFrom(InputStream input) throws IOException {
            return (Response) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Response parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Response) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Response parseDelimitedFrom(InputStream input) throws IOException {
            return (Response) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Response parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Response) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Response parseFrom(CodedInputStream input) throws IOException {
            return (Response) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Response parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Response) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Response prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Response, Builder> implements ResponseOrBuilder {
            private Builder() {
                super(Response.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ResponseOrBuilder
            public List<Contact> getContactList() {
                return DesugarCollections.unmodifiableList(((Response) this.instance).getContactList());
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ResponseOrBuilder
            public int getContactCount() {
                return ((Response) this.instance).getContactCount();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ResponseOrBuilder
            public Contact getContact(int index) {
                return ((Response) this.instance).getContact(index);
            }

            public Builder setContact(int index, Contact value) {
                copyOnWrite();
                ((Response) this.instance).setContact(index, value);
                return this;
            }

            public Builder setContact(int index, Contact.Builder builderForValue) {
                copyOnWrite();
                ((Response) this.instance).setContact(index, builderForValue.build());
                return this;
            }

            public Builder addContact(Contact value) {
                copyOnWrite();
                ((Response) this.instance).addContact(value);
                return this;
            }

            public Builder addContact(int index, Contact value) {
                copyOnWrite();
                ((Response) this.instance).addContact(index, value);
                return this;
            }

            public Builder addContact(Contact.Builder builderForValue) {
                copyOnWrite();
                ((Response) this.instance).addContact(builderForValue.build());
                return this;
            }

            public Builder addContact(int index, Contact.Builder builderForValue) {
                copyOnWrite();
                ((Response) this.instance).addContact(index, builderForValue.build());
                return this;
            }

            public Builder addAllContact(Iterable<? extends Contact> values) {
                copyOnWrite();
                ((Response) this.instance).addAllContact(values);
                return this;
            }

            public Builder clearContact() {
                copyOnWrite();
                ((Response) this.instance).clearContact();
                return this;
            }

            public Builder removeContact(int index) {
                copyOnWrite();
                ((Response) this.instance).removeContact(index);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ResponseOrBuilder
            public boolean hasSelf() {
                return ((Response) this.instance).hasSelf();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ResponseOrBuilder
            public Contact getSelf() {
                return ((Response) this.instance).getSelf();
            }

            public Builder setSelf(Contact value) {
                copyOnWrite();
                ((Response) this.instance).setSelf(value);
                return this;
            }

            public Builder setSelf(Contact.Builder builderForValue) {
                copyOnWrite();
                ((Response) this.instance).setSelf(builderForValue.build());
                return this;
            }

            public Builder mergeSelf(Contact value) {
                copyOnWrite();
                ((Response) this.instance).mergeSelf(value);
                return this;
            }

            public Builder clearSelf() {
                copyOnWrite();
                ((Response) this.instance).clearSelf();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Response();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "contact_", Contact.class, "self_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0001\u0000\u0001\u001b\u0002ဉ\u0000", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Response> parser = PARSER;
                    if (parser == null) {
                        synchronized (Response.class) {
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
            Response defaultInstance = new Response();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Response.class, defaultInstance);
        }

        public static Response getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Response> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class Contact extends GeneratedMessageLite<Contact, Builder> implements ContactOrBuilder {
        private static final Contact DEFAULT_INSTANCE;
        public static final int FIRSTNAME_FIELD_NUMBER = 3;
        public static final int FULLNAME_FIELD_NUMBER = 2;
        public static final int ID_FIELD_NUMBER = 1;
        public static final int LASTNAME_FIELD_NUMBER = 4;
        private static volatile Parser<Contact> PARSER = null;
        public static final int PHONE_FIELD_NUMBER = 5;
        public static final int UNK10_FIELD_NUMBER = 10;
        public static final int UNK12_FIELD_NUMBER = 12;
        public static final int UNK21_FIELD_NUMBER = 21;
        public static final int UNK7_FIELD_NUMBER = 7;
        public static final int UNK8_FIELD_NUMBER = 8;
        public static final int UNK9_FIELD_NUMBER = 9;
        public static final int UPDATETIME_FIELD_NUMBER = 11;
        private int bitField0_;
        private int unk10_;
        private int unk12_;
        private int unk21_;
        private int unk8_;
        private int unk9_;
        private long updateTime_;
        private String id_ = "";
        private String fullName_ = "";
        private String firstName_ = "";
        private String lastName_ = "";
        private Internal.ProtobufList<Phone> phone_ = emptyProtobufList();
        private String unk7_ = "";

        private Contact() {
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public boolean hasId() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public String getId() {
            return this.id_;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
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

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public boolean hasFullName() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public String getFullName() {
            return this.fullName_;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public ByteString getFullNameBytes() {
            return ByteString.copyFromUtf8(this.fullName_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setFullName(String value) {
            value.getClass();
            this.bitField0_ |= 2;
            this.fullName_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearFullName() {
            this.bitField0_ &= -3;
            this.fullName_ = getDefaultInstance().getFullName();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setFullNameBytes(ByteString value) {
            this.fullName_ = value.toStringUtf8();
            this.bitField0_ |= 2;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public boolean hasFirstName() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public String getFirstName() {
            return this.firstName_;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public ByteString getFirstNameBytes() {
            return ByteString.copyFromUtf8(this.firstName_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setFirstName(String value) {
            value.getClass();
            this.bitField0_ |= 4;
            this.firstName_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearFirstName() {
            this.bitField0_ &= -5;
            this.firstName_ = getDefaultInstance().getFirstName();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setFirstNameBytes(ByteString value) {
            this.firstName_ = value.toStringUtf8();
            this.bitField0_ |= 4;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public boolean hasLastName() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public String getLastName() {
            return this.lastName_;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public ByteString getLastNameBytes() {
            return ByteString.copyFromUtf8(this.lastName_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLastName(String value) {
            value.getClass();
            this.bitField0_ |= 8;
            this.lastName_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearLastName() {
            this.bitField0_ &= -9;
            this.lastName_ = getDefaultInstance().getLastName();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setLastNameBytes(ByteString value) {
            this.lastName_ = value.toStringUtf8();
            this.bitField0_ |= 8;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public List<Phone> getPhoneList() {
            return this.phone_;
        }

        public List<? extends PhoneOrBuilder> getPhoneOrBuilderList() {
            return this.phone_;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public int getPhoneCount() {
            return this.phone_.size();
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public Phone getPhone(int index) {
            return this.phone_.get(index);
        }

        public PhoneOrBuilder getPhoneOrBuilder(int index) {
            return this.phone_.get(index);
        }

        private void ensurePhoneIsMutable() {
            Internal.ProtobufList<Phone> tmp = this.phone_;
            if (!tmp.isModifiable()) {
                this.phone_ = GeneratedMessageLite.mutableCopy(tmp);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setPhone(int index, Phone value) {
            value.getClass();
            ensurePhoneIsMutable();
            this.phone_.set(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addPhone(Phone value) {
            value.getClass();
            ensurePhoneIsMutable();
            this.phone_.add(value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addPhone(int index, Phone value) {
            value.getClass();
            ensurePhoneIsMutable();
            this.phone_.add(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addAllPhone(Iterable<? extends Phone> values) {
            ensurePhoneIsMutable();
            AbstractMessageLite.addAll(values, this.phone_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearPhone() {
            this.phone_ = emptyProtobufList();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void removePhone(int index) {
            ensurePhoneIsMutable();
            this.phone_.remove(index);
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public boolean hasUnk7() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public String getUnk7() {
            return this.unk7_;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public ByteString getUnk7Bytes() {
            return ByteString.copyFromUtf8(this.unk7_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk7(String value) {
            value.getClass();
            this.bitField0_ |= 16;
            this.unk7_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk7() {
            this.bitField0_ &= -17;
            this.unk7_ = getDefaultInstance().getUnk7();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk7Bytes(ByteString value) {
            this.unk7_ = value.toStringUtf8();
            this.bitField0_ |= 16;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public boolean hasUnk8() {
            return (this.bitField0_ & 32) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public int getUnk8() {
            return this.unk8_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk8(int value) {
            this.bitField0_ |= 32;
            this.unk8_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk8() {
            this.bitField0_ &= -33;
            this.unk8_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public boolean hasUnk9() {
            return (this.bitField0_ & 64) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public int getUnk9() {
            return this.unk9_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk9(int value) {
            this.bitField0_ |= 64;
            this.unk9_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk9() {
            this.bitField0_ &= -65;
            this.unk9_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public boolean hasUnk10() {
            return (this.bitField0_ & 128) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public int getUnk10() {
            return this.unk10_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk10(int value) {
            this.bitField0_ |= 128;
            this.unk10_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk10() {
            this.bitField0_ &= -129;
            this.unk10_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public boolean hasUpdateTime() {
            return (this.bitField0_ & 256) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public long getUpdateTime() {
            return this.updateTime_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUpdateTime(long value) {
            this.bitField0_ |= 256;
            this.updateTime_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUpdateTime() {
            this.bitField0_ &= -257;
            this.updateTime_ = 0L;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public boolean hasUnk12() {
            return (this.bitField0_ & 512) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public int getUnk12() {
            return this.unk12_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk12(int value) {
            this.bitField0_ |= 512;
            this.unk12_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk12() {
            this.bitField0_ &= -513;
            this.unk12_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public boolean hasUnk21() {
            return (this.bitField0_ & 1024) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
        public int getUnk21() {
            return this.unk21_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk21(int value) {
            this.bitField0_ |= 1024;
            this.unk21_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk21() {
            this.bitField0_ &= -1025;
            this.unk21_ = 0;
        }

        public static Contact parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Contact) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Contact parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Contact) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Contact parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Contact) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Contact parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Contact) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Contact parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Contact) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Contact parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Contact) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Contact parseFrom(InputStream input) throws IOException {
            return (Contact) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Contact parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Contact) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Contact parseDelimitedFrom(InputStream input) throws IOException {
            return (Contact) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Contact parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Contact) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Contact parseFrom(CodedInputStream input) throws IOException {
            return (Contact) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Contact parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Contact) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Contact prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Contact, Builder> implements ContactOrBuilder {
            private Builder() {
                super(Contact.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public boolean hasId() {
                return ((Contact) this.instance).hasId();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public String getId() {
                return ((Contact) this.instance).getId();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public ByteString getIdBytes() {
                return ((Contact) this.instance).getIdBytes();
            }

            public Builder setId(String value) {
                copyOnWrite();
                ((Contact) this.instance).setId(value);
                return this;
            }

            public Builder clearId() {
                copyOnWrite();
                ((Contact) this.instance).clearId();
                return this;
            }

            public Builder setIdBytes(ByteString value) {
                copyOnWrite();
                ((Contact) this.instance).setIdBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public boolean hasFullName() {
                return ((Contact) this.instance).hasFullName();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public String getFullName() {
                return ((Contact) this.instance).getFullName();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public ByteString getFullNameBytes() {
                return ((Contact) this.instance).getFullNameBytes();
            }

            public Builder setFullName(String value) {
                copyOnWrite();
                ((Contact) this.instance).setFullName(value);
                return this;
            }

            public Builder clearFullName() {
                copyOnWrite();
                ((Contact) this.instance).clearFullName();
                return this;
            }

            public Builder setFullNameBytes(ByteString value) {
                copyOnWrite();
                ((Contact) this.instance).setFullNameBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public boolean hasFirstName() {
                return ((Contact) this.instance).hasFirstName();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public String getFirstName() {
                return ((Contact) this.instance).getFirstName();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public ByteString getFirstNameBytes() {
                return ((Contact) this.instance).getFirstNameBytes();
            }

            public Builder setFirstName(String value) {
                copyOnWrite();
                ((Contact) this.instance).setFirstName(value);
                return this;
            }

            public Builder clearFirstName() {
                copyOnWrite();
                ((Contact) this.instance).clearFirstName();
                return this;
            }

            public Builder setFirstNameBytes(ByteString value) {
                copyOnWrite();
                ((Contact) this.instance).setFirstNameBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public boolean hasLastName() {
                return ((Contact) this.instance).hasLastName();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public String getLastName() {
                return ((Contact) this.instance).getLastName();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public ByteString getLastNameBytes() {
                return ((Contact) this.instance).getLastNameBytes();
            }

            public Builder setLastName(String value) {
                copyOnWrite();
                ((Contact) this.instance).setLastName(value);
                return this;
            }

            public Builder clearLastName() {
                copyOnWrite();
                ((Contact) this.instance).clearLastName();
                return this;
            }

            public Builder setLastNameBytes(ByteString value) {
                copyOnWrite();
                ((Contact) this.instance).setLastNameBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public List<Phone> getPhoneList() {
                return DesugarCollections.unmodifiableList(((Contact) this.instance).getPhoneList());
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public int getPhoneCount() {
                return ((Contact) this.instance).getPhoneCount();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public Phone getPhone(int index) {
                return ((Contact) this.instance).getPhone(index);
            }

            public Builder setPhone(int index, Phone value) {
                copyOnWrite();
                ((Contact) this.instance).setPhone(index, value);
                return this;
            }

            public Builder setPhone(int index, Phone.Builder builderForValue) {
                copyOnWrite();
                ((Contact) this.instance).setPhone(index, builderForValue.build());
                return this;
            }

            public Builder addPhone(Phone value) {
                copyOnWrite();
                ((Contact) this.instance).addPhone(value);
                return this;
            }

            public Builder addPhone(int index, Phone value) {
                copyOnWrite();
                ((Contact) this.instance).addPhone(index, value);
                return this;
            }

            public Builder addPhone(Phone.Builder builderForValue) {
                copyOnWrite();
                ((Contact) this.instance).addPhone(builderForValue.build());
                return this;
            }

            public Builder addPhone(int index, Phone.Builder builderForValue) {
                copyOnWrite();
                ((Contact) this.instance).addPhone(index, builderForValue.build());
                return this;
            }

            public Builder addAllPhone(Iterable<? extends Phone> values) {
                copyOnWrite();
                ((Contact) this.instance).addAllPhone(values);
                return this;
            }

            public Builder clearPhone() {
                copyOnWrite();
                ((Contact) this.instance).clearPhone();
                return this;
            }

            public Builder removePhone(int index) {
                copyOnWrite();
                ((Contact) this.instance).removePhone(index);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public boolean hasUnk7() {
                return ((Contact) this.instance).hasUnk7();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public String getUnk7() {
                return ((Contact) this.instance).getUnk7();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public ByteString getUnk7Bytes() {
                return ((Contact) this.instance).getUnk7Bytes();
            }

            public Builder setUnk7(String value) {
                copyOnWrite();
                ((Contact) this.instance).setUnk7(value);
                return this;
            }

            public Builder clearUnk7() {
                copyOnWrite();
                ((Contact) this.instance).clearUnk7();
                return this;
            }

            public Builder setUnk7Bytes(ByteString value) {
                copyOnWrite();
                ((Contact) this.instance).setUnk7Bytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public boolean hasUnk8() {
                return ((Contact) this.instance).hasUnk8();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public int getUnk8() {
                return ((Contact) this.instance).getUnk8();
            }

            public Builder setUnk8(int value) {
                copyOnWrite();
                ((Contact) this.instance).setUnk8(value);
                return this;
            }

            public Builder clearUnk8() {
                copyOnWrite();
                ((Contact) this.instance).clearUnk8();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public boolean hasUnk9() {
                return ((Contact) this.instance).hasUnk9();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public int getUnk9() {
                return ((Contact) this.instance).getUnk9();
            }

            public Builder setUnk9(int value) {
                copyOnWrite();
                ((Contact) this.instance).setUnk9(value);
                return this;
            }

            public Builder clearUnk9() {
                copyOnWrite();
                ((Contact) this.instance).clearUnk9();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public boolean hasUnk10() {
                return ((Contact) this.instance).hasUnk10();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public int getUnk10() {
                return ((Contact) this.instance).getUnk10();
            }

            public Builder setUnk10(int value) {
                copyOnWrite();
                ((Contact) this.instance).setUnk10(value);
                return this;
            }

            public Builder clearUnk10() {
                copyOnWrite();
                ((Contact) this.instance).clearUnk10();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public boolean hasUpdateTime() {
                return ((Contact) this.instance).hasUpdateTime();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public long getUpdateTime() {
                return ((Contact) this.instance).getUpdateTime();
            }

            public Builder setUpdateTime(long value) {
                copyOnWrite();
                ((Contact) this.instance).setUpdateTime(value);
                return this;
            }

            public Builder clearUpdateTime() {
                copyOnWrite();
                ((Contact) this.instance).clearUpdateTime();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public boolean hasUnk12() {
                return ((Contact) this.instance).hasUnk12();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public int getUnk12() {
                return ((Contact) this.instance).getUnk12();
            }

            public Builder setUnk12(int value) {
                copyOnWrite();
                ((Contact) this.instance).setUnk12(value);
                return this;
            }

            public Builder clearUnk12() {
                copyOnWrite();
                ((Contact) this.instance).clearUnk12();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public boolean hasUnk21() {
                return ((Contact) this.instance).hasUnk21();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.ContactOrBuilder
            public int getUnk21() {
                return ((Contact) this.instance).getUnk21();
            }

            public Builder setUnk21(int value) {
                copyOnWrite();
                ((Contact) this.instance).setUnk21(value);
                return this;
            }

            public Builder clearUnk21() {
                copyOnWrite();
                ((Contact) this.instance).clearUnk21();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Contact();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "id_", "fullName_", "firstName_", "lastName_", "phone_", Phone.class, "unk7_", "unk8_", "unk9_", "unk10_", "updateTime_", "unk12_", "unk21_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\f\u0000\u0001\u0001\u0015\f\u0000\u0001\u0000\u0001ဈ\u0000\u0002ဈ\u0001\u0003ဈ\u0002\u0004ဈ\u0003\u0005\u001b\u0007ဈ\u0004\bဋ\u0005\tဋ\u0006\nဋ\u0007\u000bဃ\b\fဋ\t\u0015ဋ\n", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Contact> parser = PARSER;
                    if (parser == null) {
                        synchronized (Contact.class) {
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
            Contact defaultInstance = new Contact();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Contact.class, defaultInstance);
        }

        public static Contact getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Contact> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class Phone extends GeneratedMessageLite<Phone, Builder> implements PhoneOrBuilder {
        private static final Phone DEFAULT_INSTANCE;
        public static final int ID_FIELD_NUMBER = 10;
        public static final int NUMBER_FIELD_NUMBER = 1;
        private static volatile Parser<Phone> PARSER = null;
        public static final int UNK11_FIELD_NUMBER = 11;
        public static final int UNK12_FIELD_NUMBER = 12;
        public static final int UNK2_FIELD_NUMBER = 2;
        public static final int UNK3_FIELD_NUMBER = 3;
        public static final int UNK4_FIELD_NUMBER = 4;
        public static final int UNK5_FIELD_NUMBER = 5;
        public static final int UNK6_FIELD_NUMBER = 6;
        public static final int UNK7_FIELD_NUMBER = 7;
        public static final int UNK8_FIELD_NUMBER = 8;
        public static final int UNK9_FIELD_NUMBER = 9;
        private int bitField0_;
        private int unk11_;
        private int unk2_;
        private int unk3_;
        private int unk4_;
        private int unk5_;
        private int unk6_;
        private int unk7_;
        private int unk9_;
        private String number_ = "";
        private String unk8_ = "";
        private String id_ = "";
        private Internal.ProtobufList<Unk12> unk12_ = emptyProtobufList();

        private Phone() {
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public boolean hasNumber() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public String getNumber() {
            return this.number_;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public ByteString getNumberBytes() {
            return ByteString.copyFromUtf8(this.number_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setNumber(String value) {
            value.getClass();
            this.bitField0_ |= 1;
            this.number_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearNumber() {
            this.bitField0_ &= -2;
            this.number_ = getDefaultInstance().getNumber();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setNumberBytes(ByteString value) {
            this.number_ = value.toStringUtf8();
            this.bitField0_ |= 1;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public boolean hasUnk2() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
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

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public boolean hasUnk3() {
            return (this.bitField0_ & 4) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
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

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public boolean hasUnk4() {
            return (this.bitField0_ & 8) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public int getUnk4() {
            return this.unk4_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk4(int value) {
            this.bitField0_ |= 8;
            this.unk4_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk4() {
            this.bitField0_ &= -9;
            this.unk4_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public boolean hasUnk5() {
            return (this.bitField0_ & 16) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public int getUnk5() {
            return this.unk5_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk5(int value) {
            this.bitField0_ |= 16;
            this.unk5_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk5() {
            this.bitField0_ &= -17;
            this.unk5_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public boolean hasUnk6() {
            return (this.bitField0_ & 32) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public int getUnk6() {
            return this.unk6_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk6(int value) {
            this.bitField0_ |= 32;
            this.unk6_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk6() {
            this.bitField0_ &= -33;
            this.unk6_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public boolean hasUnk7() {
            return (this.bitField0_ & 64) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public int getUnk7() {
            return this.unk7_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk7(int value) {
            this.bitField0_ |= 64;
            this.unk7_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk7() {
            this.bitField0_ &= -65;
            this.unk7_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public boolean hasUnk8() {
            return (this.bitField0_ & 128) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public String getUnk8() {
            return this.unk8_;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public ByteString getUnk8Bytes() {
            return ByteString.copyFromUtf8(this.unk8_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk8(String value) {
            value.getClass();
            this.bitField0_ |= 128;
            this.unk8_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk8() {
            this.bitField0_ &= -129;
            this.unk8_ = getDefaultInstance().getUnk8();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk8Bytes(ByteString value) {
            this.unk8_ = value.toStringUtf8();
            this.bitField0_ |= 128;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public boolean hasUnk9() {
            return (this.bitField0_ & 256) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public int getUnk9() {
            return this.unk9_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk9(int value) {
            this.bitField0_ |= 256;
            this.unk9_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk9() {
            this.bitField0_ &= -257;
            this.unk9_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public boolean hasId() {
            return (this.bitField0_ & 512) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public String getId() {
            return this.id_;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public ByteString getIdBytes() {
            return ByteString.copyFromUtf8(this.id_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setId(String value) {
            value.getClass();
            this.bitField0_ |= 512;
            this.id_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearId() {
            this.bitField0_ &= -513;
            this.id_ = getDefaultInstance().getId();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setIdBytes(ByteString value) {
            this.id_ = value.toStringUtf8();
            this.bitField0_ |= 512;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public boolean hasUnk11() {
            return (this.bitField0_ & 1024) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public int getUnk11() {
            return this.unk11_;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk11(int value) {
            this.bitField0_ |= 1024;
            this.unk11_ = value;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk11() {
            this.bitField0_ &= -1025;
            this.unk11_ = 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public List<Unk12> getUnk12List() {
            return this.unk12_;
        }

        public List<? extends Unk12OrBuilder> getUnk12OrBuilderList() {
            return this.unk12_;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public int getUnk12Count() {
            return this.unk12_.size();
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
        public Unk12 getUnk12(int index) {
            return this.unk12_.get(index);
        }

        public Unk12OrBuilder getUnk12OrBuilder(int index) {
            return this.unk12_.get(index);
        }

        private void ensureUnk12IsMutable() {
            Internal.ProtobufList<Unk12> tmp = this.unk12_;
            if (!tmp.isModifiable()) {
                this.unk12_ = GeneratedMessageLite.mutableCopy(tmp);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void setUnk12(int index, Unk12 value) {
            value.getClass();
            ensureUnk12IsMutable();
            this.unk12_.set(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addUnk12(Unk12 value) {
            value.getClass();
            ensureUnk12IsMutable();
            this.unk12_.add(value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addUnk12(int index, Unk12 value) {
            value.getClass();
            ensureUnk12IsMutable();
            this.unk12_.add(index, value);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addAllUnk12(Iterable<? extends Unk12> values) {
            ensureUnk12IsMutable();
            AbstractMessageLite.addAll(values, this.unk12_);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void clearUnk12() {
            this.unk12_ = emptyProtobufList();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void removeUnk12(int index) {
            ensureUnk12IsMutable();
            this.unk12_.remove(index);
        }

        public static Phone parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Phone) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Phone parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Phone) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Phone parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Phone) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Phone parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Phone) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Phone parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Phone) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Phone parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Phone) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Phone parseFrom(InputStream input) throws IOException {
            return (Phone) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Phone parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Phone) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Phone parseDelimitedFrom(InputStream input) throws IOException {
            return (Phone) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Phone parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Phone) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Phone parseFrom(CodedInputStream input) throws IOException {
            return (Phone) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Phone parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Phone) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Phone prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Phone, Builder> implements PhoneOrBuilder {
            private Builder() {
                super(Phone.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public boolean hasNumber() {
                return ((Phone) this.instance).hasNumber();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public String getNumber() {
                return ((Phone) this.instance).getNumber();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public ByteString getNumberBytes() {
                return ((Phone) this.instance).getNumberBytes();
            }

            public Builder setNumber(String value) {
                copyOnWrite();
                ((Phone) this.instance).setNumber(value);
                return this;
            }

            public Builder clearNumber() {
                copyOnWrite();
                ((Phone) this.instance).clearNumber();
                return this;
            }

            public Builder setNumberBytes(ByteString value) {
                copyOnWrite();
                ((Phone) this.instance).setNumberBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public boolean hasUnk2() {
                return ((Phone) this.instance).hasUnk2();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public int getUnk2() {
                return ((Phone) this.instance).getUnk2();
            }

            public Builder setUnk2(int value) {
                copyOnWrite();
                ((Phone) this.instance).setUnk2(value);
                return this;
            }

            public Builder clearUnk2() {
                copyOnWrite();
                ((Phone) this.instance).clearUnk2();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public boolean hasUnk3() {
                return ((Phone) this.instance).hasUnk3();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public int getUnk3() {
                return ((Phone) this.instance).getUnk3();
            }

            public Builder setUnk3(int value) {
                copyOnWrite();
                ((Phone) this.instance).setUnk3(value);
                return this;
            }

            public Builder clearUnk3() {
                copyOnWrite();
                ((Phone) this.instance).clearUnk3();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public boolean hasUnk4() {
                return ((Phone) this.instance).hasUnk4();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public int getUnk4() {
                return ((Phone) this.instance).getUnk4();
            }

            public Builder setUnk4(int value) {
                copyOnWrite();
                ((Phone) this.instance).setUnk4(value);
                return this;
            }

            public Builder clearUnk4() {
                copyOnWrite();
                ((Phone) this.instance).clearUnk4();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public boolean hasUnk5() {
                return ((Phone) this.instance).hasUnk5();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public int getUnk5() {
                return ((Phone) this.instance).getUnk5();
            }

            public Builder setUnk5(int value) {
                copyOnWrite();
                ((Phone) this.instance).setUnk5(value);
                return this;
            }

            public Builder clearUnk5() {
                copyOnWrite();
                ((Phone) this.instance).clearUnk5();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public boolean hasUnk6() {
                return ((Phone) this.instance).hasUnk6();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public int getUnk6() {
                return ((Phone) this.instance).getUnk6();
            }

            public Builder setUnk6(int value) {
                copyOnWrite();
                ((Phone) this.instance).setUnk6(value);
                return this;
            }

            public Builder clearUnk6() {
                copyOnWrite();
                ((Phone) this.instance).clearUnk6();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public boolean hasUnk7() {
                return ((Phone) this.instance).hasUnk7();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public int getUnk7() {
                return ((Phone) this.instance).getUnk7();
            }

            public Builder setUnk7(int value) {
                copyOnWrite();
                ((Phone) this.instance).setUnk7(value);
                return this;
            }

            public Builder clearUnk7() {
                copyOnWrite();
                ((Phone) this.instance).clearUnk7();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public boolean hasUnk8() {
                return ((Phone) this.instance).hasUnk8();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public String getUnk8() {
                return ((Phone) this.instance).getUnk8();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public ByteString getUnk8Bytes() {
                return ((Phone) this.instance).getUnk8Bytes();
            }

            public Builder setUnk8(String value) {
                copyOnWrite();
                ((Phone) this.instance).setUnk8(value);
                return this;
            }

            public Builder clearUnk8() {
                copyOnWrite();
                ((Phone) this.instance).clearUnk8();
                return this;
            }

            public Builder setUnk8Bytes(ByteString value) {
                copyOnWrite();
                ((Phone) this.instance).setUnk8Bytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public boolean hasUnk9() {
                return ((Phone) this.instance).hasUnk9();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public int getUnk9() {
                return ((Phone) this.instance).getUnk9();
            }

            public Builder setUnk9(int value) {
                copyOnWrite();
                ((Phone) this.instance).setUnk9(value);
                return this;
            }

            public Builder clearUnk9() {
                copyOnWrite();
                ((Phone) this.instance).clearUnk9();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public boolean hasId() {
                return ((Phone) this.instance).hasId();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public String getId() {
                return ((Phone) this.instance).getId();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public ByteString getIdBytes() {
                return ((Phone) this.instance).getIdBytes();
            }

            public Builder setId(String value) {
                copyOnWrite();
                ((Phone) this.instance).setId(value);
                return this;
            }

            public Builder clearId() {
                copyOnWrite();
                ((Phone) this.instance).clearId();
                return this;
            }

            public Builder setIdBytes(ByteString value) {
                copyOnWrite();
                ((Phone) this.instance).setIdBytes(value);
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public boolean hasUnk11() {
                return ((Phone) this.instance).hasUnk11();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public int getUnk11() {
                return ((Phone) this.instance).getUnk11();
            }

            public Builder setUnk11(int value) {
                copyOnWrite();
                ((Phone) this.instance).setUnk11(value);
                return this;
            }

            public Builder clearUnk11() {
                copyOnWrite();
                ((Phone) this.instance).clearUnk11();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public List<Unk12> getUnk12List() {
                return DesugarCollections.unmodifiableList(((Phone) this.instance).getUnk12List());
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public int getUnk12Count() {
                return ((Phone) this.instance).getUnk12Count();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.PhoneOrBuilder
            public Unk12 getUnk12(int index) {
                return ((Phone) this.instance).getUnk12(index);
            }

            public Builder setUnk12(int index, Unk12 value) {
                copyOnWrite();
                ((Phone) this.instance).setUnk12(index, value);
                return this;
            }

            public Builder setUnk12(int index, Unk12.Builder builderForValue) {
                copyOnWrite();
                ((Phone) this.instance).setUnk12(index, builderForValue.build());
                return this;
            }

            public Builder addUnk12(Unk12 value) {
                copyOnWrite();
                ((Phone) this.instance).addUnk12(value);
                return this;
            }

            public Builder addUnk12(int index, Unk12 value) {
                copyOnWrite();
                ((Phone) this.instance).addUnk12(index, value);
                return this;
            }

            public Builder addUnk12(Unk12.Builder builderForValue) {
                copyOnWrite();
                ((Phone) this.instance).addUnk12(builderForValue.build());
                return this;
            }

            public Builder addUnk12(int index, Unk12.Builder builderForValue) {
                copyOnWrite();
                ((Phone) this.instance).addUnk12(index, builderForValue.build());
                return this;
            }

            public Builder addAllUnk12(Iterable<? extends Unk12> values) {
                copyOnWrite();
                ((Phone) this.instance).addAllUnk12(values);
                return this;
            }

            public Builder clearUnk12() {
                copyOnWrite();
                ((Phone) this.instance).clearUnk12();
                return this;
            }

            public Builder removeUnk12(int index) {
                copyOnWrite();
                ((Phone) this.instance).removeUnk12(index);
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Phone();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "number_", "unk2_", "unk3_", "unk4_", "unk5_", "unk6_", "unk7_", "unk8_", "unk9_", "id_", "unk11_", "unk12_", Unk12.class};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\f\u0000\u0001\u0001\f\f\u0000\u0001\u0000\u0001ဈ\u0000\u0002ဋ\u0001\u0003ဋ\u0002\u0004ဋ\u0003\u0005ဋ\u0004\u0006ဋ\u0005\u0007ဋ\u0006\bဈ\u0007\tဋ\b\nဈ\t\u000bဋ\n\f\u001b", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Phone> parser = PARSER;
                    if (parser == null) {
                        synchronized (Phone.class) {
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
            Phone defaultInstance = new Phone();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Phone.class, defaultInstance);
        }

        public static Phone getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Phone> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }

    /* loaded from: classes7.dex */
    public static final class Unk12 extends GeneratedMessageLite<Unk12, Builder> implements Unk12OrBuilder {
        private static final Unk12 DEFAULT_INSTANCE;
        private static volatile Parser<Unk12> PARSER = null;
        public static final int UNK1_FIELD_NUMBER = 1;
        public static final int UNK2_FIELD_NUMBER = 2;
        private int bitField0_;
        private int unk1_;
        private int unk2_;

        private Unk12() {
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.Unk12OrBuilder
        public boolean hasUnk1() {
            return (this.bitField0_ & 1) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.Unk12OrBuilder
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

        @Override // id.icapps.savera.proto.garmin.GarminContacts.Unk12OrBuilder
        public boolean hasUnk2() {
            return (this.bitField0_ & 2) != 0;
        }

        @Override // id.icapps.savera.proto.garmin.GarminContacts.Unk12OrBuilder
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

        public static Unk12 parseFrom(ByteBuffer data) throws InvalidProtocolBufferException {
            return (Unk12) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Unk12 parseFrom(ByteBuffer data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Unk12) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Unk12 parseFrom(ByteString data) throws InvalidProtocolBufferException {
            return (Unk12) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Unk12 parseFrom(ByteString data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Unk12) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Unk12 parseFrom(byte[] data) throws InvalidProtocolBufferException {
            return (Unk12) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data);
        }

        public static Unk12 parseFrom(byte[] data, ExtensionRegistryLite extensionRegistry) throws InvalidProtocolBufferException {
            return (Unk12) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, data, extensionRegistry);
        }

        public static Unk12 parseFrom(InputStream input) throws IOException {
            return (Unk12) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Unk12 parseFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Unk12) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Unk12 parseDelimitedFrom(InputStream input) throws IOException {
            return (Unk12) parseDelimitedFrom(DEFAULT_INSTANCE, input);
        }

        public static Unk12 parseDelimitedFrom(InputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Unk12) parseDelimitedFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Unk12 parseFrom(CodedInputStream input) throws IOException {
            return (Unk12) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input);
        }

        public static Unk12 parseFrom(CodedInputStream input, ExtensionRegistryLite extensionRegistry) throws IOException {
            return (Unk12) GeneratedMessageLite.parseFrom(DEFAULT_INSTANCE, input, extensionRegistry);
        }

        public static Builder newBuilder() {
            return DEFAULT_INSTANCE.createBuilder();
        }

        public static Builder newBuilder(Unk12 prototype) {
            return DEFAULT_INSTANCE.createBuilder(prototype);
        }

        /* loaded from: classes7.dex */
        public static final class Builder extends GeneratedMessageLite.Builder<Unk12, Builder> implements Unk12OrBuilder {
            private Builder() {
                super(Unk12.DEFAULT_INSTANCE);
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.Unk12OrBuilder
            public boolean hasUnk1() {
                return ((Unk12) this.instance).hasUnk1();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.Unk12OrBuilder
            public int getUnk1() {
                return ((Unk12) this.instance).getUnk1();
            }

            public Builder setUnk1(int value) {
                copyOnWrite();
                ((Unk12) this.instance).setUnk1(value);
                return this;
            }

            public Builder clearUnk1() {
                copyOnWrite();
                ((Unk12) this.instance).clearUnk1();
                return this;
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.Unk12OrBuilder
            public boolean hasUnk2() {
                return ((Unk12) this.instance).hasUnk2();
            }

            @Override // id.icapps.savera.proto.garmin.GarminContacts.Unk12OrBuilder
            public int getUnk2() {
                return ((Unk12) this.instance).getUnk2();
            }

            public Builder setUnk2(int value) {
                copyOnWrite();
                ((Unk12) this.instance).setUnk2(value);
                return this;
            }

            public Builder clearUnk2() {
                copyOnWrite();
                ((Unk12) this.instance).clearUnk2();
                return this;
            }
        }

        @Override // com.google.protobuf.GeneratedMessageLite
        protected final Object dynamicMethod(GeneratedMessageLite.MethodToInvoke method, Object arg0, Object arg1) {
            switch (method) {
                case NEW_MUTABLE_INSTANCE:
                    return new Unk12();
                case NEW_BUILDER:
                    return new Builder();
                case BUILD_MESSAGE_INFO:
                    Object[] objects = {"bitField0_", "unk1_", "unk2_"};
                    return newMessageInfo(DEFAULT_INSTANCE, "\u0001\u0002\u0000\u0001\u0001\u0002\u0002\u0000\u0000\u0000\u0001ဋ\u0000\u0002ဋ\u0001", objects);
                case GET_DEFAULT_INSTANCE:
                    return DEFAULT_INSTANCE;
                case GET_PARSER:
                    Parser<Unk12> parser = PARSER;
                    if (parser == null) {
                        synchronized (Unk12.class) {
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
            Unk12 defaultInstance = new Unk12();
            DEFAULT_INSTANCE = defaultInstance;
            GeneratedMessageLite.registerDefaultInstance(Unk12.class, defaultInstance);
        }

        public static Unk12 getDefaultInstance() {
            return DEFAULT_INSTANCE;
        }

        public static Parser<Unk12> parser() {
            return DEFAULT_INSTANCE.getParserForType();
        }
    }
}

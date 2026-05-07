package id.icapps.savera.service.devices.garmin.fit.codegen;

import androidx.annotation.Nullable;
import ch.qos.logback.core.pattern.parser.Parser;
import id.icapps.savera.service.devices.garmin.FileType;
import id.icapps.savera.service.devices.garmin.fit.FieldDefinitionFactory;
import id.icapps.savera.service.devices.garmin.fit.GlobalFITMessage;
import id.icapps.savera.service.devices.garmin.fit.RecordData;
import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;
import id.icapps.savera.service.devices.garmin.fit.RecordHeader;
import id.icapps.savera.service.devices.garmin.fit.baseTypes.BaseType;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionGoalSource;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionGoalType;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionHrvStatus;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionLanguage;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionMeasurementSystem;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionSleepStage;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionWeatherAqi;
import id.icapps.savera.service.devices.garmin.fit.fieldDefinitions.FieldDefinitionWeatherCondition;
import id.icapps.savera.util.FileUtils;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;
import p010j$.time.DayOfWeek;
import p010j$.util.Comparator;
import p010j$.util.Objects;

/* loaded from: classes5.dex */
public class FitCodeGen {
    public static void main(String[] args) throws Exception {
        new FitCodeGen().generate();
    }

    public void generate() throws IOException {
        File factoryFile = new File("app/src/main/java/id/icapps/savera/service/devices/garmin/fit/messages/FitRecordDataFactory.java");
        StringBuilder sbFactory = new StringBuilder();
        String header = getHeader(factoryFile);
        if (!header.isEmpty()) {
            sbFactory.append(header);
            sbFactory.append(StringUtils.f882LF);
        }
        sbFactory.append("package id.icapps.savera.service.devices.garmin.fit.messages;\n");
        sbFactory.append(StringUtils.f882LF);
        sbFactory.append("import id.icapps.savera.service.devices.garmin.fit.RecordData;\n");
        sbFactory.append("import id.icapps.savera.service.devices.garmin.fit.RecordDefinition;\n");
        sbFactory.append("import id.icapps.savera.service.devices.garmin.fit.RecordHeader;\n");
        sbFactory.append(StringUtils.f882LF);
        sbFactory.append("//\n");
        sbFactory.append("// WARNING: This class was auto-generated, please avoid modifying it directly.\n");
        sbFactory.append("// See ").append(getClass().getCanonicalName()).append(StringUtils.f882LF);
        sbFactory.append("//\n");
        sbFactory.append("public class FitRecordDataFactory {\n");
        sbFactory.append("    private FitRecordDataFactory() {\n");
        sbFactory.append("        // use create\n");
        sbFactory.append("    }\n");
        sbFactory.append(StringUtils.f882LF);
        sbFactory.append("    public static RecordData create(final RecordDefinition recordDefinition, final RecordHeader recordHeader) {\n");
        sbFactory.append("        switch (recordDefinition.getGlobalFITMessage().getNumber()) {\n");
        ArrayList<GlobalFITMessage> globalFITMessages = new ArrayList<>(GlobalFITMessage.KNOWN_MESSAGES.values());
        Collections.sort(globalFITMessages, Comparator.CC.comparingInt(new ToIntFunction() { // from class: id.icapps.savera.service.devices.garmin.fit.codegen.FitCodeGen$$ExternalSyntheticLambda0
            @Override // java.util.function.ToIntFunction
            public final int applyAsInt(Object obj) {
                return ((GlobalFITMessage) obj).getNumber();
            }
        }));
        Iterator<GlobalFITMessage> it = globalFITMessages.iterator();
        while (it.hasNext()) {
            GlobalFITMessage value = it.next();
            String className = "Fit" + capitalize(toCamelCase(value.name()));
            sbFactory.append("            case ").append(value.getNumber()).append(":\n");
            sbFactory.append("                return new ").append(className).append("(recordDefinition, recordHeader);\n");
            process(value);
        }
        sbFactory.append("        }\n");
        sbFactory.append(StringUtils.f882LF);
        sbFactory.append("        return new RecordData(recordDefinition, recordHeader);\n");
        sbFactory.append("    }\n");
        sbFactory.append("}\n");
        FileUtils.copyStringToFile(sbFactory.toString(), factoryFile, Parser.REPLACE_CONVERTER_WORD);
    }

    public void process(GlobalFITMessage globalFITMessage) throws IOException {
        String str;
        List<String> imports;
        FitCodeGen fitCodeGen = this;
        String className = "Fit" + fitCodeGen.capitalize(fitCodeGen.toCamelCase(globalFITMessage.name()));
        File outputFile = new File("app/src/main/java/id/icapps/savera/service/devices/garmin/fit/messages/" + className + ".java");
        List<String> imports2 = new ArrayList<>();
        imports2.add(Nullable.class.getCanonicalName());
        imports2.add(RecordData.class.getCanonicalName());
        imports2.add(RecordDefinition.class.getCanonicalName());
        imports2.add(RecordHeader.class.getCanonicalName());
        imports2.addAll(fitCodeGen.getImports(outputFile));
        Collections.sort(imports2);
        Set<String> uniqueImports = new LinkedHashSet<>(imports2);
        Iterator<GlobalFITMessage.FieldDefinitionPrimitive> it = globalFITMessage.getFieldDefinitionPrimitives().iterator();
        while (it.hasNext()) {
            Class<?> fieldType = fitCodeGen.getFieldType(it.next());
            if (!((String) Objects.requireNonNull(fieldType.getCanonicalName())).startsWith("java.lang")) {
                imports2.add(fieldType.getCanonicalName());
            }
        }
        StringBuilder sb = new StringBuilder();
        String header = fitCodeGen.getHeader(outputFile);
        if (!header.isEmpty()) {
            sb.append(header);
            sb.append(StringUtils.f882LF);
        }
        sb.append("package id.icapps.savera.service.devices.garmin.fit.messages;");
        sb.append(StringUtils.f882LF);
        sb.append(StringUtils.f882LF);
        boolean anyImport = false;
        for (String i : uniqueImports) {
            if (i.startsWith("androidx")) {
                sb.append("import ").append(i).append(";\n");
                anyImport = true;
            }
        }
        if (anyImport) {
            sb.append(StringUtils.f882LF);
            anyImport = false;
        }
        for (String i2 : uniqueImports) {
            if (i2.startsWith("java.")) {
                sb.append("import ").append(i2).append(";\n");
                anyImport = true;
            }
        }
        if (anyImport) {
            sb.append(StringUtils.f882LF);
            anyImport = false;
        }
        for (String i3 : uniqueImports) {
            if (i3.startsWith("nodomain.freeyourgadget") && !i3.startsWith("java.")) {
                sb.append("import ").append(i3).append(";\n");
                anyImport = true;
            }
        }
        if (anyImport) {
            sb.append(StringUtils.f882LF);
            anyImport = false;
        }
        for (String i4 : uniqueImports) {
            if (i4.startsWith("androidx") || i4.startsWith("nodomain.freeyourgadget") || i4.startsWith("java.")) {
                imports = imports2;
            } else {
                imports = imports2;
                sb.append("import ").append(i4).append(";\n");
                anyImport = true;
            }
            imports2 = imports;
        }
        if (anyImport) {
            sb.append(StringUtils.f882LF);
        }
        sb.append("//\n");
        sb.append("// WARNING: This class was auto-generated, please avoid modifying it directly.\n");
        sb.append("// See ").append(getClass().getCanonicalName()).append(StringUtils.f882LF);
        sb.append("//\n");
        sb.append("public class ").append(className).append(" extends RecordData {\n");
        String str2 = "    public ";
        sb.append("    public ").append(className).append("(final RecordDefinition recordDefinition, final RecordHeader recordHeader) {\n");
        sb.append("        super(recordDefinition, recordHeader);\n");
        sb.append(StringUtils.f882LF);
        sb.append("        final int globalNumber = recordDefinition.getGlobalFITMessage().getNumber();\n");
        sb.append("        if (globalNumber != ").append(globalFITMessage.getNumber()).append(") {\n");
        sb.append("            throw new IllegalArgumentException(\"").append(className).append(" expects global messages of \" + ").append(globalFITMessage.getNumber()).append(" + \", got \" + globalNumber);\n");
        sb.append("        }\n");
        sb.append("    }\n");
        for (GlobalFITMessage.FieldDefinitionPrimitive primitive : globalFITMessage.getFieldDefinitionPrimitives()) {
            String fieldTypeName = fitCodeGen.getFieldType(primitive).getSimpleName();
            sb.append(StringUtils.f882LF);
            sb.append("    @Nullable\n");
            String className2 = className;
            sb.append(str2).append(fieldTypeName).append(fitCodeGen.method(" get", primitive)).append("() {\n");
            if (fieldTypeName.endsWith("[]")) {
                String simpleTypeName = fieldTypeName.replace("[]", "");
                str = str2;
                sb.append("        final Object[] objectsArray = (Object[]) getFieldByNumber(").append(primitive.getNumber()).append(");\n");
                sb.append("        final ").append(fieldTypeName).append(" ret = new ").append(simpleTypeName).append("[objectsArray.length];\n");
                sb.append("        for (int i = 0; i < objectsArray.length; i++) {\n");
                sb.append("            ret[i] = (").append(simpleTypeName).append(") objectsArray[i];\n");
                sb.append("        }\n");
                sb.append("        return ret;\n");
            } else {
                str = str2;
                sb.append("        return (").append(fieldTypeName).append(") getFieldByNumber(").append(primitive.getNumber()).append(");\n");
            }
            sb.append("    }\n");
            fitCodeGen = this;
            className = className2;
            str2 = str;
        }
        if (outputFile.exists()) {
            String fileContents = new String(Files.readAllBytes(outputFile.toPath()), StandardCharsets.UTF_8);
            int manualChangesIndex = fileContents.indexOf("// manual changes below");
            if (manualChangesIndex > 0) {
                sb.append(StringUtils.f882LF);
                sb.append("    ");
                sb.append(fileContents.substring(manualChangesIndex));
            } else {
                sb.append("}\n");
            }
        } else {
            sb.append("}\n");
        }
        FileUtils.copyStringToFile(sb.toString(), outputFile, Parser.REPLACE_CONVERTER_WORD);
    }

    public Class<?> getFieldType(GlobalFITMessage.FieldDefinitionPrimitive primitive) {
        if (primitive.getType() != null) {
            switch (primitive.getType()) {
                case ALARM:
                    return Calendar.class;
                case ARRAY:
                    return Number[].class;
                case DAY_OF_WEEK:
                    return DayOfWeek.class;
                case FILE_TYPE:
                    return FileType.FILETYPE.class;
                case GOAL_SOURCE:
                    return FieldDefinitionGoalSource.Source.class;
                case GOAL_TYPE:
                    return FieldDefinitionGoalType.Type.class;
                case HRV_STATUS:
                    return FieldDefinitionHrvStatus.HrvStatus.class;
                case HR_TIME_IN_ZONE:
                    return Double[].class;
                case HR_ZONE_HIGH_BOUNDARY:
                    return Integer[].class;
                case MEASUREMENT_SYSTEM:
                    return FieldDefinitionMeasurementSystem.Type.class;
                case TEMPERATURE:
                    return Integer.class;
                case TIMESTAMP:
                    return Long.class;
                case WEATHER_CONDITION:
                    return FieldDefinitionWeatherCondition.Condition.class;
                case LANGUAGE:
                    return FieldDefinitionLanguage.Language.class;
                case SLEEP_STAGE:
                    return FieldDefinitionSleepStage.SleepStage.class;
                case WEATHER_AQI:
                    return FieldDefinitionWeatherAqi.AQI_LEVELS.class;
                case COORDINATE:
                    return Double.class;
                default:
                    throw new RuntimeException("Unknown field type " + primitive.getType());
            }
        }
        switch (C23001.f659xdb323125[primitive.getBaseType().ordinal()]) {
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
                if (primitive.getScale() != 1) {
                    return Float.class;
                }
                return Integer.class;
            case 9:
            case 10:
            case 11:
            case 12:
            case 13:
            case 14:
                if (primitive.getScale() != 1) {
                    return Double.class;
                }
                return Long.class;
            case 15:
                return String.class;
            case 16:
                return Float.class;
            case 17:
                return Double.class;
            default:
                throw new RuntimeException("Unknown base type " + primitive.getBaseType());
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: id.icapps.savera.service.devices.garmin.fit.codegen.FitCodeGen$1 */
    /* loaded from: classes5.dex */
    public static /* synthetic */ class C23001 {

        /* renamed from: $SwitchMap$id$icapps$savera$service$devices$garmin$fit$baseTypes$BaseType */
        static final /* synthetic */ int[] f659xdb323125 = new int[BaseType.values().length];

        static {
            try {
                f659xdb323125[BaseType.ENUM.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                f659xdb323125[BaseType.SINT8.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                f659xdb323125[BaseType.UINT8.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            try {
                f659xdb323125[BaseType.SINT16.ordinal()] = 4;
            } catch (NoSuchFieldError e4) {
            }
            try {
                f659xdb323125[BaseType.UINT16.ordinal()] = 5;
            } catch (NoSuchFieldError e5) {
            }
            try {
                f659xdb323125[BaseType.UINT8Z.ordinal()] = 6;
            } catch (NoSuchFieldError e6) {
            }
            try {
                f659xdb323125[BaseType.UINT16Z.ordinal()] = 7;
            } catch (NoSuchFieldError e7) {
            }
            try {
                f659xdb323125[BaseType.BASE_TYPE_BYTE.ordinal()] = 8;
            } catch (NoSuchFieldError e8) {
            }
            try {
                f659xdb323125[BaseType.SINT32.ordinal()] = 9;
            } catch (NoSuchFieldError e9) {
            }
            try {
                f659xdb323125[BaseType.UINT32.ordinal()] = 10;
            } catch (NoSuchFieldError e10) {
            }
            try {
                f659xdb323125[BaseType.UINT32Z.ordinal()] = 11;
            } catch (NoSuchFieldError e11) {
            }
            try {
                f659xdb323125[BaseType.SINT64.ordinal()] = 12;
            } catch (NoSuchFieldError e12) {
            }
            try {
                f659xdb323125[BaseType.UINT64.ordinal()] = 13;
            } catch (NoSuchFieldError e13) {
            }
            try {
                f659xdb323125[BaseType.UINT64Z.ordinal()] = 14;
            } catch (NoSuchFieldError e14) {
            }
            try {
                f659xdb323125[BaseType.STRING.ordinal()] = 15;
            } catch (NoSuchFieldError e15) {
            }
            try {
                f659xdb323125[BaseType.FLOAT32.ordinal()] = 16;
            } catch (NoSuchFieldError e16) {
            }
            try {
                f659xdb323125[BaseType.FLOAT64.ordinal()] = 17;
            } catch (NoSuchFieldError e17) {
            }
            f658x471314d1 = new int[FieldDefinitionFactory.FIELD.values().length];
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.ALARM.ordinal()] = 1;
            } catch (NoSuchFieldError e18) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.ARRAY.ordinal()] = 2;
            } catch (NoSuchFieldError e19) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.DAY_OF_WEEK.ordinal()] = 3;
            } catch (NoSuchFieldError e20) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.FILE_TYPE.ordinal()] = 4;
            } catch (NoSuchFieldError e21) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.GOAL_SOURCE.ordinal()] = 5;
            } catch (NoSuchFieldError e22) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.GOAL_TYPE.ordinal()] = 6;
            } catch (NoSuchFieldError e23) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.HRV_STATUS.ordinal()] = 7;
            } catch (NoSuchFieldError e24) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.HR_TIME_IN_ZONE.ordinal()] = 8;
            } catch (NoSuchFieldError e25) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.HR_ZONE_HIGH_BOUNDARY.ordinal()] = 9;
            } catch (NoSuchFieldError e26) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.MEASUREMENT_SYSTEM.ordinal()] = 10;
            } catch (NoSuchFieldError e27) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.TEMPERATURE.ordinal()] = 11;
            } catch (NoSuchFieldError e28) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.TIMESTAMP.ordinal()] = 12;
            } catch (NoSuchFieldError e29) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.WEATHER_CONDITION.ordinal()] = 13;
            } catch (NoSuchFieldError e30) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.LANGUAGE.ordinal()] = 14;
            } catch (NoSuchFieldError e31) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.SLEEP_STAGE.ordinal()] = 15;
            } catch (NoSuchFieldError e32) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.WEATHER_AQI.ordinal()] = 16;
            } catch (NoSuchFieldError e33) {
            }
            try {
                f658x471314d1[FieldDefinitionFactory.FIELD.COORDINATE.ordinal()] = 17;
            } catch (NoSuchFieldError e34) {
            }
        }
    }

    public String toCamelCase(String str) {
        StringBuilder sb = new StringBuilder(str.toLowerCase());
        for (int i = 0; i < sb.length(); i++) {
            if (sb.charAt(i) == '_') {
                sb.deleteCharAt(i);
                sb.replace(i, i + 1, String.valueOf(Character.toUpperCase(sb.charAt(i))));
            }
        }
        return sb.toString();
    }

    public String method(String methodName, GlobalFITMessage.FieldDefinitionPrimitive primitive) {
        return methodName + capitalize(toCamelCase(primitive.getName()));
    }

    public String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    public String getHeader(File file) throws IOException {
        if (file.exists()) {
            String fileContents = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            int packageIndex = fileContents.indexOf("package") - 1;
            if (packageIndex > 0) {
                return fileContents.substring(0, packageIndex);
            }
            return "";
        }
        return "";
    }

    public List<String> getImports(File file) throws IOException {
        if (file.exists()) {
            String fileContents = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            List<String> imports = new ArrayList<>();
            Matcher m = Pattern.compile("import (.+);").matcher(fileContents);
            while (m.find()) {
                imports.add(m.group(1));
            }
            return imports;
        }
        return Collections.emptyList();
    }
}

package ch.qos.logback.core.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public class FileSize {
    private static final int DOUBLE_GROUP = 1;
    private static final Pattern FILE_SIZE_PATTERN = Pattern.compile("([0-9]+)\\s*(|kb|mb|gb)s?", 2);
    public static final long GB_COEFFICIENT = 1073741824;
    public static final long KB_COEFFICIENT = 1024;
    private static final String LENGTH_PART = "([0-9]+)";
    public static final long MB_COEFFICIENT = 1048576;
    private static final int UNIT_GROUP = 2;
    private static final String UNIT_PART = "(|kb|mb|gb)s?";
    final long size;

    public FileSize(long j) {
        this.size = j;
    }

    public static FileSize valueOf(String str) {
        long j;
        Matcher matcher = FILE_SIZE_PATTERN.matcher(str);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("String value [" + str + "] is not in the expected format.");
        }
        String group = matcher.group(1);
        String group2 = matcher.group(2);
        long longValue = Long.valueOf(group).longValue();
        if (group2.equalsIgnoreCase("")) {
            j = 1;
        } else if (group2.equalsIgnoreCase("kb")) {
            j = 1024;
        } else if (group2.equalsIgnoreCase("mb")) {
            j = 1048576;
        } else {
            if (!group2.equalsIgnoreCase("gb")) {
                throw new IllegalStateException("Unexpected " + group2);
            }
            j = GB_COEFFICIENT;
        }
        return new FileSize(longValue * j);
    }

    public long getSize() {
        return this.size;
    }

    public String toString() {
        StringBuilder append;
        String str;
        long j = this.size / 1024;
        if (j == 0) {
            append = new StringBuilder().append(this.size);
            str = " Bytes";
        } else {
            long j2 = this.size / 1048576;
            if (j2 == 0) {
                append = new StringBuilder().append(j);
                str = " KB";
            } else {
                long j3 = this.size / GB_COEFFICIENT;
                if (j3 == 0) {
                    append = new StringBuilder().append(j2);
                    str = " MB";
                } else {
                    append = new StringBuilder().append(j3);
                    str = " GB";
                }
            }
        }
        return append.append(str).toString();
    }
}

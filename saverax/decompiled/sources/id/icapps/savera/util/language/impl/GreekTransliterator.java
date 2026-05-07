package id.icapps.savera.util.language.impl;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import id.icapps.savera.util.language.SimpleTransliterator;
import java.util.HashMap;

/* loaded from: classes11.dex */
public class GreekTransliterator extends SimpleTransliterator {
    public GreekTransliterator() {
        super(new HashMap<Character, String>() { // from class: id.icapps.savera.util.language.impl.GreekTransliterator.1
            {
                put((char) 945, "a");
                put((char) 940, "a");
                put((char) 946, "v");
                put((char) 947, "g");
                put((char) 948, DateTokenConverter.CONVERTER_KEY);
                put((char) 949, "e");
                put((char) 941, "e");
                put((char) 950, "z");
                put((char) 951, IntegerTokenConverter.CONVERTER_KEY);
                put((char) 942, IntegerTokenConverter.CONVERTER_KEY);
                put((char) 952, "th");
                put((char) 953, IntegerTokenConverter.CONVERTER_KEY);
                put((char) 943, IntegerTokenConverter.CONVERTER_KEY);
                put((char) 970, IntegerTokenConverter.CONVERTER_KEY);
                put((char) 912, IntegerTokenConverter.CONVERTER_KEY);
                put((char) 954, "k");
                put((char) 955, "l");
                put((char) 956, "m");
                put((char) 957, "n");
                put((char) 958, "ks");
                put((char) 959, "o");
                put((char) 972, "o");
                put((char) 960, "p");
                put((char) 961, "r");
                put((char) 963, "s");
                put((char) 962, "s");
                put((char) 964, "t");
                put((char) 965, "y");
                put((char) 973, "y");
                put((char) 971, "y");
                put((char) 944, "y");
                put((char) 966, "f");
                put((char) 967, "ch");
                put((char) 968, "ps");
                put((char) 969, "o");
                put((char) 974, "o");
                put((char) 913, "A");
                put((char) 902, "A");
                put((char) 914, "B");
                put((char) 915, "G");
                put((char) 916, "D");
                put((char) 917, "E");
                put((char) 904, "E");
                put((char) 918, "Z");
                put((char) 919, "I");
                put((char) 905, "I");
                put((char) 920, "TH");
                put((char) 921, "I");
                put((char) 906, "I");
                put((char) 938, "I");
                put((char) 922, "K");
                put((char) 923, "L");
                put((char) 924, "M");
                put((char) 925, "N");
                put((char) 926, "KS");
                put((char) 927, "O");
                put((char) 908, "O");
                put((char) 928, "P");
                put((char) 929, "R");
                put((char) 931, "S");
                put((char) 932, "T");
                put((char) 933, "Y");
                put((char) 910, "Y");
                put((char) 939, "Y");
                put((char) 934, "F");
                put((char) 935, "CH");
                put((char) 936, "PS");
                put((char) 937, "O");
                put((char) 911, "O");
            }
        });
    }
}

package id.icapps.savera.util.language.impl;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import id.icapps.savera.devices.miband.MiBandConst;
import id.icapps.savera.util.language.Transliterator;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes11.dex */
public class BengaliTransliterator implements Transliterator {
    private static final HashMap<String, String> composites = new HashMap<String, String>() { // from class: id.icapps.savera.util.language.impl.BengaliTransliterator.1
        {
            put("ক্ষ", "kkh");
            put("ঞ্চ", "NC");
            put("ঞ্ছ", "NCh");
            put("ঞ্জ", "Ng");
            put("জ্ঞ", "gg");
            put("ঞ্ঝ", "Ngh");
            put("্র", "r");
            put("্ল", "l");
            put("ষ্ম", "SSh");
            put("র্", "r");
            put("্য", "y");
            put("্ব", "w");
        }
    };
    private static final HashMap<String, String> vowels = new HashMap<String, String>() { // from class: id.icapps.savera.util.language.impl.BengaliTransliterator.2
        {
            put("আ", "aa");
            put("অ", "a");
            put("ই", IntegerTokenConverter.CONVERTER_KEY);
            put("ঈ", "ii");
            put("উ", "u");
            put("ঊ", "uu");
            put("ঋ", "ri");
            put("এ", "e");
            put("ঐ", "oi");
            put("ও", "o");
            put("ঔ", "ou");
        }
    };
    private static final HashMap<String, String> vowelsAndHasants = new HashMap<String, String>() { // from class: id.icapps.savera.util.language.impl.BengaliTransliterator.3
        {
            put("আ", "aa");
            put("অ", "a");
            put("ই", IntegerTokenConverter.CONVERTER_KEY);
            put("ঈ", "ii");
            put("উ", "u");
            put("ঊ", "uu");
            put("ঋ", "ri");
            put("এ", "e");
            put("ঐ", "oi");
            put("ও", "o");
            put("ঔ", "ou");
            put("া", "aa");
            put("ি", IntegerTokenConverter.CONVERTER_KEY);
            put("ী", "ii");
            put("ু", "u");
            put("ূ", "uu");
            put("ৃ", "r");
            put("ে", "e");
            put("ো", "o");
            put("ৈ", "oi");
            put("ৗ", "ou");
            put("ৌ", "ou");
            put("ং", "ng");
            put("ঃ", "h");
            put("।", ".");
        }
    };
    private static final HashMap<String, String> letters = new HashMap<String, String>() { // from class: id.icapps.savera.util.language.impl.BengaliTransliterator.4
        {
            put("আ", "aa");
            put("অ", "a");
            put("ই", IntegerTokenConverter.CONVERTER_KEY);
            put("ঈ", "ii");
            put("উ", "u");
            put("ঊ", "uu");
            put("ঋ", "ri");
            put("এ", "e");
            put("ঐ", "oi");
            put("ও", "o");
            put("ঔ", "ou");
            put("ক", "k");
            put("খ", "kh");
            put("গ", "g");
            put("ঘ", "gh");
            put("ঙ", "ng");
            put("চ", "ch");
            put("ছ", "chh");
            put("জ", "j");
            put("ঝ", "jh");
            put("ঞ", "Ng");
            put("ট", "T");
            put("ঠ", "Th");
            put("ড", "D");
            put("ঢ", "Dh");
            put("ণ", "N");
            put("ত", "t");
            put("থ", "th");
            put("দ", DateTokenConverter.CONVERTER_KEY);
            put("ধ", "dh");
            put("ন", "n");
            put("প", "p");
            put("ফ", "ph");
            put("ব", "b");
            put("ভ", "bh");
            put("ম", "m");
            put("য", "J");
            put("র", "r");
            put("ল", "l");
            put("শ", "sh");
            put("ষ", "Sh");
            put("স", "s");
            put("হ", "h");
            put("ড়", "rh");
            put("ঢ়", "rH");
            put("য়", "y");
            put("ৎ", "t");
            put("০", "0");
            put("১", MiBandConst.MI_1);
            put("২", "2");
            put("৩", "3");
            put("৪", "4");
            put("৫", "5");
            put("৬", "6");
            put("৭", "7");
            put("৮", "8");
            put("৯", "9");
            put("া", "aa");
            put("ি", IntegerTokenConverter.CONVERTER_KEY);
            put("ী", "ii");
            put("ু", "u");
            put("ূ", "uu");
            put("ৃ", "r");
            put("ে", "e");
            put("ো", "o");
            put("ৈ", "oi");
            put("ৗ", "ou");
            put("ৌ", "ou");
            put("ং", "ng");
            put("ঃ", "h");
            put("ঁ", "nN");
            put("।", ".");
        }
    };
    private static final String pattern = "(র্){0,1}(([অ-হড়-য়])(্([অ-মশ-হড়-য়]))*)((\u200d){0,1}(্([য-ল]))){0,1}([া-ৌ]){0,1}|([্ঁঃংৎ০-৯।])|(\\s)";
    private static final Pattern bengaliRegex = Pattern.compile(pattern);

    private static String getVal(String key) {
        if (key != null) {
            String comp = composites.get(key);
            if (comp != null) {
                return comp;
            }
            String sl = letters.get(key);
            if (sl != null) {
                return letters.get(key);
            }
            return null;
        }
        return null;
    }

    @Override // id.icapps.savera.util.language.Transliterator
    public String transliterate(String txt) {
        boolean thisNeedsO;
        String appendableString;
        boolean thisNeedsO2;
        boolean thisNeedsO3;
        boolean nextNeedsO;
        boolean lastHadKaar;
        String singleStr;
        String kaarStr;
        if (txt == null || txt.isEmpty()) {
            return txt;
        }
        Matcher m = bengaliRegex.matcher(txt);
        StringBuffer sb = new StringBuffer();
        String lastChar = "";
        boolean lastHadComposition = false;
        boolean lastHadKaar2 = false;
        boolean nextNeedsO2 = false;
        int lastHadO = 0;
        while (m.find()) {
            boolean thisNeedsO4 = false;
            boolean changePronounciation = false;
            String reff = m.group(1);
            String appendableString2 = reff != null ? "rr" : "";
            String mainPart = getVal(m.group(2));
            if (mainPart != null) {
                appendableString = appendableString2 + mainPart;
                thisNeedsO = false;
            } else {
                String firstPart = getVal(m.group(3));
                if (firstPart != null) {
                    appendableString2 = appendableString2 + firstPart;
                }
                int g = 4;
                while (true) {
                    thisNeedsO = thisNeedsO4;
                    if (g >= 6) {
                        appendableString = appendableString2;
                        break;
                    }
                    String part = getVal(m.group(g));
                    if (part != null) {
                        appendableString = appendableString2 + part;
                        break;
                    }
                    g++;
                    thisNeedsO4 = thisNeedsO;
                }
            }
            if (m.group(2) != null && m.group(2).equals("ক্ষ")) {
                changePronounciation = true;
                thisNeedsO2 = true;
            } else {
                thisNeedsO2 = thisNeedsO;
            }
            int g2 = 6;
            while (true) {
                if (g2 >= 10) {
                    thisNeedsO3 = thisNeedsO2;
                    break;
                }
                String key = getVal(m.group(g2));
                if (key != null) {
                    thisNeedsO3 = thisNeedsO2;
                    appendableString = appendableString + key;
                    break;
                }
                g2++;
            }
            String phala = m.group(8);
            if (phala != null && phala.equals("্য")) {
                changePronounciation = true;
                thisNeedsO3 = true;
            }
            String jukto = m.group(4);
            if (jukto != null) {
                thisNeedsO3 = true;
            }
            String kaar = m.group(10);
            if (kaar != null && (kaarStr = letters.get(kaar)) != null) {
                appendableString = appendableString + kaarStr;
                if (kaarStr.equals(IntegerTokenConverter.CONVERTER_KEY) || kaarStr.equals("ii") || kaarStr.equals("u") || kaarStr.equals("uu")) {
                    changePronounciation = true;
                }
            }
            String singleton = m.group(11);
            if (singleton != null && (singleStr = letters.get(singleton)) != null) {
                appendableString = appendableString + singleStr;
            }
            if (changePronounciation && lastChar.equals("a")) {
                sb.setCharAt(sb.length() - 1, 'o');
            }
            String others = m.group(0);
            if (others != null && appendableString.length() <= 0) {
                appendableString = appendableString + others;
            }
            String whitespace = m.group(12);
            if (nextNeedsO2 && kaar == null && whitespace == null) {
                if (!vowels.containsKey(m.group(0))) {
                    appendableString = appendableString + "o";
                    lastHadO++;
                    thisNeedsO3 = false;
                }
            }
            if (((kaar != null && lastHadO > 1) || whitespace != null) && !lastHadKaar2 && sb.length() > 0 && sb.charAt(sb.length() - 1) == 'o' && !lastHadComposition) {
                sb.deleteCharAt(sb.length() - 1);
                lastHadO = 0;
            }
            if (thisNeedsO3 && kaar == null && whitespace == null) {
                nextNeedsO = false;
                if (!vowels.containsKey(m.group(0))) {
                    appendableString = appendableString + "o";
                    lastHadO++;
                }
            } else {
                nextNeedsO = false;
            }
            if (appendableString.length() > 0 && !vowelsAndHasants.containsKey(m.group(0)) && kaar == null) {
                nextNeedsO2 = true;
            } else {
                nextNeedsO2 = nextNeedsO;
            }
            if (reff != null || m.group(4) != null || m.group(6) != null) {
                lastHadComposition = true;
            } else {
                lastHadComposition = false;
            }
            if (kaar != null) {
                lastHadKaar = true;
            } else {
                lastHadKaar = false;
            }
            lastHadKaar2 = lastHadKaar;
            m.appendReplacement(sb, appendableString);
            lastChar = appendableString;
        }
        if (!lastHadKaar2 && sb.length() > 0 && sb.charAt(sb.length() - 1) == 'o' && !lastHadComposition) {
            sb.deleteCharAt(sb.length() - 1);
        }
        m.appendTail(sb);
        return sb.toString();
    }
}

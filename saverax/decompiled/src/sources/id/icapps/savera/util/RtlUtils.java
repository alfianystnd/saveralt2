package id.icapps.savera.util;

import android.text.TextUtils;
import ch.qos.logback.core.CoreConstants;
import id.icapps.savera.GBApplication;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.lang3.StringEscapeUtils;

/* loaded from: classes3.dex */
public class RtlUtils {
    private static Map<Character, Character> directionSignsMap = new HashMap<Character, Character>() { // from class: id.icapps.savera.util.RtlUtils.1
        {
            Character valueOf = Character.valueOf(CoreConstants.LEFT_PARENTHESIS_CHAR);
            Character valueOf2 = Character.valueOf(CoreConstants.RIGHT_PARENTHESIS_CHAR);
            put(valueOf, valueOf2);
            put(valueOf2, valueOf);
            put('[', ']');
            put(']', '[');
            Character valueOf3 = Character.valueOf(CoreConstants.CURLY_LEFT);
            Character valueOf4 = Character.valueOf(CoreConstants.CURLY_RIGHT);
            put(valueOf3, valueOf4);
            put(valueOf4, valueOf3);
        }
    };
    private static Map<Character, Character> contextualArabicIsolated = new HashMap<Character, Character>() { // from class: id.icapps.savera.util.RtlUtils.2
        {
            put((char) 1575, (char) 65165);
            put((char) 1576, (char) 65167);
            put((char) 1578, (char) 65173);
            put((char) 1579, (char) 65177);
            put((char) 1580, (char) 65181);
            put((char) 1581, (char) 65185);
            put((char) 1582, (char) 65189);
            put((char) 1583, (char) 65193);
            put((char) 1584, (char) 65195);
            put((char) 1585, (char) 65197);
            put((char) 1586, (char) 65199);
            put((char) 1587, (char) 65201);
            put((char) 1588, (char) 65205);
            put((char) 1589, (char) 65209);
            put((char) 1590, (char) 65213);
            put((char) 1591, (char) 65217);
            put((char) 1592, (char) 65221);
            put((char) 1593, (char) 65225);
            put((char) 1594, (char) 65229);
            put((char) 1601, (char) 65233);
            put((char) 1602, (char) 65237);
            put((char) 1603, (char) 65241);
            put((char) 1604, (char) 65245);
            put((char) 1605, (char) 65249);
            put((char) 1606, (char) 65253);
            put((char) 1607, (char) 65257);
            put((char) 1608, (char) 65261);
            put((char) 1610, (char) 65265);
            put((char) 1570, (char) 65153);
            put((char) 1577, (char) 65171);
            put((char) 1609, (char) 65263);
            put((char) 1574, (char) 65161);
            put((char) 1573, (char) 65159);
            put((char) 1571, (char) 65155);
            put((char) 1569, (char) 65152);
            put((char) 1572, (char) 65157);
            put((char) 3174, (char) 65269);
            put((char) 3175, (char) 65271);
            put((char) 3177, (char) 65273);
            put((char) 3179, (char) 65275);
            put((char) 1711, (char) 64402);
            put((char) 1705, (char) 64398);
            put((char) 1670, (char) 64378);
            put((char) 1662, (char) 64342);
            put((char) 1688, (char) 64394);
            put((char) 1740, (char) 64508);
        }
    };
    private static Map<Character, Character> contextualArabicBeginning = new HashMap<Character, Character>() { // from class: id.icapps.savera.util.RtlUtils.3
        {
            put((char) 1576, (char) 65169);
            put((char) 1578, (char) 65175);
            put((char) 1579, (char) 65179);
            put((char) 1580, (char) 65183);
            put((char) 1581, (char) 65187);
            put((char) 1582, (char) 65191);
            put((char) 1587, (char) 65203);
            put((char) 1588, (char) 65207);
            put((char) 1589, (char) 65211);
            put((char) 1590, (char) 65215);
            put((char) 1591, (char) 65219);
            put((char) 1592, (char) 65223);
            put((char) 1593, (char) 65227);
            put((char) 1594, (char) 65231);
            put((char) 1601, (char) 65235);
            put((char) 1602, (char) 65239);
            put((char) 1603, (char) 65243);
            put((char) 1604, (char) 65247);
            put((char) 1605, (char) 65251);
            put((char) 1606, (char) 65255);
            put((char) 1607, (char) 65259);
            put((char) 1610, (char) 65267);
            put((char) 1574, (char) 65163);
            put((char) 1711, (char) 64404);
            put((char) 1705, (char) 64400);
            put((char) 1670, (char) 64380);
            put((char) 1662, (char) 64344);
            put((char) 1740, (char) 64510);
        }
    };
    private static Map<Character, Character> contextualArabicMiddle = new HashMap<Character, Character>() { // from class: id.icapps.savera.util.RtlUtils.4
        {
            put((char) 1576, (char) 65170);
            put((char) 1578, (char) 65176);
            put((char) 1579, (char) 65180);
            put((char) 1580, (char) 65184);
            put((char) 1581, (char) 65188);
            put((char) 1582, (char) 65192);
            put((char) 1587, (char) 65204);
            put((char) 1588, (char) 65208);
            put((char) 1589, (char) 65212);
            put((char) 1590, (char) 65216);
            put((char) 1591, (char) 65220);
            put((char) 1592, (char) 65224);
            put((char) 1593, (char) 65228);
            put((char) 1594, (char) 65232);
            put((char) 1601, (char) 65236);
            put((char) 1602, (char) 65240);
            put((char) 1603, (char) 65244);
            put((char) 1604, (char) 65248);
            put((char) 1605, (char) 65252);
            put((char) 1606, (char) 65256);
            put((char) 1607, (char) 65260);
            put((char) 1610, (char) 65268);
            put((char) 1574, (char) 65164);
            put((char) 1711, (char) 64405);
            put((char) 1705, (char) 64401);
            put((char) 1670, (char) 64381);
            put((char) 1662, (char) 64345);
            put((char) 1740, (char) 64511);
        }
    };
    private static Map<Character, Character> contextualArabicEnd = new HashMap<Character, Character>() { // from class: id.icapps.savera.util.RtlUtils.5
        {
            put((char) 1575, (char) 65166);
            put((char) 1576, (char) 65168);
            put((char) 1578, (char) 65174);
            put((char) 1579, (char) 65178);
            put((char) 1580, (char) 65182);
            put((char) 1581, (char) 65186);
            put((char) 1582, (char) 65190);
            put((char) 1583, (char) 65194);
            put((char) 1584, (char) 65196);
            put((char) 1585, (char) 65198);
            put((char) 1586, (char) 65200);
            put((char) 1587, (char) 65202);
            put((char) 1588, (char) 65206);
            put((char) 1589, (char) 65210);
            put((char) 1590, (char) 65214);
            put((char) 1591, (char) 65218);
            put((char) 1592, (char) 65222);
            put((char) 1593, (char) 65226);
            put((char) 1594, (char) 65230);
            put((char) 1601, (char) 65234);
            put((char) 1602, (char) 65238);
            put((char) 1603, (char) 65242);
            put((char) 1604, (char) 65246);
            put((char) 1605, (char) 65250);
            put((char) 1606, (char) 65254);
            put((char) 1607, (char) 65258);
            put((char) 1608, (char) 65262);
            put((char) 1610, (char) 65266);
            put((char) 1570, (char) 65154);
            put((char) 1577, (char) 65172);
            put((char) 1609, (char) 65264);
            put((char) 1574, (char) 65162);
            put((char) 1573, (char) 65160);
            put((char) 1571, (char) 65156);
            put((char) 1572, (char) 65158);
            put((char) 3174, (char) 65270);
            put((char) 3175, (char) 65272);
            put((char) 3177, (char) 65274);
            put((char) 3179, (char) 65276);
            put((char) 1711, (char) 64403);
            put((char) 1705, (char) 64399);
            put((char) 1670, (char) 64379);
            put((char) 1662, (char) 64343);
            put((char) 1688, (char) 64395);
            put((char) 1740, (char) 64509);
        }
    };

    /* loaded from: classes3.dex */
    public enum characterType {
        ltr,
        rtl,
        rtl_arabic,
        punctuation,
        lineEnd,
        space
    }

    /* loaded from: classes3.dex */
    public enum contextualState {
        isolate,
        begin,
        middle,
        end
    }

    public static boolean rtlSupport() {
        return GBApplication.getPrefs().getBoolean(GBPrefs.RTL_SUPPORT, false);
    }

    public static characterType getCharacterType(Character c) {
        switch (Character.getDirectionality(c.charValue())) {
            case 1:
                characterType type = characterType.rtl;
                return type;
            case 2:
                characterType type2 = characterType.rtl_arabic;
                return type2;
            case 3:
            case 6:
            case 8:
            case 11:
            default:
                characterType type3 = characterType.ltr;
                return type3;
            case 4:
            case 5:
            case 7:
            case 13:
                characterType type4 = characterType.punctuation;
                return type4;
            case 9:
            case 10:
                characterType type5 = characterType.lineEnd;
                return type5;
            case 12:
                characterType type6 = characterType.space;
                return type6;
        }
    }

    public static boolean contextualSupport() {
        return GBApplication.getPrefs().getBoolean(GBPrefs.RTL_CONTEXTUAL_ARABIC, false);
    }

    public static boolean isHebrew(Character c) {
        return getCharacterType(c) == characterType.rtl;
    }

    public static boolean isArabic(Character c) {
        return getCharacterType(c) == characterType.rtl_arabic;
    }

    public static boolean isLtr(Character c) {
        return getCharacterType(c) == characterType.ltr;
    }

    public static boolean isRtl(Character c) {
        return getCharacterType(c) == characterType.rtl || getCharacterType(c) == characterType.rtl_arabic;
    }

    public static boolean isPunctuations(Character c) {
        return getCharacterType(c) == characterType.punctuation;
    }

    public static boolean isSpaceSign(Character c) {
        return getCharacterType(c) == characterType.space;
    }

    public static boolean isEndLineSign(Character c) {
        return getCharacterType(c) == characterType.lineEnd;
    }

    public static boolean exceptionAfterLam(Character c) {
        switch (c.charValue()) {
            case 1570:
            case 1571:
            case 1573:
            case 1575:
                return true;
            case 1572:
            case 1574:
            default:
                return false;
        }
    }

    public static Character getContextualSymbol(Character c, contextualState state) {
        Character newChar;
        switch (state.ordinal()) {
            case 1:
                newChar = contextualArabicBeginning.get(c);
                break;
            case 2:
                newChar = contextualArabicMiddle.get(c);
                break;
            case 3:
                newChar = contextualArabicEnd.get(c);
                break;
            default:
                newChar = contextualArabicIsolated.get(c);
                break;
        }
        if (newChar != null) {
            return newChar;
        }
        return c;
    }

    public static contextualState getCharContextualState(contextualState prevState, Character curChar, Character nextChar) {
        if ((prevState == contextualState.isolate || prevState == contextualState.end) && contextualArabicBeginning.containsKey(curChar) && contextualArabicEnd.containsKey(nextChar)) {
            contextualState curState = contextualState.begin;
            return curState;
        }
        contextualState curState2 = contextualState.begin;
        if ((prevState == curState2 || prevState == contextualState.middle) && contextualArabicEnd.containsKey(curChar)) {
            if (contextualArabicMiddle.containsKey(curChar) && contextualArabicEnd.containsKey(nextChar)) {
                contextualState curState3 = contextualState.middle;
                return curState3;
            }
            contextualState curState4 = contextualState.end;
            return curState4;
        }
        contextualState curState5 = contextualState.isolate;
        return curState5;
    }

    public static String convertToContextual(String s) {
        if (s == null || s.isEmpty() || s.length() == 1) {
            return s;
        }
        int length = s.length();
        StringBuilder newWord = new StringBuilder(length);
        Character nextChar = Character.valueOf(s.charAt(0));
        contextualState prevState = contextualState.isolate;
        contextualState curState = contextualState.isolate;
        int i = 0;
        while (true) {
            if (i >= length - 1) {
                break;
            }
            Character curChar = nextChar;
            nextChar = Character.valueOf(s.charAt(i + 1));
            if (curChar.charValue() == 1604 && exceptionAfterLam(nextChar)) {
                i++;
                curChar = Character.valueOf((char) (nextChar.charValue() + curChar.charValue()));
                if (i < length - 1) {
                    nextChar = Character.valueOf(s.charAt(i + 1));
                } else {
                    nextChar = curChar;
                    prevState = curState;
                    break;
                }
            }
            curState = getCharContextualState(prevState, curChar, nextChar);
            newWord.append(getContextualSymbol(curChar, curState));
            prevState = curState;
            i++;
        }
        contextualState curState2 = getCharContextualState(prevState, nextChar, null);
        newWord.append(getContextualSymbol(nextChar, curState2));
        return newWord.toString();
    }

    public static String reverse(String s) {
        int j = s.length();
        char[] newWord = new char[j];
        if (j == 0) {
            return s;
        }
        for (int i = 0; i < s.length() - 0; i++) {
            if (directionSignsMap.containsKey(Character.valueOf(s.charAt(i)))) {
                j--;
                newWord[j] = directionSignsMap.get(Character.valueOf(s.charAt(i))).charValue();
            } else {
                j--;
                newWord[j] = s.charAt(i);
            }
        }
        return new String(newWord);
    }

    public static String fixWhitespace(String s) {
        int length = s.length();
        if (length > 0 && isSpaceSign(Character.valueOf(s.charAt(length - 1)))) {
            return s.charAt(length - 1) + s.substring(0, length - 1);
        }
        return s;
    }

    public static String fixRtl(String oldString) {
        characterType CurRtlType;
        String phraseString;
        if (oldString == null || oldString.isEmpty()) {
            return oldString;
        }
        debug("before: |" + StringEscapeUtils.escapeJava(oldString) + "|");
        int length = oldString.length();
        String newString = "";
        List<String> lines = new ArrayList<>();
        char[] newWord = new char[length];
        int line_max_size = GBApplication.getPrefs().getInt("rtl_max_line_length", 18);
        int startPos = 0;
        characterType CurRtlType2 = isRtl(Character.valueOf(oldString.charAt(0))) ? characterType.rtl : characterType.ltr;
        characterType PhraseRtlType = CurRtlType2;
        StringBuilder word = new StringBuilder();
        StringBuilder phrase = new StringBuilder();
        StringBuilder line = new StringBuilder();
        int i = 0;
        while (i < length) {
            String newString2 = newString;
            Character c = Character.valueOf(oldString.charAt(i));
            boolean addCharToWord = false;
            char[] newWord2 = newWord;
            int startPos2 = startPos;
            debug("char: " + c + " :" + ((int) Character.getDirectionality(c.charValue())));
            if (isLtr(c)) {
                CurRtlType = characterType.ltr;
            } else if (!isRtl(c)) {
                CurRtlType = CurRtlType2;
            } else {
                CurRtlType = characterType.rtl;
            }
            if (CurRtlType == PhraseRtlType && !isSpaceSign(c) && !isEndLineSign(c)) {
                debug("add: " + c + " to: " + ((Object) word));
                word.append(c);
                addCharToWord = true;
                if (i < length - 1) {
                    i++;
                    CurRtlType2 = CurRtlType;
                    newWord = newWord2;
                    newString = newString2;
                    startPos = startPos2;
                }
            }
            while (true) {
                if (line.length() + phrase.length() + word.length() < line_max_size || (line.length() == 0 && word.length() >= line_max_size)) {
                    if (isSpaceSign(c)) {
                        word.append(c);
                        addCharToWord = true;
                    }
                    phrase.append((CharSequence) word);
                    word.setLength(0);
                    if (isSpaceSign(c)) {
                        break;
                    }
                }
                String phraseString2 = phrase.toString();
                debug("phrase:   |" + phraseString2 + "|");
                if (PhraseRtlType != characterType.rtl) {
                    phraseString = phraseString2;
                } else {
                    if (contextualSupport()) {
                        phraseString2 = convertToContextual(phraseString2);
                    }
                    phraseString = reverse(phraseString2);
                }
                line.insert(0, fixWhitespace(phraseString));
                debug("line now: |" + ((Object) line) + "|");
                phrase.setLength(0);
                if (word.length() > 0) {
                    line.append('\n');
                } else if (isEndLineSign(c)) {
                    line.append(c);
                } else if (!addCharToWord) {
                    word.append(c);
                    if (i == length - 1) {
                        addCharToWord = true;
                    } else {
                        characterType PhraseRtlType2 = PhraseRtlType == characterType.rtl ? characterType.ltr : characterType.rtl;
                        PhraseRtlType = PhraseRtlType2;
                    }
                }
                lines.add(line.toString());
                debug("line: |" + ((Object) line) + "|");
                line.setLength(0);
                if (word.length() == 0) {
                    break;
                }
            }
            i++;
            CurRtlType2 = CurRtlType;
            newWord = newWord2;
            newString = newString2;
            startPos = startPos2;
        }
        String newString3 = line.toString();
        lines.add(newString3);
        String newString4 = TextUtils.join("", lines);
        debug("after : |" + StringEscapeUtils.escapeJava(newString4) + "|");
        return newString4;
    }

    private static void debug(String s) {
    }
}

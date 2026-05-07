package id.icapps.savera.util.language.impl;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import id.icapps.savera.util.language.Transliterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.ahocorasick.trie.Emit;
import org.ahocorasick.trie.Trie;

/* loaded from: classes11.dex */
public class ArmenianTransliterator implements Transliterator {
    private static final Map<String, String> transliterateMap = new LinkedHashMap<String, String>() { // from class: id.icapps.savera.util.language.impl.ArmenianTransliterator.1
        {
            Map<String, String> simpleSubstitions = new HashMap<String, String>() { // from class: id.icapps.savera.util.language.impl.ArmenianTransliterator.1.1
                {
                    put("ա", "a");
                    put("բ", "b");
                    put("գ", "g");
                    put("դ", DateTokenConverter.CONVERTER_KEY);
                    put("ե", "e");
                    put("զ", "z");
                    put("է", "e");
                    put("ը", "y");
                    put("թ", "t");
                    put("ժ", "j");
                    put("ի", IntegerTokenConverter.CONVERTER_KEY);
                    put("լ", "l");
                    put("խ", "x");
                    put("ծ", "c");
                    put("կ", "k");
                    put("հ", "h");
                    put("ձ", "dz");
                    put("ղ", "x");
                    put("ճ", "c");
                    put("մ", "m");
                    put("յ", "y");
                    put("ն", "n");
                    put("շ", "sh");
                    put("չ", "ch");
                    put("պ", "p");
                    put("ջ", "j");
                    put("ռ", "r");
                    put("ս", "s");
                    put("վ", "v");
                    put("տ", "t");
                    put("ր", "r");
                    put("ց", "c");
                    put("փ", "p");
                    put("ք", "q");
                    put("օ", "o");
                    put("և", "ev");
                    put("ֆ", "f");
                }
            };
            char[] letterMapU = {1377, 1378, 1379, 1380, 1381, 1382, 1383, 1384, 1385, 1386, 1387, 1388, 1389, 1390, 1391, 1392, 1393, 1394, 1395, 1396, 1397, 1398, 1399, 1401, 1402, 1403, 1404, 1405, 1406, 1407, 1408, 1409, 1411, 1412, 1413, 1415, 1414, 1400};
            int length = letterMapU.length;
            int i = 0;
            while (i < length) {
                char letter = letterMapU[i];
                char capitalLetter = Character.toUpperCase(letter);
                String transliteratedLetter = simpleSubstitions.get(Character.toString(letter));
                String transliteratedCapitalLetter = simpleSubstitions.get(Character.toString(capitalLetter));
                put(Character.toString(letter) + "ու", transliteratedLetter + "u");
                put(Character.toString(capitalLetter) + "ու", transliteratedCapitalLetter + "u");
                put(Character.toString(letter) + "ՈՒ", transliteratedLetter + "U");
                put(Character.toString(capitalLetter) + "ՈՒ", transliteratedCapitalLetter + "U");
                put(Character.toString(letter) + "Ու", transliteratedLetter + "U");
                put(Character.toString(capitalLetter) + "Ու", transliteratedCapitalLetter + "U");
                put(Character.toString(letter) + "ոՒ", transliteratedLetter + "U");
                put(Character.toString(capitalLetter) + "ոՒ", transliteratedCapitalLetter + "U");
                i++;
                letterMapU = letterMapU;
            }
            put("ու", "u");
            put("Ու", "U");
            put("ոՒ", "U");
            put("ՈՒ", "U");
            char[] letterMapVo = {1378, 1379, 1380, 1382, 1385, 1386, 1388, 1389, 1390, 1391, 1392, 1393, 1394, 1395, 1396, 1397, 1398, 1399, 1401, 1402, 1403, 1404, 1405, 1406, 1407, 1408, 1409, 1411, 1412, 1415, 1414};
            for (char letter2 : letterMapVo) {
                char capitalLetter2 = Character.toUpperCase(letter2);
                String transliteratedLetter2 = simpleSubstitions.get(Character.toString(letter2));
                String transliteratedCapitalLetter2 = simpleSubstitions.get(Character.toString(capitalLetter2));
                put(Character.toString(letter2) + "ո", transliteratedLetter2 + "o");
                put(Character.toString(capitalLetter2) + "ո", transliteratedCapitalLetter2 + "o");
                put(Character.toString(letter2) + "Ո", transliteratedLetter2 + "Օ");
                put(Character.toString(capitalLetter2) + "Ո", transliteratedCapitalLetter2 + "Օ");
            }
            put("ո", "vo");
            put("Ո", "VO");
            put("եւ", "ev");
            put("եվ", "ev");
            put("Եւ", "Ev");
            put("Եվ", "Ev");
            put("ԵՒ", "EV");
            put("ԵՎ", "EV");
            put("ւ", "");
            put("Ւ", "");
            for (Map.Entry<String, String> entry : simpleSubstitions.entrySet()) {
                put(entry.getKey(), entry.getValue());
                put(entry.getKey().toUpperCase(), entry.getValue().toUpperCase());
            }
        }
    };
    private static final Map<String, Integer> transliterationPriorityMap = new HashMap<String, Integer>() { // from class: id.icapps.savera.util.language.impl.ArmenianTransliterator.2
        {
            int priority = 0;
            for (String key : ArmenianTransliterator.transliterateMap.keySet()) {
                put(key, Integer.valueOf(priority));
                priority++;
            }
        }
    };
    private static final Trie transliterationTrie;

    static {
        Trie.TrieBuilder builder = Trie.builder();
        for (String key : transliterateMap.keySet()) {
            builder.addKeyword(key);
        }
        transliterationTrie = builder.build();
    }

    private static String ahoCorasick(String text) {
        StringBuilder sb = new StringBuilder((text.length() * 10) / 12);
        List<Emit> emits = new ArrayList<>(transliterationTrie.parseText(text));
        Collections.sort(emits, new Comparator<Emit>() { // from class: id.icapps.savera.util.language.impl.ArmenianTransliterator.3
            @Override // java.util.Comparator
            public int compare(Emit a, Emit b) {
                int cmp = Integer.compare(a.getStart(), b.getStart());
                if (cmp == 0) {
                    int priorityA = ((Integer) ArmenianTransliterator.transliterationPriorityMap.get(a.getKeyword())).intValue();
                    int priorityB = ((Integer) ArmenianTransliterator.transliterationPriorityMap.get(b.getKeyword())).intValue();
                    return Integer.compare(priorityA, priorityB);
                }
                return cmp;
            }
        });
        int prevIndex = 0;
        for (Emit emit : emits) {
            int matchIndex = emit.getStart();
            if (matchIndex >= prevIndex) {
                sb.append(text.substring(prevIndex, matchIndex));
                sb.append(transliterateMap.get(emit.getKeyword()));
                prevIndex = emit.getEnd() + 1;
            }
        }
        sb.append(text.substring(prevIndex));
        return sb.toString();
    }

    @Override // id.icapps.savera.util.language.Transliterator
    public String transliterate(String txt) {
        if (txt == null || txt.isEmpty()) {
            return txt;
        }
        return ahoCorasick(txt);
    }
}

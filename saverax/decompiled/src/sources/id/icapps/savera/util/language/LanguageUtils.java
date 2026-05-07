package id.icapps.savera.util.language;

import androidx.core.text.util.LocalePreferences;
import id.icapps.savera.GBApplication;
import id.icapps.savera.activities.devicesettings.DeviceSettingsPreferenceConst;
import id.icapps.savera.devices.DeviceCoordinator;
import id.icapps.savera.impl.GBDevice;
import id.icapps.savera.util.Prefs;
import id.icapps.savera.util.language.impl.ArabicTransliterator;
import id.icapps.savera.util.language.impl.ArmenianTransliterator;
import id.icapps.savera.util.language.impl.BengaliTransliterator;
import id.icapps.savera.util.language.impl.CommonSymbolsTransliterator;
import id.icapps.savera.util.language.impl.CroatianTransliterator;
import id.icapps.savera.util.language.impl.CzechTransliterator;
import id.icapps.savera.util.language.impl.EstonianTransliterator;
import id.icapps.savera.util.language.impl.ExtendedAsciiTransliterator;
import id.icapps.savera.util.language.impl.FlattenToAsciiTransliterator;
import id.icapps.savera.util.language.impl.FrenchTransliterator;
import id.icapps.savera.util.language.impl.GeorgianTransliterator;
import id.icapps.savera.util.language.impl.GermanTransliterator;
import id.icapps.savera.util.language.impl.GreekTransliterator;
import id.icapps.savera.util.language.impl.HebrewTransliterator;
import id.icapps.savera.util.language.impl.HungarianTransliterator;
import id.icapps.savera.util.language.impl.IcelandicTransliterator;
import id.icapps.savera.util.language.impl.KoreanTransliterator;
import id.icapps.savera.util.language.impl.LatvianTransliterator;
import id.icapps.savera.util.language.impl.LithuanianTransliterator;
import id.icapps.savera.util.language.impl.PersianTransliterator;
import id.icapps.savera.util.language.impl.PolishTransliterator;
import id.icapps.savera.util.language.impl.RussianTransliterator;
import id.icapps.savera.util.language.impl.ScandinavianTransliterator;
import id.icapps.savera.util.language.impl.SerbianTransliterator;
import id.icapps.savera.util.language.impl.TurkishTransliterator;
import id.icapps.savera.util.language.impl.UkranianTransliterator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/* loaded from: classes6.dex */
public class LanguageUtils {
    private static final Logger LOG = LoggerFactory.getLogger((Class<?>) LanguageUtils.class);
    private static final Map<String, Transliterator> TRANSLITERATORS_MAP = new HashMap<String, Transliterator>() { // from class: id.icapps.savera.util.language.LanguageUtils.1
        {
            put("arabic", new ArabicTransliterator());
            put("bengali", new BengaliTransliterator());
            put("common_symbols", new CommonSymbolsTransliterator());
            put("croatian", new CroatianTransliterator());
            put("czech", new CzechTransliterator());
            put("estonian", new EstonianTransliterator());
            put("extended_ascii", new ExtendedAsciiTransliterator());
            put("french", new FrenchTransliterator());
            put("georgian", new GeorgianTransliterator());
            put("german", new GermanTransliterator());
            put("greek", new GreekTransliterator());
            put(LocalePreferences.CalendarType.HEBREW, new HebrewTransliterator());
            put("hungarian", new HungarianTransliterator());
            put("icelandic", new IcelandicTransliterator());
            put("korean", new KoreanTransliterator());
            put("latvian", new LatvianTransliterator());
            put("lithuanian", new LithuanianTransliterator());
            put(LocalePreferences.CalendarType.PERSIAN, new PersianTransliterator());
            put("polish", new PolishTransliterator());
            put("russian", new RussianTransliterator());
            put("scandinavian", new ScandinavianTransliterator());
            put("serbian", new SerbianTransliterator());
            put("turkish", new TurkishTransliterator());
            put("ukranian", new UkranianTransliterator());
            put("armenian", new ArmenianTransliterator());
        }
    };

    public static Transliterator getTransliterator(String language) {
        if (!TRANSLITERATORS_MAP.containsKey(language)) {
            throw new IllegalArgumentException(String.format("Transliterator for %s not found", language));
        }
        return TRANSLITERATORS_MAP.get(language);
    }

    public static Transliterator getTransliterator(GBDevice device) {
        DeviceCoordinator coordinator = device.getDeviceCoordinator();
        Prefs devicePrefs = new Prefs(GBApplication.getDeviceSpecificSharedPrefs(device.getAddress()));
        String transliterateLanguagesPref = devicePrefs.getString(DeviceSettingsPreferenceConst.PREF_TRANSLITERATION_LANGUAGES, "");
        if (transliterateLanguagesPref.isEmpty()) {
            return null;
        }
        List<String> languages = Arrays.asList(transliterateLanguagesPref.split(","));
        List<Transliterator> transliterators = new ArrayList<>(languages.size());
        for (String language : languages) {
            if (!TRANSLITERATORS_MAP.containsKey(language)) {
                LOG.warn("Transliterator for {} not found", language);
            } else {
                transliterators.add(TRANSLITERATORS_MAP.get(language));
            }
        }
        if (!coordinator.supportsUnicodeEmojis()) {
            transliterators.add(new FlattenToAsciiTransliterator());
        }
        return new MultiTransliterator(transliterators);
    }
}

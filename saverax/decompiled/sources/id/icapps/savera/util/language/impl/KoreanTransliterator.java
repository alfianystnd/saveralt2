package id.icapps.savera.util.language.impl;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import id.icapps.savera.util.language.Transliterator;
import java.text.Normalizer;
import p010j$.util.Optional;

/* loaded from: classes11.dex */
public class KoreanTransliterator implements Transliterator {
    private static final char COMPAT_JAMO_BLOCK_END = 12686;
    private static final char COMPAT_JAMO_BLOCK_START = 12593;
    private static final char JAMO_BLOCK_END = 4607;
    private static final char JAMO_BLOCK_START = 4352;
    private static final char SYLLABLES_BLOCK_END = 55203;
    private static final char SYLLABLES_BLOCK_START = 44032;

    private static boolean inRange(char c, char start, char end) {
        return c >= start && c <= end;
    }

    private static char decompatJamo(char jamo) {
        if (!inRange(jamo, COMPAT_JAMO_BLOCK_START, COMPAT_JAMO_BLOCK_END)) {
            return jamo;
        }
        if (jamo >= 12623 && jamo < 12644) {
            return (char) (jamo - 8174);
        }
        switch (jamo) {
            case 12593:
                return JAMO_BLOCK_START;
            case 12594:
                return (char) 4353;
            case 12595:
            case 12597:
            case 12598:
            case 12602:
            case 12603:
            case 12604:
            case 12605:
            case 12606:
            case 12607:
            case 12608:
            case 12612:
            default:
                return jamo;
            case 12596:
                return (char) 4354;
            case 12599:
                return (char) 4355;
            case 12600:
                return (char) 4356;
            case 12601:
                return (char) 4357;
            case 12609:
                return (char) 4358;
            case 12610:
                return (char) 4359;
            case 12611:
                return (char) 4360;
            case 12613:
                return (char) 4361;
            case 12614:
                return (char) 4362;
            case 12615:
                return (char) 4363;
            case 12616:
                return (char) 4364;
            case 12617:
                return (char) 4365;
            case 12618:
                return (char) 4366;
            case 12619:
                return (char) 4367;
            case 12620:
                return (char) 4368;
            case 12621:
                return (char) 4369;
            case 12622:
                return (char) 4370;
        }
    }

    private static String transliterateSingleJamo(char jamo) {
        char jamo2 = decompatJamo(jamo);
        switch (jamo2) {
            case 4352:
                return "g";
            case 4353:
                return "kk";
            case 4354:
                return "n";
            case 4355:
                return DateTokenConverter.CONVERTER_KEY;
            case 4356:
                return "tt";
            case 4357:
                return "r";
            case 4358:
                return "m";
            case 4359:
                return "b";
            case 4360:
                return "pp";
            case 4361:
                return "s";
            case 4362:
                return "ss";
            case 4363:
                return "";
            case 4364:
                return "j";
            case 4365:
                return "jj";
            case 4366:
                return "ch";
            case 4367:
                return "k";
            case 4368:
                return "t";
            case 4369:
                return "p";
            case 4370:
                return "h";
            case 4449:
                return "a";
            case 4450:
                return "ae";
            case 4451:
                return "ya";
            case 4452:
                return "yae";
            case 4453:
                return "eo";
            case 4454:
                return "e";
            case 4455:
                return "yeo";
            case 4456:
                return "ye";
            case 4457:
                return "o";
            case 4458:
                return "wa";
            case 4459:
                return "wae";
            case 4460:
                return "oe";
            case 4461:
                return "yo";
            case 4462:
                return "u";
            case 4463:
                return "wo";
            case 4464:
                return "we";
            case 4465:
                return "wi";
            case 4466:
                return "yu";
            case 4467:
                return "eu";
            case 4468:
                return "ui";
            case 4469:
                return IntegerTokenConverter.CONVERTER_KEY;
            case 4520:
                return "k";
            case 4521:
                return "k";
            case 4523:
                return "n";
            case 4526:
                return "t";
            case 4527:
                return "l";
            case 4535:
                return "m";
            case 4536:
                return "p";
            case 4538:
                return "t";
            case 4539:
                return "t";
            case 4540:
                return "ng";
            case 4541:
                return "t";
            case 4542:
                return "t";
            case 4543:
                return "k";
            case 4544:
                return "t";
            case 4545:
                return "p";
            case 4546:
                return "t";
            default:
                return String.valueOf(jamo2);
        }
    }

    public static Optional<String> transliterateSpecialProvisions(char previousEnding, char nextInitial) {
        if (!inRange(previousEnding, JAMO_BLOCK_START, JAMO_BLOCK_END)) {
            return Optional.empty();
        }
        if (!inRange(nextInitial, JAMO_BLOCK_START, JAMO_BLOCK_END)) {
            return Optional.empty();
        }
        if (previousEnding == 4546) {
            switch (nextInitial) {
                case 4352:
                    return Optional.m816of("k");
                case 4353:
                case 4356:
                case 4360:
                case 4362:
                case 4365:
                case 4366:
                case 4367:
                case 4368:
                case 4369:
                default:
                    return Optional.empty();
                case 4354:
                    return Optional.m816of("nn");
                case 4355:
                    return Optional.m816of("t");
                case 4357:
                    return Optional.m816of("nn");
                case 4358:
                    return Optional.m816of("nm");
                case 4359:
                    return Optional.m816of("p");
                case 4361:
                    return Optional.m816of("hs");
                case 4363:
                    return Optional.m816of("h");
                case 4364:
                    return Optional.m816of("ch");
                case 4370:
                    return Optional.m816of("t");
            }
        }
        switch (nextInitial) {
            case 4352:
                switch (previousEnding) {
                    case 4523:
                        return Optional.m816of("n-g");
                    default:
                        return Optional.empty();
                }
            case 4354:
                switch (previousEnding) {
                    case 4520:
                        return Optional.m816of("ngn");
                    case 4526:
                    case 4538:
                    case 4541:
                    case 4542:
                    case 4544:
                        return Optional.m816of("nn");
                    case 4527:
                        return Optional.m816of("ll");
                    case 4536:
                        return Optional.m816of("mn");
                    default:
                        return Optional.empty();
                }
            case 4357:
                switch (previousEnding) {
                    case 4520:
                    case 4523:
                    case 4527:
                        return Optional.m816of("ll");
                    case 4526:
                    case 4538:
                    case 4541:
                    case 4542:
                    case 4544:
                        return Optional.m816of("nn");
                    case 4535:
                    case 4536:
                        return Optional.m816of("mn");
                    case 4540:
                        return Optional.m816of("ngn");
                    default:
                        return Optional.empty();
                }
            case 4358:
                switch (previousEnding) {
                    case 4520:
                        return Optional.m816of("ngm");
                    case 4526:
                    case 4538:
                    case 4541:
                    case 4542:
                    case 4544:
                        return Optional.m816of("nm");
                    case 4536:
                        return Optional.m816of("mm");
                    default:
                        return Optional.empty();
                }
            case 4363:
                switch (previousEnding) {
                    case 4520:
                        return Optional.m816of("g");
                    case 4526:
                        return Optional.m816of(DateTokenConverter.CONVERTER_KEY);
                    case 4527:
                        return Optional.m816of("r");
                    case 4536:
                        return Optional.m816of("b");
                    case 4538:
                        return Optional.m816of("s");
                    case 4540:
                        return Optional.m816of("ng-");
                    case 4541:
                        return Optional.m816of("j");
                    case 4542:
                        return Optional.m816of("ch");
                    default:
                        return Optional.empty();
                }
            case 4367:
                switch (previousEnding) {
                    case 4520:
                        return Optional.m816of("k-k");
                    default:
                        return Optional.empty();
                }
            case 4368:
                switch (previousEnding) {
                    case 4526:
                    case 4538:
                    case 4541:
                    case 4542:
                    case 4544:
                        return Optional.m816of("t-t");
                    default:
                        return Optional.empty();
                }
            case 4369:
                switch (previousEnding) {
                    case 4536:
                        return Optional.m816of("p-p");
                    default:
                        return Optional.empty();
                }
            default:
                return Optional.empty();
        }
    }

    public static char[] decompose(char syllable) {
        String normalized = Normalizer.normalize(String.valueOf(syllable), Normalizer.Form.NFD);
        return normalized.toCharArray();
    }

    /* JADX WARN: Generic types in debug info not equals: j$.util.Optional != java.util.Optional<java.lang.String> */
    @Override // id.icapps.savera.util.language.Transliterator
    public String transliterate(String txt) {
        if (txt == null || txt.isEmpty()) {
            return txt;
        }
        StringBuilder builder = new StringBuilder();
        boolean nextInitialJamoConsumed = false;
        char[] syllables = txt.toCharArray();
        for (int i = 0; i < syllables.length; i++) {
            char thisSyllable = syllables[i];
            if (!inRange(thisSyllable, JAMO_BLOCK_START, JAMO_BLOCK_END) && !inRange(thisSyllable, SYLLABLES_BLOCK_START, SYLLABLES_BLOCK_END) && !inRange(thisSyllable, COMPAT_JAMO_BLOCK_START, COMPAT_JAMO_BLOCK_END)) {
                builder.append(thisSyllable);
            } else {
                char[] theseJamo = decompose(thisSyllable);
                for (int j = 0; j < theseJamo.length; j++) {
                    char thisJamo = theseJamo[j];
                    if (j == 0 && nextInitialJamoConsumed) {
                        nextInitialJamoConsumed = false;
                    } else if (j == theseJamo.length - 1 && i < syllables.length - 1) {
                        char nextSyllable = syllables[i + 1];
                        char nextJamo = decompose(nextSyllable)[0];
                        Optional<String> transliterateSpecialProvisions = transliterateSpecialProvisions(thisJamo, nextJamo);
                        if (transliterateSpecialProvisions.isPresent()) {
                            builder.append(transliterateSpecialProvisions.get());
                            nextInitialJamoConsumed = true;
                        } else {
                            builder.append(transliterateSingleJamo(thisJamo));
                        }
                    } else {
                        builder.append(transliterateSingleJamo(thisJamo));
                    }
                }
            }
        }
        return builder.toString();
    }
}

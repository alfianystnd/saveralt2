package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.Token;
import id.icapps.savera.devices.huawei.HuaweiConstants;
import id.icapps.savera.devices.pebble.PebbleIconID;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class Tokenizer {
    final String pattern;
    final int patternLength;
    TokenizerState state = TokenizerState.LITERAL_STATE;
    int pointer = 0;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public enum TokenizerState {
        LITERAL_STATE,
        START_STATE,
        DEFAULT_VAL_STATE
    }

    public Tokenizer(String str) {
        this.pattern = str;
        this.patternLength = str.length();
    }

    private void addLiteralToken(List<Token> list, StringBuilder sb) {
        if (sb.length() == 0) {
            return;
        }
        list.add(new Token(Token.Type.LITERAL, sb.toString()));
    }

    private void handleDefaultValueState(char c, List<Token> list, StringBuilder sb) {
        TokenizerState tokenizerState;
        Token token;
        switch (c) {
            case '$':
                sb.append(CoreConstants.COLON_CHAR);
                addLiteralToken(list, sb);
                sb.setLength(0);
                tokenizerState = TokenizerState.START_STATE;
                break;
            case '-':
                token = Token.DEFAULT_SEP_TOKEN;
                list.add(token);
                tokenizerState = TokenizerState.LITERAL_STATE;
                break;
            case '{':
                sb.append(CoreConstants.COLON_CHAR);
                addLiteralToken(list, sb);
                sb.setLength(0);
                token = Token.CURLY_LEFT_TOKEN;
                list.add(token);
                tokenizerState = TokenizerState.LITERAL_STATE;
                break;
            default:
                sb.append(CoreConstants.COLON_CHAR).append(c);
                tokenizerState = TokenizerState.LITERAL_STATE;
                break;
        }
        this.state = tokenizerState;
    }

    private void handleLiteralState(char c, List<Token> list, StringBuilder sb) {
        TokenizerState tokenizerState;
        Token token;
        switch (c) {
            case '$':
                addLiteralToken(list, sb);
                sb.setLength(0);
                tokenizerState = TokenizerState.START_STATE;
                this.state = tokenizerState;
                return;
            case PebbleIconID.NOTIFICATION_BLACKBERRY_MESSENGER /* 58 */:
                addLiteralToken(list, sb);
                sb.setLength(0);
                tokenizerState = TokenizerState.DEFAULT_VAL_STATE;
                this.state = tokenizerState;
                return;
            case '{':
                addLiteralToken(list, sb);
                token = Token.CURLY_LEFT_TOKEN;
                break;
            case HuaweiConstants.CryptoTags.initVector /* 125 */:
                addLiteralToken(list, sb);
                token = Token.CURLY_RIGHT_TOKEN;
                break;
            default:
                sb.append(c);
                return;
        }
        list.add(token);
        sb.setLength(0);
    }

    private void handleStartState(char c, List<Token> list, StringBuilder sb) {
        if (c == '{') {
            list.add(Token.START_TOKEN);
        } else {
            sb.append('$').append(c);
        }
        this.state = TokenizerState.LITERAL_STATE;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public List<Token> tokenize() throws ScanException {
        char c;
        ArrayList arrayList = new ArrayList();
        StringBuilder sb = new StringBuilder();
        while (this.pointer < this.patternLength) {
            char charAt = this.pattern.charAt(this.pointer);
            this.pointer++;
            switch (this.state) {
                case LITERAL_STATE:
                    handleLiteralState(charAt, arrayList, sb);
                    break;
                case START_STATE:
                    handleStartState(charAt, arrayList, sb);
                    break;
                case DEFAULT_VAL_STATE:
                    handleDefaultValueState(charAt, arrayList, sb);
                    break;
            }
        }
        switch (this.state) {
            case LITERAL_STATE:
                addLiteralToken(arrayList, sb);
                break;
            case START_STATE:
                c = '$';
                sb.append(c);
                addLiteralToken(arrayList, sb);
                break;
            case DEFAULT_VAL_STATE:
                c = CoreConstants.COLON_CHAR;
                sb.append(c);
                addLiteralToken(arrayList, sb);
                break;
        }
        return arrayList;
    }
}

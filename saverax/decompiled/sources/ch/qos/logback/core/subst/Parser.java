package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.subst.Node;
import ch.qos.logback.core.subst.Token;
import java.util.List;

/* loaded from: classes.dex */
public class Parser {
    int pointer = 0;
    final List<Token> tokenList;

    public Parser(List<Token> list) {
        this.tokenList = list;
    }

    /* renamed from: C */
    private Node m303C() throws ScanException {
        Node m304E = m304E();
        if (isDefaultToken(peekAtCurentToken())) {
            advanceTokenPointer();
            m304E.append(makeNewLiteralNode(CoreConstants.DEFAULT_VALUE_SEPARATOR));
            m304E.append(m304E());
        }
        return m304E;
    }

    /* renamed from: E */
    private Node m304E() throws ScanException {
        Node m305T = m305T();
        if (m305T == null) {
            return null;
        }
        Node Eopt = Eopt();
        if (Eopt != null) {
            m305T.append(Eopt);
        }
        return m305T;
    }

    private Node Eopt() throws ScanException {
        if (peekAtCurentToken() == null) {
            return null;
        }
        return m304E();
    }

    /* renamed from: T */
    private Node m305T() throws ScanException {
        Token peekAtCurentToken = peekAtCurentToken();
        switch (peekAtCurentToken.type) {
            case LITERAL:
                advanceTokenPointer();
                return makeNewLiteralNode(peekAtCurentToken.payload);
            case CURLY_LEFT:
                advanceTokenPointer();
                Node m303C = m303C();
                expectCurlyRight(peekAtCurentToken());
                advanceTokenPointer();
                Node makeNewLiteralNode = makeNewLiteralNode(CoreConstants.LEFT_ACCOLADE);
                makeNewLiteralNode.append(m303C);
                makeNewLiteralNode.append(makeNewLiteralNode(CoreConstants.RIGHT_ACCOLADE));
                return makeNewLiteralNode;
            case START:
                advanceTokenPointer();
                Node m306V = m306V();
                expectCurlyRight(peekAtCurentToken());
                advanceTokenPointer();
                return m306V;
            default:
                return null;
        }
    }

    /* renamed from: V */
    private Node m306V() throws ScanException {
        Node node = new Node(Node.Type.VARIABLE, m304E());
        if (isDefaultToken(peekAtCurentToken())) {
            advanceTokenPointer();
            node.defaultPart = m304E();
        }
        return node;
    }

    private boolean isDefaultToken(Token token) {
        return token != null && token.type == Token.Type.DEFAULT;
    }

    private Node makeNewLiteralNode(String str) {
        return new Node(Node.Type.LITERAL, str);
    }

    void advanceTokenPointer() {
        this.pointer++;
    }

    void expectCurlyRight(Token token) throws ScanException {
        expectNotNull(token, "}");
        if (token.type != Token.Type.CURLY_RIGHT) {
            throw new ScanException("Expecting }");
        }
    }

    void expectNotNull(Token token, String str) {
        if (token == null) {
            throw new IllegalArgumentException("All tokens consumed but was expecting \"" + str + "\"");
        }
    }

    public Node parse() throws ScanException {
        if (this.tokenList == null || this.tokenList.isEmpty()) {
            return null;
        }
        return m304E();
    }

    Token peekAtCurentToken() {
        if (this.pointer < this.tokenList.size()) {
            return this.tokenList.get(this.pointer);
        }
        return null;
    }
}

package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;

/* loaded from: classes.dex */
public class Node {
    Object defaultPart;
    Node next;
    Object payload;
    Type type;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public enum Type {
        LITERAL,
        VARIABLE
    }

    public Node(Type type, Object obj) {
        this.type = type;
        this.payload = obj;
    }

    public Node(Type type, Object obj, Object obj2) {
        this.type = type;
        this.payload = obj;
        this.defaultPart = obj2;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void append(Node node) {
        if (node == null) {
            return;
        }
        Node node2 = this;
        while (node2.next != null) {
            node2 = node2.next;
        }
        node2.next = node;
    }

    public void dump() {
        System.out.print(toString());
        System.out.print(" -> ");
        if (this.next != null) {
            this.next.dump();
        } else {
            System.out.print(" null");
        }
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Node node = (Node) obj;
        if (this.type != node.type) {
            return false;
        }
        if (this.payload == null ? node.payload != null : !this.payload.equals(node.payload)) {
            return false;
        }
        if (this.defaultPart == null ? node.defaultPart == null : this.defaultPart.equals(node.defaultPart)) {
            return this.next == null ? node.next == null : this.next.equals(node.next);
        }
        return false;
    }

    public int hashCode() {
        return ((((((this.type != null ? this.type.hashCode() : 0) * 31) + (this.payload != null ? this.payload.hashCode() : 0)) * 31) + (this.defaultPart != null ? this.defaultPart.hashCode() : 0)) * 31) + (this.next != null ? this.next.hashCode() : 0);
    }

    void recursive(Node node, StringBuilder sb) {
        while (node != null) {
            sb.append(node.toString()).append(" --> ");
            node = node.next;
        }
        sb.append("null ");
    }

    public void setNext(Node node) {
        this.next = node;
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:2:0x000e. Please report as an issue. */
    public String toString() {
        StringBuilder append;
        switch (this.type) {
            case LITERAL:
                append = new StringBuilder().append("Node{type=").append(this.type).append(", payload='").append(this.payload).append("'}");
                return append.toString();
            case VARIABLE:
                StringBuilder sb = new StringBuilder();
                StringBuilder sb2 = new StringBuilder();
                if (this.defaultPart != null) {
                    recursive((Node) this.defaultPart, sb2);
                }
                recursive((Node) this.payload, sb);
                String str = "Node{type=" + this.type + ", payload='" + sb.toString() + "'";
                if (this.defaultPart != null) {
                    str = str + ", defaultPart=" + sb2.toString();
                }
                append = new StringBuilder().append(str).append(CoreConstants.CURLY_RIGHT);
                return append.toString();
            default:
                return null;
        }
    }
}

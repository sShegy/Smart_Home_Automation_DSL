package parser.ast;

public class Literal extends Expression {
    private final Object value;
    public Literal(Object value) { this.value = value; }
    public Object getValue() { return value; }
    @Override public <T> T accept(ASTVisitor<T> visitor) { return visitor.visit(this); }
}

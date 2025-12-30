package parser.ast;

public class SetCommand extends Statement {
    private final String device;
    private final String property;
    private final Expression value;

    public SetCommand(String device, String property, Expression value) {
        this.device = device;
        this.property = property;
        this.value = value;
    }
    public String getDevice() { return device; }
    public String getProperty() { return property; }
    public Expression getValue() { return value; }
    @Override public <T> T accept(ASTVisitor<T> visitor) { return visitor.visit(this); }
}

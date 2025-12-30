package parser.ast;

public class DeviceProperty extends Expression {
    private final String device;
    private final String property;

    public DeviceProperty(String device, String property) {
        this.device = device;
        this.property = property;
    }
    public String getDevice() { return device; }
    public String getProperty() { return property; }
    @Override public <T> T accept(ASTVisitor<T> visitor) { return visitor.visit(this); }
}

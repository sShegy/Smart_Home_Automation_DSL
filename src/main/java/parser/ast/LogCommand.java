package parser.ast;

public class LogCommand extends Statement {
    private final String message;
    public LogCommand(String message) { this.message = message; }
    public String getMessage() { return message; }
    @Override public <T> T accept(ASTVisitor<T> visitor) { return visitor.visit(this); }
}

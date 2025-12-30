package parser.ast;
import lexer.TokenType;

public class WaitCommand extends Statement {
    private final Expression value;
    private final TokenType unit; // SEC ili MIN

    public WaitCommand(Expression value, TokenType unit) {
        this.value = value;
        this.unit = unit;
    }
    public Expression getValue() { return value; }
    public TokenType getUnit() { return unit; }
    @Override public <T> T accept(ASTVisitor<T> visitor) { return visitor.visit(this); }
}

package parser.ast;

public class RandomExpression extends Expression {
    private final Expression min;
    private final Expression max;

    public RandomExpression(Expression min, Expression max) {
        this.min = min;
        this.max = max;
    }
    public Expression getMin() { return min; }
    public Expression getMax() { return max; }
    @Override public <T> T accept(ASTVisitor<T> visitor) { return visitor.visit(this); }
}

package parser.ast;

public class IfStatement extends Statement {
    private final Expression condition;
    private final Block thenBlock;
    private final Block elseBlock;

    public IfStatement(Expression condition, Block thenBlock, Block elseBlock) {
        this.condition = condition;
        this.thenBlock = thenBlock;
        this.elseBlock = elseBlock;
    }
    public Expression getCondition() { return condition; }
    public Block getThenBlock() { return thenBlock; }
    public Block getElseBlock() { return elseBlock; }
    @Override public <T> T accept(ASTVisitor<T> visitor) { return visitor.visit(this); }
}

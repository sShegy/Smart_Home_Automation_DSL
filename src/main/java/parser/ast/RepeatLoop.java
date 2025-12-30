package parser.ast;

public class RepeatLoop extends Statement {
    private final Expression count;
    private final Block block;

    public RepeatLoop(Expression count, Block block) {
        this.count = count;
        this.block = block;
    }
    public Expression getCount() { return count; }
    public Block getBlock() { return block; }
    @Override public <T> T accept(ASTVisitor<T> visitor) { return visitor.visit(this); }
}
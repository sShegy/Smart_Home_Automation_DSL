package parser.ast;

public class Scenario extends ASTNode {
    private final String name;
    private final Expression trigger; // Može biti null (MANUAL)
    private final Block block;

    public Scenario(String name, Expression trigger, Block block) {
        this.name = name;
        this.trigger = trigger;
        this.block = block;
    }
    public String getName() { return name; }
    public Expression getTrigger() { return trigger; }
    public Block getBlock() { return block; }
    @Override public <T> T accept(ASTVisitor<T> visitor) { return visitor.visit(this); }
}

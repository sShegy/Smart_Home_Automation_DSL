package parser.ast;
import java.util.List;

public class Block extends ASTNode {
    private final List<Statement> statements;
    public Block(List<Statement> statements) { this.statements = statements; }
    public List<Statement> getStatements() { return statements; }
    @Override public <T> T accept(ASTVisitor<T> visitor) { return visitor.visit(this); }
}

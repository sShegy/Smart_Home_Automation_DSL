package parser.ast;
import java.util.List;

public class Program extends ASTNode {
    private final List<Scenario> scenarios;
    public Program(List<Scenario> scenarios) { this.scenarios = scenarios; }
    public List<Scenario> getScenarios() { return scenarios; }
    @Override public <T> T accept(ASTVisitor<T> visitor) { return visitor.visit(this); }
}

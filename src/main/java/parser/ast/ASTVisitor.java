package parser.ast;

public interface ASTVisitor<T> {
    T visit(Program program);
    T visit(Scenario scenario);
    T visit(Block block);
    
    // Statements
    T visit(SetCommand setCmd);
    T visit(WaitCommand waitCmd);
    T visit(LogCommand logCmd);
    T visit(IfStatement ifStmt);
    T visit(RepeatLoop repeatLoop);
    
    // Expressions
    T visit(BinaryExpression binExpr);
    T visit(Literal literal);
    T visit(DeviceProperty deviceProp);
    T visit(RandomExpression randomExpr);
}

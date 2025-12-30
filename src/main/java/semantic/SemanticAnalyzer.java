package semantic;

import parser.ast.*;

import lexer.TokenType;

public class SemanticAnalyzer implements ASTVisitor<Object> { 
    // Promenio sam povratni tip u Object da bih mogao da vraćam tip podatka (npr. "NUMBER", "BOOLEAN")

    @Override
    public Object visit(Program program) {
        System.out.println("Semantička analiza: Provera tipova...");
        for (Scenario s : program.getScenarios()) {
            s.accept(this);
        }
        return null;
    }

    @Override
    public Object visit(Scenario scenario) {
        if (scenario.getTrigger() != null) {
            Object triggerType = scenario.getTrigger().accept(this);
            // Trigger mora biti logički izraz (BOOLEAN)
            // Ovde je teško znati tačan tip bez izvršavanja, ali možemo proveriti strukturu
        }
        scenario.getBlock().accept(this);
        return null;
    }

    @Override
    public Object visit(Block block) {
        for (Statement stmt : block.getStatements()) {
            stmt.accept(this);
        }
        return null;
    }

    @Override
    public Object visit(SetCommand cmd) {
        cmd.getValue().accept(this);
        return null;
    }

    @Override
    public Object visit(WaitCommand cmd) {
        Object type = cmd.getValue().accept(this);
        // Ako je literal, možemo proveriti da li je broj
        if (type != null && type.equals("STRING")) {
            throw new RuntimeException("Semantička greška: WAIT komanda očekuje broj, a dobijen je STRING.");
        }
        return null;
    }

    @Override
    public Object visit(LogCommand cmd) {
        return null;
    }

    @Override
    public Object visit(IfStatement stmt) {
        stmt.getCondition().accept(this);
        stmt.getThenBlock().accept(this);
        if (stmt.getElseBlock() != null) {
            stmt.getElseBlock().accept(this);
        }
        return null;
    }

    @Override
    public Object visit(RepeatLoop loop) {
        Object type = loop.getCount().accept(this);
        if (type != null && type.equals("STRING")) {
             throw new RuntimeException("Semantička greška: REPEAT petlja očekuje broj ponavljanja.");
        }
        loop.getBlock().accept(this);
        return null;
    }

    @Override
    public Object visit(BinaryExpression expr) {
        Object left = expr.getLeft().accept(this);
        Object right = expr.getRight().accept(this);
        
        // Jednostavna provera: ne možemo porediti broj i string operatorima >, <
        if ((expr.getOperator() == TokenType.GREATER || expr.getOperator() == TokenType.LESS) 
            && (left != null && right != null && !left.equals(right))) {
             // Ovo je samo heuristika jer ne znamo tipove promenljivih pre runtime-a
             // Ali ako su literali, uhvatićemo grešku
             if (left.equals("STRING") && right.equals("NUMBER")) {
                 throw new RuntimeException("Semantička greška: Ne mogu se porediti STRING i NUMBER.");
             }
        }
        return "BOOLEAN"; // Binarni izrazi u ovom jeziku uglavnom vraćaju boolean
    }

    @Override
    public Object visit(Literal literal) {
        if (literal.getValue() instanceof String) return "STRING";
        if (literal.getValue() instanceof Double) return "NUMBER";
        return "UNKNOWN";
    }

    @Override public Object visit(DeviceProperty prop) { return "UNKNOWN"; } // Ne znamo tip dok ne pokrenemo
    @Override public Object visit(RandomExpression expr) { return "NUMBER"; }
}

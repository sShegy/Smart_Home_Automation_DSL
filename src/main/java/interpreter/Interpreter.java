package interpreter;

import parser.ast.*;
import lexer.TokenType;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class Interpreter implements ASTVisitor<Object> {

    // Memorija pametne kuće (Device.Property -> Value)
    private final Map<String, Object> memory = new HashMap<>();
    private final Random random = new Random();

    public Interpreter() {
        // Inicijalno stanje (Simulacija senzora)
        memory.put("WindowSensor.State", "OPEN");
        memory.put("Time.Value", "07:00");
        memory.put("TempSensor.Value", 25.0);
    }

    @Override
    public Object visit(Program program) {
        for (Scenario s : program.getScenarios()) {
            s.accept(this);
        }
        return null;
    }

    @Override
    public Object visit(Scenario scenario) {
        System.out.println("\n>>> Pokrećem scenario: " + scenario.getName());
        
        boolean shouldRun = false;
        if (scenario.getTrigger() == null) {
            System.out.println("    Tip: MANUAL (Izvršavam odmah)");
            shouldRun = true;
        } else {
            Object result = scenario.getTrigger().accept(this);
            if (result instanceof Boolean && (Boolean) result) {
                System.out.println("    Tip: WHEN (Uslov ispunjen)");
                shouldRun = true;
            } else {
                System.out.println("    Tip: WHEN (Uslov NIJE ispunjen, preskačem)");
            }
        }

        if (shouldRun) {
            scenario.getBlock().accept(this);
        }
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
        String key = cmd.getDevice() + "." + cmd.getProperty();
        Object val = cmd.getValue().accept(this);
        memory.put(key, val);
        System.out.println("[HARDWARE] SET " + key + " = " + val);
        return null;
    }

    @Override
    public Object visit(WaitCommand cmd) {
        Object valObj = cmd.getValue().accept(this);
        if (valObj instanceof Double) {
            double val = (Double) valObj;
            long millis = 0;
            if (cmd.getUnit() == TokenType.SEC) millis = (long) (val * 1000);
            if (cmd.getUnit() == TokenType.MIN) millis = (long) (val * 60000);
            
            System.out.println("[WAIT] Čekam " + val + " " + cmd.getUnit());
            try {
                Thread.sleep(millis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return null;
    }

    @Override
    public Object visit(LogCommand cmd) {
        System.out.println("[LOG] " + cmd.getMessage());
        return null;
    }

    @Override
    public Object visit(IfStatement stmt) {
        Object cond = stmt.getCondition().accept(this);
        if (cond instanceof Boolean && (Boolean) cond) {
            stmt.getThenBlock().accept(this);
        } else if (stmt.getElseBlock() != null) {
            stmt.getElseBlock().accept(this);
        }
        return null;
    }

    @Override
    public Object visit(RepeatLoop loop) {
        Object countObj = loop.getCount().accept(this);
        if (countObj instanceof Double) {
            int count = ((Double) countObj).intValue();
            for (int i = 0; i < count; i++) {
                loop.getBlock().accept(this);
            }
        }
        return null;
    }

    @Override
    public Object visit(BinaryExpression expr) {
        Object left = expr.getLeft().accept(this);
        Object right = expr.getRight().accept(this);

        if (left == null || right == null) {
            System.err.println("Greška: Vrednost je null (možda nepostojeći uređaj?)");
            return false;
        }

        if (left instanceof Double && right instanceof Double) {
            double l = (Double) left;
            double r = (Double) right;
            switch (expr.getOperator()) {
                case GREATER: return l > r;
                case LESS: return l < r;
                case GREATER_EQ: return l >= r;
                case LESS_EQ: return l <= r;
                case EQUALS: return l == r;
                case NOT_EQUALS: return l != r;
                default: break;
            }
        }

        if (left instanceof String && right instanceof String) {
            String l = (String) left;
            String r = (String) right;
            int compare = l.compareTo(r); // Vraća <0, 0, ili >0
            switch (expr.getOperator()) {
                case GREATER: return compare > 0;
                case LESS: return compare < 0;
                case GREATER_EQ: return compare >= 0;
                case LESS_EQ: return compare <= 0;
                case EQUALS: return l.equals(r);
                case NOT_EQUALS: return !l.equals(r);
                default: break;
            }
        }

        if (expr.getOperator() == TokenType.EQUALS) return left.equals(right);
        if (expr.getOperator() == TokenType.NOT_EQUALS) return !left.equals(right);

        if (left instanceof Boolean && right instanceof Boolean) {
            boolean l = (Boolean) left;
            boolean r = (Boolean) right;
            if (expr.getOperator() == TokenType.AND) return l && r;
            if (expr.getOperator() == TokenType.OR) return l || r;
        }

        return null;
    }

    @Override
    public Object visit(Literal literal) {
        return literal.getValue();
    }

    @Override
    public Object visit(DeviceProperty prop) {
        String key = prop.getDevice() + "." + prop.getProperty();
        return memory.getOrDefault(key, 0.0); // Vraća 0.0 ako ne postoji
    }

    @Override
    public Object visit(RandomExpression expr) {
        double min = (Double) expr.getMin().accept(this);
        double max = (Double) expr.getMax().accept(this);
        return min + (max - min) * random.nextDouble();
    }
}

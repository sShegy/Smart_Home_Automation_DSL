package semantic;

import parser.ast.*;
import lexer.TokenType;
import java.util.HashMap;
import java.util.Map;

public class SemanticAnalyzer implements ASTVisitor<Object> {

    private static final Map<String, String> DEVICE_TYPES = new HashMap<>();
    private static final Map<String, String> DEVICE_DATA_TYPES = new HashMap<>();

    static {
        // Aktuatori (Uređaji kojima upravljamo - dozvoljen SET)
        defineDevice("Heater", "ACTUATOR", "STATE");
        defineDevice("Blinds", "ACTUATOR", "NUMBER");
        defineDevice("CoffeeMachine", "ACTUATOR", "STATE");
        defineDevice("Speaker", "ACTUATOR", "STATE"); // Može imati i Volume (NUMBER), ali uprostićemo
        defineDevice("LivingRoomLight", "ACTUATOR", "STATE");
        defineDevice("MainLight", "ACTUATOR", "STATE");
        defineDevice("LedStrip", "ACTUATOR", "STATE");
        defineDevice("DoorLock", "ACTUATOR", "STATE");
        defineDevice("Ventilation", "ACTUATOR", "STATE");
        defineDevice("Alarm", "ACTUATOR", "STATE");
        defineDevice("AllLights", "ACTUATOR", "NUMBER");

        // Senzori (Samo čitanje - zabranjen SET)
        defineDevice("WindowSensor", "SENSOR", "STATE");
        defineDevice("TempSensor", "SENSOR", "NUMBER");
        defineDevice("SmokeSensor", "SENSOR", "STATE");

        // Sistemske promenljive
        defineDevice("Time", "SYSTEM", "STRING");
    }

    private static void defineDevice(String name, String type, String dataType) {
        DEVICE_TYPES.put(name, type);
        DEVICE_DATA_TYPES.put(name, dataType);
    }

    @Override
    public Object visit(Program program) {
        System.out.println("Semantička analiza: Provera okruženja i tipova...");
        for (Scenario s : program.getScenarios()) {
            s.accept(this);
        }
        return null;
    }

    @Override
    public Object visit(Scenario scenario) {
        if (scenario.getTrigger() != null) {
            scenario.getTrigger().accept(this);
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
        if (!DEVICE_TYPES.containsKey(cmd.getDevice())) {
            throw new RuntimeException("Semantička greška: Uređaj '" + cmd.getDevice() + "' nije definisan u sistemu.");
        }

        String type = DEVICE_TYPES.get(cmd.getDevice());
        if ("SENSOR".equals(type) || "SYSTEM".equals(type)) {
            throw new RuntimeException("Semantička greška: Zabranjena izmena vrednosti za '" + cmd.getDevice() + "' (Read-Only).");
        }

        cmd.getValue().accept(this);
        return null;
    }

    @Override
    public Object visit(WaitCommand cmd) {
        Object type = cmd.getValue().accept(this);
        if ("STRING".equals(type)) {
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
        if ("STRING".equals(type)) {
            throw new RuntimeException("Semantička greška: REPEAT petlja očekuje broj ponavljanja.");
        }
        loop.getBlock().accept(this);
        return null;
    }

    @Override
    public Object visit(BinaryExpression expr) {
        Object left = expr.getLeft().accept(this);
        Object right = expr.getRight().accept(this);

        if ((expr.getOperator() == TokenType.GREATER || expr.getOperator() == TokenType.LESS)
                && (left != null && right != null)) {
            if ("STRING".equals(left) && "NUMBER".equals(right)) {
                throw new RuntimeException("Semantička greška: Ne mogu se porediti STRING i NUMBER.");
            }
        }
        return "BOOLEAN";
    }

    @Override
    public Object visit(Literal literal) {
        if (literal.getValue() instanceof String) return "STRING";
        if (literal.getValue() instanceof Double) return "NUMBER";
        return "UNKNOWN";
    }

    @Override
    public Object visit(DeviceProperty prop) {
        if (!DEVICE_TYPES.containsKey(prop.getDevice())) {
            throw new RuntimeException("Semantička greška: Nepoznat uređaj '" + prop.getDevice() + "'.");
        }
        return DEVICE_DATA_TYPES.get(prop.getDevice());
    }

    @Override
    public Object visit(RandomExpression expr) {
        return "NUMBER";
    }
}
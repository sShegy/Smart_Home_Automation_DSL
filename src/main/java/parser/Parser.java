package parser;

import lexer.Token;
import lexer.TokenType;
import parser.ast.*;
import java.util.ArrayList;
import java.util.List;

public class Parser {
    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public Program parse() {
        List<Scenario> scenarios = new ArrayList<>();
        while (!isAtEnd()) {
            scenarios.add(parseScenario());
        }
        return new Program(scenarios);
    }

    private Scenario parseScenario() {
        consume(TokenType.SCENARIO, "Očekivano SCENARIO");
        String name = consume(TokenType.IDENTIFIER, "Očekivano ime scenarija").getValue();
        
        Expression trigger = null;
        if (match(TokenType.WHEN)) {
            trigger = parseExpression();
        } else {
            consume(TokenType.MANUAL, "Očekivano WHEN ili MANUAL");
        }

        Block block = parseBlock();
        consume(TokenType.END, "Očekivano END posle scenarija");
        return new Scenario(name, trigger, block);
    }

    private Block parseBlock() {
        List<Statement> statements = new ArrayList<>();
        while (!check(TokenType.END) && !check(TokenType.ELSE) && !isAtEnd()) {
            statements.add(parseStatement());
        }
        return new Block(statements);
    }

    private Statement parseStatement() {
        if (match(TokenType.SET)) return parseSet();
        if (match(TokenType.WAIT)) return parseWait();
        if (match(TokenType.LOG)) return parseLog();
        if (match(TokenType.REPEAT)) return parseRepeat();
        if (match(TokenType.IF)) return parseIf();
        throw new RuntimeException("Neočekivan token na početku naredbe: " + peek());
    }

    private SetCommand parseSet() {
        String device = consume(TokenType.IDENTIFIER, "Očekivan naziv uređaja").getValue();
        consume(TokenType.DOT, "Očekivana tačka");
        String property = consume(TokenType.IDENTIFIER, "Očekivano svojstvo").getValue();
        consume(TokenType.ASSIGN, "Očekivano =");
        Expression value = parseExpression();
        return new SetCommand(device, property, value);
    }

    private WaitCommand parseWait() {
        Expression value = parseExpression();
        Token unit = advance();
        if (unit.getType() != TokenType.SEC && unit.getType() != TokenType.MIN) {
            throw new RuntimeException("Očekivano SEC ili MIN");
        }
        return new WaitCommand(value, unit.getType());
    }

    private LogCommand parseLog() {
        String msg = consume(TokenType.STRING, "Očekivan string za LOG").getValue();
        return new LogCommand(msg);
    }

    private RepeatLoop parseRepeat() {
        Expression count = parseExpression();
        consume(TokenType.TIMES, "Očekivano TIMES");
        Block block = parseBlock();
        consume(TokenType.END, "Očekivano END za REPEAT");
        return new RepeatLoop(count, block);
    }

    private IfStatement parseIf() {
        Expression condition = parseExpression();
        consume(TokenType.THEN, "Očekivano THEN");
        Block thenBlock = parseBlock();
        Block elseBlock = null;
        if (match(TokenType.ELSE)) {
            elseBlock = parseBlock();
        }
        consume(TokenType.END, "Očekivano END za IF");
        return new IfStatement(condition, thenBlock, elseBlock);
    }

    // Parsiranje izraza (Expression Parsing)
    private Expression parseExpression() {
        return parseLogicalOr();
    }

    private Expression parseLogicalOr() {
        Expression left = parseLogicalAnd();
        while (match(TokenType.OR)) {
            TokenType op = previous().getType();
            Expression right = parseLogicalAnd();
            left = new BinaryExpression(left, op, right);
        }
        return left;
    }

    private Expression parseLogicalAnd() {
        Expression left = parseEquality();
        while (match(TokenType.AND)) {
            TokenType op = previous().getType();
            Expression right = parseEquality();
            left = new BinaryExpression(left, op, right);
        }
        return left;
    }

    private Expression parseEquality() {
        Expression left = parseComparison();
        while (match(TokenType.EQUALS) || match(TokenType.NOT_EQUALS)) {
            TokenType op = previous().getType();
            Expression right = parseComparison();
            left = new BinaryExpression(left, op, right);
        }
        return left;
    }

    private Expression parseComparison() {
        Expression left = parsePrimary();
        while (match(TokenType.GREATER) || match(TokenType.LESS) || 
               match(TokenType.GREATER_EQ) || match(TokenType.LESS_EQ)) {
            TokenType op = previous().getType();
            Expression right = parsePrimary();
            left = new BinaryExpression(left, op, right);
        }
        return left;
    }

    private Expression parsePrimary() {
        if (match(TokenType.NUMBER)) return new Literal(Double.parseDouble(previous().getValue()));
        if (match(TokenType.STRING)) return new Literal(previous().getValue());
        if (match(TokenType.ON)) return new Literal("ON");
        if (match(TokenType.OFF)) return new Literal("OFF");
        if (match(TokenType.OPEN)) return new Literal("OPEN");
        if (match(TokenType.CLOSED)) return new Literal("CLOSED");
        if (match(TokenType.LOCKED)) return new Literal("LOCKED");
        if (match(TokenType.UNLOCKED)) return new Literal("UNLOCKED");
        if (match(TokenType.DETECTED)) return new Literal("DETECTED");
        
        if (match(TokenType.RANDOM)) {
            consume(TokenType.LPAREN, "(");
            Expression min = parseExpression();
            consume(TokenType.COMMA, ",");
            Expression max = parseExpression();
            consume(TokenType.RPAREN, ")");
            return new RandomExpression(min, max);
        }

        if (match(TokenType.IDENTIFIER)) {
            String name = previous().getValue();
            if (match(TokenType.DOT)) {
                String prop = consume(TokenType.IDENTIFIER, "Property").getValue();
                return new DeviceProperty(name, prop);
            }
            // Ako nema tačke, pretpostavljamo da je to neka globalna promenljiva (npr. Time)
            return new DeviceProperty(name, "Value");
        }

        if (match(TokenType.LPAREN)) {
            Expression expr = parseExpression();
            consume(TokenType.RPAREN, ")");
            return expr;
        }

        throw new RuntimeException("Neočekivan token: " + peek());
    }

    // Helper metode
    private boolean match(TokenType type) { if (check(type)) { advance(); return true; } return false; }
    private boolean check(TokenType type) { if (isAtEnd()) return false; return peek().getType() == type; }
    private Token advance() { if (!isAtEnd()) current++; return previous(); }
    private boolean isAtEnd() { return peek().getType() == TokenType.EOF; }
    private Token peek() { return tokens.get(current); }
    private Token previous() { return tokens.get(current - 1); }
    private Token consume(TokenType type, String msg) { if (check(type)) return advance(); throw new RuntimeException(msg); }
}

package lexer;

public enum TokenType {
    // Ključne reči
    SCENARIO, WHEN, SET, IF, THEN, ELSE, WAIT, LOG, REPEAT, TIMES, END, MANUAL, AND, OR, RANDOM,
    
    // Jedinice i Stanja
    SEC, MIN, PERCENT,
    ON, OFF, OPEN, CLOSED, LOCKED, UNLOCKED, DETECTED,

    // Tipovi vrednosti
    IDENTIFIER, NUMBER, STRING,

    // Operatori
    ASSIGN,       // =
    EQUALS,       // ==
    NOT_EQUALS,   // !=
    GREATER,      // >
    LESS,         // <
    GREATER_EQ,   // >=
    LESS_EQ,      // <=

    // Interpunkcija
    DOT, COMMA, LPAREN, RPAREN,
    
    EOF // Kraj fajla
}

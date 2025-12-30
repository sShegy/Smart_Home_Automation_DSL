package lexer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Lexer {
    private final String input;
    private final List<Token> tokens = new ArrayList<>();

    // Regex hvata: Ključne reči, Brojeve, Stringove, Operatore, Identifikatore
    private static final Pattern PATTERN = Pattern.compile(
        "\\b(SCENARIO|WHEN|SET|IF|THEN|ELSE|WAIT|LOG|REPEAT|TIMES|END|MANUAL|AND|OR|RANDOM|" +
        "SEC|MIN|PERCENT|ON|OFF|OPEN|CLOSED|LOCKED|UNLOCKED|DETECTED)\\b|" + // 1. Keywords
        "(\\d+(\\.\\d+)?)|" +              // 2. Numbers
        "\"([^\"]*)\"|" +                  // 3. Strings
        "([a-zA-Z_][a-zA-Z0-9_]*)|" +      // 4. Identifiers
        "(==|!=|>=|<=|>|<|=)|" +           // 5. Operators
        "(\\.|,|\\(|\\))"                  // 6. Punctuation
    );

    public Lexer(String input) {
        this.input = input;
    }

    public List<Token> tokenize() {
        Matcher matcher = PATTERN.matcher(input);
        while (matcher.find()) {
            if (matcher.group(1) != null) {
                tokens.add(new Token(TokenType.valueOf(matcher.group(1)), matcher.group(1)));
            } else if (matcher.group(2) != null) {
                tokens.add(new Token(TokenType.NUMBER, matcher.group(2)));
            } else if (matcher.group(4) != null) {
                tokens.add(new Token(TokenType.STRING, matcher.group(4)));
            } else if (matcher.group(5) != null) {
                tokens.add(new Token(TokenType.IDENTIFIER, matcher.group(5)));
            } else if (matcher.group(6) != null) {
                String op = matcher.group(6);
                TokenType type = switch (op) {
                    case "=" -> TokenType.ASSIGN;
                    case "==" -> TokenType.EQUALS;
                    case "!=" -> TokenType.NOT_EQUALS;
                    case ">" -> TokenType.GREATER;
                    case "<" -> TokenType.LESS;
                    case ">=" -> TokenType.GREATER_EQ;
                    case "<=" -> TokenType.LESS_EQ;
                    default -> null;
                };
                tokens.add(new Token(type, op));
            } else if (matcher.group(7) != null) {
                String p = matcher.group(7);
                TokenType type = switch (p) {
                    case "." -> TokenType.DOT;
                    case "," -> TokenType.COMMA;
                    case "(" -> TokenType.LPAREN;
                    case ")" -> TokenType.RPAREN;
                    default -> null;
                };
                tokens.add(new Token(type, p));
            }
        }
        tokens.add(new Token(TokenType.EOF, ""));
        return tokens;
    }
}

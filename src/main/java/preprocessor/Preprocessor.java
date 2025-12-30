package preprocessor;

public class Preprocessor {
    private final String sourceCode;

    public Preprocessor(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public String process() {
        StringBuilder cleanCode = new StringBuilder();
        String[] lines = sourceCode.split("\n");

        for (String line : lines) {
            boolean insideString = false;
            int commentIndex = -1;

            for (int i = 0; i < line.length() - 1; i++) {
                char c = line.charAt(i);
                if (c == '"') {
                    insideString = !insideString;
                }
                // Ako nađemo // a nismo unutar stringa, to je komentar
                if (!insideString && c == '/' && line.charAt(i + 1) == '/') {
                    commentIndex = i;
                    break;
                }
            }

            if (commentIndex != -1) {
                line = line.substring(0, commentIndex);
            }
            
            line = line.trim();
            if (!line.isEmpty()) {
                cleanCode.append(line).append("\n");
            }
        }
        return cleanCode.toString();
    }
}

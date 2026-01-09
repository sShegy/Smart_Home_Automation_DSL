package main;

import preprocessor.Preprocessor;
import lexer.Lexer;
import lexer.Token;
import parser.Parser;
import parser.ast.Program;
import semantic.SemanticAnalyzer;
import interpreter.Interpreter;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            String sourceCode;
            boolean simulationMode = false; // Podrazumevano je PRAVO vreme (Real mode)


            if (args.length > 0) {
                sourceCode = new String(Files.readAllBytes(Paths.get(args[0])));

                if (args.length > 1 && args[1].equals("--sim")) {
                    simulationMode = true;
                    System.out.println(">>> REŽIM RADA: SIMULACIJA (Bez čekanja)");
                }
            } else {
                sourceCode =
                        "SCENARIO Test\n" +
                                "  LOG \"Nema fajla, pokrecem test...\"\n" +
                                "  WAIT 2 SEC\n" +
                                "END";
                simulationMode = true;
            }

            System.out.println("--- 1. PRETPROCESIRANJE ---");
            Preprocessor preprocessor = new Preprocessor(sourceCode);
            String cleanCode = preprocessor.process();

            System.out.println("--- 2. LEKSIČKA ANALIZA ---");
            Lexer lexer = new Lexer(cleanCode);
            List<Token> tokens = lexer.tokenize();

            System.out.println("--- 3. SINTAKSNA ANALIZA ---");
            Parser parser = new Parser(tokens);
            Program program = parser.parse();

            System.out.println("--- 4. SEMANTIČKA ANALIZA ---");
            SemanticAnalyzer semantic = new SemanticAnalyzer();
            program.accept(semantic);

            System.out.println("--- 5. INTERPRETACIJA ---");
            Interpreter interpreter = new Interpreter(simulationMode);
            program.accept(interpreter);

        } catch (Exception e) {
            System.err.println("Greška: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
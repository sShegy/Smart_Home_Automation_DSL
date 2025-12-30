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
            
            // Učitavanje koda
            if (args.length > 0) {
                sourceCode = new String(Files.readAllBytes(Paths.get(args[0])));
            } else {
                // Hardkodovan primer za testiranje ako nema fajla
                sourceCode = 
                    "SCENARIO TestScenario\n" +
                    "  WHEN WindowSensor.State == OPEN\n" +
                    "  SET Heater.State = OFF\n" +
                    "  LOG \"URL: http://google.com\" // Komentar posle stringa\n" +
                    "  WAIT 2 SEC\n" +
                    "END";
            }

            System.out.println("--- 1. PRETPROCESIRANJE ---");
            Preprocessor preprocessor = new Preprocessor(sourceCode);
            String cleanCode = preprocessor.process();
            // System.out.println(cleanCode);

            System.out.println("--- 2. LEKSIČKA ANALIZA ---");
            Lexer lexer = new Lexer(cleanCode);
            List<Token> tokens = lexer.tokenize();
            // tokens.forEach(System.out::println);

            System.out.println("--- 3. SINTAKSNA ANALIZA ---");
            Parser parser = new Parser(tokens);
            Program program = parser.parse();

            System.out.println("--- 4. SEMANTIČKA ANALIZA ---");
            SemanticAnalyzer semantic = new SemanticAnalyzer();
            program.accept(semantic);

            System.out.println("--- 5. INTERPRETACIJA ---");
            Interpreter interpreter = new Interpreter();
            program.accept(interpreter);

        } catch (Exception e) {
            System.err.println("Greška: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
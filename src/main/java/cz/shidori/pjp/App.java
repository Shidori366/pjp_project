package cz.shidori.pjp;

import cz.shidori.pjp.utils.ErrorStorage;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class App {
    public static void main(String[] args) {
        ClassLoader classLoader = App.class.getClassLoader();
        try (InputStream inputStream = classLoader.getResourceAsStream("input.txt")) {
            CharStream charStream = CharStreams.fromStream(inputStream, StandardCharsets.UTF_8);
            PjpLangLexer lexer = new PjpLangLexer(charStream);
            CommonTokenStream commonTokenStream = new CommonTokenStream(lexer);
            PjpLangParser parser = new PjpLangParser(commonTokenStream);
            ParseTree parseTree = parser.program();

            TypeCheckVisitor visitor = new TypeCheckVisitor();
            visitor.visit(parseTree);
            int errorCount = ErrorStorage.getCount();
            ErrorStorage.printAndClear();

            if (errorCount > 0) {
                return;
            }

            System.out.println("CODE ------------------------------------");

            CodeGenerator codeGeneratorVisitor = new CodeGenerator(visitor.getSymbolTable(), visitor.getTypes());
            String result = codeGeneratorVisitor.visit(parseTree);

            System.out.println(result);

        } catch (IOException ignored) {

        }
    }
}
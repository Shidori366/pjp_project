package cz.shidori.pjp.utils;

import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.List;

public class ErrorStorage {
    private static final List<String> errors = new ArrayList<>();

    public static void reportError(Token token, String message) {
        errors.add(String.format("%d:%d - %s", token.getLine(), token.getCharPositionInLine(), message));
    }

    public static int getCount() {
        return errors.size();
    }

    public static void printAndClear() {
        errors.forEach(System.out::println);
        errors.clear();
    }
}

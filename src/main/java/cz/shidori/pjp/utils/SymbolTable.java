package cz.shidori.pjp.utils;

import org.antlr.v4.runtime.Token;

import java.util.HashMap;
import java.util.Map;

public class SymbolTable {
    Map<String, Type> memory = new HashMap<>();

    public void add(Token token, Type type) {
        String name = token.getText().trim();
        if (memory.containsKey(name)) {
            ErrorStorage.reportError(token, "Duplicate variable declaration");
        } else {
            memory.put(name, type);
        }
    }

    public Type get(Token token) {
        String name = token.getText().trim();

        if (memory.containsKey(name)) {
            return memory.get(name);
        }
        ErrorStorage.reportError(token, "Variable " + token.getText() + " was not declared");
        return Type.ERROR;
    }
}

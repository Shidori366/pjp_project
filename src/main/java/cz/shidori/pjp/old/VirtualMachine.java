/*
package cz.shidori.pjp.old;

import java.util.*;

public class VirtualMachine {
    List<String> code;
    Stack<Object> stack = new Stack<>();
    Map<String, Object> variables = new HashMap<>();

    public VirtualMachine(String code) {
        this.code.addAll(Arrays.stream(code.split("\n")).toList());
    }

    public void process() {
        code.forEach(instruction -> {
            String[] parts = instruction.split(" ");

            if (parts[0].equals("PUSH")) {
                if (parts[1].equals("I")) {
                    stack.add(Integer.parseInt(parts[2]));
                } else {
                    stack.add(Float.parseFloat(parts[2]));
                }
            } else if (parts[0].equals("PRINT")) {
                Object value = stack.pop();
                if (parts[1].equals("I")) {
                    System.out.println((int) value);
                } else {
                    System.out.println((float) value);
                }
            } else if (parts[0].equals("LOAD")) {
                stack.add(variables.get(parts[1]));
            } else if (parts[0].equals("SAVE")) {
                Object value = stack.pop();
                if (parts[1].equals("I")) {
                    variables.put(parts[2], value);
                } else {
                    float realValue = value instanceof Integer ? (int) value : (float) value;
                    variables.put(parts[2], realValue);
                }
            } else {
                Object right = stack.pop();
                Object left = stack.pop();

                if (left instanceof Integer && right instanceof Integer) {
                    int realLeft = (int)left;
                    int realright = (int)right;
                    int result = switch (parts[0]) {
                        case "ADD" -> realLeft + realright;
                        case "SUB" -> realLeft - realright;
                        case "MUL" -> realLeft * realright;
                        case "DIV" -> realLeft / realright;
                        case "MOD" -> realLeft % realright;
                        default -> throw new RuntimeException();
                    };
                    stack.push(result);
                } else {
                    float realLeft = (int)left;
                    float realright = (int)right;
                    float result = switch (parts[0]) {
                        case "ADD" -> realLeft + realright;
                        case "SUB" -> realLeft - realright;
                        case "MUL" -> realLeft * realright;
                        case "DIV" -> realLeft / realright;
                        default -> throw new RuntimeException();
                    };
                    stack.push(result);
                }
            }
        });
    }
}
*/
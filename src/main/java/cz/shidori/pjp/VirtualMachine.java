package cz.shidori.pjp;

import cz.shidori.pjp.utils.Type;
import org.apache.commons.text.StringEscapeUtils;

import java.util.*;

public class VirtualMachine {
    private final List<String> code = new ArrayList<>();
    private final Stack<Object> stack = new Stack<>();
    private final Map<String, Object> variables = new HashMap<>();
    private final Map<Integer, Integer> labels = new HashMap<>();

    public VirtualMachine(String instructions) {
        this.code.addAll(Arrays.stream(instructions.split("\n")).toList());
    }

    public void loadLabels() {
        int i = 0;
        for (String s : code) {
            if (s.startsWith("label")) {
                String[] parts = getInstructionParts(s);
                labels.put(Integer.parseInt(parts[1]), i);
            }

            ++i;
        }
    }

    public String[] getInstructionParts(String instruction) {
        List<String> parts = new ArrayList<>(3);
        StringBuilder stringBuilder = new StringBuilder();
        boolean insideQuotes = false;
        boolean canBeEmptyString = false;

        for (char c : instruction.toCharArray()) {
            if (c == '\"') {
                canBeEmptyString = true;
                insideQuotes = !insideQuotes;
                continue;
            }
            if (c == ' ') {
                if (insideQuotes) {
                    stringBuilder.append(c);
                    continue;
                }
                parts.add(stringBuilder.toString());
                stringBuilder.setLength(0);
                canBeEmptyString = false;
                continue;
            }

            stringBuilder.append(c);
        }
        if (!stringBuilder.isEmpty() || canBeEmptyString) {
            parts.add(stringBuilder.toString());
        }

        return parts.toArray(new String[0]);
    }

    public void process() {
        int i = 0;
        Scanner scanner = new Scanner(System.in);

        loadLabels();

        while (i < code.size()) {
            String[] parts = getInstructionParts(code.get(i));

            if (isBinaryArithmeticOperator(parts[0])) {
                handleBinaryArithmeticOperators(parts);
            } else if (parts[0].equals("uminus")) {
                if (parts[1].equals("I")) {
                    stack.push(-(int) stack.pop());
                } else {
                    stack.push(-(float) stack.pop());
                }
            } else if (parts[0].equals("concat")) {
                String val2 = stack.pop().toString();
                String val1 = stack.pop().toString();

                stack.push(val1 + val2);
            } else if (parts[0].equals("and") || parts[0].equals("or")) {
                handleLogical(parts);
            } else if (parts[0].equals("gt") || parts[0].equals("lt")) {
                handleRelational(parts);
            } else if (parts[0].equals("eq")) {
                Object val2 = stack.pop();
                Object val1 = stack.pop();

                switch (parts[1]) {
                    case "I" -> {
                        stack.push((int) val1 == (int) val2);
                    }
                    case "F" -> {
                        stack.push((float) val1 == (float) val2);
                    }
                    case "S" -> {
                        stack.push(val1.toString().equals(val2.toString()));
                    }
                }
            } else if (parts[0].equals("not")) {
                stack.push(!(boolean) stack.pop());
            } else if (parts[0].equals("itof")) {
                int val = (int) stack.pop();
                stack.push((float) val);
            } else if (parts[0].equals("load")) {
                stack.push(variables.get(parts[1]));
            } else if (parts[0].equals("save")) {
                variables.put(parts[1], stack.pop());
            } else if (parts[0].equals("print")) {
                int count = Integer.parseInt(parts[1]);
                Stack<Object> values = new Stack<>();
                for (int j = 0; j < count; j++) {
                    values.push(stack.pop());
                }
                while (!values.isEmpty()) {
                    System.out.print(values.pop());
                }
                System.out.println();
            } else if (parts[0].equals("push")) {
                String type = parts[1];
                String value = parts[2];

                switch (type) {
                    case "I" -> stack.push(Integer.parseInt(value));
                    case "F" -> stack.push(Float.parseFloat(value));
                    case "B" -> stack.push(Boolean.parseBoolean(value));
                    case "S" -> {
                        String unescaped = StringEscapeUtils.unescapeJava(value);
                        stack.push(unescaped);
                    }
                }
            } else if (parts[0].equals("pop")) {
                stack.pop();
            } else if (parts[0].equals("read")) {
                String input = scanner.nextLine();

                switch (parts[1]) {
                    case "I" -> stack.push(Integer.parseInt(input));
                    case "F" -> stack.push(Float.parseFloat(input));
                    case "B" -> stack.push(Boolean.parseBoolean(input));
                    case "S" -> stack.push(input);
                }
            } else if (parts[0].equals("jmp")) {
                int label = Integer.parseInt(parts[1]);
                i = labels.get(label);
                continue;
            } else if (parts[0].equals("fjmp")) {
                boolean val = (boolean) stack.pop();
                if (!val) {
                    int label = Integer.parseInt(parts[1]);
                    i = labels.get(label);
                    continue;
                }
            } else if (parts[0].equals("createarr")) {
                int size = (int) stack.pop();
                switch (parts[1]) {
                    case "I" -> stack.push(new int[size]);
                    case "F" -> stack.push(new float[size]);
                    case "S" -> stack.push(new String[size]);
                    case "B" -> stack.push(new boolean[size]);
                }
            } else if (parts[0].equals("arraysave")) {
                int index = (int) stack.pop();
                Object val = stack.pop();

                switch (parts[2]) {
                    case "I" -> ((int[]) variables.get(parts[1]))[index] = (int) val;
                    case "F" -> ((float[]) variables.get(parts[1]))[index] = (float) val;
                    case "S" -> ((String[]) variables.get(parts[1]))[index] = (String) val;
                    case "B" -> ((boolean[]) variables.get(parts[1]))[index] = (boolean) val;
                }
                stack.push(val);
            } else if (parts[0].equals("arrayload")) {
                int index = (int) stack.pop();

                switch (parts[2]) {
                    case "I" -> stack.push(((int[])variables.get(parts[1]))[index]);
                    case "F" -> stack.push(((float[])variables.get(parts[1]))[index]);
                    case "S" -> stack.push(((String[])variables.get(parts[1]))[index]);
                    case "B" -> stack.push(((boolean[])variables.get(parts[1]))[index]);
                }
            }

            ++i;
        }
    }

    private void handleBinaryArithmeticOperators(String[] parts) {
        Type t = Type.INT;
        if (parts.length > 1 && parts[1].equals("F")) {
            t = Type.FLOAT;
        }

        Object val2 = stack.pop();
        Object val1 = stack.pop();

        switch (parts[0]) {
            case "add" -> {
                if (t == Type.INT) {
                    stack.push((int) val1 + (int) val2);
                } else {
                    stack.push((float) val1 + (float) val2);
                }
            }
            case "sub" -> {
                if (t == Type.INT) {
                    stack.push((int) val1 - (int) val2);
                } else {
                    stack.push((float) val1 - (float) val2);
                }
            }
            case "mul" -> {
                if (t == Type.INT) {
                    stack.push((int) val1 * (int) val2);
                } else {
                    stack.push((float) val1 * (float) val2);
                }
            }
            case "div" -> {
                if (t == Type.INT) {
                    stack.push((int) val1 / (int) val2);
                } else {
                    stack.push((float) val1 / (float) val2);
                }
            }
            case "mod" -> {
                stack.push((int) val1 % (int) val2);
            }
        }
    }

    private void handleLogical(String[] parts) {
        boolean val2 = (boolean) stack.pop();
        boolean val1 = (boolean) stack.pop();

        if (parts[0].equals("and")) {
            stack.push(val1 && val2);
        } else if (parts[0].equals("or")) {
            stack.push(val1 || val2);
        }
    }

    private void handleRelational(String[] parts) {
        Object val2 = stack.pop();
        Object val1 = stack.pop();

        if (parts[0].equals("gt")) {
            if (parts[1].equals("I")) {
                stack.push((int) val1 > (int) val2);
            } else {
                stack.push((float) val1 > (float) val2);
            }
        } else {
            if (parts[1].equals("I")) {
                stack.push((int) val1 < (int) val2);
            } else {
                stack.push((float) val1 < (float) val2);
            }
        }
    }

    private boolean isBinaryArithmeticOperator(String s) {
        return switch (s) {
            case "add", "sub", "mul", "div", "mod" -> true;
            default -> false;
        };
    }
}

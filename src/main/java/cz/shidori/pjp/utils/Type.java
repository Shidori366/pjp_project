package cz.shidori.pjp.utils;

public enum Type {
    INT,
    FLOAT,
    BOOL,
    STRING,
    ERROR,
    VOID,
    ARRAY_INT,
    ARRAY_FLOAT,
    ARRAY_BOOL,
    ARRAY_STRING;

    public static boolean isArrayType(Type t) {
        return switch (t) {
            case ARRAY_INT, ARRAY_FLOAT, ARRAY_STRING, ARRAY_BOOL -> true;
            default -> false;
        };
    }

    public static Type arrayTypeToPrimitive(Type t) {
        return switch (t) {
            case ARRAY_INT -> INT;
            case ARRAY_FLOAT -> FLOAT;
            case ARRAY_STRING -> STRING;
            default -> BOOL;
        };
    }
    public static Type primitiveTypeToArray(Type t) {
        return switch (t) {
            case INT -> ARRAY_INT;
            case FLOAT -> ARRAY_FLOAT;
            case STRING -> ARRAY_STRING;
            default -> ARRAY_BOOL;
        };
    }

    public static String arrayTypeToPrimitiveString(Type t) {
        return switch (t) {
            case ARRAY_INT -> "I";
            case ARRAY_FLOAT -> "F";
            case ARRAY_STRING -> "S";
            default -> "B";
        };
    }
}

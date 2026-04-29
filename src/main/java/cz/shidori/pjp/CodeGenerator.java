package cz.shidori.pjp;

import cz.shidori.pjp.utils.SymbolTable;
import cz.shidori.pjp.utils.Type;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.Map;

public class CodeGenerator extends PjpLangBaseVisitor<String> {
    private final SymbolTable symbolTable;
    private final Map<ParseTree, Type> types;
    int labelNum;

    CodeGenerator(SymbolTable symbolTable, Map<ParseTree, Type> types) {
        this.symbolTable = symbolTable;
        this.types = types;
        labelNum = 0;
    }

    @Override
    public String visitProgram(PjpLangParser.ProgramContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        ctx.statement().forEach(s ->
                stringBuilder.append(visit(s))
        );

        return stringBuilder.toString();
    }

    @Override
    public String visitEmpty(PjpLangParser.EmptyContext ctx) {
        return "";
    }

    @Override
    public String visitDeclaration(PjpLangParser.DeclarationContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();

        ctx.id_decl().forEach(idDecl -> {
            Type type = symbolTable.get(idDecl.IDENTIFIER().getSymbol());
            if (Type.isArrayType(type)) {
                stringBuilder.append(visit(idDecl.expr()));
                stringBuilder.append("createarr ").append(Type.arrayTypeToPrimitiveString(type)).append('\n');
            } else {
                if (type == Type.INT) {
                    stringBuilder.append("push I 0\n");
                } else if (type == Type.FLOAT) {
                    stringBuilder.append("push F 0.0\n");
                } else if (type == Type.STRING) {
                    stringBuilder.append("push S \"\"\n");
                } else {
                    stringBuilder.append("push B false\n");
                }
            }

            stringBuilder.append("save ").append(idDecl.IDENTIFIER().getSymbol().getText()).append("\n");
        });

        return stringBuilder.toString();
    }

    @Override
    public String visitExpression(PjpLangParser.ExpressionContext ctx) {
        return visit(ctx.expr()) + "pop\n";
    }

    @Override
    public String visitRead(PjpLangParser.ReadContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();

        ctx.IDENTIFIER().forEach(id -> {
            Type t = symbolTable.get(id.getSymbol());
            Character typeChar = 'I';
            if (t == Type.FLOAT) {
                typeChar = 'F';
            } else if (t == Type.STRING) {
                typeChar = 'S';
            } else if (t == Type.BOOL) {
                typeChar = 'B';
            }
            stringBuilder.append("read ").append(typeChar).append('\n');
            stringBuilder.append("save ").append(id.getSymbol().getText()).append('\n');
        });

        return stringBuilder.toString();
    }

    @Override
    public String visitWrite(PjpLangParser.WriteContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();

        ctx.expr().forEach(expr ->
                stringBuilder.append(visit(expr))
        );

        stringBuilder.append("print ").append(ctx.expr().size()).append("\n");
        return stringBuilder.toString();
    }

    @Override
    public String visitBlock(PjpLangParser.BlockContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        ctx.statement().forEach(s ->
                stringBuilder.append(visit(s))
        );

        return stringBuilder.toString();
    }

    @Override
    public String visitIfelse(PjpLangParser.IfelseContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        boolean hasElse = ctx.ELSE_KEYWORD() != null;
        int falseLabel = getNextLabel();

        stringBuilder.append(visit(ctx.expr()));
        stringBuilder.append("fjmp ").append(falseLabel).append('\n');
        stringBuilder.append(visit(ctx.statement(0)));

        if (hasElse) {
            int endLabel = getNextLabel();
            stringBuilder.append("jmp ").append(endLabel).append('\n');
            stringBuilder.append("label ").append(falseLabel).append('\n');
            stringBuilder.append(visit(ctx.statement(1)));
            stringBuilder.append("label ").append(endLabel).append("\n");
        } else {
            stringBuilder.append("label ").append(falseLabel).append('\n');
        }

        return stringBuilder.toString();
    }

    @Override
    public String visitWhile(PjpLangParser.WhileContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        int loopLabel = getNextLabel();
        int endLabel = getNextLabel();

        stringBuilder.append("label ").append(loopLabel).append("\n");
        stringBuilder.append(visit(ctx.expr()));
        stringBuilder.append("fjmp ").append(endLabel).append('\n');
        stringBuilder.append(visit(ctx.statement()));
        stringBuilder.append("jmp ").append(loopLabel).append("\n");
        stringBuilder.append("label ").append(endLabel).append("\n");

        return stringBuilder.toString();
    }

    @Override
    public String visitMulDivMod(PjpLangParser.MulDivModContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        Type left = types.get(ctx.expr(0));
        Type right = types.get(ctx.expr(1));

        stringBuilder.append(visit(ctx.expr(0)));
        if (left == Type.INT && right == Type.FLOAT) {
            stringBuilder.append("itof").append('\n');
        }

        stringBuilder.append(visit(ctx.expr(1)));
        if (left == Type.FLOAT && right == Type.INT) {
            stringBuilder.append("itof").append('\n');
        }

        Character typeChar = types.get(ctx) == Type.INT ? 'I' : 'F';

        switch (ctx.op.getType()) {
            case PjpLangParser.MUL -> stringBuilder.append("mul ").append(typeChar);
            case PjpLangParser.DIV -> stringBuilder.append("div ").append(typeChar);
            case PjpLangParser.MOD -> stringBuilder.append("mod ");
        }
        stringBuilder.append('\n');

        return stringBuilder.toString();
    }

    @Override
    public String visitCom(PjpLangParser.ComContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        Type left = types.get(ctx.expr(0));
        Type right = types.get(ctx.expr(1));

        stringBuilder.append(visit(ctx.expr(0)));
        if (left == Type.INT && right == Type.FLOAT) {
            left = Type.FLOAT;
            stringBuilder.append("itof").append('\n');
        }

        stringBuilder.append(visit(ctx.expr(1)));
        if (left == Type.FLOAT && right == Type.INT) {
            stringBuilder.append("itof").append('\n');
        }

        stringBuilder.append("eq ");

        switch (left) {
            case INT -> stringBuilder.append('I');
            case FLOAT -> stringBuilder.append('F');
            case STRING -> stringBuilder.append('S');
        }
        stringBuilder.append('\n');

        if (ctx.COMPARISON().getText().equals("!=")) {
            stringBuilder.append("not").append('\n');
        }

        return stringBuilder.toString();
    }

    @Override
    public String visitParens(PjpLangParser.ParensContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public String visitOr(PjpLangParser.OrContext ctx) {
        return visit(ctx.expr(0)) +
                visit(ctx.expr(1)) +
                "or\n";
    }

    @Override
    public String visitBool(PjpLangParser.BoolContext ctx) {
        return "push B " + ctx.BOOL().getText() + '\n';
    }

    @Override
    public String visitString(PjpLangParser.StringContext ctx) {
        return "push S " + ctx.STRING().getText() + '\n';
    }

    @Override
    public String visitAssignment(PjpLangParser.AssignmentContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        Type idType = symbolTable.get(ctx.id_decl().IDENTIFIER().getSymbol());
        Type exprType = types.get(ctx.expr());

        stringBuilder.append(visit(ctx.expr()));

        if (idType == Type.FLOAT && exprType == Type.INT) {
            stringBuilder.append("itof").append('\n');
        }

        if (ctx.id_decl().expr() != null) {
            stringBuilder.append(visit(ctx.id_decl().expr()));
            stringBuilder.append("arraysave ").append(ctx.id_decl().IDENTIFIER().getText()).append(' ')
                    .append(Type.arrayTypeToPrimitiveString(idType)).append('\n');
        } else {
            stringBuilder.append("save ").append(ctx.id_decl().IDENTIFIER().getText()).append('\n');
            stringBuilder.append("load ").append(ctx.id_decl().IDENTIFIER().getText()).append('\n');
        }


        return stringBuilder.toString();
    }

    @Override
    public String visitFloat(PjpLangParser.FloatContext ctx) {
        return "push F " + ctx.FLOAT().getText() + '\n';
    }

    @Override
    public String visitInt(PjpLangParser.IntContext ctx) {
        return "push I " + ctx.INT().getText() + '\n';
    }

    @Override
    public String visitAddSubCon(PjpLangParser.AddSubConContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        Type left = types.get(ctx.expr(0));
        Type right = types.get(ctx.expr(1));

        stringBuilder.append(visit(ctx.expr(0)));
        if (left == Type.INT && right == Type.FLOAT) {
            stringBuilder.append("itof").append('\n');
        }

        stringBuilder.append(visit(ctx.expr(1)));
        if (left == Type.FLOAT && right == Type.INT) {
            stringBuilder.append("itof").append('\n');
        }

        Character typeChar = types.get(ctx) == Type.INT ? 'I' : 'F';

        switch (ctx.op.getType()) {
            case PjpLangParser.ADD -> stringBuilder.append("add ").append(typeChar);
            case PjpLangParser.SUB -> stringBuilder.append("sub ").append(typeChar);
            case PjpLangParser.CONCAT -> stringBuilder.append("concat");
        }
        stringBuilder.append('\n');

        return stringBuilder.toString();
    }

    @Override
    public String visitNot(PjpLangParser.NotContext ctx) {
        return visit(ctx.expr()) + "not\n";
    }

    @Override
    public String visitAnd(PjpLangParser.AndContext ctx) {
        return visit(ctx.expr(0)) +
                visit(ctx.expr(1)) +
                "and\n";
    }

    @Override
    public String visitUnaryMinus(PjpLangParser.UnaryMinusContext ctx) {
        char typeChar = types.get(ctx) == Type.INT ? 'I' : 'F';
        return visit(ctx.expr()) + "uminus " + typeChar + '\n';
    }

    @Override
    public String visitRel(PjpLangParser.RelContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        Type left = types.get(ctx.expr(0));
        Type right = types.get(ctx.expr(1));

        stringBuilder.append(visit(ctx.expr(0)));
        if (left == Type.INT && right == Type.FLOAT) {
            left = Type.FLOAT;
            stringBuilder.append("itof").append('\n');
        }

        stringBuilder.append(visit(ctx.expr(1)));
        if (left == Type.FLOAT && right == Type.INT) {
            stringBuilder.append("itof").append('\n');
        }

        char typeChar = left == Type.INT ? 'I' : 'F';
        if (ctx.RELATIONAL().getText().equals(">")) {
            stringBuilder.append("gt ").append(typeChar);
        } else {
            stringBuilder.append("lt ").append(typeChar);
        }
        stringBuilder.append('\n');
        return stringBuilder.toString();
    }

    @Override
    public String visitId(PjpLangParser.IdContext ctx) {
        Type t = symbolTable.get(ctx.id_decl().IDENTIFIER().getSymbol());

        if (ctx.id_decl().expr() != null) {
            return visit(ctx.id_decl().expr()) + "arrayload " + ctx.id_decl().IDENTIFIER().getText()
                    + " " + Type.arrayTypeToPrimitiveString(t) + '\n';
        }

        return "load " + ctx.id_decl().IDENTIFIER().getText() + '\n';
    }

    @Override
    public String visitPrimitiveType(PjpLangParser.PrimitiveTypeContext ctx) {
        return "";
    }

    private int getNextLabel() {
        return labelNum++;
    }
}

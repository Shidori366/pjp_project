/*
package cz.shidori.pjp.old;

import cz.shidori.pjp.utils.ErrorStorage;
import cz.shidori.pjp.utils.SymbolTable;
import cz.shidori.pjp.utils.Type;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.HashMap;

public class TypeCheckVisitor extends MyLangBaseVisitor<Type> {
    private final SymbolTable symbolTable;
    private final HashMap<ParseTree, Type> types = new HashMap<>();

    public TypeCheckVisitor() {
        symbolTable = new SymbolTable();
    }

    @Override
    public Type visitProgram(MyLangParser.ProgramContext ctx) {
        ctx.statement().forEach(this::visit);
        return Type.ERROR;
    }

    @Override
    public Type visitDeclaration(MyLangParser.DeclarationContext ctx) {
        Type type = visit(ctx.primitiveType());
        ctx.IDENTIFIER().forEach(id -> {
            symbolTable.add(id.getSymbol(), type);
        });
        return Type.ERROR;
    }

    @Override
    public Type visitPrintExpr(MyLangParser.PrintExprContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Type visitMulDivMod(MyLangParser.MulDivModContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (ctx.op.getType() == MyLangParser.MOD) {
            if (left == Type.INT && right == Type.INT) {
                types.put(ctx, Type.INT);
                return Type.INT;
            } else {
                types.put(ctx, Type.ERROR);
                ErrorStorage.reportError(ctx.MOD().getSymbol(), "Module can only be used with integers");
                return Type.ERROR;
            }
        }
        if (left == Type.FLOAT || right == Type.FLOAT) {
            types.put(ctx, Type.FLOAT);
            return Type.FLOAT;
        }

        types.put(ctx, Type.INT);
        return Type.INT;
    }

    @Override
    public Type visitParens(MyLangParser.ParensContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Type visitAssignment(MyLangParser.AssignmentContext ctx) {
        Type exprType = visit(ctx.expr());
        Type varType = symbolTable.get(ctx.IDENTIFIER().getSymbol());

        if (exprType == Type.ERROR || varType == Type.ERROR) {
            return Type.ERROR;
        }

        if (varType == Type.INT && exprType == Type.FLOAT) {
            ErrorStorage.reportError(
                    ctx.IDENTIFIER().getSymbol(),
                    "Variable: "
                            + ctx.IDENTIFIER().getText()
                            + " type is int, but the assigned value is float."
            );
            return Type.ERROR;
        }

        return varType;
    }

    @Override
    public Type visitAddSub(MyLangParser.AddSubContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (left == Type.ERROR || right == Type.ERROR) {
            types.put(ctx, Type.ERROR);
            return Type.ERROR;
        }

        if (left == Type.FLOAT || right == Type.FLOAT) {
            types.put(ctx, Type.FLOAT);
            return Type.FLOAT;
        }

        types.put(ctx, Type.INT);
        return Type.INT;
    }

    @Override
    public Type visitId(MyLangParser.IdContext ctx) {
        return symbolTable.get(ctx.IDENTIFIER().getSymbol());
    }

    @Override
    public Type visitFloat(MyLangParser.FloatContext ctx) {
        return Type.FLOAT;
    }

    @Override
    public Type visitInt(MyLangParser.IntContext ctx) {
        return Type.INT;
    }

    @Override
    public Type visitPrimitiveType(MyLangParser.PrimitiveTypeContext ctx) {
        if (ctx.type.getType() == MyLangParser.INT_KEYWORD) {
            return Type.INT;
        }

        return Type.FLOAT;
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }

    public HashMap<ParseTree, Type> getTypes() {
        return types;
    }
}
*/
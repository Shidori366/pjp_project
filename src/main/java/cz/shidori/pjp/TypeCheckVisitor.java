package cz.shidori.pjp;

import cz.shidori.pjp.utils.ErrorStorage;
import cz.shidori.pjp.utils.SymbolTable;
import cz.shidori.pjp.utils.Type;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.HashMap;
import java.util.Map;

public class TypeCheckVisitor extends PjpLangBaseVisitor<Type> {
    private final SymbolTable symbolTable;
    private final Map<ParseTree, Type> types;

    public TypeCheckVisitor() {
        symbolTable = new SymbolTable();
        types = new HashMap<>();
    }

    @Override
    public Type visitProgram(PjpLangParser.ProgramContext ctx) {
        ctx.statement().forEach(this::visit);
        return Type.VOID;
    }

    @Override
    public Type visitEmpty(PjpLangParser.EmptyContext ctx) {
        return Type.VOID;
    }

    @Override
    public Type visitDeclaration(PjpLangParser.DeclarationContext ctx) {
        Type primitiveType = visit(ctx.primitiveType());
        ctx.id_decl().forEach(idDecl -> {
            if (idDecl.expr() != null) {
                Type indexingType = visit(idDecl.expr());
                if (indexingType != Type.INT) {
                    ErrorStorage.reportError(idDecl.IDENTIFIER().getSymbol(), "Indexing type can only be int");
                }

                Type arrayType = Type.primitiveTypeToArray(primitiveType);
                symbolTable.add(idDecl.IDENTIFIER().getSymbol(), arrayType);
                return;
            }

            symbolTable.add(idDecl.IDENTIFIER().getSymbol(), primitiveType);
        });

        return Type.VOID;
    }

    @Override
    public Type visitExpression(PjpLangParser.ExpressionContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Type visitRead(PjpLangParser.ReadContext ctx) {
        boolean hasError = false;

        for (TerminalNode idNode : ctx.IDENTIFIER()) {
            Token token = idNode.getSymbol();
            Type idType = symbolTable.get(token);

            if (idType == Type.ERROR) {
                hasError = true;
            }
        }
        return hasError ? Type.ERROR : Type.VOID;
    }

    @Override
    public Type visitWrite(PjpLangParser.WriteContext ctx) {
        boolean hasError = false;

        for (PjpLangParser.ExprContext exprContext : ctx.expr()) {
            Type t = visit(exprContext);

            if (t == Type.ERROR) {
                hasError = true;
            }
        }
        return hasError ? Type.ERROR : Type.VOID;
    }

    @Override
    public Type visitBlock(PjpLangParser.BlockContext ctx) {
        ctx.statement().forEach(this::visit);

        return Type.VOID;
    }

    @Override
    public Type visitIfelse(PjpLangParser.IfelseContext ctx) {
        Type conditionType = visit(ctx.expr());

        if (conditionType == Type.ERROR) {
            return Type.ERROR;
        }

        if (conditionType != Type.BOOL) {
            ErrorStorage.reportError(ctx.IF_KEYWORD().getSymbol(), "Condition in if statement must be of type bool");
            return Type.ERROR;
        }

        visit(ctx.statement(0));

        if (ctx.ELSE_KEYWORD() != null) {
            visit(ctx.statement(1));
        }

        return Type.VOID;
    }

    @Override
    public Type visitWhile(PjpLangParser.WhileContext ctx) {
        Type conditionType = visit(ctx.expr());
        visit(ctx.statement());

        if (conditionType == Type.ERROR) {
            return Type.ERROR;
        }

        if (conditionType != Type.BOOL) {
            ErrorStorage.reportError(ctx.WHILE_KEYWORD().getSymbol(), "Condition in while statement must be of type bool");
            return Type.ERROR;
        }

        return Type.VOID;
    }

    @Override
    public Type visitMulDivMod(PjpLangParser.MulDivModContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (left == Type.ERROR || right == Type.ERROR) {
            return Type.ERROR;
        }

        if ((left != Type.INT && left != Type.FLOAT) || (right != Type.INT && right != Type.FLOAT)) {
            ErrorStorage.reportError(ctx.op, ctx.op.getText() + " can only be used with int and float");
            return Type.ERROR;
        }

        if (ctx.op.getType() == PjpLangParser.MOD && (left != Type.INT || right != Type.INT)) {
            ErrorStorage.reportError(ctx.op, "Module can only be used with int");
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
    public Type visitCom(PjpLangParser.ComContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (left == Type.ERROR || right == Type.ERROR) {
            return Type.ERROR;
        }

        if ((left == Type.INT && right == Type.FLOAT) || (left == Type.FLOAT && right == Type.INT)) {
            left = Type.FLOAT;
            right = Type.FLOAT;
        }

        if (left != right) {
            ErrorStorage.reportError(ctx.COMPARISON().getSymbol(), "Comparison requires the same type of both operands");
            return Type.ERROR;
        }

        boolean isValidType = left == Type.INT || left == Type.FLOAT || left == Type.STRING;

        if (!isValidType) {
            ErrorStorage.reportError(ctx.COMPARISON().getSymbol(), "Comparison is not defined for type: " + left.toString());
            return Type.ERROR;
        }

        types.put(ctx, Type.BOOL);
        return Type.BOOL;
    }

    @Override
    public Type visitParens(PjpLangParser.ParensContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Type visitOr(PjpLangParser.OrContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (left != Type.BOOL || right != Type.BOOL) {
            ErrorStorage.reportError(ctx.OR().getSymbol(), "OR is defined only for operands of type bool");
            return Type.ERROR;
        }

        types.put(ctx, Type.BOOL);
        return Type.BOOL;
    }

    @Override
    public Type visitBool(PjpLangParser.BoolContext ctx) {
        types.put(ctx, Type.BOOL);
        return Type.BOOL;
    }

    @Override
    public Type visitString(PjpLangParser.StringContext ctx) {
        types.put(ctx, Type.STRING);
        return Type.STRING;
    }

    @Override
    public Type visitAssignment(PjpLangParser.AssignmentContext ctx) {
        Type right = visit(ctx.expr());
        Type idType = symbolTable.get(ctx.id_decl().IDENTIFIER().getSymbol());

        if (idType == Type.ERROR || right == Type.ERROR) {
            return Type.ERROR;
        }

        if (idType == Type.FLOAT && right == Type.INT) {
            right = Type.FLOAT;
        }

        if (ctx.id_decl().expr() != null) {
            Type indexingType = visit(ctx.id_decl().expr());
            if (indexingType != Type.INT) {
                ErrorStorage.reportError(ctx.ASSIGN().getSymbol(), "Indexing can only be done using int");
                return Type.ERROR;
            }

            Type arrayPrimitive = Type.arrayTypeToPrimitive(idType);
            if (right != arrayPrimitive) {
                ErrorStorage.reportError(ctx.ASSIGN().getSymbol(), "Wrong type for array assignment");
                return Type.ERROR;
            }

            types.put(ctx, arrayPrimitive);
            return arrayPrimitive;
        }

        if (idType != right) {
            ErrorStorage.reportError(ctx.ASSIGN().getSymbol(), "Assignment requires the same type of both operands");
            return Type.ERROR;
        }

        types.put(ctx, idType);
        return idType;
    }

    @Override
    public Type visitFloat(PjpLangParser.FloatContext ctx) {
        types.put(ctx, Type.FLOAT);
        return Type.FLOAT;
    }

    @Override
    public Type visitInt(PjpLangParser.IntContext ctx) {
        types.put(ctx, Type.INT);
        return Type.INT;
    }

    @Override
    public Type visitAddSubCon(PjpLangParser.AddSubConContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (left == Type.ERROR || right == Type.ERROR) {
            return Type.ERROR;
        }

        if ((left == Type.FLOAT && right == Type.INT) || (left == Type.INT && right == Type.FLOAT)) {
            left = Type.FLOAT;
            right = Type.FLOAT;
        }

        if (ctx.op.getType() == PjpLangParser.CONCAT) {
            if (left == Type.STRING && right == Type.STRING) {
                types.put(ctx, Type.STRING);
                return Type.STRING;
            }
            ErrorStorage.reportError(ctx.op, "Concat can only be used with strings");
            return Type.ERROR;
        }

        if ((left != right) || (left != Type.INT && left != Type.FLOAT)) {
            ErrorStorage.reportError(ctx.op, ctx.op.getText() + " can only be used with operands of type int or float");
            return Type.ERROR;
        }

        types.put(ctx, left);
        return left;
    }

    @Override
    public Type visitNot(PjpLangParser.NotContext ctx) {
        Type right = visit(ctx.expr());

        if (right != Type.BOOL) {
            ErrorStorage.reportError(ctx.NOT().getSymbol(), "NOT can only be used with bool");
            return Type.ERROR;
        }

        types.put(ctx, Type.BOOL);
        return Type.BOOL;
    }

    @Override
    public Type visitAnd(PjpLangParser.AndContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if (left != Type.BOOL || right != Type.BOOL) {
            ErrorStorage.reportError(ctx.AND().getSymbol(), "AND is defined only for operands of type bool");
            return Type.ERROR;
        }

        types.put(ctx, Type.BOOL);
        return Type.BOOL;
    }

    @Override
    public Type visitUnaryMinus(PjpLangParser.UnaryMinusContext ctx) {
        Type right = visit(ctx.expr());

        if (right != Type.INT && right != Type.FLOAT) {
            ErrorStorage.reportError(ctx.SUB().getSymbol(), "Unary Minus can only be used with float or int");
            return Type.ERROR;
        }

        types.put(ctx, right);
        return right;
    }

    @Override
    public Type visitRel(PjpLangParser.RelContext ctx) {
        Type left = visit(ctx.expr(0));
        Type right = visit(ctx.expr(1));

        if ((left == Type.INT && right == Type.FLOAT) || (left == Type.FLOAT && right == Type.INT)) {
            left = Type.FLOAT;
            right = Type.FLOAT;
        }

        if ((left != right) || (left != Type.INT && left != Type.FLOAT)) {
            ErrorStorage.reportError(ctx.RELATIONAL().getSymbol(), "Relational operator can only be used with operands of type int or float");
            return Type.ERROR;
        }

        types.put(ctx, Type.BOOL);
        return Type.BOOL;
    }

    @Override
    public Type visitId(PjpLangParser.IdContext ctx) {
        Type t = symbolTable.get(ctx.id_decl().IDENTIFIER().getSymbol());

        if (ctx.id_decl().expr() != null) {
            Type index = visit(ctx.id_decl().expr());
            if (index != Type.INT) {
                ErrorStorage.reportError(ctx.id_decl().IDENTIFIER().getSymbol(), "Index must be of type int");
                return Type.ERROR;
            }

            Type returnType = Type.arrayTypeToPrimitive(t);
            types.put(ctx, returnType);
            return returnType;
        }

        types.put(ctx, t);
        return t;
    }

    @Override
    public Type visitPrimitiveType(PjpLangParser.PrimitiveTypeContext ctx) {
        if (ctx.type.getType() == PjpLangParser.INT_KEYWORD) {
            return Type.INT;
        } else if (ctx.type.getType() == PjpLangParser.FLOAT_KEYWORD) {
            return Type.FLOAT;
        } else if (ctx.type.getType() == PjpLangParser.BOOL_KEYWORD) {
            return Type.BOOL;
        }

        return Type.STRING;
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }

    public Map<ParseTree, Type> getTypes() {
        return types;
    }
}

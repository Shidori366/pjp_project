/* package cz.shidori.pjp.old;

import cz.shidori.pjp.utils.SymbolTable;
import cz.shidori.pjp.utils.Type;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.Map;

public class CodeGeneratorVisitor extends MyLangBaseVisitor<String> {
    private final SymbolTable symbolTable;
    private final Map<ParseTree, Type> types;

    CodeGeneratorVisitor(SymbolTable symbolTable, Map<ParseTree, Type> types) {
        this.symbolTable = symbolTable;
        this.types = types;
    }

    @Override
    public String visitProgram(MyLangParser.ProgramContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        ctx.statement().forEach(s -> {
            stringBuilder.append(visit(s));
        });

        return stringBuilder.toString();
    }

    @Override
    public String visitDeclaration(MyLangParser.DeclarationContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        ctx.IDENTIFIER().forEach(id -> {
            String type = symbolTable.get(id.getSymbol()) == Type.INT ? "I" : "F";
            stringBuilder.append(String.format("PUSH %s %d\n", type, 0));
            stringBuilder.append(String.format("SAVE %s %s\n", type, id.getSymbol().getText()));
        });

        return stringBuilder.toString();
    }

    @Override
    public String visitPrintExpr(MyLangParser.PrintExprContext ctx) {
        String right = visit(ctx.expr());
        return right + "PRINT " + (this.types.get(ctx.expr()) == Type.INT ? "I" : "F") + '\n';
    }

    @Override
    public String visitMulDivMod(MyLangParser.MulDivModContext ctx) {
        String left = visit(ctx.expr(0));
        String right = visit(ctx.expr(1));
        String instruction = "MUL";

        if (ctx.op.getType() == MyLangParser.MOD) {
            instruction = "MOD";
        } else if (ctx.op.getType() == MyLangParser.DIV) {
            instruction = "DIV";
        }

        return left + right + instruction + '\n';
    }

    @Override
    public String visitParens(MyLangParser.ParensContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public String visitAssignment(MyLangParser.AssignmentContext ctx) {
        StringBuilder stringBuilder = new StringBuilder();
        String type = symbolTable.get(ctx.IDENTIFIER().getSymbol()) == Type.INT ? "I" : "F";
        String right = visit(ctx.expr());

        stringBuilder.append(right);
        stringBuilder.append(String.format("SAVE %s %s", type, ctx.IDENTIFIER().getSymbol().getText()));
        stringBuilder.append('\n');
        stringBuilder.append(String.format("LOAD %s", ctx.IDENTIFIER().getSymbol().getText()));
        stringBuilder.append('\n');

        return stringBuilder.toString();
    }

    @Override
    public String visitAddSub(MyLangParser.AddSubContext ctx) {
        String left = visit(ctx.expr(0));
        String right = visit(ctx.expr(1));

        return left + right + (ctx.op.getType() == MyLangParser.ADD ? "ADD" : "SUB") + '\n';
    }

    @Override
    public String visitId(MyLangParser.IdContext ctx) {
        return "LOAD " + ctx.IDENTIFIER().getText() + '\n';
    }

    @Override
    public String visitFloat(MyLangParser.FloatContext ctx) {
        return "PUSH F " + ctx.FLOAT().getSymbol().getText() + '\n';
    }

    @Override
    public String visitInt(MyLangParser.IntContext ctx) {
        return "PUSH I " + ctx.INT().getSymbol().getText() + '\n';
    }

    @Override
    public String visitPrimitiveType(MyLangParser.PrimitiveTypeContext ctx) {
        if (ctx.type.getType() == MyLangParser.INT_KEYWORD) {
            return "I";
        }

        return "F";
    }
}
*/
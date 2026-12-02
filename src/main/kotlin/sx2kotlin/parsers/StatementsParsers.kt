package sx2kotlin.parsers

import sx2kotlin.Text
import sx2kotlin.startsWithArrayPostfix
import sx2kotlin.startsWithCommandPostfix
import sx2kotlin.startsWithMemberAccessPostfix
import sx2kotlin.words.Array
import sx2kotlin.words.Assignment
import sx2kotlin.words.Command
import sx2kotlin.words.AbstractExpression
import sx2kotlin.words.MemberAccess
import sx2kotlin.words.Statement

object StatementParser : SxParser<Statement> {

    override fun read(text: Text): Statement {
        return AssignmentParser.read(text)
    }
}

object AssignmentParser : SxParser<Assignment> {

    override fun read(text: Text): Assignment {
        var lvalue : AbstractExpression = VariableParser.read(text)
        lvalue = readPostfixes(text, lvalue)

        val assignSymbol = AssigmentSymbolParser.read(text)
        val expression = ExpressionParser.read(text)
        return Assignment(lvalue, assignSymbol, expression)
    }

    private tailrec fun readPostfixes(text: Text, expr: AbstractExpression): AbstractExpression {
        if  (text.isEndOfFile() || !text.startsWithPostfix()) return expr

        val newExpr = when {
            text.startsWithMemberAccessPostfix() -> MemberAccess(expr, MemberAccessPostfixParser.read(text))
            text.startsWithArrayPostfix() -> Array(expr, ArrayPostfixParser.read(text))
            else -> return expr
        }

        return readPostfixes(text, newExpr)
    }

    private fun Text.startsWithPostfix(): Boolean {
        return  startsWithMemberAccessPostfix() ||
                startsWithArrayPostfix()
    }
}
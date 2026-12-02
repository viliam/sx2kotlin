package sx2kotlin.parsers

import sx2kotlin.*
import sx2kotlin.words.*

object IntegerParser : SxParser<Integer> {

    override fun read(text: Text): Integer {
        val intWord = WordParser.read(text)
        val aInt = intWord.content
        if (!aInt.all { it.isDigit() }) {
            throw SxError.create(SxErrorType.EXPECTED_INT, text.position, text.line)
        }
        return Integer(aInt.toInt(), intWord)
    }
}

object VariableParser : SxParser<Variable> {

    override fun read(text: Text): Variable {
        val name = WordParser.read(text)
        return Variable(name)
    }
}

object SimpleExpressionParser : SxParser<AbstractExpression> {

    override fun read(text: Text): AbstractExpression {
        return when {
            text.startsWithInt() -> IntegerParser.read(text)
            text.startsWithVariable() -> VariableParser.read(text)
            else -> throw SxError.create(SxErrorType.UNEXPECTED_PREFIX, text.position, text.line)
        }
    }
}

object ExpressionParser : SxParser<AbstractExpression> {

    override fun read(text: Text): AbstractExpression {
        var expr = if (text.startsWithBracketOpen()) {
            BracketExpressionParser.read(text)
        } else if (text.startsWithSquareBracketOpen()) {
            ArrayPostfixParser.read(text)
        } else {
            SimpleExpressionParser.read(text)
        }

        expr = readPostfixes(text, expr)

        if (text.isEndOfFile()) {
            return expr
        }

        if (text.startsWithOperator()) {
            val op = OperatorExpressionParser.read(text)
            return Expression(expr, op, read(text))
        }

        if (!text.isEndOfFile() &&
            !text.startsWithOperator() &&
            !text.startsWithComma() &&
            !text.startsWithBracketClosed() &&
            !text.startsWithSquareBracketClose() &&
            !text.startsWithMemberAccessPostfix()
        ) {
            throw SxError.create(SxErrorType.UNCORRECTED_END_OF_EXPRESSION, text.position, text.line)
        }

        return expr
    }

    private fun readPostfixes(text: Text, expr: AbstractExpression): AbstractExpression {
        if (text.isEndOfFile() || !text.startsWithPostfix()) return expr

        val newExpr = when {
            text.startsWithCommandPostfix() ->  Command(expr, CommandPostfixParser.read(text))
            text.startsWithMemberAccessPostfix() -> MemberAccess(expr, MemberAccessPostfixParser.read(text))
            text.startsWithArrayPostfix() -> Array(expr, ArrayPostfixParser.read(text))
            else -> return expr
        }

        return readPostfixes(text, newExpr)
    }

    private fun Text.startsWithPostfix(): Boolean {
        return startsWithCommandPostfix() ||
                startsWithMemberAccessPostfix() ||
                startsWithArrayPostfix()
    }
}

object BracketExpressionParser : SxParser<AbstractExpression> {

    override fun read(text: Text): AbstractExpression {
        val z1 = BracketParser.read(text)
        val ex = ExpressionParser.read(text)
        val z2 = BracketParser.read(text)

        return BracketExpression(z1, ex, z2)
    }
}

object ParametersParser : SxParser<Parameters> {

    override fun read(text: Text): Parameters {
        val parameters = mutableListOf<AbstractExpression>()
        val pos = text.position

        while (true) {
            parameters.add(ExpressionParser.read(text))
            if (text.startsWithBracketClosed())
                return Parameters(parameters)
            if (!text.startsWithComma())
                throw SxError.createNoMsg(SxErrorType.EXPECTED_PARAMETER, text.position)

            CommaParser.read(text)
        }
    }
}

object CommandPostfixParser : SxParser<CommandPostfix> {

    override fun read(text: Text): CommandPostfix {
        val bracketOpen = BracketParser.read(text)
        val parameters = ParametersParser.read(text)
        val bracketClose = BracketParser.read(text)
        return CommandPostfix(bracketOpen, parameters, bracketClose)
    }
}


object MemberAccessPostfixParser : SxParser<MemberAccessPostfix> {

    override fun read(text: Text): MemberAccessPostfix {
        val dot = DotParser.read(text)
        val name = WordParser.read(text)
        return MemberAccessPostfix(dot, name)
    }
}


object ArrayPostfixParser : SxParser<ArrayPostfix> {

    override fun read(text: Text): ArrayPostfix {
        val bracketOpen = BracketParser.read(text)

        val elements = mutableListOf<AbstractExpression>()
        while  (!text.startsWithSquareBracketClose()) {
            elements.add(ExpressionParser.read(text))
            if (text.startsWithComma() )
                CommaParser.read(text)
        }

        val bracketClose = BracketParser.read(text)

        return ArrayPostfix(bracketOpen, elements, bracketClose)
    }
}

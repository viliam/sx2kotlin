package sx2kotlin.words

import sx2kotlin.ExpType
import sx2kotlin.Position

sealed class AbstractExpression(position: Position) : AbstractWord(position) {
    abstract val expType: ExpType
}

sealed class WordExpression(word: Word) : AbstractExpression(word.position) {
    override val content: String = word.content
}

data class Variable(val word: Word) : WordExpression(word) {
    override val expType: ExpType get() = ExpType.UNKNOWN
}

data class DataType(val word: Word) : WordExpression(word) {
    override val expType: ExpType get() = ExpType.VOID
}

data class Integer(val value: Int, val word: Word) : WordExpression(word) {
    override val expType: ExpType get() = ExpType.INT
}

data class Expression(val v1: AbstractExpression, val op: Operator, val v2: AbstractExpression) : AbstractExpression(v1.position) {
    override val expType: ExpType
        get() = listOf(v1.expType, v2.expType, op.expType).maxBy { it.metadata.priority }

    override val content: String get() = v1.content + op.content + v2.content
}

data class BracketExpression(val bracketOpen: Bracket, val expression: AbstractExpression, val bracketClose: Bracket) : AbstractExpression(bracketOpen.position) {
    override val expType: ExpType get() = expression.expType
    override val content: String get() = bracketOpen.content + expression.content + bracketClose.content
}


data class Parameters( val parameters: List<AbstractExpression>) : AbstractWord(parameters.first().position) {
    override val content: String get() = parameters.joinToString(",") { it.content }
}

data class CommandPostfix(val bracketOpen: Bracket, val parameters: Parameters, val bracketClose: Bracket) : AbstractWord(bracketOpen.position) {
    override val content: String
        get() =  bracketOpen.content + parameters.content + bracketClose.content

}

data class Command(val expression: AbstractExpression, val commandPostfix: CommandPostfix) : AbstractExpression(expression.position) {
    override val expType: ExpType get() = ExpType.UNKNOWN
    override val content: String get() = expression.content + commandPostfix.content    
}

data class ArrayPostfix(val bracketOpen: Bracket, val elements: List<AbstractExpression>, val bracketClose: Bracket) : AbstractExpression(bracketOpen.position) {
    override val expType: ExpType get() = ExpType.UNKNOWN
    override val content: String
        get() = bracketOpen.content + elements.joinToString(",") { it.content } + bracketClose.content
}

data class Array(val expression: AbstractExpression, val arrayPostfix: ArrayPostfix) : AbstractExpression(expression.position) {
    override val expType: ExpType get() = ExpType.UNKNOWN
    override val content: String get() = expression.content + arrayPostfix.content
}

data class MemberAccessPostfix(val dot : Symbol, val name: Word): AbstractWord(dot.position) {
    override val content: String
        get() = dot.content + name

}

data class MemberAccess(val expression: AbstractExpression, val memberAccessPostfix: MemberAccessPostfix): AbstractExpression(expression.position) {
    override val expType: ExpType get() = ExpType.UNKNOWN
    override val content: String get() = expression.content + memberAccessPostfix.content
}


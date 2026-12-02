package sx2kotlin.parsers

import sx2kotlin.*
import sx2kotlin.words.Word

object WordParser : SxParser<Word> {

    override fun read(text: Text): Word {
        text.nextCharPosition()
        val pos = text.position
        val wordContent = text.peekWord()

        if (wordContent.isEmpty()) {
            throw SxError.create(SxErrorType.EXPECTED_TOKEN, text.position, text.line)
        }

        val endX = pos.x + wordContent.length
        text.position = Position(endX, pos.y)
        return Word(pos, wordContent)
    }
}

package Table.Position

object PositionCounter {

  def countPosition(positionStr: String) : Position = {
    validatePosition(positionStr)
    val (leftPart, rightPart) = splitPosition(positionStr)

    val columnIndex = letterToNumber(leftPart) - 1
    val rowIndex = rightPart.toInt - 1

    new Position(rowIndex, columnIndex)
  }

  private def validatePosition(str: String): Unit = {
    val positionPatter = "^[A-Z]+[0-9]+$".r
    if (!positionPatter.matches(str)){
      throw new IllegalArgumentException(s"Invalid position format: ${str}. Expected format: Letters followed by digits (eg. A1 AB12)")
    }
  }


  private def letterToNumber(str: String) : Int = {
    var result = 0
    for (letter <- str){
      result = result * 26 + (letter.toUpper - 'A'+ 1)
    }
    result
  }


  private def splitPosition(positionStr: String): (String, String) = {
    val leftPart = positionStr.takeWhile(_.isLetter)
    val rightPart = positionStr.dropWhile(_.isLetter)
    (leftPart, rightPart)
  }

}

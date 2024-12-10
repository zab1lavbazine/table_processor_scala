package services.positionService

import models.position.Position


// rework position counter for different position formats


class PositionServiceImpl extends PositionService {

  // Convert a position to a table index (e.g., Position(0, 0) -> "A1")
  def convertToTableIndex(position: Position): String = {
    val x = position.x + 1
    val y = position.y + 1
    val xChar = ('A'.toInt + x - 1).toChar
    s"$xChar$y"
  }

  // Parse a table index string (e.g., "A1") into a Position
  def countPosition(positionStr: String): Position = {
    validatePosition(positionStr)
    val (colPart, rowPart) = splitPosition(positionStr)
    val x = letterToNumber(colPart) - 1
    val y = rowPart.toInt - 1
    Position(x, y)
  }

  def getPositionCoordinates(position: Position): (Int, Int) = {
    validatePosition(position)
  }

  // Validate the position format (e.g., "A1", "AB12")
  def validatePosition(position: Position): Unit = {
    val positionPattern = "^[A-Z]+[0-9]+$".r
    if (!positionPattern.matches(positionStr)) {
      throw new IllegalArgumentException(
        s"Invalid position format: $positionStr. Expected format: Letters followed by digits (e.g., A1, AB12)"
      )
    }
  }

  // Utility: Convert column letters (e.g., "A", "AB") to a number
  private def letterToNumber(colStr: String): Int = {
    colStr.foldLeft(0)((result, char) => result * 26 + (char.toUpper - 'A' + 1))
  }

  // Utility: Split position string into column part (letters) and row part (digits)
  private def splitPosition(positionStr: String): (String, String) = {
    val colPart = positionStr.takeWhile(_.isLetter)
    val rowPart = positionStr.dropWhile(_.isLetter)
    (colPart, rowPart)
  }
}


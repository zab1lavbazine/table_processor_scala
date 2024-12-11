package services.positionService

import models.position.{PointsPosition, Position, StringPosition}


// rework position counter for different position formats


class PositionServiceImpl extends PositionService {

  override def getPosition(position: Position): (Int, Int) = {
    position match {
      case StringPosition(pos) =>
        validatePosition(pos)
        val (columnLetters, rowNumber) = parsePosition(pos)
        val colIndex = lettersToColumnIndex(columnLetters)
        val rowIndex = rowNumber.toInt - 1 // Make row zero-based
        (rowIndex, colIndex)

      case PointsPosition(x, y) =>
        validatePosition(x, y)
        (x, y)

      case _ =>
        throw new IllegalArgumentException(s"Unsupported position type: $position")
    }
  }

  private def validatePosition(pos: String): Unit = {
    val validPattern = """^[A-Z]+[0-9]+$""".r
    if (!validPattern.matches(pos)) {
      throw new IllegalArgumentException(s"Invalid position format: $pos")
    }
  }

  private def validatePosition(x: Int, y: Int): Unit = {
    if (x < 0 || y < 0) {
      throw new IllegalArgumentException(s"Invalid PointsPosition: x=$x, y=$y. Coordinates must be non-negative.")
    }
  }

  private def parsePosition(pos: String): (String, String) = {
    val pattern = """([A-Z]+)([0-9]+)""".r
    pos match {
      case pattern(columnLetters, rowNumber) => (columnLetters, rowNumber)
      case _ => throw new IllegalArgumentException(s"Invalid position format: $pos")
    }
  }

  private def lettersToColumnIndex(letters: String): Int = {
    letters.foldLeft(0)((acc, char) => acc * 26 + (char - 'A' + 1)) - 1
  }
}


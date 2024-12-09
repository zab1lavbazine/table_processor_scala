package services.positionService


import models.position.Position

trait PositionService {

  /**
   * Convert a position to a table index (e.g., Position(0, 0) -> "A1").
   *
   * @param position The position to convert.
   * @return The table index as a string.
   */
  def convertToTableIndex(position: Position): String

  /**
   * Parse a table index string (e.g., "A1") into a Position object.
   *
   * @param positionStr The table index string.
   * @return The corresponding Position object.
   */
  def countPosition(positionStr: String): Position

  /**
   * Validate the format of a table index string.
   *
   * @param positionStr The table index string to validate.
   * @throws IllegalArgumentException if the format is invalid.
   */
  def validatePosition(positionStr: String): Unit
}

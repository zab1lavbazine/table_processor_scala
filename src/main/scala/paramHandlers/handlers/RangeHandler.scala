package paramHandlers.handlers
import config.Config

class RangeHandler extends BParameterHandler [(String, String)](
  optionName = "--range",
  description = "--range [FROM] [TO]. Specifies the range for the output(optional, default all table)"
){

  private val rangePattern = "^[A-Z]+[1-9][0-9]*$".r

  private def isValidRange(value: String): Boolean = {
    rangePattern.matches(value)
  }

  private def validateRangeOrder(from: String, to: String): Boolean = {
    val (fromCol, fromRow) = splitPosition(from)
    val (toCol, toRow) = splitPosition(to)

    if (fromCol < toCol) true
    else if (fromCol == toCol) fromRow <= toRow
    else false
  }

  private def splitPosition(position: String): (String, Int) = {
    val column = position.takeWhile(_.isLetter)
    val row = position.dropWhile(_.isLetter).toInt
    (column, row)
  }

  override protected def convertValue(value: String): (String, String) = {
    val range = value.split(" ")
    (range(0), range(1))
  }

  override def handle(args: List[String], config: Config): (Config, List[String]) = {
    args match {
      case `optionName` :: from :: to :: tail if isValidRange(from) && isValidRange(to) =>
        if (validateRangeOrder(from, to)) {
          (config.copy(range = Some(from, to)), tail)
        } else {
          throw new IllegalArgumentException("Invalid range order. Start position '$from' is after end position '$to'.")
        }
      case `optionName` :: _ =>
        throw new IllegalArgumentException("Invalid range format. Excepted Excel-like format")
      case _ => (config, args)
    }
  }
}
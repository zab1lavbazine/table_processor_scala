package paramHandlers.handlers
import config.Config

class RangeHandler extends BParameterHandler [(String, String)](
  optionName = "--range",
  description = "--range [FROM] [TO]. Specifies the range for the output(optional, default all table)"
){

  private val rangePattern = "^[A-Z]+[1-9][0-9]*$".r

  private def isValidRange(value: String): Boolean = rangePattern.matches(value)


  override protected def convertValue(value: String): (String, String) = {
    val range = value.split(" ")
    (range(0), range(1))
  }

  override def handle(args: List[String], config: Config): (Config, List[String]) = {
    args match {
      case `optionName` :: from :: to :: tail if isValidRange(from) && isValidRange(to) =>
        (config.copy(range = Some(from, to)), tail)
      case `optionName` :: _ =>
        println(s"Error: Invalid range format. Expected Excel-like format (e.g., A1 to ZZZ999).")
        (config, args)
      case _ => (config, args)
    }
  }
}
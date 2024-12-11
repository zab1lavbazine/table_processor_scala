package paramHandlers.handlers
import config.Config

class RangeHandler extends BParameterHandler [(String, String)](
  optionName = "--range",
  description = "--range [FROM] [TO]. Specifies the range for the output(optional, default all table)"
){


  override protected def convertValue(value: String): (String, String) = {
    val range = value.split(" ")
    (range(0), range(1))
  }

  override def handle(args: List[String], config: Config): (Config, List[String]) = {
    args match {
      case `optionName` :: from :: to :: tail =>
        (config.copy(range = Some(from, to)), tail)
      case _ => (config, args)
    }
  }
}
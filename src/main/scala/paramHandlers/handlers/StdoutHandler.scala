package paramHandlers.handlers
import config.Config

class StdoutHandler extends BParameterHandler [Boolean](
  optionName = "--stdout",
  description = "--stdout. Specify to print table in the terminal (optional, default false)"
){

  override protected def convertValue(value: String): Boolean = true

  override def handle(args: List[String], config: Config): (Config, List[String]) = {
    parseFlag(args, config, flag => config.copy(stdout = flag))
  }
}

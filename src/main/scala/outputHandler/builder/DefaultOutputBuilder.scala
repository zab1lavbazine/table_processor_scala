package outputHandler.builder

import config.Config
import outputHandler.{DefaultOutputHandler, OutputHandler}
import serviceBuilder.Service

class DefaultOutputBuilder extends BOutputBuilder[String, String] {

  override def build(config: Config): OutputHandler[String, String] = {
    new DefaultOutputHandler(config.outputFile.get)
  }

  override def create[I, O](config: Config): Option[Service[_, _]] = {
    try {
      validateConfig(config)
      Some(build(config))
    } catch {
      case _ : IllegalArgumentException => None
    }
  }
}

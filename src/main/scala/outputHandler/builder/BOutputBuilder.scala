package outputHandler.builder

import config.Config

abstract class BOutputBuilder extends OutputBuilder {
  override def validateConfig(config: Config): Unit = {
    if (config.outputFile.isEmpty){
      throw new IllegalArgumentException("No output file")
    }
  }
}

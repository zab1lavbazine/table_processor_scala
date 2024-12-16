package stdout.builder

import config.Config

abstract class BStdoutBuilder[T] extends StdoutBuilder[T] {
  override def validateConfig(config: Config): Unit = {
    if (!config.stdout){
      throw new IllegalArgumentException("No stdout flag")
    }
  }
}

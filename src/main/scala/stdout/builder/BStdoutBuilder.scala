package stdout.builder

import config.Config

abstract class BStdoutBuilder[T] extends StdoutBuilder[T] {
  override def validateConfig(config: Config): Unit = {
    //validating config
  }
}

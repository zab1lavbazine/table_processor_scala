package loader.builder

import config.Config
import loader.Loader
import serviceBuilder.Builder

trait LoaderBuilder[T] extends Builder {
  def build(config: Config): Loader[T]
}

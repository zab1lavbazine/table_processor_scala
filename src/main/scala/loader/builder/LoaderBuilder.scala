package loader.builder

import config.Config
import loader.Loader
import serviceBuilder.Builder

trait LoaderBuilder[I, O] extends Builder {
  def build(config: Config): Loader[I , O]
}

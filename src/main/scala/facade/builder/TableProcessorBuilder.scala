package facade.builder

import config.Config
import facade.TableProcessor
import serviceBuilder.Builder

trait TableProcessorBuilder[T] extends Builder {
  def build(config: Config): TableProcessor[T]
}

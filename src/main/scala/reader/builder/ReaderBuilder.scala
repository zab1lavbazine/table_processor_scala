package reader.builder

import config.Config
import reader.Reader
import serviceBuilder.Builder

trait ReaderBuilder[T] extends Builder {
  def build(config: Config): Reader[T]
}

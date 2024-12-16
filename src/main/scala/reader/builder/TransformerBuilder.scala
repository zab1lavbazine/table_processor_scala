package reader.builder

import config.Config
import reader.TableTransformer
import serviceBuilder.Builder

trait TransformerBuilder[T] extends Builder {
  def build(config: Config): TableTransformer[T]
}

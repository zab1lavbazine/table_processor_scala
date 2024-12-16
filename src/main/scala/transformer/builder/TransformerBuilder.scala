package transformer.builder

import config.Config
import transformer.TableTransformer
import serviceBuilder.Builder

trait TransformerBuilder[T] extends Builder {
  def build(config: Config): TableTransformer[T]
}

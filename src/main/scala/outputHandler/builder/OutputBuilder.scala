package outputHandler.builder

import config.Config
import outputHandler.OutputHandler
import serviceBuilder.Builder

trait OutputBuilder[T, O] extends Builder {
  def build(config: Config): OutputHandler[T, O]
}

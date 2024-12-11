package paramHandlers.handlers

import config.Config
import config.visitor.ConfigVisitor

trait ParameterHandler {
  def handle(args: List[String], config: Config): (Config, List[String])
  def accept(visitor: ConfigVisitor): Unit
}

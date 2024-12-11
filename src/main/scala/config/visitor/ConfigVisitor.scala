package config.visitor

import paramHandlers.handlers.ParameterHandler

trait ConfigVisitor {
  def visit(handler: ParameterHandler, optionName:String, description: String): Unit
}

package paramHandlers

import config.visitor.ConfigVisitor
import paramHandlers.handlers.ParameterHandler

trait ParameterHandlerChain {

  def accept(visitor: ConfigVisitor): Unit

  def getHandlers: List[ParameterHandler]

}

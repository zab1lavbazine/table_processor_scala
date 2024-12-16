package paramHandlers

import config.visitor.ConfigVisitor
import paramHandlers.handlers.ParameterHandler

abstract class HandlerChain extends ParameterHandlerChain {

  protected val handlers : List[ParameterHandler]

  override def accept(visitor: ConfigVisitor): Unit = {
    handlers.foreach(_.accept(visitor))
  }

  override def getHandlers: List[ParameterHandler] = handlers
}

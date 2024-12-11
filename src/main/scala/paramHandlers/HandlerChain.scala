package paramHandlers

import paramHandlers.handlers.ParameterHandler

abstract class HandlerChain extends ParameterHandlerChain {

  protected val handlers : List[ParameterHandler]

  override def getHandlers: List[ParameterHandler] = handlers
}

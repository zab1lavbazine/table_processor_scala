package paramHandlers

import paramHandlers.handlers.ParameterHandler

trait ParameterHandlerChain {

  def getHandlers: List[ParameterHandler]

}

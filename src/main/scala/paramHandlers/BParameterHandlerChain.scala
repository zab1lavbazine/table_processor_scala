package paramHandlers

import paramHandlers.handlers.{FilterHandler, HeaderHandler, InputFileHandler, InputSeparatorHandler, OutputFileHandler, OutputFormatHandler, OutputSeparatorHandler, ParameterHandler, RangeHandler, StdoutHandler}


class BParameterHandlerChain ( override val handlers : List[ParameterHandler ] ) extends HandlerChain {

  override def getHandlers: List[ParameterHandler] = handlers
}

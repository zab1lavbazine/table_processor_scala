package paramHandlers

import paramHandlers.handlers.{FilterHandler, HeaderHandler, InputFileHandler, InputSeparatorHandler, OutputFileHandler, OutputFormatHandler, OutputSeparatorHandler, ParameterHandler, RangeHandler, StdoutHandler}


class BParameterHandlerChain extends HandlerChain {

  override protected val handlers: List[ParameterHandler] = List(
    new InputFileHandler(),
    new InputSeparatorHandler(),
    new OutputFileHandler(),
    new StdoutHandler(),
    new OutputFormatHandler(),
    new OutputSeparatorHandler(),
    new HeaderHandler(),
    new RangeHandler(),
    new FilterHandler()
  )

  override def getHandlers: List[ParameterHandler] = handlers
}

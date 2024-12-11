package serviceBuilder.chain

import config.Config
import serviceBuilder.Service

class DefaultSequenceChain(
                          config: Config,
                          services: List[Service[_, _]]
                          ) extends BServiceChain {

  override def execute(): Unit = {
    var input: Any = config // Placeholder for the input to the first service

    services.foreach { service =>
      input = service.asInstanceOf[Service[Any, Any]].execute(input)
    }
  }
}

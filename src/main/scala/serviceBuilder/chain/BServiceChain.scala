package serviceBuilder.chain

import config.Config
import serviceBuilder.Service

abstract class BServiceChain[Input, Output](
                                             config: Option[Config],
                                             services: List[Service[_, _]]
                                           ) extends ServiceChain {

  def getServices(): List[Service[_,_]] = services

  override def execute(): Unit = {
    if (config.isDefined) {
      executeChain(config.get.inputFile.asInstanceOf[Input])
    }
  }

  private def executeChain(initialInput: Input): Output = {
    services.foldLeft(initialInput.asInstanceOf[Any]) { (input, service) =>
      try {
        val result = service.asInstanceOf[Service[Any, Any]].execute(input)
        result
      } catch {
        case e: Exception =>
          throw new RuntimeException(s"Error executing service: ${service.getClass.getSimpleName} with error: ${e.getMessage}", e)
      }
    }.asInstanceOf[Output]
  }
}


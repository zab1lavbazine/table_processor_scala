package facade.builder
import config.Config


abstract class BTableProcessorBuilder[T] extends TableProcessorBuilder [T]{
  override def validateConfig(config: Config): Unit = {
    //validation
  }
}

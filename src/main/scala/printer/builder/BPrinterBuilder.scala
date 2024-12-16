package printer.builder
import config.Config

abstract class  BPrinterBuilder[T] extends PrinterBuilder[T] {
  override def validateConfig(config: Config): Unit = {
    // Optional validation logic
  }
}

package printer.builder

import config.Config
import printer.Printer
import serviceBuilder.Builder

trait PrinterBuilder[T] extends Builder {
  def build(config: Config) : Printer[T]
}

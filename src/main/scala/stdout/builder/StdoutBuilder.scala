package stdout.builder

import serviceBuilder.Builder
import stdout.Stdout

trait StdoutBuilder[T] extends Builder {
  def build(): Stdout[T]
}

package stdout.builder
import config.Config
import serviceBuilder.Service
import stdout.{DefaultStdout, Stdout}

class DefaultStdoutBuilder extends BStdoutBuilder[String] {


  override def build(): Stdout[String] = {
    new DefaultStdout
  }

  override def create[I, O](config: Config): Option[Service[_, _]] = {
    validateConfig(config)
    Some(build())
  }
}

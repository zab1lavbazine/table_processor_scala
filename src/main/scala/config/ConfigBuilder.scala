package config

trait ConfigBuilder {
  def parse(args: List[String]): Option[Config]
}

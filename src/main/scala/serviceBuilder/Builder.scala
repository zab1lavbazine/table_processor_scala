package serviceBuilder

import config.Config

trait Builder {
  def create[_, _] (config: Config) : Option[Service[_,_]]
  def validateConfig(config: Config): Unit
}

package serviceBuilder

import config.Config

trait Builder {
  def create[I, O] (config: Config) : Option[Service[_,_]]
  def validateConfig(config: Config): Unit
}

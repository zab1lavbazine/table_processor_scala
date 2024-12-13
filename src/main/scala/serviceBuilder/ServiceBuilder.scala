package serviceBuilder

import config.Config
import serviceBuilder.chain.ServiceChain

trait ServiceBuilder {
  def build(config: Option[Config]): ServiceChain
}

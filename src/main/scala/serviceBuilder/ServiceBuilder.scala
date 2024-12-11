package serviceBuilder

import config.Config
import serviceBuilder.chain.ServiceChain

trait ServiceBuilder {
  def build(config: Config): ServiceChain
}

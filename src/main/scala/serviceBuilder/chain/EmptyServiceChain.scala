package serviceBuilder.chain

import config.Config
import serviceBuilder.Service

class EmptyServiceChain extends BServiceChain(
  config = None, services = List()
)

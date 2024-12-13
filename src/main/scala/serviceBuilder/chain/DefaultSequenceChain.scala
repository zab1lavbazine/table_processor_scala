package serviceBuilder.chain

import config.Config
import serviceBuilder.Service

class DefaultSequenceChain(
                          config: Config,
                          services: List[Service[_,_]]
                          ) extends BServiceChain(config = Some(config), services = services)
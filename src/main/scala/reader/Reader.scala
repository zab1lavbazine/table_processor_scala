package reader

import config.Config
import models.table.Table
import serviceBuilder.Service

trait Reader[T] extends Service[Config ,Table[T]] {
}

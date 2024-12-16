package reader

import config.Config
import models.table.Table
import serviceBuilder.Service

trait Reader[T] extends Service[List[List[String]] ,Table[T]]

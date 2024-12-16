package transformer

import config.Config
import models.table.Table
import serviceBuilder.Service

trait TableTransformer[T] extends Service[List[List[String]] ,Table[T]]

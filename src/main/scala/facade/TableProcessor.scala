package facade


import models.table.Table
import serviceBuilder.Service

trait TableProcessor[T] extends Service[T, T] {
}

package CellEntity

sealed trait CellEntityType

case object Text extends CellEntityType
case object Num extends CellEntityType
case object Emp extends CellEntityType

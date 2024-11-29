package table.tableGraph

sealed trait FilterType

case object IsNotEmpty extends FilterType

case object IsEmpty extends FilterType

case object WithOperator extends FilterType
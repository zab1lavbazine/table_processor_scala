package filters

case class FilterChain(filterList: List[Filter]) extends Filter {
    override def matches(row: ArrayBuffer[T]): Boolean = {
        filterList.forall(_.matches(row))
    }
}

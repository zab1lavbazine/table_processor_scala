package filters

case class FilterChain(filterList: List[Filter]) extends Filter {
    override def matchs(row: ArrayBuffer[T]): Boolean = {
        filterList.forall(_.matches(row))
    }
}

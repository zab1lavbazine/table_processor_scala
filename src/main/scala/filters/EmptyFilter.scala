package filters


case class EmptyFilter(col : String, isEmpty: Boolean) extends Filter {

    override def matchs(): Boolean = {

    }

}

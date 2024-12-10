package printer

abstract class BasePrinter extends Printer {

    protected def buildHeader(table: Table, includeHeaders : Boolean): Option[String]

    protected def buildBody(table: Table) : Option[String]


    override def print(table: Table, includeHeaders: Boolean): String = {
        val headerStr = buildHeader(table, includeHeaders)
        val bodyStr = buildBody(table)
        headerStr + bodyStr
    }
  
}

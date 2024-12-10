package printer

class CSVPrinter(sep : CSVSeparator) extends Printer {

    override def buildBody(table: Table): Option[String] = {

    }

    override def buildHeader(table: Table, includeHeaders: Boolean) : Option[String] = {
        
    }
  
}

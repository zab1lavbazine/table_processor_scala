package printer

class MarkdownPrinter extends BasePrinter {

    override protected def buildHeader(table: Table, includeHeaders: Boolean): Option[String] = {
        if (!includeHeaders){
            return Option(Nil)
        } else {

        }
    }

    override protected def buildBody(table: Table): Option[String] = {
    }

  
}

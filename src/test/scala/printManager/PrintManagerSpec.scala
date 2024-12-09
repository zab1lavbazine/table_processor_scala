package tableManager

import models.cell.Cell
import models.cellEntity.{EmptyEntity, NumberEntity, TextEntity}
import org.scalacheck.Properties
import table.tableGraph._

class PrintManagerSpec extends Properties("printManager") {

  // Helper function to create a sample table
  private def createSampleTable(): Array[Array[Cell]] = {
    Array(
      Array(new Cell(new TextEntity("Alice")), new Cell(new NumberEntity(25))),
      Array(new Cell(new TextEntity("Bob")), new Cell(new NumberEntity(30))),
      Array(new Cell(new EmptyEntity()), new Cell(new NumberEntity(35)))
    )
  }

  property("print table in CSV format with header") = {
    val table = createSampleTable()
    val args = List("--csv", "--header")

    val csvOutput = printManager.PrintManager.printTable(table, args)
    val expectedCsv =
      """A,B
        |Alice,25
        |Bob,30
        |,35
        |""".stripMargin.trim


    csvOutput.trim == expectedCsv
  }

  property("print table in CSV format without header") = {
    val table = createSampleTable()
    val args = List("--csv")

    val csvOutput = printManager.PrintManager.printTable(table, args)
    val expectedCsv =
      """Alice,25
        |Bob,30
        |,35
        |""".stripMargin.trim

    csvOutput.trim == expectedCsv
  }

  property("print table in Markdown format with header") = {
    val table = createSampleTable()
    val args = List("--md", "--header")

    val markdownOutput = printManager.PrintManager.printTable(table, args)
    val expectedMarkdown =
      """|| A | B |
        || --- | --- |
        || Alice | 25 |
        || Bob | 30 |
        ||  | 35 |
        |""".stripMargin.trim

    markdownOutput.trim == expectedMarkdown
  }

  property("print table in Markdown format without header") = {
    val table = createSampleTable()
    val args = List("--md")

    val markdownOutput = printManager.PrintManager.printTable(table, args)
    val expectedMarkdown =
      """|| Alice | 25 |
        || Bob | 30 |
        ||  | 35 |
        |""".stripMargin.trim

    markdownOutput.trim == expectedMarkdown
  }

  property("filter table with isEmpty filter") = {
    val table = createSampleTable()
    val args = List("A", "--md")

    val output = printManager.PrintManager.filterTable(table, IsEmpty, args)
    val expectedMarkdown =
      """||  |
        |""".stripMargin.trim



    output.trim == expectedMarkdown
  }

  property("filter table with isNotEmpty filter") = {
    val table = createSampleTable()
    val args = List("B", "--csv")

    val output = printManager.PrintManager.filterTable(table, IsNotEmpty, args)
    val expectedCsv =
      """25
        |30
        |35
        |""".stripMargin.trim

    output.trim == expectedCsv
  }

  property("filter table with operator filter") = {
    val table = createSampleTable()
    val args = List("B", ">", "25", "--csv")

    val output = printManager.PrintManager.filterTable(table, WithOperator, args)
    val expectedCsv =
      """30
        |35
        |""".stripMargin.trim
 
    output.trim == expectedCsv
  }

  property("print table with range") = {
    val table = createSampleTable()
    val args = List("--range", "A1-B2", "--md", "--header")

    val output = printManager.PrintManager.printTable(table, args)
    val expectedMarkdown =
      """|| A | B |
        || --- | --- |
        || Alice | 25 |
        || Bob | 30 |
        |""".stripMargin.trim
    output.trim == expectedMarkdown
  }

  property("print empty table") = {
    val table = Array.empty[Array[Cell]]
    val args = List("--csv")

    val output = printManager.PrintManager.printTable(table, args)
    val expectedOutput = ""

    output.trim == expectedOutput
  }

  property("filter table with invalid operator") = {
    val table = createSampleTable()
    val args = List("B", "%", "25", "--csv")

    try {
      printManager.PrintManager.filterTable(table, WithOperator, args)
      false // Should throw an exception
    } catch {
      case _: IllegalArgumentException => true
    }
  }
}

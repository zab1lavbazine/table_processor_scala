package printerTests

import config.Config
import filters.{EmptyFilter, FilterChain, ValueFilter}
import mock.{MockCell, MockTable}
import models.operator.Operator
import models.separator.CSVSeparator
import org.scalatest.funsuite.AnyFunSuite
import printer.CSVPrinter

class CSVPrinterTest extends AnyFunSuite {

  test("CSVPrinter should generate header with all columns when no range is specified") {
    val config = Config(header = true, range = None, stdout = true)
    val table = MockTable(Seq(
      Seq(MockCell("A1"), MockCell("B1"), MockCell("C1")),
      Seq(MockCell("A2"), MockCell("B2"), MockCell("C2"))
    ))
    val printer = new CSVPrinter(CSVSeparator(","), config)
    val output = printer.print(table)

    val expectedOutput =
      """|A,B,C
         |A1,B1,C1
         |A2,B2,C2""".stripMargin

    assert(output == expectedOutput)
  }

  test("CSVPrinter should generate header and body for specified range") {
    val config = Config(header = true, range = Some(("B1", "C2")))
    val table = MockTable(Seq(
      Seq(MockCell("A1"), MockCell("B1"), MockCell("C1")),
      Seq(MockCell("A2"), MockCell("B2"), MockCell("C2"))
    ))
    val printer = new CSVPrinter(CSVSeparator(","), config)
    val output = printer.print(table)

    val expectedOutput =
      """|B,C
         |B1,C1
         |B2,C2""".stripMargin

    assert(output == expectedOutput)
  }

  test("CSVPrinter should handle empty table gracefully") {
    val config = Config(header = true, range = None)
    val table = MockTable(Seq.empty) // Empty table
    val printer = new CSVPrinter(CSVSeparator(","), config)
    val output = printer.print(table)

    val expectedOutput = ""

    assert(output == expectedOutput)
  }

  test("CSVPrinter should respect filters and exclude rows") {
    val config = Config(
      header = true,
      range = None,
      filters = FilterChain( List(row => row.head.toString == "Include"))
    )
    val table = MockTable(Seq(
      Seq(MockCell("Include"), MockCell("B1")),
      Seq(MockCell("Exclude"), MockCell("B2")),
      Seq(MockCell("Include"), MockCell("B3"))
    ))
    val printer = new CSVPrinter(CSVSeparator(","), config)
    val output = printer.print(table)

    val expectedOutput =
      """|A,B
         |Include,B1
         |Include,B3""".stripMargin

    assert(output == expectedOutput)
  }


  test("CSVPrinter should respect multiple filters") {
    // Configuring filters
    val config = Config(
      header = true,
      filters = FilterChain(List(
        ValueFilter(columnIndex = 1, operator = Operator.fromString("=="), value = 12.0), // Column 1 must be 12
        EmptyFilter(colIndex = 2, isEmpty = true),                 // Column 2 must be empty
        EmptyFilter(colIndex = 3, isEmpty = false)                // Column 3 must not be empty
      ))
    )

    // Initializing the CSVPrinter
    val printer = new CSVPrinter(CSVSeparator("/"), config)

    // Mock table data
    val table = MockTable(Seq(
      Seq(MockCell("Row1Col1"), MockCell(12.0), MockCell(null), MockCell("NonEmpty")), // Matches all filters
      Seq(MockCell("Row2Col1"), MockCell(12.0), MockCell(null), MockCell(null)),      // Fails last filter (Column 3 is empty)
      Seq(MockCell("Row3Col1"), MockCell(10.0), MockCell(null), MockCell("NonEmpty")), // Fails first filter (Column 1 is not 12)
      Seq(MockCell("Row4Col1"), MockCell(12.0), MockCell("NonEmpty"), MockCell("NonEmpty")) // Fails second filter (Column 2 is not empty)
    ))

    println(table.toString)

    // Generating the CSV output
    val output = printer.print(table)
    println(output)

    // Expected output with the correct header and matching rows
    val expectedOutput =
      """|A/B/C/D
         |Row1Col1/12.0//NonEmpty""".stripMargin

    // Assertion
    assert(output == expectedOutput)
  }

}

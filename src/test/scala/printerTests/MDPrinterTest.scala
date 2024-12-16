package printerTests

import config.Config
import mock.{MockCell, MockTable}
import org.scalatest.funsuite.AnyFunSuite
import printer.MarkdownPrinter

class MDPrinterTest extends AnyFunSuite {

  test("MarkdownPrinter should generate full table with header when no range is specified") {
    val config = Config(header = true, range = None)
    val table = MockTable(Seq(
      Seq(MockCell("A1"), MockCell("B1"), MockCell("C1")),
      Seq(MockCell("A2"), MockCell("B2"), MockCell("C2"))
    ))

    val printer = new MarkdownPrinter(config)
    val output = printer.execute(table)

    val expectedOutput =
      """|| A | B | C |
         || --- | --- | --- |
         || A1 | B1 | C1 |
         || A2 | B2 | C2 |""".stripMargin

    assert(output == expectedOutput)
  }

  test("MarkdownPrinter should generate table for a specified range") {
    val config = Config(header = true, range = Some(("B1", "C2")))
    val table = MockTable(Seq(
      Seq(MockCell("A1"), MockCell("B1"), MockCell("C1")),
      Seq(MockCell("A2"), MockCell("B2"), MockCell("C2"))
    ))

    val printer = new MarkdownPrinter(config)
    val output = printer.execute(table)

    val expectedOutput =
      """|| B | C |
         || --- | --- |
         || B1 | C1 |
         || B2 | C2 |""".stripMargin

    assert(output == expectedOutput)
  }

  test("MarkdownPrinter should handle empty table gracefully") {
    val config = Config(header = true, range = None)
    val table = MockTable(Seq.empty) // Empty table

    val printer = new MarkdownPrinter(config)
    val output = printer.execute(table)

    val expectedOutput = ""

    assert(output == expectedOutput)
  }

  test("MarkdownPrinter should generate body without a header when header is false") {
    val config = Config(header = false, range = None)
    val table = MockTable(Seq(
      Seq(MockCell("A1"), MockCell("B1"), MockCell("C1")),
      Seq(MockCell("A2"), MockCell("B2"), MockCell("C2"))
    ))

    val printer = new MarkdownPrinter(config)
    val output = printer.execute(table)

    val expectedOutput =
      """|| A1 | B1 | C1 |
         || A2 | B2 | C2 |""".stripMargin

    assert(output == expectedOutput)
  }
}

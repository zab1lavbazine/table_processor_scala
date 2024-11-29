package tableManager

import cell.Cell
import cellEntity.TextEntity
import org.scalacheck.Properties

class FileManagerSpec extends Properties("fileManager") {

  property("export table as CSV with header") = {
    val table = Map(
      "A" -> Map(1 -> new Cell(new TextEntity("Alice")), 2 -> new Cell(new TextEntity("Bob"))),
      "B" -> Map(1 -> new Cell(new TextEntity("25")), 2 -> new Cell(new TextEntity("30")))
    )
    val flags = List("--csv", "--header")

    val exportedCsv = fileManager.FileManager.exportTable(table, flags)
    val expectedCsv = "A,B\nAlice,25\nBob,30\n"

    exportedCsv == expectedCsv
  }

  property("export table as CSV without header") = {
    val table = Map(
      "A" -> Map(1 -> new Cell(new TextEntity("Alice")), 2 -> new Cell(new TextEntity("Bob"))),
      "B" -> Map(1 -> new Cell(new TextEntity("25")), 2 -> new Cell(new TextEntity("30")))
    )
    val flags = List("--csv")

    val exportedCsv = fileManager.FileManager.exportTable(table, flags)
    val expectedCsv = "Alice,25\nBob,30\n"

    exportedCsv == expectedCsv
  }

  property("export table as Markdown with header") = {
    val table = Map(
      "A" -> Map(1 -> new Cell(new TextEntity("Alice")), 2 -> new Cell(new TextEntity("Bob"))),
      "B" -> Map(1 -> new Cell(new TextEntity("25")), 2 -> new Cell(new TextEntity("30")))
    )
    val flags = List("--md", "--header")

    val exportedMarkdown = fileManager.FileManager.exportTable(table, flags)
    val expectedMarkdown =
      """|| A | B |
        || --- | --- |
        || Alice | 25 |
        || Bob | 30 |
        """.stripMargin.trim
    exportedMarkdown.trim == expectedMarkdown
  }

  property("export table as Markdown without header") = {
    val table = Map(
      "A" -> Map(1 -> new Cell(new TextEntity("Alice")), 2 -> new Cell(new TextEntity("Bob"))),
      "B" -> Map(1 -> new Cell(new TextEntity("25")), 2 -> new Cell(new TextEntity("30")))
    )
    val flags = List("--md")

    val exportedMarkdown = fileManager.FileManager.exportTable(table, flags)
    val expectedMarkdown =
      """|| Alice | 25 |
        || Bob | 30 |
        |""".stripMargin.trim

    exportedMarkdown.trim == expectedMarkdown
  }

  property("export empty table as CSV with header") = {
    val table = Map[String, Map[Int, Cell]]()
    val flags = List("--csv", "--header")

    val exportedCsv = fileManager.FileManager.exportTable(table, flags)
    val expectedCsv = "\n"

    exportedCsv == expectedCsv
  }

  property("export empty table as Markdown without header") = {
    val table = Map[String, Map[Int, Cell]]()
    val flags = List("--md")

    val exportedMarkdown = fileManager.FileManager.exportTable(table, flags)
    val expectedMarkdown = ""

    exportedMarkdown == expectedMarkdown
  }
}

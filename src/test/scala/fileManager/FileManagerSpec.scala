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


  property("import table with custom separator") = {
    val testFileContent =
      """A;B;C
        |1;Alice;25
        |2;Bob;30
        |""".stripMargin

    val filePath = "test_file.csv"
    writeToFile(filePath, testFileContent)

    val (header, rows) = fileManager.FileManager.importTable(filePath, separator = ";")

    val expectedHeader = Array("A", "B", "C")
    val expectedRows = Map(
      1 -> List("1", "Alice", "25"),
      2 -> List("2", "Bob", "30")
    )

    println(s"HEADER: $header")
    println(s"Rows: $rows")

    header.sameElements(expectedHeader) && rows == expectedRows
}

property("import table with missing values") = {
    val testFileContent =
      """A,B,C
        |1,Alice,
        |2,Bob,30
        |""".stripMargin

    val filePath = "test_missing_values.csv"
    writeToFile(filePath, testFileContent)

    val (header, rows) = fileManager.FileManager.importTable(filePath, separator = ",")
    
    val expectedHeader = Array("A", "B", "C")
    val expectedRows = Map(
      1 -> List("1", "Alice", ""),
      2 -> List("2", "Bob", "30")
    )

    header.sameElements(expectedHeader) && rows == expectedRows
  }


 property("import table with empty file") = {
    val testFileContent = ""
    val filePath = "test_empty_file.csv"
    writeToFile(filePath, testFileContent)

    try {
      fileManager.FileManager.importTable(filePath, separator = ",")
      false // should not reach this point
    } catch {
      case e: IllegalArgumentException => e.getMessage == "File is empty"
    }
  }

  property("import table with non-standard header format") = {
    val testFileContent =
      """Name,Age
        |Alice,25
        |Bob,30
        |""".stripMargin

    val filePath = "test_non_standard_header.csv"
    writeToFile(filePath, testFileContent)

    val (header, rows) = fileManager.FileManager.importTable(filePath, separator = ",")
    

    val expectedRows = Map(
      1 -> List("Name", "Age"),
      2 -> List("Alice", "25"),
      3 -> List("Bob", "30")
    )

    println(s"Expected rows: $rows")

    rows == expectedRows
  }



def writeToFile(filePath: String, content: String): Unit = {
  import java.nio.file.{Files, Paths}
  import java.nio.charset.StandardCharsets
  Files.write(Paths.get(filePath), content.getBytes(StandardCharsets.UTF_8))
}


}

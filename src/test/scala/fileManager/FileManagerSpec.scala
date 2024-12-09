package tableManager

import models.cell.Cell
import models.cellEntity.TextEntity
import org.scalacheck.Properties

import scala.collection.mutable

class FileManagerSpec extends Properties("fileManager") {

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
    val expectedRows = mutable.HashMap(
      1 -> List("1", "Alice", "25"),
      2 -> List("2", "Bob", "30")
    )

    // Validate the header
    val headerMatches = header.sameElements(expectedHeader)

    // Validate the rows
    val rowsMatch = rows == expectedRows

    headerMatches && rowsMatch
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
    val expectedRows = mutable.HashMap(
      1 -> List("1", "Alice", ""),
      2 -> List("2", "Bob", "30")
    )

    // Validate the header
    val headerMatches = header.sameElements(expectedHeader)

    // Validate the rows
    val rowsMatch = rows == expectedRows

    headerMatches && rowsMatch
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

    println(s"Rows: $rows")

    val expectedRows = mutable.HashMap(
      1 -> List("Name", "Age"),
      2 -> List("Alice", "25"),
      3 -> List("Bob", "30")
    )

    // Validate the rows
    val rowsMatch = rows == expectedRows
    rowsMatch
  }

  def writeToFile(filePath: String, content: String): Unit = {
    import java.nio.file.{Files, Paths}
    import java.nio.charset.StandardCharsets
    Files.write(Paths.get(filePath), content.getBytes(StandardCharsets.UTF_8))
  }
}

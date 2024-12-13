package reader

import config.Config
import models.cell.Cell
import models.table.Table
import models.supportModels.CSVSeparator
import org.scalatest.funsuite.AnyFunSuite

import java.io.{File, FileNotFoundException, PrintWriter}

class CSVReaderTest extends AnyFunSuite {

  private val testFilePath = "test.csv"

  // Utility function to create a test CSV file
  private def createTestFile(content: String): Unit = {
    val file = new PrintWriter(new File(testFilePath))
    file.write(content)
    file.close()
  }

  // Utility function to delete the test CSV file
  private def deleteTestFile(): Unit = {
    new File(testFilePath).delete()
  }

  test("CSVReader should correctly read a valid CSV file") {
    val csvContent =
      """|A,B,C
         |1,2,3
         |4,5,6""".stripMargin
    createTestFile(csvContent)

    val config = Config(inputFile = Some(testFilePath))
    val reader = new CSVReader(CSVSeparator(","))

    val table: Table[Cell] = reader.execute(config)
    val rawTable = table.getTable

    assert(table.getRowCount == 3)
    assert(table.getColumnCount == 3)
    assert(rawTable(0)(0).toString == "A")
    assert(rawTable(2)(2).toString == "6.0")

    deleteTestFile()
  }

  test("CSVReader should handle empty cells correctly") {
    val csvContent =
      """|A,B,C
         |1,,3
         |,5,6""".stripMargin
    createTestFile(csvContent)

    val config = Config(inputFile = Some(testFilePath))
    val reader = new CSVReader(CSVSeparator(","))

    val table: Table[Cell] = reader.execute(config)
    val rawTable = table.getTable

    assert(table.getRowCount == 3)
    assert(table.getColumnCount == 3)
    assert(rawTable(0)(1).content.isInstanceOf[models.cellEntity.TextEntity])
    assert(rawTable(1)(0).content.isInstanceOf[models.cellEntity.NumberEntity])

    deleteTestFile()
  }

  test("CSVReader should throw an error for missing file") {
    val config = Config(inputFile = Some("nonexistent.csv"))
    val reader = new CSVReader(CSVSeparator(","))

    val thrown = intercept[FileNotFoundException] {
      reader.execute(config)
    }
    assert(thrown.getMessage == "No such file or directory")
  }

  test("CSVReader should correctly parse numbers and text") {
    val csvContent =
      """|123,Hello,456.78
         |789,World,0""".stripMargin
    createTestFile(csvContent)

    val config = Config(inputFile = Some(testFilePath))
    val reader = new CSVReader(CSVSeparator(","))

    val table: Table[Cell] = reader.execute(config)
    val rawTable = table.getTable

    assert(rawTable(0)(0).content.toString == "123.0")
    assert(rawTable(0)(1).content.toString == "Hello")
    assert(rawTable(0)(2).content.toString == "456.78")
    assert(rawTable(1)(2).content.toString == "0.0")

    deleteTestFile()
  }

  test("CSVReader should handle an empty file gracefully") {
    val csvContent = ""
    createTestFile(csvContent)

    val config = Config(inputFile = Some(testFilePath))
    val reader = new CSVReader(CSVSeparator(","))

    val table: Table[Cell] = reader.execute(config)

    assert(table.getRowCount == 0)
    assert(table.getColumnCount == 0)

    deleteTestFile()
  }
}

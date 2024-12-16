package loaderTest

import loader.CSVFileLoader
import models.supportModels.{CSVSeparator, Separator}
import org.scalatest.funsuite.AnyFunSuite

import java.io.{File, PrintWriter}

class CSVLoaderTest extends AnyFunSuite {

  val separator: CSVSeparator = CSVSeparator(",")
  val loader = new CSVFileLoader(separator)

  // Helper method to create temporary files for testing
  private def createTempFile(content: String): File = {
    val tempFile = File.createTempFile("test_csv_loader", ".csv")
    tempFile.deleteOnExit() // Ensure the file is deleted after the test
    val writer = new PrintWriter(tempFile)
    writer.write(content)
    writer.close()
    tempFile
  }

  // Positive Tests

  test("execute should correctly parse a valid CSV file") {
    val csvContent =
      """1,Hello,3.5
        |2,World,4.0
        |3,Test,5.5""".stripMargin

    val tempFile = createTempFile(csvContent)
    val result = loader.execute(Some(tempFile.getAbsolutePath))

    assert(result == List(
      List("1", "Hello", "3.5"),
      List("2", "World", "4.0"),
      List("3", "Test", "5.5")
    ))
  }

  test("execute should handle a CSV file with empty fields") {
    val csvContent =
      """1,,3.5
        |,World,
        |3,,5.5""".stripMargin

    val tempFile = createTempFile(csvContent)
    val result = loader.execute(Some(tempFile.getAbsolutePath))

    assert(result == List(
      List("1", "", "3.5"),
      List("", "World", ""),
      List("3", "", "5.5")
    ))
  }

  test("execute should handle a CSV file with a different separator") {
    val semicolonSeparator = CSVSeparator(";")
    val customLoader = new CSVFileLoader(semicolonSeparator)

    val csvContent =
      """1;Hello;3.5
        |2;World;4.0""".stripMargin

    val tempFile = createTempFile(csvContent)
    val result = customLoader.execute(Some(tempFile.getAbsolutePath))

    assert(result == List(
      List("1", "Hello", "3.5"),
      List("2", "World", "4.0")
    ))
  }

  test("execute should return an empty list for an empty file") {
    val tempFile = createTempFile("")
    val result = loader.execute(Some(tempFile.getAbsolutePath))
    assert(result.isEmpty)
  }

  test("execute should handle a file with only header row") {
    val csvContent = "Column1,Column2,Column3"
    val tempFile = createTempFile(csvContent)
    val result = loader.execute(Some(tempFile.getAbsolutePath))

    assert(result == List(
      List("Column1", "Column2", "Column3")
    ))
  }

  // Negative Tests

  test("execute should return an empty list for a non-existent file") {
    val result = loader.execute(Some("non_existent_file.csv"))
    assert(result.isEmpty)
  }

  test("execute should throw an exception for a null input") {
    val exception = intercept[NoSuchElementException] {
      loader.execute(None)
    }
    assert(exception.getMessage.contains("None.get"))
  }


  test("execute should handle special characters in CSV content and check row consistency") {
    val csvContent =
      """1,"Hello World"
        |2,"quoteExample"""".stripMargin

    val tempFile = createTempFile(csvContent)
    val result = loader.execute(Some(tempFile.getAbsolutePath))

    // Check that each row has the same number of columns
    val columnCounts = result.map(_.length)
    assert(columnCounts.distinct.size == 1, s"Inconsistent row lengths: ${columnCounts.mkString(", ")}")

    // Ensure that special characters are preserved
    assert(result == List(
      List("1", "\"Hello World\""),
      List("2", "\"quoteExample\"")
    ))
  }

}

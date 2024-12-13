package outputHandler

import config.Config
import org.scalatest.funsuite.AnyFunSuite
import java.io.{File, FileReader, BufferedReader}

class DefaultOutputHandlerTest extends AnyFunSuite {

  private val testFilePath = "test_output.txt"

  // Utility function to read file content
  private def readFile(filePath: String): String = {
    val reader = new BufferedReader(new FileReader(filePath))
    val content = Iterator.continually(reader.readLine()).takeWhile(_ != null).mkString("\n")
    reader.close()
    content
  }

  // Utility function to delete the test file
  private def deleteTestFile(): Unit = {
    new File(testFilePath).delete()
  }

  test("DefaultOutputHandler should write content to a file") {
    // Setup
    val config = Config(outputFile = Some(testFilePath))
    val handler = new DefaultOutputHandler(config)

    val inputContent = "Hello, this is a test!"

    // Execute
    val result = handler.execute(inputContent)

    // Verify
    val writtenContent = readFile(testFilePath)
    assert(writtenContent == inputContent)
    assert(result == inputContent)

    deleteTestFile()
  }

  test("DefaultOutputHandler should handle missing output file gracefully") {
    // Setup
    val config = Config(outputFile = None)
    val handler = new DefaultOutputHandler(config)

    val inputContent = "Hello, this is a test!"

    // Execute and Verify
    val thrown = intercept[NoSuchElementException] {
      handler.execute(inputContent)
    }
    assert(thrown.getMessage == "None.get")
  }

  test("DefaultOutputHandler should handle file write errors gracefully") {
    // Setup
    val invalidPath = "/invalid/path/test_output.txt"
    val config = Config(outputFile = Some(invalidPath))
    val handler = new DefaultOutputHandler(config)

    val inputContent = "This will fail to write."

    // Execute
    val result = handler.execute(inputContent)

    // Verify
    assert(result == inputContent) // Should still return the input
    assert(!new File(invalidPath).exists) // File should not be created
  }
}

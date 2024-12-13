package outputHandler

import config.Config

import java.io.{File, FileWriter}

class DefaultOutputHandler(config: Config) extends BOutputHandler[String, String] {

  override def execute(input: String): String = write(input)

  override def write(content: String): String = {
    val outputFileName = config.outputFile.get
    try {
      val fileWriter = new FileWriter(new File(outputFileName))
      fileWriter.write(content)
      fileWriter.close()
    } catch {
      case e: Exception =>
        println(s"Error while writing in file: ${e.getMessage}")
    }
    // return content for the next service / stdout service
    content
  }

}

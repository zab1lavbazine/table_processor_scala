package outputHandler

import java.io.{FileWriter,BufferedWriter,File}

class FileOutputHandler(path: String) extends OutputHandler {
    private val file = new File(path).getAbsoluteFile

    override def write(content: String): Unit = {
        val outputWriter = new BufferedWriter(new FileWriter(file))
        try {
            outputWriter.write(content)
            outputWriter.flush()
        } catch (e : Exception) {
            println(s"Error saving in file: ${file.getName()}, error: ${e.message}")
        } finally {
            outputWriter.close()
        }
    }
}

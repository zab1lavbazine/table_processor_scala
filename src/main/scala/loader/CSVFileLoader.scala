package loader

import models.supportModels.Separator

import scala.io.Source
import scala.util.{Success, Using}

class CSVFileLoader(separator: Separator) extends BLoader {

  override def execute(input: Option[String]): List[List[String]] = {
    val fileName = input.get
    println("executing file loader")

    Using(Source.fromFile(fileName)) { source =>
      source.getLines()
        .map(_.split(separator.getSeparator).toList) // Split each line by the separator
        .toList                         // Convert iterator to a list
    } match {
      case Success(data) => data
      case _ =>
        println(s"Failed to process file: $fileName")
        List.empty
    }
  }
}

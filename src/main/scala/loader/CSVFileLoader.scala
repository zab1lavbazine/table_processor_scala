package loader

import models.separator.Separator
import scala.io.Source
import scala.util.{Success, Using}

class CSVFileLoader(separator: Separator) extends BLoader[Option[String], List[List[String]]] {

  override def execute(input: Option[String]): List[List[String]] = {
    val fileName = input.get

    Using(Source.fromFile(fileName)) { source =>
      val lines = source.getLines().toList

      val maxColumns = lines.map(_.split(separator.getSeparator, -1).length).max

      val table = lines.map(_.split(separator.getSeparator, -1).toList)
      // check if table has the same amount of columns in the row, if one has size -1 -> the last element is empty
      validateTableConsistency(table, maxColumns)

      val resultTable = table.map { row =>
        if (row.length == maxColumns - 1) row :+ "" // Append EMPTY element if the last column is missing
        else row
      }

      resultTable
    } match {
      case Success(data) => data
      case _ =>
        println(s"Failed to process file: $fileName")
        List.empty
    }
  }


  private def validateTableConsistency(table: List[List[String]], maxColumns: Int): Unit = {
    table.zipWithIndex.foreach { case (row, rowIndex) =>
      if (row.length < maxColumns - 1) {
        throw new IllegalArgumentException(
          s"Row $rowIndex has invalid length: ${row.length}. " +
            s"Expected at least ${maxColumns - 1} or $maxColumns columns."
        )
      }
    }
  }
}


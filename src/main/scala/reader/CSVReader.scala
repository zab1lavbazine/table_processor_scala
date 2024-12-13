package reader

import config.Config
import models.cell.Cell
import models.cellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}
import models.supportModels.CSVSeparator
import models.table.Table

import java.io.FileNotFoundException
import scala.io.{BufferedSource, Source}



class CSVReader(separator: CSVSeparator) extends BReader[Cell] {

  override def execute(config: Config): Table[Cell] = {
    // Read and parse rows

    config.inputFile.getOrElse {
      throw new IllegalArgumentException("Input file path is not specified in the configuration.")
    }
    parseTable(config)
  }

  private def parseTable(config: Config): Table[Cell] = {
    val filePath = config.inputFile.get

    var input: BufferedSource = null
    try {
     input = Source.fromFile(filePath)
    } catch {
      case _: FileNotFoundException => throw new FileNotFoundException("No such file or directory")
    }

    val parsedRows = input.getLines().filter(_.trim.nonEmpty).map { line =>
      line.split(separator.value).map(_.trim).toList
    }.toList

    val numRows = parsedRows.length
    val numCols = if (parsedRows.nonEmpty) parsedRows.head.length else 0

    // Initialize the table
    val table = new Table[Cell](numRows, numCols)
    val rawTable = table.getTable

    parsedRows.zipWithIndex.foreach { case (row, rowIndex) =>
      row.zipWithIndex.foreach { case (content, colIndex) =>
        val cellEntity = parseCellEntity(content)
        val id = generateCellId(rowIndex, colIndex)
        rawTable(rowIndex)(colIndex) = Cell(content = cellEntity, id = Some(id))
      }
    }

    table
  }

  // Parses the content of a cell and returns a corresponding CellEntity
  private def parseCellEntity(value: String): CellEntity = {
    if (value.trim.isEmpty) {
      EmptyEntity()
    } else if (value.matches("-?\\d+(\\.\\d+)?")) { // Matches integers and floating-point numbers
       NumberEntity(value.toDouble)
    } else {
       TextEntity(value)
    }
  }

  // Generates a unique cell ID in the format similar to Excel (e.g., A1, B2)
  private def generateCellId(rowIndex: Int, colIndex: Int): String = {
    val column = getExcelColumn(colIndex)
    val row = rowIndex + 1 // Excel rows are 1-based
    s"$column$row"
  }

  // Converts a column index into Excel-style column name (e.g., 0 -> A, 27 -> AA)
  private def getExcelColumn(colIndex: Int): String = {
    var index = colIndex
    val column = new StringBuilder

    while (index >= 0) {
      column.insert(0, (index % 26 + 'A').toChar)
      index = index / 26 - 1
    }
    column.toString
  }

}

package transformer

import config.Config
import models.cell.Cell
import models.cellEntity.{CellEntity, EmptyEntity, NumberEntity, TextEntity}
import models.supportModels.CSVSeparator
import models.table.Table

import java.io.FileNotFoundException
import scala.io.{BufferedSource, Source}



class DefaultTableTransformer extends BTableTransformer[Cell] {

  override def execute(input: List[List[String]]): Table[Cell] = {
    if (input == null) throw new IllegalArgumentException("Table cannot be null")
    parseTable(input)
  }

  private def parseTable(input: List[List[String]]): Table[Cell] = {

    val numRows = input.length
    val numCols = if (input.nonEmpty) input.head.length else 0

    // Initialize the table
    val table = new Table[Cell](numRows, numCols)
    val rawTable = table.getTable

    input.zipWithIndex.foreach { case (row, rowIndex) =>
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

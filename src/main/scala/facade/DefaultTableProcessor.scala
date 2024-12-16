package facade

import config.Config
import models.cell.Cell
import models.cellEntity.{NumberEntity, TextEntity}
import models.position.PointsPosition
import models.table.Table
import services.evaluatorService.EvaluatorService
import services.formulaParserService.FormulaParserService
import services.tableGraphService.TableGraphService
import services.tableService.TableService

class DefaultTableProcessor(
                           tableService: TableService[Cell],
                           tableGraphService: TableGraphService,
                           evaluationService: EvaluatorService,
                           formulaParserTreeService: FormulaParserService
                           ) extends BTableProcessor[Table[Cell]] {


  override def execute(table: Table[Cell]): Table[Cell] = {
    tableService.setTable(table)
    processTable()
    table
  }


  private def processTable(): Unit = {
    // getting raw table like Array[Array[]]
    val rawTable = tableService.getTable.getTable

    for (rowIndex <- rawTable.indices) {
      for (colIndex <- rawTable(rowIndex).indices) {
        val cell = tableService.getCell(PointsPosition(rowIndex, colIndex))

        cell.content match {
          case formula: TextEntity if isFormula(formula.getContent) =>
            // Parse the formula into a parse tree
            val parseTree = formulaParserTreeService.buildParseTree(formula.getContent)
            val result = evaluationService.evaluate(parseTree)
            val relations = evaluationService.getRelations


            val childId = cell.id
            val relationSuccess = relations.forall{ parentReference =>
              val parentId = parentReference
              tableGraphService.addRelation(parentId = parentId, childId = childId.get)
            }

            if (!relationSuccess){
              throw new IllegalStateException(s"Cycle detected when adding relations for cell ${cell.id.get}")
            }

            tableService.setCell(result.copy(id = cell.id), PointsPosition(rowIndex, colIndex))
          case _ => // Do nothing for non-formula cells
        }
      }
    }
  }

  private def isFormula(value: String): Boolean = {
    // Regular expression to detect references like A1, B2, AA10, etc.
    val cellReferencePattern = """[A-Z]+[0-9]+""".r

    // Check for the presence of mathematical operators or cell references
    value.contains("+") ||
      value.contains("-") ||
      value.contains("*") ||
      value.contains("/") ||
      cellReferencePattern.findFirstIn(value).isDefined
  }

}

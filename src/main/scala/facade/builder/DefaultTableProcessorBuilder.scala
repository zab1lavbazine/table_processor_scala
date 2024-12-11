package facade.builder

import config.Config
import facade.{DefaultTableProcessor, TableProcessor}
import models.TableGraph.TableGraph
import models.cell.Cell
import models.table.Table
import serviceBuilder.Service
import services.cellService.CellServiceImpl
import services.evaluatorService.EvaluatorServiceImpl
import services.formulaParserService.FormulaParserServiceImpl
import services.positionService.PositionServiceImpl
import services.tableGraphService.{TableGraphService, TableGraphServiceImpl}
import services.tableService.BTableServiceImpl

class DefaultTableProcessorBuilder extends BTableProcessorBuilder [Table[Cell]]{

  override def create[I, O](config: Config): Option[Service[_, _]] = {
    validateConfig(config)
    Some(build())
  }


  override def build(): TableProcessor[Table[Cell]] = {
    val tableService = new BTableServiceImpl(new PositionServiceImpl, new Table[Cell]())
    val tableGraphService = new TableGraphServiceImpl(new TableGraph)
    val evaluatorService = new EvaluatorServiceImpl[Cell](new CellServiceImpl(), tableService)
    val formulaParserService = new FormulaParserServiceImpl

    new DefaultTableProcessor( tableService, tableGraphService, evaluatorService, formulaParserService )
  }

}

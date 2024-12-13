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
import services.tableGraphService.TableGraphServiceImpl
import services.tableService.TableServiceImpl

class DefaultTableProcessorBuilder extends BTableProcessorBuilder [Table[Cell]]{

  override def create[I, O](config: Config): Option[Service[_, _]] = {
    validateConfig(config)
    Some(build(config))
  }


  override def build(config: Config): TableProcessor[Table[Cell]] = {
    val tableService = new TableServiceImpl(new PositionServiceImpl, new Table[Cell]())
    val tableGraphService = new TableGraphServiceImpl(new TableGraph)
    val evaluatorService = new EvaluatorServiceImpl[Cell](new CellServiceImpl(), tableService)
    val formulaParserService = new FormulaParserServiceImpl

    new DefaultTableProcessor( tableService, tableGraphService, evaluatorService, formulaParserService )
  }

}

package services.formulaParserService

import models.pnode.PNode

trait FormulaParserService {
  def buildParseTree(formula: String): PNode
}

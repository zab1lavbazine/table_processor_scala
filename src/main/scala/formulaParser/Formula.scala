package formulaParser


class Formula(private var _formula : PNode = null) {

  def setFormula(otherFormula: PNode): Unit = {
    _formula = otherFormula
  }

  def getFormula: PNode = {
    _formula
  }
}

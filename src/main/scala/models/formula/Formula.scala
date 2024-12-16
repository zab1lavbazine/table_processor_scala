package models.formula

import models.pnode.PNode

case class Formula(formula: Option[PNode] = None) {

  // Update the formula and return a new Formula instance
  def withFormula(newFormula: PNode): Formula = {
    this.copy(formula = Some(newFormula))
  }

  // Retrieve the formula or throw an exception if not set
  def getFormula: PNode = {
    formula.getOrElse(throw new IllegalStateException("Formula is not set"))
  }
}

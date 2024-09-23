package FormulaParser


import org.scalacheck.Properties

case object FormulaParserSpec extends Properties("FormulaParser") {

  property("parse") = {
    val formulaParser = FormulaParser
    val rootNode = formulaParser.buildParseTree("A1 + B2")
    rootNode.toString == "(A1 + B2)"
    val rootNode2 = formulaParser.buildParseTree("A1 + B2 * C3")
    rootNode2.toString == "(A1 + (B2 * C3))"
    val rootNode3 = formulaParser.buildParseTree("12 + 15 * 3")
    rootNode3.toString == "(12 + (15 * 3))"
    val rootNode4 = formulaParser.buildParseTree("12 + \"hello\" + 23 * 3")
    rootNode4.toString == "((12 + \"hello\") + (23 * 3))"
  }

}
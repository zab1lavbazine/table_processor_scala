package FormulaParser


import org.scalacheck.{Prop, Properties}

case object FormulaParserSpec extends Properties("FormulaParser") {

    property("Check build parse tree") = {
        val formulaParser = FormulaParser
        val rootNode = formulaParser.buildParseTree("12 + \"hello\"")
        println(rootNode)

    }
}
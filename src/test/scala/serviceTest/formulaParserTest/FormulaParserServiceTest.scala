package serviceTest.formulaParserTest

import org.scalatest.funsuite.AnyFunSuite
import services.formulaParserService.FormulaParserServiceImpl

class FormulaParserServiceTest extends AnyFunSuite {

  val formulaParser = new FormulaParserServiceImpl

  // Positive Tests

  test("buildParseTree should correctly parse a simple addition formula") {
    val formula = "2 + 3"
    val tree = formulaParser.buildParseTree(formula)

    assert(tree.value == "+")
    assert(tree.leftNode.get.value == "2")
    assert(tree.rightNode.get.value == "3")
  }

  test("buildParseTree should correctly parse a formula with multiplication and addition") {
    val formula = "2 + 3 * 4"
    val tree = formulaParser.buildParseTree(formula)

    assert(tree.value == "+")
    assert(tree.leftNode.get.value == "2")
    assert(tree.rightNode.get.value == "*")
    assert(tree.rightNode.get.leftNode.get.value == "3")
    assert(tree.rightNode.get.rightNode.get.value == "4")
  }

  test("buildParseTree should correctly parse a formula with parentheses") {
    val formula = "(2 + 3) * 4"
    val tree = formulaParser.buildParseTree(formula)

    assert(tree.value == "*")
    assert(tree.leftNode.get.value == "+")
    assert(tree.leftNode.get.leftNode.get.value == "2")
    assert(tree.leftNode.get.rightNode.get.value == "3")
    assert(tree.rightNode.get.value == "4")
  }

  test("buildParseTree should correctly parse a formula with strings") {
    val formula = "\"hello\" + \"world\""
    val tree = formulaParser.buildParseTree(formula)

    assert(tree.value == "+")
    assert(tree.leftNode.get.value == "\"hello\"")
    assert(tree.rightNode.get.value == "\"world\"")
  }

  test("buildParseTree should correctly parse a formula with negative numbers") {
    val formula = "-5 + 3"
    val tree = formulaParser.buildParseTree(formula)

    assert(tree.value == "+")
    assert(tree.leftNode.get.value == "-")
    assert(tree.leftNode.get.rightNode.get.value == "5")
    assert(tree.rightNode.get.value == "3")
  }

  test("buildParseTree should correctly parse a formula with a complex nested structure") {
    val formula = "((1 + 2) * (3 - 4)) / 5"
    val tree = formulaParser.buildParseTree(formula)

    assert(tree.value == "/")
    assert(tree.rightNode.get.value == "5")

    val leftTree = tree.leftNode.get
    assert(leftTree.value == "*")
    assert(leftTree.leftNode.get.value == "+")
    assert(leftTree.leftNode.get.leftNode.get.value == "1")
    assert(leftTree.leftNode.get.rightNode.get.value == "2")
    assert(leftTree.rightNode.get.value == "-")
    assert(leftTree.rightNode.get.leftNode.get.value == "3")
    assert(leftTree.rightNode.get.rightNode.get.value == "4")
  }

  // Negative Tests

  test("buildParseTree should throw an exception for unbalanced parentheses") {
    val formula = "(2 + 3"
    val exception = intercept[IllegalArgumentException] {
      formulaParser.buildParseTree(formula)
    }
    assert(exception.getMessage.contains("Unbalanced parentheses"))
  }

  test("buildParseTree should throw an exception for invalid characters") {
    val formula = "2 + $"
    val exception = intercept[IllegalArgumentException] {
      formulaParser.buildParseTree(formula)
    }
    assert(exception.getMessage.contains("Unexpected character in formula"))
  }

  test("buildParseTree should throw an exception for empty formula") {
    val formula = ""
    val exception = intercept[IllegalArgumentException] {
      formulaParser.buildParseTree(formula)
    }
    assert(exception.getMessage.contains("Empty formula"))
  }

  test("buildParseTree should throw an exception for formula starting with operator") {
    val formula = "*2 + 3"
    val exception = intercept[IllegalArgumentException] {
      formulaParser.buildParseTree(formula)
    }
    assert(exception.getMessage.contains("Unexpected character in formula"))
  }

  test("buildParseTree should throw an exception for incomplete formulas") {
    val formula = "2 +"
    val exception = intercept[IllegalArgumentException] {
      formulaParser.buildParseTree(formula)
    }
    assert(exception.getMessage.contains("Incomplete formula: missing term"))
  }

  test("buildParseTree should correctly handle formulas with spaces inside strings") {
    val formula = "\"hello world\" + 5"
    val tree = formulaParser.buildParseTree(formula)

    assert(tree.value == "+")
    assert(tree.leftNode.get.value == "\"hello world\"")
    assert(tree.rightNode.get.value == "5")
  }

  test("buildParseTree should correctly handle formulas with multiple operators of the same precedence") {
    val formula = "1 + 2 + 3"
    val tree = formulaParser.buildParseTree(formula)

    assert(tree.value == "+")
    assert(tree.leftNode.get.value == "+")
    assert(tree.leftNode.get.leftNode.get.value == "1")
    assert(tree.leftNode.get.rightNode.get.value == "2")
    assert(tree.rightNode.get.value == "3")
  }
}

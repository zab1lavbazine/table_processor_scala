package services.formulaParserService

import models.pnode.PNode

class FormulaParserServiceImpl extends FormulaParserService {

  // Remove spaces while preserving spaces within quotes
  private def removeSpaces(formula: String): String = {
    val result = new StringBuilder
    var insideString = false
    for (ch <- formula) {
      if (ch == '"') {
        insideString = !insideString
      }
      if (!ch.isWhitespace || insideString) {
        result += ch
      }
    }
    result.toString()
  }

  // Check if a character is an operator
  private def isOperator(sym: Char): Boolean = sym match {
    case '*' | '+' | '-' | '/' => true
    case _ => false
  }

  // Build the parse tree for a formula
  def buildParseTree(formula: String): PNode = {
    if (formula.isEmpty){ throw new IllegalArgumentException("Empty formula")}
    val cleanedFormula = removeSpaces(formula)
    val (node, _) = parseExpression(cleanedFormula, 0, cleanedFormula.length)
    node
  }

  // Parse an expression: handles + and -
  private def parseExpression(formula: String, index: Int, length: Int): (PNode, Int) = {
    if (index >= length) {
      throw new IllegalArgumentException("Incomplete formula: missing expression")
    }
    var i = index
    var (left, newIndex) = parseTerm(formula, i, length)
    i = newIndex

    while (i < length && (formula(i) == '+' || formula(i) == '-')) {
      val op = formula(i).toString
      i += 1
      val (right, nextIndex) = parseTerm(formula, i, length)
      i = nextIndex
      left = PNode(value = op, leftNode = Some(left), rightNode = Some(right))
    }

    (left, i)
  }

  // Parse a term: handles * and /
  private def parseTerm(formula: String, index: Int, length: Int): (PNode, Int) = {
    if (index >= length) {
      throw new IllegalArgumentException("Incomplete formula: missing term")
    }
    var i = index
    var (left, newIndex) = parseFactor(formula, i, length)
    i = newIndex

    while (i < length && (formula(i) == '*' || formula(i) == '/')) {
      val op = formula(i).toString
      i += 1
      val (right, nextIndex) = parseFactor(formula, i, length)
      i = nextIndex
      left = PNode(value = op, leftNode = Some(left), rightNode = Some(right))
    }

    (left, i)
  }

  // Parse a factor: handles numbers, strings, and parentheses
  private def parseFactor(formula: String, index: Int, length: Int): (PNode, Int) = {
    if (index >= length) {
      throw new IllegalArgumentException("Incomplete formula: missing factor")
    }
    var i = index
    val ch = formula(i)

    // Check for unary minus
    if (ch == '-') {
      i += 1
      val (factorNode, newIndex) = parseFactor(formula, i, length)
      return (PNode(value = "-", rightNode = Some(factorNode)), newIndex)
    }

    if (ch.isDigit || ch == '.') {
      parseNumberToken(formula, i, length)
    } else if (ch.isLetter) {
      parseAlphaToken(formula, i, length)
    } else if (ch == '"') {
      parseStringToken(formula, i, length)
    } else if (ch == '(') {
      parseSubexpression(formula, i, length)
    } else {
      throw new IllegalArgumentException(s"Unexpected character in formula: $ch")
    }
  }

  // Parse alphabetic tokens
  private def parseAlphaToken(formula: String, index: Int, length: Int): (PNode, Int) = {
    var i = index
    while (i < length && formula(i).isLetter) {
      i += 1
    }
    while (i < length && formula(i).isDigit) {
      i += 1
    }
    val token = formula.substring(index, i)
    (PNode(value = token), i)
  }

  // Parse numeric tokens
  private def parseNumberToken(formula: String, index: Int, length: Int): (PNode, Int) = {
    var i = index
    while (i < length && (formula(i).isDigit || formula(i) == '.')) {
      i += 1
    }
    val number = formula.substring(index, i)
    (PNode(value = number), i)
  }

  // Parse string tokens
  private def parseStringToken(formula: String, index: Int, length: Int): (PNode, Int) = {
    var i = index + 1
    while (i < length && formula(i) != '"') {
      i += 1
    }
    val stringToken = formula.substring(index, i + 1)
    i += 1
    (PNode(value = stringToken), i)
  }

  // Parse subexpressions enclosed in parentheses
  private def parseSubexpression(formula: String, index: Int, length: Int): (PNode, Int) = {
    var i = index + 1
    val (expression, newIndex) = parseExpression(formula, i, length)
    i = newIndex

    if (i < length && formula(i) == ')') {
      i += 1
    } else {
      throw new IllegalArgumentException("Unbalanced parentheses in formula")
    }

    (expression, i)
  }
}

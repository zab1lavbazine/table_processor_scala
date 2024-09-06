package FormulaParser


object FormulaParser {

  // Helper function to remove spaces but keep them inside quotes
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

  private def isOperator(sym: Char): Boolean = sym match {
    case '*' | '+' | '-' | '/' => true  // Matches any of the operators
    case _ => false  // For any other character, return false
  }

  // Build the parse tree by removing spaces and recursively parsing the expression
  def buildParseTree(formula: String): PNode = {
    val cleanedFormula = removeSpaces(formula)
    val length = cleanedFormula.length
    var index = 0 // Make index a mutable variable
    parseExpression(cleanedFormula, index, length)
  }

  private def parseExpression(formula: String, index: Int, length: Int): PNode = {
    var i = index
    var left = parseTerm(formula, i, length)

    while (i < length && (formula(i) == '+' || formula(i) == '-')) {
      val op = formula(i).toString
      i += 1
      val right = parseTerm(formula, i, length)
      left = new PNode(right, left, op)
    }

    left
  }

  private def parseTerm(formula: String, index: Int, length: Int): PNode = {
    var i = index
    var left = parseFactor(formula, i, length)

    while (i < length && (formula(i) == '*' || formula(i) == '/')) {
      val op = formula(i).toString
      i += 1
      val right = parseFactor(formula, i, length)
      left = new PNode(right, left, op)
    }

    left
  }

  private def parseFactor(formula: String, index: Int, length: Int): PNode = {
    var i = index
    val ch = formula(i)

    if (ch.isDigit || ch == '.') {
      parseNumberToken(formula, i, length)
    } else if (ch == '"') {
      parseStringToken(formula, i, length)
    } else if (ch == '(') {
      parseSubexpression(formula, i, length)
    } else {
      throw new IllegalArgumentException(s"Unexpected character in formula: $ch")
    }
  }

  private def parseNumberToken(formula: String, index: Int, length: Int): PNode = {
    var i = index
    while (i < length && (formula(i).isDigit || formula(i) == '.')) {
      i += 1
    }
    val number = formula.substring(index, i)
    new PNode(value = number)
  }

  private def parseStringToken(formula: String, index: Int, length: Int): PNode = {
    var i = index + 1 // Skip the initial "
    while (i < length && formula(i) != '"') {
      i += 1
    }
    val stringToken = formula.substring(index, i + 1) // Capture the entire string, including quotes
    i += 1 // Skip closing "
    new PNode(value = stringToken)
  }

  private def parseSubexpression(formula: String, index: Int, length: Int): PNode = {
    var i = index + 1 // Skip opening '('
    val expression = parseExpression(formula, i, length)

    if (i < length && formula(i) == ')') {
      i += 1 // Skip closing ')'
    } else {
      throw new IllegalArgumentException("Unbalanced parentheses in formula")
    }

    expression
  }
}
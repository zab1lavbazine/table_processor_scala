package formulaParser

object FormulaParser {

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
    case '*' | '+' | '-' | '/' => true
    case _ => false
  }

  // Build the parse tree
  def buildParseTree(formula: String): PNode = {
    val cleanedFormula = removeSpaces(formula)
    val (node, _) = parseExpression(cleanedFormula, 0, cleanedFormula.length)
    node
  }

  // Parse an expression: handles + and -
  private def parseExpression(formula: String, index: Int, length: Int): (PNode, Int) = {
    var i = index
    var (left, newIndex) = parseTerm(formula, i, length)
    i = newIndex

    while (i < length && (formula(i) == '+' || formula(i) == '-')) {
      val op = formula(i).toString
      i += 1
      val (right, nextIndex) = parseTerm(formula, i, length)
      i = nextIndex
      left = new PNode(right, left, op)
    }

    (left, i)
  }

  // Parse a term: handles * and /
  private def parseTerm(formula: String, index: Int, length: Int): (PNode, Int) = {
    var i = index
    var (left, newIndex) = parseFactor(formula, i, length)
    i = newIndex

    while (i < length && (formula(i) == '*' || formula(i) == '/')) {
      val op = formula(i).toString
      i += 1
      val (right, nextIndex) = parseFactor(formula, i, length)
      i = nextIndex
      left = new PNode(right, left, op)
    }

    (left, i)
  }

  // Parse a factor: handles numbers, strings, and parentheses
  private def parseFactor(formula: String, index: Int, length: Int): (PNode, Int) = {
    var i = index
    val ch = formula(i)

  // Check for unary minus
  if (ch == '-') {
    i += 1 // Move to the next character
    val (factorNode, newIndex) = parseFactor(formula, i, length) // Parse the next factor
    val negationNode = new PNode(value = "-", _right_node = factorNode) // Create a negation node
    return (negationNode, newIndex)
  }

    if (ch.isDigit || ch == '.') {
       parseNumberToken(formula, i, length)
    } else if (ch.isLetter){
      parseAlphaToken(formula, i, length)
    } else if (ch == '"') {
       parseStringToken(formula, i, length)
    } else if (ch == '(') {
       parseSubexpression(formula, i, length)
    } else {
      throw new IllegalArgumentException(s"Unexpected character in formula: $ch")
    }
  }

  private def parseAlphaToken(formula: String, index: Int, length: Int): (PNode, Int) = {
    var i = index

    // Find the end of the letters
    while (i < length && formula(i).isLetter) {
      i += 1
    }

    // Find the end of the digits
    while (i < length && formula(i).isDigit) {
      i += 1
    }
    // Extract the token and create a PNode
    val token = formula.substring(index, i)
    (new PNode(value = token), i)
  }

  private def parseNumberToken(formula: String, index: Int, length: Int): (PNode, Int) = {
    var i = index
    while (i < length && (formula(i).isDigit || formula(i) == '.')) {
      i += 1
    }
    val number = formula.substring(index, i)
    (new PNode(value = number), i)
  }

  private def parseStringToken(formula: String, index: Int, length: Int): (PNode, Int) = {
    var i = index + 1 // Skip the initial "
    while (i < length && formula(i) != '"') {
      i += 1
    }
    val stringToken = formula.substring(index, i + 1) // Capture the entire string, including quotes
    i += 1 // Skip closing "
    (new PNode(value = stringToken), i)
  }

  private def parseSubexpression(formula: String, index: Int, length: Int): (PNode, Int) = {
    var i = index + 1 // Skip opening '('
    val (expression, newIndex) = parseExpression(formula, i, length)
    i = newIndex

    if (i < length && formula(i) == ')') {
      i += 1 // Skip closing ')'
    } else {
      throw new IllegalArgumentException("Unbalanced parentheses in formula")
    }

    (expression, i)
  }
}

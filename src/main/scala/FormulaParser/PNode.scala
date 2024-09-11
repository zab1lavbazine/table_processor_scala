package FormulaParser


class PNode(private var _right_node: PNode = null, private var _left_node: PNode = null, private var value: String = null) {

  def setRightNode(rightNode : PNode): Unit = {
    _right_node = rightNode
  }

  def setLeftNode(leftNode : PNode) : Unit = {
    _left_node = leftNode
  }

  def printNode(indent: String = ""): Unit = {
    // Print the current node with indentation
    println(indent + value)

    // Print the left and right child nodes recursively with increased indentation
    if (_left_node != null) _left_node.printNode(indent + "  ")
    if (_right_node != null) _right_node.printNode(indent + "  ")
  }

  // Override the toString method to represent the tree structure
  override def toString: String = {
    if (_left_node == null && _right_node == null) {
      value
    } else {
      val leftStr = if (_left_node != null) _left_node.toString else ""
      val rightStr = if (_right_node != null) _right_node.toString else ""

      s"($leftStr $value $rightStr)"
    }
  }
}

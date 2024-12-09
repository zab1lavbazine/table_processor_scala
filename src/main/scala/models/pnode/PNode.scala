package models.pnode

case class PNode(
                  value: String,
                  leftNode: Option[PNode] = None,
                  rightNode: Option[PNode] = None
                ) {

  // Print the node and its children with indentation
  def printNode(indent: String = ""): Unit = {
    println(indent + value)
    leftNode.foreach(_.printNode(indent + "  "))
    rightNode.foreach(_.printNode(indent + "  "))
  }

  // Override toString for tree representation
  override def toString: String = {
    (leftNode, rightNode) match {
      case (None, None) => value
      case (Some(left), Some(right)) => s"($left $value $right)"
      case (Some(left), None) => s"($left $value)"
      case (None, Some(right)) => s"($value $right)"
    }
  }

  // Create a new PNode with an updated left child
  def withLeftNode(newLeft: PNode): PNode = this.copy(leftNode = Some(newLeft))

  // Create a new PNode with an updated right child
  def withRightNode(newRight: PNode): PNode = this.copy(rightNode = Some(newRight))
}

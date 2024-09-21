package CellEntity

import org.scalacheck.Prop.forAll
import org.scalacheck.Properties

object CellEntitySpec extends Properties("CellEntity") {


  // Test equality of two NumberEntity instances with the same content
  property("CellEntity should be equal") = forAll { _: Unit =>
    val cellEntity1 = new NumberEntity(10)
    val cellEntity2 = new NumberEntity(10)
    cellEntity1.equalsTo(cellEntity2)
  }

  // Test inequality of two NumberEntity instances with different content
  property("CellEntity should not be equal") = forAll { _: Unit =>
    val cellEntity1 = new NumberEntity(10)
    val cellEntity2 = new NumberEntity(20)
    !cellEntity1.equalsTo(cellEntity2)
  }


  // Test comparison between NumberEntity and TextEntity
  property("Compare Number and Text entities") = forAll { _: Unit =>
    val cellEntity1 = new NumberEntity(10)
    val cellEntity2 = new TextEntity("10")
    cellEntity1.compare(cellEntity2) == 0
  }


  property("Add operation between difference entities") = {
    val cellEntity1 = new NumberEntity(10)
    val cellEntity2 = new TextEntity("10")
    cellEntity1.add(cellEntity2).equalsTo(new TextEntity("1010"))
  }


}

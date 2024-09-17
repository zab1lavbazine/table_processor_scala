package Position

import Table.Position.Position
import org.scalacheck.Properties

object PositionSpec extends Properties("Position") {

  property("Position should be equal") = {
    val position1 = new Position(1, 1)
    val position2 = new Position(1, 1)
    position1 == position2
  }

  property("Position should not be equal") = {
    val position1 = new Position(1, 1)
    val position2 = new Position(1, 2)
    position1 != position2
  }
}

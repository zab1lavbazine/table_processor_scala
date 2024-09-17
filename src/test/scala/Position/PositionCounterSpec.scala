package Position

import Table.Position.PositionCounter
import org.scalacheck.Properties

object PositionCounterSpec extends Properties("PositionCounter"){


  property("countPosition should return correct position") = {
    val positionStr = "A1"
    val position = PositionCounter.countPosition(positionStr)
    position._x == 0 && position._y== 0
  }

  property("countPosition should return correct position") = {
    val positionStr = "B2"
    val position = PositionCounter.countPosition(positionStr)
    position._x == 1 && position._y== 1
  }

  property("countPosition should return correct position") = {
    val positionStr = "C3"
    val position = PositionCounter.countPosition(positionStr)
    position._x == 2 && position._y== 2
  }

  property("invalid position should throw exception") = {
    val positionStr = "A"
    try {
      PositionCounter.countPosition(positionStr)
      false
    } catch {
      case e: IllegalArgumentException => true
    }
  }

  property("invalid position should throw exception") = {
    val positionStr = "1"
    try {
      PositionCounter.countPosition(positionStr)
      false
    } catch {
      case e: IllegalArgumentException => true
    }
  }

}

package services.positionService


import models.position.Position

trait PositionService {
  def getPosition(position: Position): (Int, Int)
}

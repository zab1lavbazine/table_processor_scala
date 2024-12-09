package models.TableGraph

import scala.collection.mutable
import scala.collection.mutable.{ArrayBuffer, HashMap}

class TableGraph {
  // Adjacency lists for child and parent relations
  private val graphChild: mutable.HashMap[String, ArrayBuffer[String]] = mutable.HashMap()
  private val graphParent: mutable.HashMap[String, ArrayBuffer[String]] = mutable.HashMap()

  // Getters for the graph structure
  def getGraphChild: mutable.HashMap[String, ArrayBuffer[String]] = graphChild

  def getGraphParent: mutable.HashMap[String, ArrayBuffer[String]] = graphParent
}


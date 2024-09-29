package TableManager


import Cell.Cell

object PrintManager {
    def printTable(table: Array[Array[Cell]]): Unit = {
        for (row <- table) {
            println(row.mkString(", "))
        }
    }


    def printDebugTable(table: Array[Array[Cell]]): Unit = {
        for (row <- table) {
            println(row.mkString(", "))
        }
    }
}
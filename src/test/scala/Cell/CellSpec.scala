package Cell

import CellEntity.{NumberEntity, TextEntity}
import org.scalacheck.{Prop, Properties}

 case object CellSpec extends Properties("Cell") {
    property("Cell") = {
      val cell = new Cell
      cell.toString == "EMPTY"
    }

    property("Cell with number entity") = {
        val cell = new Cell(new NumberEntity(5))
        cell.toString == "5"
    } 

    property ("Cell with text entity") = {
        val cell = new Cell(new TextEntity("Hello"))
        cell.toString == "Hello"
    }

    property ("Cell with number entity and text entity") ={
        val cell = new Cell(new NumberEntity(5))
        cell.updateContent(new TextEntity("Hello"))
        cell.toString == "Hello"
    }

    property("Operations between cells") = {
        val cell1 = new Cell(new NumberEntity(5))
        val cell2 = new Cell(new NumberEntity(3))
        // Addition
        val cell3 = cell1 + cell2
        cell3.toString == "8"
        // Subtraction
        val cell4 = cell1 - cell2
        cell4.toString == "2"
        // Multiplication
        val cell5 = cell1 * cell2
        cell5.toString == "15"
        // Division
        val cell6 = cell1 / cell2
        cell6.toString == "1.6666666666666667"
    }

    property ("Check for equal cells == false") = {
        val cell1 = new Cell(new NumberEntity(6))
        val cell2 = new Cell(new NumberEntity(7))
        // make random id
        val id1 = "A1"
        val id2 = "A2" 
        cell1.setId(id1)
        cell2.setId(id2)
        // different id in the cells
        cell1.equals(cell2) == false
        // same id 
        cell1.setId(id2)
        cell1.equals(cell2) == true
    }
 }
package cell

import models.cell.Cell
import models.cellEntity.{EmptyEntity, NumberEntity, TextEntity}
import org.scalacheck.{Prop, Properties}

 class CellSpec extends Properties("cell") {
    property("cell") = {
      val cell = new Cell
      cell.toString == ""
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

    property("Operations between different cells") = {
        val numberCell = new Cell(new NumberEntity(4))
        numberCell.setId("A1")
        val textCell = new Cell(new TextEntity("hello world"))
        textCell.setId("A2")
        val emptyCell = new Cell(new EmptyEntity())
        emptyCell.setId("A3")

        val numberText = numberCell + textCell
        numberText.toString() == "4hello world"

        val error = try {
            numberCell / textCell
            false
        } catch {
            case _ : Exception => true
        }


        val textNumber = textCell + numberCell
        textNumber.toString() == "hello world4"
    }
 }
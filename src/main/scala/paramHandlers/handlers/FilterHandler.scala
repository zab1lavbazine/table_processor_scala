package paramHandlers.handlers

import config.Config
import filters.{EmptyFilter, Filter, FilterChain, ValueFilter}
import models.operator.Operator

import scala.annotation.tailrec

class FilterHandler extends BParameterHandler [List[Filter]](
  optionName = "--filter",
  description = "--filter. Specifies filters for the table. " +
    "Options: " +
    "--filter [COLUMN] [OPERATOR] [VALUE] " +
    "--filter-is-not-empty [COLUMN] " +
    "--filter-is-empty [COLUMN] " +
    "(optional, default not filters)"
){
  override protected def convertValue(value: String): List[Filter] = List.empty

  override def handle(inputArgs: List[String], config: Config): (Config, List[String]) = {
    val (filters: List[Filter], remainingArgs: List[String]) = getFilters(inputArgs)

    // Merge new filters with existing filters in Config
    val updatedFilters = config.filters.filterList ++ filters
    val updatedFilterChain = FilterChain(updatedFilters)

    (config.copy(filters = updatedFilterChain), remainingArgs)
  }

  private def getFilters(args: List[String]): (List[Filter], List[String]) = {
    // Recursive helper function to process arguments and accumulate filters
    @tailrec
    def processArgs(
                     remainingArgs: List[String],
                     filters: List[Filter]
                   ): (List[Filter], List[String]) = {
      remainingArgs match {
        case "--filter" :: column :: operator :: value :: tail =>
          val updatedFilters = try {
            val numericValue = value.toDouble // Parse value as Double
            val columnIndex = getColumnIndex(column)
            operatorCheck(operator)
            filters :+ ValueFilter(columnIndex, Operator.fromString(operator), numericValue)
          } catch {
            case _: NumberFormatException =>
              println(s"Error: Invalid value '$value' for --filter. Expected a numeric value.")
              return (filters, remainingArgs) // Stop processing and return
          }
          processArgs(tail, updatedFilters)

        case "--filter-is-empty" :: column :: tail =>
          val columnIndex = getColumnIndex(column)
          val updatedFilters = filters :+ EmptyFilter(columnIndex, isEmpty = true)
          processArgs(tail, updatedFilters)

        case "--filter-is-not-empty" :: column :: tail =>
          val columnIndex = getColumnIndex(column)
          val updatedFilters = filters :+ EmptyFilter(columnIndex, isEmpty = false)
          processArgs(tail, updatedFilters)

        case _ =>
          (filters, remainingArgs) // Return accumulated filters and remaining arguments
      }
    }

    // Start processing with the initial empty filter list
    val (filters, remainingArgs) = processArgs(args, List.empty)


    (filters, remainingArgs)
  }

  private def operatorCheck(operator: String): Unit = {
    // if operator is not supported, it will throw error
    Operator.fromString(operator)
  }

}




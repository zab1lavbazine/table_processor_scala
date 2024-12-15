package config

import config.OutputFormat.OutputFormat
import filters.{Filter, FilterChain}


case class Config(
                 inputFile: Option[String] = None,
                 inSeparator: String = ",",
                 filters: FilterChain = FilterChain(List()),
                 outputFormat: OutputFormat = OutputFormat.CSV,
                 outputSeparator: String = ",",
                 header: Boolean = false,
                 stdout : Boolean = false,
                 range: Option[(String, String)] = None,
                 outputFile: Option[String] = None,
                 ){
    override def toString: String = {
      val filtersString = if (filters.filterList.isEmpty) "None" else filters.filterList.mkString(", ")
      val rangeString = range.map { case (start, end) => s"Start: $start, End: $end" }.getOrElse("None")

      s"""
         |Config:
         |  Input File       : ${inputFile.getOrElse("None")}
         |  Input Separator  : $inSeparator
         |  Filters          : $filtersString
         |  Output Format    : $outputFormat
         |  Output Separator : $outputSeparator
         |  Header Included  : $header
         |  Stdout Enabled   : $stdout
         |  Range            : $rangeString
         |  Output File      : ${outputFile.getOrElse("None")}
    """.stripMargin
    }
}

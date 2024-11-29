package inputValidator


import commands.{CommandFlag, CommandType, Commands, RangeFlag, SeparatorFlag}

import scala.util.matching.Regex

object InputValidator {

  private val commandList: List[CommandType] = Commands.commandList

  def determineCommand(input: String): Option[(CommandType, List[String])] = {
    commandList.collectFirst {
      case cmd if matchesCommand(input, cmd.pattern) =>
        val params = extractParams(input, cmd.pattern)
        val flags = extractFlags(input, cmd.supportedFlags)
        (cmd, params ++ flags)
    }
  }


  private def matchesCommand(input: String, pattern: Regex): Boolean = {
    pattern.findFirstMatchIn(input).isDefined
  }


  private def extractParams(input: String, pattern: Regex): List[String] = {
    pattern.findFirstMatchIn(input).map(_.subgroups).getOrElse(Nil)
  }

private def extractFlags(input: String, supportedFlags: List[CommandFlag]): List[String] = {
  // Extract all potential flags (e.g., --md, --range, etc.)
  val inputParts = input.split("\\s+")
  val inputFlags = inputParts.filter(_.startsWith("--")) // All `--` prefixed elements
  val mainCommand = inputParts.headOption.getOrElse("")  // First part is the command

  // Validate that all flags except the main command are supported
  val invalidFlags = inputFlags.filterNot(flag => 
    supportedFlags.exists(_.name == flag) || flag == mainCommand
  )
  if (invalidFlags.nonEmpty) {
    throw new IllegalArgumentException(s"Invalid flags detected: ${invalidFlags.mkString(", ")}")
  }

  // Extract flags with parameters (e.g., --range A1 B2)
  val flagsWithParams = supportedFlags.collect {
    case RangeFlag =>
      RangeFlag.pattern.findFirstMatchIn(input).map { matched =>
        val start = matched.group(1) // Start of the range
        val end = matched.group(2)   // End of the range
        List(RangeFlag.name, s"$start-$end") // Return the flag and its value
      }.getOrElse(Nil) // Default to empty if no match
    case SeparatorFlag =>
      SeparatorFlag.pattern.findFirstMatchIn(input).map { matched =>
        val separatorValue = matched.group(3).replaceAll("^['\"]|['\"]$", "") // Remove surrounding quotes
        List(s"${SeparatorFlag.name}, $separatorValue") // Return in the format `--separator=value`
      }.getOrElse(Nil)
  }.flatten

  // Extract simple flags (e.g., --md, --csv)
  val simpleFlags = supportedFlags.collect{
    case flag if inputParts.contains(flag.name) && flag != SeparatorFlag && flag != RangeFlag =>
      flag.name
  }

  // Combine all detected flags
  simpleFlags ++ flagsWithParams
}



}

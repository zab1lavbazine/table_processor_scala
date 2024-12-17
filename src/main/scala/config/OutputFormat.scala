package config


object OutputFormat extends Enumeration {
  type OutputFormat = Value
  val MD, CSV = Value
  val Unknown: Value = Value("UNKNOWN")
}

package config.visitor
import paramHandlers.handlers.ParameterHandler

class HelpCommandVisitor extends ConfigVisitor {

  private val builder = new StringBuilder

  override def visit(handler: ParameterHandler, optionName: String, description: String): Unit = {
    builder.append(f"$optionName%-20s $description%n")
  }

  def getHelpMessage: String = builder.toString()
}

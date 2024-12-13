package config

import config.visitor.HelpCommandVisitor
import paramHandlers.HandlerChain

class BConfigBuilder(
                    val handlers: HandlerChain
                    ) extends ConfigBuilder {


  override def parse(args: List[String]): Option[Config] = {
    if (args.contains("--help") || args.contains("-h")) {
      printHelp()
      return None
    }

    val initialConfig = Config()
    processArguments(args, initialConfig) match {
      case Some(finalConfig) =>
        // Ensure required arguments are present
        if (finalConfig.inputFile.isEmpty) {
          println("Error: --input-file is required.")
          printHelp()
          None
        } else {
          Some(finalConfig)
        }
      case None =>
        None
    }
  }

  private def processArguments(args: List[String], config: Config): Option[Config] = {
    var remainingArgs = args
    var currentConfig = config

    while (remainingArgs.nonEmpty) {
      val argsProcessed = handlers.getHandlers.exists { handler =>
        val (updatedConfig, argsAfterHandler) = handler.handle(remainingArgs, currentConfig)

        if (argsAfterHandler != remainingArgs) {
          currentConfig = updatedConfig
          remainingArgs = argsAfterHandler
          true // Successfully processed by this handler
        } else {
          false // This handler did not process the arguments
        }
      }

      if (!argsProcessed) {
        println(s"Error: Unrecognized argument '${remainingArgs.head}'")
        printHelp()
        return None
      }
    }
    Some(currentConfig)
  }

  private def printHelp(): Unit = {

    val visitor = new HelpCommandVisitor()
    handlers.accept(visitor) // Use the visitor on all handlers
    println("Available Commands:")
    println(visitor.getHelpMessage) // Print the collected help messages
  }


}
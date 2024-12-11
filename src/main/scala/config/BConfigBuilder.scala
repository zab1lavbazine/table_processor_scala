package config

import paramHandlers.HandlerChain

class BConfigBuilder(
                    val handlers: HandlerChain
                    ) extends ConfigBuilder {


  override def parse(args: List[String]): Option[Config] = {
    if (args.contains("--help") || args.contains("-h")) {
//      printHelp()
      return None
    }

    val initialConfig = Config()
    processArguments(args, initialConfig) match {
      case Some(finalConfig) =>
        // Ensure required arguments are present
        if (finalConfig.inputFile.isEmpty) {
          println("Error: --input-file is required.")
//          printHelp()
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
//        printHelp()
        return None
      }
    }
    Some(currentConfig)
  }


}



//def parse(args: List[String]): Option[CLIConfig] = {
//  if (args.contains("--help") || args.contains("-h")) {
//    printHelp() // Help function
//    return None
//  }
//  var remainingArgs = args
//  var config = CLIConfig()
//
//  //Process arguments iteratively until all arguments are handled
//  while (remainingArgs.nonEmpty) {
//    var argsProcessed = false
//
//    for (handler <- handlers if !argsProcessed) {
//      val (updatedConfig, argsAfterHandler) = handler.handle(remainingArgs, config)
//
//      //Check if the handler processed any arguments
//      if (argsAfterHandler != remainingArgs) {
//        config = updatedConfig
//        remainingArgs = argsAfterHandler
//        argsProcessed = true //Flag as processed and exit the handler loop
//      }
//    }
//
//    //If no handler processed the current argument, it's an unknown argument
//    if (!argsProcessed) {
//      println(s"Error: Unrecognized argument '${remainingArgs.head}'")
//      printHelp()
//      return None
//    }
//  }
//
//  //Check for the required input file parameter
//  if (config.inputFile.isEmpty) {
//    println("Error: --input-file is required.")
//    printHelp()
//    None
//  } else {
//    Some(config)
//  }
//}
//
//
//// Helper method to print the help page
//def printHelp(): Unit = {
//  val visitor = new HelpVisitor()
//  handlers.foreach(_.accept(visitor))
//  println(visitor.getHelpText)
//}
//}
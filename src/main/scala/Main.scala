import config.{BConfigBuilder, Config}
import facade.builder.DefaultTableProcessorBuilder
import outputHandler.builder.DefaultOutputBuilder
import paramHandlers.BParameterHandlerChain
import printer.builder.DefaultPrinterBuilder
import reader.builder.DefaultReaderBuilder
import serviceBuilder.DefaultServiceBuilder
import stdout.builder.DefaultStdoutBuilder


object Main extends App {
  val handlers = new BParameterHandlerChain
  val builder = new BConfigBuilder(handlers)

  try {
    val config = builder.parse(args.toList)

    //print config
//    println(config.toString)

    val readerBuilder = new DefaultReaderBuilder
    val printerBuilder = new DefaultPrinterBuilder
    val tableProcessorBuilder = new DefaultTableProcessorBuilder
    val stdoutBuilder = new DefaultStdoutBuilder
    val outputBuilder = new DefaultOutputBuilder
    val defaultBuilder = new DefaultServiceBuilder(
      readerBuilder,
      printerBuilder,
      tableProcessorBuilder,
      stdoutBuilder,
      outputBuilder
    )
    val chain = defaultBuilder.build(config.get)
    chain.execute()


  } catch {
    case e: Exception => println(s"Exception: ${e.getMessage}")
  }


}






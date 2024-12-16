import config.{BConfigBuilder, Config}
import facade.builder.DefaultTableProcessorBuilder
import loader.builder.DefaultLoaderBuilder
import outputHandler.builder.DefaultOutputBuilder
import paramHandlers.BParameterHandlerChain
import paramHandlers.handlers.{FilterHandler, HeaderHandler, InputFileHandler, InputSeparatorHandler, OutputFileHandler, OutputFormatHandler, OutputSeparatorHandler, RangeHandler, StdoutHandler}
import printer.builder.DefaultPrinterBuilder
import transformer.builder.DefaultTransformerBuilder
import serviceBuilder.DefaultServiceBuilder
import stdout.builder.DefaultStdoutBuilder


object Main extends App {
  val handlers = new BParameterHandlerChain(
      List(
        new InputFileHandler(),
        new InputSeparatorHandler(),
        new OutputFileHandler(),
        new StdoutHandler(),
        new OutputFormatHandler(),
        new OutputSeparatorHandler(),
        new HeaderHandler(),
        new RangeHandler(),
        new FilterHandler()
      )
  )
  val builder = new BConfigBuilder(handlers)

  try {
    val config = builder.parse(args.toList)

    //print config
//        println(config.toString)

    val loaderBuilder = new DefaultLoaderBuilder
    val readerBuilder = new DefaultTransformerBuilder
    val printerBuilder = new DefaultPrinterBuilder
    val tableProcessorBuilder = new DefaultTableProcessorBuilder
    val stdoutBuilder = new DefaultStdoutBuilder
    val outputBuilder = new DefaultOutputBuilder
    val defaultBuilder = new DefaultServiceBuilder(
      loaderBuilder,
      readerBuilder,
      printerBuilder,
      tableProcessorBuilder,
      stdoutBuilder,
      outputBuilder
    )
    val chain = defaultBuilder.build(config)
    chain.execute()


  } catch {
    case e: Exception => println(s"Exception: ${e.getMessage}")
  }


}






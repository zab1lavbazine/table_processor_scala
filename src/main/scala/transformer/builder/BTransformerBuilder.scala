package transformer.builder

import config.Config

abstract class BTransformerBuilder[T] extends TransformerBuilder[T] {


  override def validateConfig(config: Config): Unit = {
    if (config.inputFile.isEmpty){
      throw new IllegalArgumentException("Input file is required for the configuration.")
    }
  }

}

package reader.builder

import config.Config

abstract class BReaderBuilder[T] extends ReaderBuilder[T] {


  override def validateConfig(config: Config): Unit = {
    if (config.inputFile.isEmpty){
      throw new IllegalArgumentException("Input file is required for the configuration.")
    }
  }

}

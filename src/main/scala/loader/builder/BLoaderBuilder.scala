package loader.builder

import config.Config

abstract class BLoaderBuilder[T] extends LoaderBuilder [T]{
  
  override def validateConfig(config: Config): Unit = {
    if (config.inputFile.isEmpty){
      throw new IllegalArgumentException("Input file is required for the configuration.")
    }
  }
}

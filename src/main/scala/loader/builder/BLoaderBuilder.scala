package loader.builder

import config.Config

abstract class BLoaderBuilder[I, O] extends LoaderBuilder [I, O]{
  
  override def validateConfig(config: Config): Unit = {
    if (config.inputFile.isEmpty){
      throw new IllegalArgumentException("Input file is required for the configuration.")
    }
  }
}

package loader

import serviceBuilder.Service

trait Loader[I] extends Service [I, List[List[String]]]

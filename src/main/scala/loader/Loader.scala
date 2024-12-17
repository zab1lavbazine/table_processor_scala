package loader

import serviceBuilder.Service

trait Loader[I, O] extends Service [I, O]

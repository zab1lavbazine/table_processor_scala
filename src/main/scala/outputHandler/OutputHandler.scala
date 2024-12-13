
package outputHandler

import serviceBuilder.Service

trait OutputHandler[I, O] extends Service[I, O ] {
    def write(content: String) : String
}

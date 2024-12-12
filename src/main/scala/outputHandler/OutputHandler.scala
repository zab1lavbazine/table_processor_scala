
package outputHandler

import serviceBuilder.Service

trait OutputHandler extends Service[String, String] {
    def write(content: String) : String
}

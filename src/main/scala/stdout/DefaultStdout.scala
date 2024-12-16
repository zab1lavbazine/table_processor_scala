package stdout

class DefaultStdout extends BStdout[String] {

  override def execute(input: String): Unit = {
    println(input) // ;)
  }
}

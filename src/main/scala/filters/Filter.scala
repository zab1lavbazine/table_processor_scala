package filters

trait Filter {
  def matchs(row: ArrayBuffer[T]): Boolean
}

package serviceBuilder


trait Service[I, O] {
  def execute(input: I): O
}

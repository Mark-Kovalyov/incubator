package enot.mt.v4

case class PersonEntity(name : String, age : Int) {
  override def toString: String = s"PersonEntity(name=$name, age=$age)"
}
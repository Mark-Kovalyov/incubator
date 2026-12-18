package enot.mt.v3

import java.time.LocalDate

case class PhoneEntity(phone:String, localDate: LocalDate) {
  override def toString: String = s"PhoneEntity(phone=$phone, localDate=$localDate)"
}

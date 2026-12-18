package enot.mt.v3

import java.time.LocalDate

object Main extends AutoPuskTrait[PhoneEntity] {

  private val r = scala.util.Random

  def process1(d1: LocalDate, d2: LocalDate): Either[String, Vector[PhoneEntity]] = {
    val timeout = 1 + r.nextInt(3)
    Thread.sleep(timeout * 1000)
    Right(Vector(PhoneEntity("", d1)))
  }

  def main(args: Array[String]): Unit = {
    println("V3")
    val result = pusk(
      LocalDate.now(),
      LocalDate.now().plusDays(365),
      process1
    )
    println(s"Final result: $result")
  }

}

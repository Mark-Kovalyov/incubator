package enot.mt.v2

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import scala.util.Random

case class BusinessEntity(d: LocalDate)

object AutoPuskV2  {

  val r: Random.type = scala.util.Random

  def process1(d1 : LocalDate, d2 : LocalDate) : Either[String, Vector[BusinessEntity]] = {
    val timeout = r.nextInt(3)
    Thread.sleep(timeout * 1000)
    Right(Vector(BusinessEntity(d1)))
  }
  
  def combineResults[T](r1: Either[String, Vector[T]], r2: Either[String, Vector[T]]): Either[String, Vector[T]] = {
    (r1, r2) match {
      case (Right(v1), Right(v2)) => Right(v1 ++ v2)
      case (Left(err), _) => Left(err)
      case (_, Left(err)) => Left(err)
    }
  }

  def pusk[T](d1 : LocalDate, d2 : LocalDate,
           businessProcess : (arg1 : LocalDate, arg2 : LocalDate) => Either[String, Vector[T]]) : Either[String, Vector[T]] = {
    businessProcess(d1, d2) match {
      case Left(err) => {
        println(s"Error: $err")

        val days = ChronoUnit.DAYS.between(d1, d2)

        if (days <= 1) {
          Left("Cannot split interval further")
        } else {
          val middle = d1.plusDays(days / 2)

          println(s"Middle date: $middle")

          val r1 = pusk(d1, middle, businessProcess)
          val r2 = pusk(middle, d2, businessProcess)
          val res = combineResults(r1, r2)
          res
        }

      }
      case Right(result) => {
        println(s"Result: $result")
        Right(Vector())
      }
    }
    
  }


  def main(args: Array[String]): Unit = {
    val result = pusk(
      LocalDate.now(),
      LocalDate.now().plusDays(365),
      process1)
  }

}

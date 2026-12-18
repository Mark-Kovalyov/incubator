package enot.mt.v3

import java.time.LocalDate
import java.time.temporal.ChronoUnit

// Enot: This is a manager for the automated launch of
// complex processes, with recovery following failures.
//
//

trait AutoPuskTrait[T] {

  type BusinessProcess = (LocalDate, LocalDate) => Either[String, Vector[T]]
  type BusinessProcessResult = Either[String, Vector[T]]

  def combineResults(r1: BusinessProcessResult, r2: BusinessProcessResult): BusinessProcessResult = {
    (r1, r2) match {
      case (Right(v1), Right(v2)) => Right(v1 ++ v2)
      case (Left(err), _) => Left(err)
      case (_, Left(err)) => Left(err)
    }
  }

  def pusk(d1: LocalDate, d2: LocalDate, businessProcess: BusinessProcess): BusinessProcessResult = {
    require(d1.isBefore(d2))
    businessProcess(d1, d2) match {
      case Left(err) => {
        val days = ChronoUnit.DAYS.between(d1, d2)
        if (days <= 1) {
          Left("Cannot split interval further")
        } else {
          val middle = d1.plusDays(days / 2)
          val r1 = pusk(d1, middle, businessProcess)
          val r2 = pusk(middle, d2, businessProcess)
          val res = combineResults(r1, r2)
          res
        }
      }
      case Right(result) => {
        Right(Vector())
      }
    }

  }
}

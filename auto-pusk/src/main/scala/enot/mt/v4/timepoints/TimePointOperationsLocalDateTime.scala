package enot.mt.v4.timepoints

import enot.mt.v4.TimePointOperations
import java.time.LocalDateTime

object TimePointOperationsLocalDateTime extends TimePointOperations[LocalDateTime] {
  
  override def isBefore(point1: LocalDateTime, point2: LocalDateTime): Boolean = point1.isBefore(point2)

  override def split(point1: LocalDateTime, point2: LocalDateTime): LocalDateTime = {
    val duration = java.time.Duration.between(point1, point2)
    val halfDuration = duration.dividedBy(2)
    point1.plus(halfDuration)
  }

  override def isSmallestInterval(point1: LocalDateTime, point2: LocalDateTime): Boolean = {
    val duration = java.time.Duration.between(point1, point2)
    duration.toMillis <= 1
  }

}

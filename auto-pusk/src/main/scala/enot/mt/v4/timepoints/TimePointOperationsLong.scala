package enot.mt.v4.timepoints

import enot.mt.v4.TimePointOperations

object TimePointOperationsLong extends TimePointOperations[Long] {
  override def isBefore(point1: Long, point2: Long): Boolean = point1 < point2

  override def split(point1: Long, point2: Long): Long = (point1 + point2) / 2

  override def isSmallestInterval(point1: Long, point2: Long): Boolean = (point2 - point1) <= 1

}

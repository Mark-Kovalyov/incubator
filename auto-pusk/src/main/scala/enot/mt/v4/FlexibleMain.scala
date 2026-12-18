package enot.mt.v4

import enot.mt.v4.timepoints.TimePointOperationsLong

object FlexibleMain extends FlexibleAutoPuskTrait[PersonEntity, Long](using TimePointOperationsLong) {

  def businessProcess(t1 : Long, t2: Long) : BusinessProcessResult = {
    Thread.sleep(1) // Simulate some processing time
    Left("Timeout")
  }

  def main(args: Array[String]): Unit = {
    print("Started")
    pusk(
      0L,
      100L,
      businessProcess
    ) match {
      case Right(result) => println(s"Final result: $result")
      case Left(error) => println(s"Error: $error")
    }
    print("Finished")
  }

}

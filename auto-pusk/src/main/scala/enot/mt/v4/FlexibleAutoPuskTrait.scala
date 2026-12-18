package enot.mt.v4

// Enot : Интерфейс темпорального типа. Определеяет операции
// сравнения и разбиения временных точек.
trait TimePointOperations[T] {
  def isBefore(point1: T, point2: T): Boolean
  def split(point1: T, point2: T): T // Разделяет интервал между двумя временными точками
                                     // на две части и возвращает среднюю точку.
  def isSmallestInterval(point1: T, point2: T): Boolean // Проверяет, является ли интервал между двумя
                                     // временными точками минимальным
                                     // Например для некоторых процессов
                                     // нет смысла запускать интервал меньше 1 дня.
}

// Enot : Интерфейс для гибкого автопуска процессов.
//        Общая природа процесса нам неизвестна. Но мы знаем, обход сбоя достигается
//        разбиением интервала на две части и повторным запуском процесса на каждой из частей.

// Enot:  Мультипоточность здесь пока не поддерживается но можно это добавить. Правда
// нужно знать ограничения внешнего сервиса который мы вызвваем

// Enot:  E - тип бизнес сущности (платежи, заказы, события и т.д.)
trait FlexibleAutoPuskTrait[E, T](using timePointOperations: TimePointOperations[T]) {

  type BusinessProcessResult = Either[String, Set[E]]
  type BusinessProcess = (T, T) => BusinessProcessResult

  // Enot:  Объединяет результаты двух запусков бизнес процесса. В данном случае порядок
  //        не учитывается. Коллекция Set - делает дедупликацию сущностей.
  //        Возможен вариант передачи пустого типа Unit если результат сохраняется в другом месте
  //        (в БД или файловом хранилище).
  def combineResults(r1: BusinessProcessResult, r2: BusinessProcessResult): BusinessProcessResult = {
    (r1, r2) match {
      case (Right(v1), Right(v2)) => Right(v1 ++ v2)
      case (Left(err), _) => Left(err)
      case (_, Left(err)) => Left(err)
    }
  }

  def pusk(t1: T, t2: T, businessProcess: BusinessProcess): BusinessProcessResult = {
    if (!timePointOperations.isBefore(t1, t2))
      Left("t1 must be before t2")
    else
      businessProcess(t1, t2) match {
        case Left(_) =>
          if (timePointOperations.isSmallestInterval(t1, t2)) {
            Left("Cannot split interval further")
          } else {
            val middle = timePointOperations.split(t1, t2)
            val r1 = pusk(t1, middle, businessProcess)
            val r2 = pusk(middle, t2, businessProcess)
            combineResults(r1, r2)
          }
        case Right(result) =>
          Right(result)
      }
  }

}

package enot.net
package v1

import java.util.concurrent.*
import java.util.logging.{Level, Logger}
import scala.util.control.NonFatal

object Pipeline {

  private val logger = Logger.getLogger("Pipeline")

  private enum Message[+A] {
    case Item(value: A)
    case Stop
  }

  case class Config(transformWorkers: Int = 8, queueCapacity: Int = 1000)

  def run(source: Iterator[Obj1], transform: Obj1 => Obj2, write: Obj2 => Unit, config: Config = Config()): Unit = {

    require(config.transformWorkers > 0)
    require(config.queueCapacity > 0)

    val executor = Executors.newVirtualThreadPerTaskExecutor()

    val queue1 = new ArrayBlockingQueue[Message[Obj1]](config.queueCapacity)

    val queue2 = new ArrayBlockingQueue[Message[Obj2]](config.queueCapacity)

    try {
      val workers = (1 to config.transformWorkers).map { id =>
        executor.submit(new Callable[Unit] {
          override def call(): Unit = {
            var running = true
            while (running) {
              queue1.take() match {
                case Message.Item(obj) => {
                  try {
                    val result = transform(obj)
                    queue2.put(Message.Item(result))
                  } catch {
                    case NonFatal(ex) =>
                      logger.log(Level.WARNING, s"Transform failed for id=${obj.id}", ex)
                  }
                }
                case Message.Stop => running = false
              }
            }
          }
        })
      }

      // Stage 3: start CSV writer
      val writer = executor.submit(new Callable[Unit] {
        override def call(): Unit = {
          var running = true
          while (running) {
            queue2.take() match {
              case Message.Item(obj) => {
                try {
                  write(obj)
                } catch {
                  case NonFatal(ex) =>
                    logger.log(Level.WARNING, s"Write failed for id=${obj.id}", ex)
                }
              }
              case Message.Stop =>
                running = false
            }
          }
        }
      })

      // Stage 1: producer

      val producer = executor.submit(new Callable[Unit] {
        override def call(): Unit = {
          try {
            while (source.hasNext) {
              queue1.put(Message.Item(source.next()))
            }
          } catch {
            case NonFatal(ex) =>
              logger.log(Level.SEVERE, "Producer failed", ex)
          }
        }
      })

      // Wait for producer completion

      producer.get()

      // Tell all transformation workers to stop

      (1 to config.transformWorkers).foreach { _ =>
        queue1.put(Message.Stop)
      }

      // Wait for all transformations to finish

      workers.foreach(_.get())

      // Tell CSV writer to stop

      queue2.put(Message.Stop)

      // Wait for writer completion

      writer.get()
    }
    finally {
      executor.shutdown()
      executor.awaitTermination(1, TimeUnit.MINUTES)
    }
  }
}
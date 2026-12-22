package enot.net.v3

import db.DbComponent
import entities.{BlockingQueueEntity, NetapiEntity, PoisonPillow, SSLInfoBigDataEntity}
import com.google.gson.Gson
import enot.net.v3.MetricsComponent.registry
import io.micrometer.core.instrument.{Counter, Timer}
import org.slf4j.{Logger, LoggerFactory, MDC}

import java.io.PrintWriter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.{ArrayBlockingQueue, TimeUnit}
import scala.jdk.CollectionConverters.*
import java.util.concurrent.atomic.*

class DomainEntityConsumer(
                            bq: ArrayBlockingQueue[BlockingQueueEntity],
                            jsonl: PrintWriter
                          ) extends Runnable {

  val atomicStop = new AtomicBoolean(false)

  def stop(): Unit = {
    logger.info("Stopping DomainEntityConsumer thread")
    atomicStop.set(true)
  }

  val logger: Logger = LoggerFactory.getLogger("Main")

  var recordsCount = 0

  lazy val processedCounter: Counter = Counter.builder("domains.processed").description("Number of processed domains").register(registry)

  lazy val sslCallTimer = Timer.builder("ssl.processing.duration").description("SSL processing duration").register(registry)

  logger.info(s"Thread ${Thread.currentThread().threadId()} started")

  def saveWrite(json: String): Unit = {
      jsonl.println(json)
  }

  override def run(): Unit = {
    val threadId = Thread.currentThread().threadId()
    MDC.put("threadId", threadId.toString)
    var taken: BlockingQueueEntity = null
    while ( {
      taken = bq.take(); taken != PoisonPillow && !atomicStop.get()
    }) {
      processedCounter.increment()
      recordsCount += 1
      logger.info("Processing domain")
      MDC.put("domain", taken match {
        case entity: NetapiEntity => entity.domain
        case _ => "?"
      })
      taken match {
        case entity: NetapiEntity =>
          val gson = new Gson()
          val oldDomainInfoOption : Option[SSLInfoBigDataEntity] = DbComponent.tryToGet(entity.domain)
          if (oldDomainInfoOption.isDefined) {
            logger.info("Found cached info for domain")
            val json : String = gson.toJson(oldDomainInfoOption.get)
            saveWrite(json)
          } else {
            logger.info("Fetching info for domain")
            val upd: String = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            val t1 = System.nanoTime
            val sslResult = SSLInformator.collect(entity.domain)
            val t2 = System.nanoTime
            sslCallTimer.record(t2 - t1, TimeUnit.NANOSECONDS)
             sslResult match {
              case Right(sslInfo) => {
                val out : SSLInfoBigDataEntity = SSLInfoBigDataEntity(sslInfo.domain, sslInfo.dsaAlgorithms.asJava, null, upd)
                val json : String = gson.toJson(out)
                saveWrite(json)
                DbComponent.upsert(out)
              }
              case Left(error) => {
                val out : SSLInfoBigDataEntity = SSLInfoBigDataEntity(entity.domain, null, error, upd)
                val json : String = gson.toJson(out)
                saveWrite(json)
                DbComponent.upsert(out)
                logger.warn("Unable to fetch SSL info for domain")
              }
            }
          }
        case _ =>
          logger.warn("Received unknown entity type.")
      }
    }
    logger.info("Thread finished")
    jsonl.close();
  }

}

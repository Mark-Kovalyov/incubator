package enot.net.v3

import org.slf4j.LoggerFactory
import enot.net.v3.DomainEntityConsumer
import enot.net.v3.db.DbComponent
import enot.net.v3.entities.{BlockingQueueEntity, NetapiEntity, PoisonPillow, SSLInfoBigDataEntity}
import io.micrometer.core.instrument.{Counter, Timer}
import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import org.apache.commons.csv.{CSVFormat, CSVParser, CSVRecord}

import java.io.{FileInputStream, PrintWriter}
import java.nio.charset.StandardCharsets.UTF_8
import java.util.concurrent.{ArrayBlockingQueue, ExecutorService, Executors, TimeUnit}
import java.util.concurrent.locks.ReentrantLock
import scala.jdk.CollectionConverters.*
import scala.util.Using

object Main {

  val LIMIT = 800
  val THREADS = 24
  val PAUSE_MS = 3000
  val BLOCKING_QUENE_SIZE = 1000

  

  lazy val logger = LoggerFactory.getLogger("Main")

  private def cleanup(consumers : Seq[DomainEntityConsumer]): Unit = {
    consumers.foreach(_.stop())
  }

  def main(args: Array[String]): Unit = {

    logger.info("Begin")
    val dbComponent = DbComponent

    val executor: ExecutorService = Executors.newVirtualThreadPerTaskExecutor()
    val bq: ArrayBlockingQueue[BlockingQueueEntity] = new ArrayBlockingQueue(BLOCKING_QUENE_SIZE)

    val jsonlWriterLock = new ReentrantLock()

    val jsonWriters : List[PrintWriter] = (1 to THREADS).map(i => new PrintWriter(f"ssl_info.part-$i%04d.jsonl")).toList

    val consumers: IndexedSeq[DomainEntityConsumer] = for (i <- 0 until THREADS) yield {
      logger.info(s"Start DomainEntityConsumer thread $i")
      val consumer = new DomainEntityConsumer(bq, jsonWriters(i))
      executor.execute(consumer)
      consumer
    }

    Runtime.getRuntime.addShutdownHook(new Thread(() => {
      cleanup(consumers)
    }))

    // Expected CSV file:
    // NetAPI_Rank,Domain
    //1,google.com
    //2,microsoft.com
    //3,apple.com
    //4,facebook.com
    //5,youtube.com
    //6,instagram.com
    Using.resource(new FileInputStream("netapi_top1mln.csv")) { csvStream =>

      val csvFormat = CSVFormat.DEFAULT.builder()
        .setHeader()
        .setSkipHeaderRecord(true)
        .get()

      val csvParser = CSVParser.parse(csvStream, UTF_8, csvFormat)

      val rows: java.util.Iterator[CSVRecord] = csvParser.iterator()

      for (row <- rows.asScala) {
        val domain = row.get("Domain")
        val rank = row.get("NetAPI_Rank")
        bq.put(NetapiEntity(rank, domain))
      }

    }

    for (i <- 1 to THREADS) {
      bq.put(PoisonPillow)
    }

    logger.info(s"Waiting for executor shutdown...")
    executor.shutdown()
    logger.info(s"Waiting termination of all threads...")
    executor.awaitTermination(Long.MaxValue, TimeUnit.NANOSECONDS)

    jsonWriters.foreach(writer => {
      writer.flush()
      writer.close()
    })

    logger.info("End")
  }
}
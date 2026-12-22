package enot.net
package v3.db

import v3.entities.SSLInfoBigDataEntity

import enot.net.v3.MetricsComponent.registry
import enot.net.v3.SSLInformator
import io.micrometer.core.instrument.Timer

import java.sql.{Connection, DriverManager, PreparedStatement}
import java.util.concurrent.TimeUnit
import scala.jdk.CollectionConverters.*

object DbComponent {

  lazy val upsertTimer = Timer.builder("db.upsert.duration").description("DB (SQLite) upsert duration").register(registry)

  val lock = new java.util.concurrent.locks.ReentrantLock()
  val conn = DriverManager.getConnection("jdbc:sqlite:db/domain-collector-cache.db")
  conn.createStatement().execute("CREATE TABLE IF NOT EXISTS domain_cache (domain TEXT PRIMARY KEY, dsa_algorithms TEXT, error TEXT, upd TEXT)")
  var select_ststmt: PreparedStatement = conn.prepareStatement("SELECT * FROM domain_cache WHERE domain = ?")
  var upsert_ststmt: PreparedStatement = conn.prepareStatement(
      """INSERT INTO domain_cache (domain, dsa_algorithms, error, upd)
        |VALUES (?, ?, ?, ?)
        |ON CONFLICT(domain)
        |DO UPDATE SET
        |    dsa_algorithms = excluded.dsa_algorithms,
        |    error          = excluded.error,
        |    upd            = excluded.upd;
        |""".stripMargin)

  def tryToGet(key: String): Option[SSLInfoBigDataEntity] = {
    lock.lock()
    try {
      select_ststmt.setString(1, key)
      val rs = select_ststmt.executeQuery()
      if (rs.next()) {
        val domain = rs.getString("domain")
        val dsaAlgorithms = rs.getString("dsa_algorithms")
        val error = rs.getString("error")
        val upd = rs.getString("upd")
        Some(SSLInfoBigDataEntity(
          domain,
          if (dsaAlgorithms != null) dsaAlgorithms.split(",").toList.asJava else null,
          error, upd))
      } else {
        None
      }
    } finally {
      lock.unlock()
    }
  }

  def upsert(sslInfo: SSLInfoBigDataEntity): Unit = {
    val t1 = System.nanoTime
    lock.lock()
    try {
      upsert_ststmt.setString(1, sslInfo.domain)
      upsert_ststmt.setString(2,
        if (sslInfo.dsaAlgorithms != null)
          sslInfo.dsaAlgorithms.asScala.mkString(",")
        else
          null
      )
      upsert_ststmt.setString(3, sslInfo.error)
      upsert_ststmt.setString(4, sslInfo.upd)
      upsert_ststmt.executeUpdate()
    } finally {
      lock.unlock()
      val t2 = System.nanoTime
      upsertTimer.record(t2 - t1, TimeUnit.NANOSECONDS)
    }
  }

  def close(): Unit = {
    conn.close()
  }

}

package enot.net
package v3.entities

trait BlockingQueueEntity

case class NetapiEntity(netAPIRank : String, domain : String) extends BlockingQueueEntity

object PoisonPillow extends BlockingQueueEntity
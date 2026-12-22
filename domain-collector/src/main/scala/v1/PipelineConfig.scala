package enot.net
package v1

case class PipelineConfig(
                           producerWorkers: Int = 1,
                           transformWorkers: Int = 8,
                           queueCapacity: Int = 1000
                         )

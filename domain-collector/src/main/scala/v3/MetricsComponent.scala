package enot.net
package v3

import io.micrometer.core.instrument.simple.SimpleMeterRegistry

object MetricsComponent {

  lazy val registry = new SimpleMeterRegistry
  
}

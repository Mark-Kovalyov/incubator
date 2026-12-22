package enot.net
package v3

import enot.net.v3.entities.SSLInfo

import java.net.{InetSocketAddress, Socket}
import javax.net.ssl.{SSLContext, SSLSocket}
import scala.util.{Try, Using}

object SSLInformator {

  private val PORT = 443

  private val TIMEOUT_MILLIS = 10000

  private lazy val socketFactory = SSLContext.getDefault.getSocketFactory

  def collect(domain: String): Either[String, SSLInfo] = {

    if (domain == null || domain.trim.isEmpty) {
      return Left("domain must not be empty")
    }

    Try {
      Using.resource(new Socket()) { transport =>

        transport.connect(new InetSocketAddress(domain, PORT), TIMEOUT_MILLIS)

        Using.resource(socketFactory.createSocket(transport, domain, PORT, true)) {

          case socket: SSLSocket =>
            socket.setSoTimeout(TIMEOUT_MILLIS)

            val parameters = socket.getSSLParameters
            parameters.setEndpointIdentificationAlgorithm("HTTPS")
            socket.setSSLParameters(parameters)
            socket.startHandshake()

            val algorithms = socket
              .getSession
              .getPeerCertificates
              .toList
              .collect {
                case certificate: java.security.cert.X509Certificate => certificate.getSigAlgName
                case _ => "Unknown certificate type"
              }
              .distinct

            if (algorithms.isEmpty) {
              Right(SSLInfo(domain, List()))
            } else {
              Right(SSLInfo(domain, algorithms))
            }

          case _ =>
            Left("SSL socket factory returned a non-SSL socket")
        }
      }
    }.toEither.left.map { error =>
      val description = Option(error.getMessage).filter(_.nonEmpty).getOrElse(error.getClass.getSimpleName)
      s"Failed to retrieve SSL information for $domain: $description"
    }.flatMap(identity)
  }

}

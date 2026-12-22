package enot.net.v1


import java.net.URI
import java.nio.file.Paths

object Main {

  def main(args: Array[String]): Unit = {

    val input = Iterator(
      Obj1(1, "https://google.com"),
      Obj1(2, "https://github.com"),
      Obj1(3, "https://example.com")
    )

    def transform(obj: Obj1): Obj2 = {

      // Replace with actual HTTP request

      val domain = URI.create(obj.url).getHost

      Obj2(
        id = obj.id,
        domain = domain,
        status = 200
      )
    }

    CsvWriter.write(
      path = Paths.get("output.csv"),
      rows = input,
      transform = transform
    )

    println("Pipeline completed")
  }
}
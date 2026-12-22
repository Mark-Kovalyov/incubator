package enot.net
package v1


import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Path}
import scala.util.Using

object CsvWriter {

  def write(path: Path, rows: Iterator[Obj1], transform: Obj1 => Obj2): Unit = {
    Using.resource(
      Files.newBufferedWriter(path, UTF_8)
    ) { out =>

      out.write("id,domain,status\n")

      Pipeline.run(
        source = rows,
        transform = transform,
        write = obj =>
          out.write(s"${obj.id},${(obj.domain)},${obj.status}\n")
      )
    }
  }
}
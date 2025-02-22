package storage

import model._
import java.io._
import play.api.libs.json._

object SessionIndex:
  private val indexFile = "data/session_index.json"

  implicit val sessionIndexEntryFormat: Format[SessionIndexEntry] =
    Json.format[SessionIndexEntry]


  def loadIndex(): List[SessionIndexEntry] =
    val source = scala.io.Source.fromFile(indexFile)

    try
      val jsonString = source.getLines().mkString
      Json.parse(jsonString).as[List[SessionIndexEntry]]
    catch
      case _: Exception => List()
    finally source.close()
  end loadIndex


  def updateIndex(newSessions: List[Session]): Option[Boolean] =
    val existingEntries = loadIndex()

    val newEntries = newSessions.map(s => SessionIndexEntry(s.id, s.date))
    
    val updatedEntries = (existingEntries ++ newEntries).distinct

     val json = Json.prettyPrint(Json.toJson(updatedEntries))

    try
      val writer = new PrintWriter(new File((indexFile)))
      try
        writer.write(json)
        Some(true)
      finally
        writer.close()
    catch
      case e: NullPointerException =>
        println(s"Error: Session data stored incorrectly - ${e.getMessage}")
        Some(false)
      case e: IOException =>
        println(s"Error: IO failure while writing index file - ${e.getMessage}")
        Some(false)
      case e: Exception =>
        println(s"Unexpected error: ${e.getMessage}")
        None
    end try
  end updateIndex

package storage

import model._
import java.io._
import play.api.libs.json._

object IndexHandler:
  private val indexFile = "data/session_index.json"

  implicit val sessionIndexEntryFormat: Format[SessionIndexEntry] =
    Json.format[SessionIndexEntry]

  def loadIndex(): List[SessionIndexEntry] =
    val source = scala.io.Source.fromFile(indexFile)

    try
      val jsonString = source.getLines().mkString
      Json.parse(jsonString).as[List[SessionIndexEntry]]
    catch
      case e: Exception =>
        println(s"Unexpected error when loading index: ${e.getMessage}")
        List()
    finally source.close()
  end loadIndex


  def addIndex(newEntry: SessionIndexEntry): Option[Boolean] =
    val existingEntries = loadIndex()

    if existingEntries.exists(_.id == newEntry.id) then
      return Some(false)

    val updatedEntries = existingEntries :+ newEntry

    val json = Json.prettyPrint(Json.toJson(updatedEntries))

    try
      val writer = new PrintWriter(new File(indexFile))
      try
        writer.write(json)
        Some(true)
      finally
        writer.close()
    catch
      case e: NullPointerException =>
        println(s"Session data stored incorrectly: ${e.getMessage}")
        Some(false)
      case e: IOException =>
        println(s"Error: IO failure while writing index file: ${e.getMessage}")
        Some(false)
      case e: Exception =>
        println(s"Unexpected error while writing index file: ${e.getMessage}")
        None
    end try
  end addIndex
  
  
  def updateIndex(id: String, newDate: String): Option[Boolean] =
    val existingEntries = loadIndex()
    val updatedEntries = existingEntries.map {
      case entry if entry.id == id => entry.copy(date = newDate)
      case entry => entry
    }
    val json = Json.prettyPrint(Json.toJson(updatedEntries))
    try
      val writer = new PrintWriter(new File(indexFile))
      try
        writer.write(json)
        Some(true)
      finally
        writer.close()
    catch
      case e: Exception =>
        println(s"Error updating index: ${e.getMessage}")
        Some(false)
  end updateIndex


  def deleteIndex(sessionId: String): Option[Boolean] =
    val existingEntries = loadIndex()
    val updatedEntries = existingEntries.filterNot(_.id == sessionId)

    if existingEntries == updatedEntries then
      println("Unable to delete index: index doesn't exist")
      return Some(false)

    val json = Json.prettyPrint(Json.toJson(updatedEntries))

    try
      val writer = new PrintWriter(new File(indexFile))
      try
        writer.write(json)
        Some(true)
      finally writer.close()
    catch
      case e: Exception =>
        println(s"Unexpected error when deleting index: ${e.getMessage}")
        None
  end deleteIndex

end IndexHandler
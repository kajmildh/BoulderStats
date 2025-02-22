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
        //Session data stored incorrectly
        Some(false)
      case e: IOException =>
        //Error: IO failure while writing index file
        Some(false)
      case e: Exception =>
        //Unexpected error
        None
    end try
  end addIndex


  def deleteIndex(sessionId: String): Option[Boolean] =
    val existingEntries = loadIndex()
    val updatedEntries = existingEntries.filterNot(_.id == sessionId)

    if existingEntries == updatedEntries then
      //Index doesn't exist error
      return Some(false)

    val json = Json.prettyPrint(Json.toJson(updatedEntries))

    try
      val writer = new PrintWriter(new File(indexFile))
      try
        writer.write(json)
        Some(true)
      finally writer.close()
    catch
      case _: Exception =>
        //Other error
        None
  end deleteIndex

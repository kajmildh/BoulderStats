package storage

import model._
import java.io._
import play.api.libs.json._

object FileHandler:
  private val sessionDirectory = "data/sessions/"

  private def ensureDirectoryExists(): Unit =
    val dir = new File(sessionDirectory)
    if !dir.exists() then dir.mkdirs()

  implicit val fontGradeFormat: Format[FontGrade] = Json.format[FontGrade]
  implicit val routeFormat: Format[Route] = Json.format[Route]
  implicit val sessionFormat: Format[Session] = Json.format[Session]

  def saveSession(session: Session): Option[Boolean] =
    ensureDirectoryExists()
    val sessionFile = new File(sessionDirectory + s"session${session.id}.json")
    val json = Json.prettyPrint(Json.toJson(session))

    try
      val writer = new PrintWriter(sessionFile)
      try
        writer.write(json)
        IndexHandler.addIndex(SessionIndexEntry(session.id, session.date))
        Some(true)
      finally
        writer.close()
    catch
      case e: IOException =>
        println(s"Error saving session ${session.id}: ${e.getMessage}")
        Some(false)
      case e: Exception =>
        println(s"Unexpected error while saving session: ${e.getMessage}")
        None
  end saveSession


  def loadSession(id: String): Option[Session] =
    val sessionFile = new File(sessionDirectory + s"session$id.json")

    if !sessionFile.exists() then
      println(s"Error: Session $id not found.")
      return None

    val source = scala.io.Source.fromFile(sessionFile)

    try
      val jsonString = source.getLines().mkString
      Some(Json.parse(jsonString).as[Session])
    catch
      case e: IOException =>
        println(s"Error reading session $id: ${e.getMessage}")
        None
      case e: Exception =>
        println(s"Unexpected error while loading session: ${e.getMessage}")
        None
    finally source.close()
  end loadSession

  def deleteSession(id: String): Boolean =
    val sessionFile = new File(sessionDirectory + s"session$id.json")

    if sessionFile.exists() && sessionFile.delete() then
      IndexHandler.deleteIndex(id)
      true
    else false
  end deleteSession
  
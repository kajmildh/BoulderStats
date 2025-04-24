package controller

import model._
import storage._

object SessionManager:

  private var listeners: Seq[() => Unit] = Seq.empty

  def addListener(listener: () => Unit): Unit =
    listeners = listeners :+ listener

  def notifyListeners(): Unit =
    listeners.foreach(_.apply())

  def addSesssion(session: Session): Option[Boolean] =
    FileHandler.saveSession(session).flatMap { saved =>
    if saved then
      IndexHandler.addIndex(SessionIndexEntry(session.id, session.date))
    else
      Some(false)
    }
    
  def updateSession(session: Session): Option[Boolean] =
    val existingEntries = IndexHandler.loadIndex()
    if existingEntries.exists(_.id == session.id) then
      FileHandler.saveSession(session).flatMap { saved =>
        if saved then
          IndexHandler.updateIndex(session.id, session.date)
        else
          Some(false)
      }
    else
      println(s"Session ${session.id} does not exist.")
      Some(false)

  def removeSession(id: String): Boolean = FileHandler.deleteSession(id)

  def getAllSessions: List[Session] =
    IndexHandler.loadIndex().flatMap(entry => FileHandler.loadSession(entry.id))
    
  def getAllRoutes: List[Route] =
    getAllSessions.flatMap(_.routes)

  def getSessionsInDateRange(startDate: String, endDate: String): List[Session] =
    val allSessions = getAllSessions
    allSessions.filter( session => session.date >= startDate && session.date <= endDate )

  def generateNextSessionId(): String =
    val existingEntries = IndexHandler.loadIndex()
    if existingEntries.isEmpty then
      "001" // Start with "001" if no sessions exist
    else
      val currentIds = existingEntries.map(_.id)
      val maxId = currentIds.map(_.toInt).max
      val nextId = maxId + 1
      f"$nextId%03d" // Format as three digits with leading zeros (e.g., "002")

end SessionManager
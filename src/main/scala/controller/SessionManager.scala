package controller

import model._
import storage._

object SessionManager:

  def addSesssion(session: Session): Option[Boolean] = FileHandler.saveSession(session)

  def removeSession(id: String): Boolean = FileHandler.deleteSession(id)

  def getAllSessions: List[Session] =
    IndexHandler.loadIndex().flatMap(entry => FileHandler.loadSession(entry.id))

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

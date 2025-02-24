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

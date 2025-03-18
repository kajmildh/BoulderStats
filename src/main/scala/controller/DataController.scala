package controller

import model.{FilterCriteria, FontGrade, Session}
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DataController:

  private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

  def getFilteredSessions(criteria: FilterCriteria): List[Session] = {
    val allSessions = SessionManager.getAllSessions
    allSessions.filter { session =>
      val sessionDate = LocalDate.parse(session.date, dateFormatter)

      // Date range filter
      val dateMatch =
        criteria.startDate.forall { start =>
          val startDate = LocalDate.parse(start, dateFormatter)
          !sessionDate.isBefore(startDate) // sessionDate >= startDate
        } &&
        criteria.endDate.forall { end =>
          val endDate = LocalDate.parse(end, dateFormatter)
          !sessionDate.isAfter(endDate)    // sessionDate <= endDate
        }

      // Location filter
      val locationMatch = criteria.location.forall(_ == session.location)

      // Climbed with others filter
      val othersMatch = criteria.others.forall(_ == session.others)

      // Difficulty range filter
      val difficultyMatch =
        if (criteria.minDifficulty.isDefined || criteria.maxDifficulty.isDefined) {
          session.routes.nonEmpty && // Exclude sessions with no routes
          criteria.minDifficulty.forall { minGrade =>
            FontGrade.fromString(minGrade).exists { minFont =>
              session.routes.exists(_.difficulty.levelNum >= minFont.levelNum)
            }
          } &&
          criteria.maxDifficulty.forall { maxGrade =>
            FontGrade.fromString(maxGrade).exists { maxFont =>
              session.routes.forall(_.difficulty.levelNum <= maxFont.levelNum)
            }
          }
        } else {
          true // No difficulty filters, include all sessions
        }

      val durationMatch =
      criteria.minDuration.forall(min => session.duration >= min) &&
      criteria.maxDuration.forall(max => session.duration <= max)

      dateMatch && locationMatch && othersMatch && difficultyMatch && durationMatch
    }.sortBy(_.date)
  }
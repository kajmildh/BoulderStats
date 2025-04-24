package controller

import java.time.LocalDate
import model.{Session, FontGrade}

trait StatCalculator:
  def overallValue(sessions: Seq[Session]): String
  def chartData(sessions: Seq[Session]): Seq[(LocalDate, Double)]

object TotalSessionsCalculator extends StatCalculator:
  override def overallValue(sessions: Seq[Session]): String = s"${sessions.size.toString} sessions"
  override def chartData(sessions: Seq[Session]): Seq[(LocalDate, Double)] =
    val sortedSessions = sessions.sortBy(_.date)
    sortedSessions.zipWithIndex.map { case (s, i) => (LocalDate.parse(s.date), (i + 1).toDouble) }
end TotalSessionsCalculator


object SessionDurationCalculator extends StatCalculator:
  override def overallValue(sessions: Seq[Session]): String =
    if (sessions.isEmpty) "Total: 0 min\nAverage: 0 min"
    else
      val total = sessions.map(_.duration).sum
      val average = total / sessions.size
      s"Total: $total min\nAverage: $average min"

  override def chartData(sessions: Seq[Session]): Seq[(LocalDate, Double)] =
    sessions.sortBy(_.date).map(s => (LocalDate.parse(s.date), s.duration.toDouble))
end SessionDurationCalculator


object HighestGradeCalculator extends StatCalculator:
  override def overallValue(sessions: Seq[Session]): String =
    val allGrades = sessions.flatMap(_.routes.map(_.difficulty.levelNum))
    if (allGrades.isEmpty) "N/A"
    else FontGrade.fromDouble(allGrades.max).map(_.levelStr).getOrElse("N/A")

  override def chartData(sessions: Seq[Session]): Seq[(LocalDate, Double)] =
    sessions.filter(_.routes.nonEmpty).sortBy(_.date).map { s =>
      val maxGrade = s.routes.map(_.difficulty.levelNum).max
      (LocalDate.parse(s.date), maxGrade)
    }
end HighestGradeCalculator


object AverageDifficultyCalculator extends StatCalculator:
  override def overallValue(sessions: Seq[Session]): String =
    val allRoutes = sessions.flatMap(_.routes)
    if allRoutes.isEmpty then "No routes climbed"
    else FontGrade.reverseMapping((((allRoutes.map(_.difficulty.levelNum).sum / allRoutes.size) * 2).round / 2.0))

  override def chartData(sessions: Seq[Session]): Seq[(LocalDate, Double)] =
    sessions.filter(_.routes.nonEmpty).sortBy(_.date).map { s =>
      val avg = (((s.routes.map(_.difficulty.levelNum).sum / s.routes.size) * 2).round / 2.0)
      (LocalDate.parse(s.date), avg)
    }
end AverageDifficultyCalculator
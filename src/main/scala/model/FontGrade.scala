package model

case class FontGrade(levelStr: String, levelNum: Double)

object FontGrade:
  private val gradeMapping: Map[String, Double] = Map(
    "3" -> 3.0,
    "4" -> 4.0,
    "4+" -> 4.5,
    "5" -> 5.0,
    "5+" -> 5.5,
    "6A" -> 6.0,
    "6A+" -> 6.5,
    "6B" -> 7.0,
    "6B+" -> 7.5,
    "6C" -> 8.0,
    "6C+" -> 8.5,
    "7A" -> 9.0,
    "7A+" -> 9.5,
    "7B" -> 10.0,
    "7B+" -> 10.5,
    "7C" -> 11.0,
    "7C+" -> 11.5,
    "8A" -> 12.0,
    "8A+" -> 12.5,
    "8B" -> 13.0,
    "8B+" -> 13.5,
    "8C" -> 14.0,
    "8C+" -> 14.5,
    "9A" -> 15.0
  )

  private val reverseMapping: Map[Double, String] = gradeMapping.map(_.swap)

  def fromString(levelStr: String): Option[FontGrade] =
    gradeMapping.get(levelStr).map(num => FontGrade(levelStr, num))

  def fromDouble(levelNum: Double): Option[FontGrade] =
    reverseMapping.get(levelNum).map(str => FontGrade(str, levelNum))

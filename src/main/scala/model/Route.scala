package model

case class FontGrade(level: String):
    require(
      Set(
        "3",
        "4",
        "4+",
        "5",
        "5+",
        "6A",
        "6A+",
        "6B",
        "6B+",
        "6C",
        "6C+",
        "7A",
        "7A+",
        "7B",
        "7B+",
        "7C",
        "7C+",
        "8A",
        "8A+",
        "8B",
        "8B+",
        "8C",
        "8C+",
        "9A"
      ).contains(level),
      s"Virheellinen vaikeustaso ${level}."
    )

case class Route(
  difficulty: FontGrade,
  attempts: Int,
  style: String,
  comment: String
)

case class Session(
  id: String,
  date: String,
  duration: Int,
  location: String,
  routes: List[Route]
)

case class SessionIndexEntry(id: String, date: String)

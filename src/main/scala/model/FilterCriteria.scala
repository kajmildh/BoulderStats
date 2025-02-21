package model

case class FilterCriteria(
  startDate: String,
  endDate: String,
  location: Option[String] = None,
  minDuration: Option[Int],
  minDifficulty: Option[FontGrade] = None,
  chosenFields: List[String]
)

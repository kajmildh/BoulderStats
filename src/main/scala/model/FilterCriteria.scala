package model

case class FilterCriteria(
  startDate: Option[String] = None,    // "YYYY-MM-DD"
  endDate: Option[String] = None,      // "YYYY-MM-DD"
  location: Option[String] = None,     // e.g., "Gym"
  minDifficulty: Option[String] = None, // e.g., "6A"
  maxDifficulty: Option[String] = None, // e.g., "7A"
  others: Option[Boolean] = None,       // true if climbed with others
  minDuration: Option[Int] = None,  // Minimum duration in minutes
  maxDuration: Option[Int] = None   // Maximum duration in minutes
)

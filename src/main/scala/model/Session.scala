package model

case class Session(
  id: String,
  date: String,
  duration: Int,
  location: String,
  others: Boolean,
  routes: List[Route]
)

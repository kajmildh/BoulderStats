package model

case class Session(
  id: String,
  date: String,
  duration: Int,
  location: String,
  routes: List[Route]
)
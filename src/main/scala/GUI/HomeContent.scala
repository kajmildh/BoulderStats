package GUI

import app.dropShadow
import controller.{ClimbingStats, SessionManager}
import model.{Route, Session}
import scalafx.scene.layout.VBox
import scalafx.scene.text.Text
import scalafx.geometry.Pos
import scalafx.scene.control.Button
import scalafx.Includes.*

class HomeContent extends VBox {
  alignment = Pos.Center
  spacing = 20
  style = "-fx-background-color: linear-gradient(to bottom, #3D1F7A, #22224F); -fx-padding: 20px;"
  effect = dropShadow

  val newSessionButton = new Button("➕ New Session"):
    style = "-fx-background-color: #000000; -fx-border-color: #FFFFFF; -fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 10; -fx-border-radius: 10;"
    onAction = () =>
      val form = new NewSessionForm((session: Session) => {
        SessionManager.addSesssion(session) match
          case Some(true) =>
            SessionManager.notifyListeners()
            println(s"Session ${session.id} saved successfully!")
          case Some(false) => println("Failed to save session.")
          case None => println("Unexpected error while saving session.")
      })
      form.showForm()

  val allRoutes = SessionManager.getAllRoutes

  val gradeBarChart = new GradeBarChart {
    alignment = Pos.Center
  }
  gradeBarChart.setData(allRoutes)

  val maxGradeText = new Text("") {
    style = "-fx-font-size: 18px; -fx-fill: white;"
  }

  private def updateCharts(): Unit =
    val allRoutes = SessionManager.getAllRoutes
    gradeBarChart.setData(allRoutes)
    val maxGrade = ClimbingStats.getMaxGrade(allRoutes)
    maxGradeText.text = s"Max grade: ${maxGrade.map(_.levelStr).getOrElse("N/A")}"

  updateCharts()

  //Add listener to automatically update route chart after adding, editing or removing session
  SessionManager.addListener(() => updateCharts())

  val statsSection = new VBox {
    alignment = Pos.Center
    spacing = 10
    maxWidth = 300
    children = Seq(
      new Text("Your Climbing Stats") {
        style = "-fx-font-size: 20px; -fx-fill: white;"
      },
      gradeBarChart,
      maxGradeText
    )
  }

  children = Seq(
    maxGradeText,
    statsSection,
    newSessionButton
  )
}
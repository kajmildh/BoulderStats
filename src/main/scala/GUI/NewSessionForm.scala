package GUI

import app.dropShadow
import controller.SessionManager
import model.{FontGrade, Route, Session}
import scalafx.scene.layout.VBox
import scalafx.scene.control.{Button, CheckBox, ComboBox, TextField}
import scalafx.scene.text.Text
import scalafx.geometry.Pos
import scalafx.Includes.*
import scalafx.scene.Scene
import scalafx.scene.paint.Color

import scala.collection.mutable.ListBuffer
import scalafx.stage.Stage

class NewSessionForm(onSave: Session => Unit) extends VBox:
  alignment = Pos.TopCenter
  spacing = 15
  style = "-fx-background-color: #23405C; -fx-padding: 20px;"
  effect = dropShadow

  // Session fields
  val dateField = new TextField:
    promptText = "YYYY-MM-DD"
    style = "-fx-background-color: white; -fx-text-fill: black;"

  val durationField = new TextField:
    promptText = "Duration (minutes)"
    style = "-fx-background-color: white; -fx-text-fill: black;"

  val locationField = new TextField:
    promptText = "Location"
    style = "-fx-background-color: white; -fx-text-fill: black;"

  val othersCheckBox = new CheckBox("Climbed with others?"):
    style = "-fx-text-fill: white;"

  // Route input fields
  val routes = ListBuffer[Route]()
  val difficultyCombo = new ComboBox[String](FontGrade.gradeMapping.keys.toSeq.sorted):
    promptText = "Select Difficulty"
    style = "-fx-background-color: white;"

  val attemptsField = new TextField:
    promptText = "Attempts"
    style = "-fx-background-color: white; -fx-text-fill: black;"

  val styleField = new TextField:
    promptText = "Style (e.g., slab, overhang)"
    style = "-fx-background-color: white; -fx-text-fill: black;"

  val commentField = new TextField:
    promptText = "Comment"
    style = "-fx-background-color: white; -fx-text-fill: black;"

  val addRouteButton = new Button("Add Route"):
    style = "-fx-background-color: #6B9AC7; -fx-text-fill: white; -fx-font-size: 14px;"
    onAction = () =>
      val difficultyOpt = FontGrade.fromString(difficultyCombo.value.value)
      val attempts = attemptsField.text.value.toIntOption.getOrElse(0)
      difficultyOpt.foreach { difficulty =>
        val route = Route(difficulty, attempts, styleField.text.value, commentField.text.value)
        routes += route
        println(s"Added route: $route")
        // Clear route fields after adding
        difficultyCombo.value = ""
        attemptsField.text = ""
        styleField.text = ""
        commentField.text = ""
      }

  val saveButton = new Button("Save Session"):
    style = "-fx-background-color: #152737; -fx-border-color: #FFFFFF; -fx-text-fill: white; -fx-font-size: 16px;"

  val addRoutesText = new Text("Add Routes"):
    style = "-fx-font-size: 18px; -fx-fill: white;"

  // Layout for route input
  val routeInputPane = new VBox:
    spacing = 10
    children = Seq(
      addRoutesText,
      difficultyCombo,
      attemptsField,
      styleField,
      commentField,
      addRouteButton
    )

  val titleText = new Text("New Climbing Session"):
    style = "-fx-font-size: 24px; -fx-fill: white;"

  children = Seq(
    titleText,
    dateField,
    durationField,
    locationField,
    othersCheckBox,
    routeInputPane,
    saveButton
  )

  def formPane: VBox = this

  // Method to show the form and set up the save button with stage reference
  def showForm(): Unit =
    val formStage = new Stage {
      title = "New Climbing Session"
      val formScene = new Scene(400, 500) {
        fill = Color.web("#23405C")
        root = NewSessionForm.this
      }
      scene = formScene
    }

    saveButton.onAction = () =>
      val session = Session(
        id = SessionManager.generateNextSessionId(),
        date = dateField.text.value,
        duration = durationField.text.value.toIntOption.getOrElse(0),
        location = locationField.text.value,
        others = othersCheckBox.selected.value,
        routes = routes.toList
      )
      onSave(session)
      formStage.close() // Close the stage after saving

    formStage.show()
end NewSessionForm
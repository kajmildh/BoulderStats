package GUI

import app.dropShadow
import controller.SessionManager
import model.{FontGrade, Route, Session}
import scalafx.scene.layout.{VBox, HBox}
import scalafx.scene.control.{Button, CheckBox, ComboBox, TextField}
import scalafx.scene.text.Text
import scalafx.geometry.Pos
import scalafx.Includes.*
import scalafx.scene.Scene
import scalafx.scene.paint.Color
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

import scala.collection.mutable.ListBuffer
import scalafx.stage.Stage

class NewSessionForm(onSave: Session => Unit) extends VBox:
  alignment = Pos.TopCenter
  spacing = 5
  style = "-fx-background-color: linear-gradient(to bottom, #172331, #1A1E23); -fx-padding: 20px;"
  effect = dropShadow

  // Styles for valid and invalid fields
  private val validStyle = "-fx-background-color: white; -fx-text-fill: black;"
  private val invalidStyle = "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: red; -fx-border-width: 2;"
  private val errorTextStyle = "-fx-font-size: 12px; -fx-fill: #FF5555; -fx-effect: dropshadow(gaussian, #000000, 2, 0, 0, 1);"
  // Session fields
  val dateField = new TextField:
    promptText = "YYYY-MM-DD"
    style = validStyle
  val dateError = new Text("") { style = errorTextStyle; alignment = Pos.CenterLeft }

  val durationField = new TextField:
    promptText = "Duration (minutes)"
    style = validStyle
  val durationError = new Text("") { style = errorTextStyle; alignment = Pos.CenterLeft }

  val locationField = new TextField:
    promptText = "Location"
    style = validStyle
  val locationError = new Text("") { style = errorTextStyle; alignment = Pos.CenterLeft }

  val othersCheckBox = new CheckBox("Climbed with others?"):
    style = "-fx-text-fill: white;"

  // Route input fields
  val routes = ListBuffer[Route]()
  val difficultyCombo = new ComboBox[String](FontGrade.gradeMapping.keys.toSeq.sorted):
    promptText = "Select Difficulty"
    style = "-fx-background-color: white;"
  val difficultyError = new Text("") { style = errorTextStyle; alignment = Pos.CenterLeft }

  val attemptsField = new TextField:
    promptText = "Attempts"
    style = validStyle
  val attemptsError = new Text("") { style = errorTextStyle; alignment = Pos.CenterLeft }

  val styleField = new TextField:
    promptText = "Style (e.g., slab, overhang)"
    style = validStyle

  val commentField = new TextField:
    promptText = "Comment"
    style = validStyle

  val addRouteButton = new Button("Add Route"):
    style = "-fx-background-color: #BB78F1; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 10;"
    onAction = () =>
      // Reset styles and error messages
      difficultyCombo.style = "-fx-background-color: white;"
      attemptsField.style = validStyle
      difficultyError.text = ""
      attemptsError.text = ""

      val difficultyOpt = FontGrade.fromString(difficultyCombo.value.value)
      val attemptsText = attemptsField.text.value.trim
      val attemptsOpt = if attemptsText.isEmpty then Some(0) else attemptsText.toIntOption

      // Validate route fields
      var isValid = true
      if difficultyOpt.isEmpty then
        difficultyCombo.style = "-fx-background-color: white; -fx-border-color: red; -fx-border-width: 2;"
        difficultyError.text = "Difficulty is required"
        isValid = false
      if attemptsText.nonEmpty then // Only validate if user entered something
        attemptsOpt match
          case None =>
            attemptsField.style = invalidStyle
            attemptsError.text = "Must be a number"
            isValid = false
          case Some(attempts) if attempts <= 0 =>
            attemptsField.style = invalidStyle
            attemptsError.text = "Must be greater than 0"
            isValid = false
          case _ => // Valid input (positive integer)
            ()

      if isValid then
        val attempts = attemptsOpt.getOrElse(0) // Safe default if valid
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
    style = "-fx-background-color: #A310A5; -fx-border-color: #A310A5; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 10; -fx-border-radius: 10; -fx-font-weight: bold;"
  val saveButtonPane = new HBox:
    alignment = Pos.Center
    children = saveButton
    
  val addRoutesText = new Text("Add Routes"):
    style = "-fx-font-size: 18px; -fx-fill: white;"

  // Layout for route input
  val routeInputPane = new VBox:
    spacing = 5
    children = Seq(
      addRoutesText,
      difficultyCombo,
      difficultyError,
      attemptsField,
      attemptsError,
      styleField,
      commentField,
      addRouteButton
    )

  val titleText = new Text("New Climbing Session"):
    style = "-fx-font-size: 24px; -fx-fill: white;"

  children = Seq(
    titleText,
    dateField,
    dateError,
    durationField,
    durationError,
    locationField,
    locationError,
    othersCheckBox,
    routeInputPane,
    saveButtonPane
  )

  def formPane: VBox = this

  private def isValidDate(date: String): Boolean =
    try
      val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
      val parsedDate = LocalDate.parse(date, formatter)
      val formattedBack = parsedDate.format(formatter)
      date == formattedBack
    catch
      case _: DateTimeParseException => false

  private def isValidDuration(duration: String): Boolean =
    duration.toIntOption.exists(d => d > 0 && d < 1440) // betwen 0 and 24 hours

  // Method to show the form and set up the save button with stage reference
  def showForm(): Unit =
    val formStage = new Stage {
      title = "New Climbing Session"
      val formScene = new Scene(400, 600) {
        fill = Color.web("#23405C")
        root = NewSessionForm.this
      }
      scene = formScene
    }

    saveButton.onAction = () =>
      // Reset styles to valid initially
      dateField.style = validStyle
      durationField.style = validStyle
      locationField.style = validStyle
      dateError.text = ""
      durationError.text = ""
      locationError.text = ""

      // Check mandatory session fields
      val dateText = dateField.text.value.trim
      val durationText = durationField.text.value.trim
      val locationText = locationField.text.value.trim

      var isValid = true
      if !isValidDate(dateText) then
        dateField.style = invalidStyle
        dateError.text = "Use YYYY-MM-DD (e.g., 2025-03-17)"
        isValid = false
      if durationText.isEmpty || !isValidDuration(durationText) then
        durationField.style = invalidStyle
        durationError.text = "Must be between 1 and 1439"
        isValid = false
      if locationText.isEmpty then
        locationField.style = invalidStyle
        locationError.text = "Location is required"
        isValid = false

      if isValid then
        val session = Session(
          id = SessionManager.generateNextSessionId(),
          date = dateText,
          duration = durationText.toInt, // Safe to convert since validated
          location = locationText,
          others = othersCheckBox.selected.value,
          routes = routes.toList
        )
        onSave(session)
        formStage.close() // Close the stage after saving

    formStage.show()
end NewSessionForm
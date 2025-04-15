package GUI

import app.dropShadow
import controller.SessionManager
import model.{FontGrade, Route, Session}
import scalafx.scene.layout.{HBox, VBox}
import scalafx.scene.control.{Button, CheckBox, ComboBox, ScrollPane, TextField}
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

class NewSessionForm(onSave: Session => Unit, editingSession: Option[Session] = None) extends VBox {
  alignment = Pos.TopCenter
  spacing = 3
  style = "-fx-background-color: linear-gradient(to bottom, #172331, #1A1E23); -fx-padding: 20px;"
  effect = dropShadow

  // Styles for valid and invalid fields
  private val validStyle = "-fx-background-color: white; -fx-text-fill: black;"
  private val invalidStyle = "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: red; -fx-border-width: 2;"
  private val errorTextStyle = "-fx-font-size: 12px; -fx-fill: #FF5555; -fx-effect: dropshadow(gaussian, #000000, 2, 0, 0, 1);"

  // Determine if we are editing an existing session
  private val isEditing = editingSession.isDefined

  // Session fields
  val dateField = new TextField {
    promptText = "Date (YYYY-MM-DD)"
    style = validStyle
  }
  val dateError = new Text("") { style = errorTextStyle }

  val durationField = new TextField {
    promptText = "Duration (minutes)"
    style = validStyle
  }
  val durationError = new Text("") { style = errorTextStyle }

  val locationField = new TextField {
    promptText = "Location"
    style = validStyle
  }
  val locationError = new Text("") { style = errorTextStyle }

  val othersCheckBox = new CheckBox("Climbed with others?") {
    style = "-fx-text-fill: white;"
  }

  // Pre-fill fields if editing
  editingSession.foreach { session =>
    dateField.text = session.date
    durationField.text = session.duration.toString
    locationField.text = session.location
    othersCheckBox.selected = session.others
  }

  // Route input fields with error handling
  val routeInputs = ListBuffer[(ComboBox[String], Text, TextField, TextField, TextField)]()

  // VBox to hold route input groups
    val routesVBox = new VBox {
      spacing = 10
    }

  val routesScrollPane = new ScrollPane {
    content = routesVBox
    fitToWidth = true
    maxHeight = 230
    style = "-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;"
  }

  // Function to add a new route input group
  def addRouteInput(route: Option[Route] = None): Unit = {
    val difficultyCombo = new ComboBox[String](FontGrade.gradeMapping.keys.toSeq.sorted) {
      minWidth = 90
      promptText = "Difficulty"
      style = validStyle
      value = route.map(_.difficulty.levelStr).orNull
    }
    val difficultyError = new Text("") { style = errorTextStyle }
    val attemptsField = new TextField {

      promptText = "Attempts"
      style = validStyle
      text = route.map(r => if r.attempts == 0 then "" else r.attempts.toString).getOrElse("")
    }
    val styleField = new TextField {
      promptText = "Style (e.g., slab, overhang)"
      style = validStyle
      text = route.map(_.style).getOrElse("")
    }
    val commentField = new TextField {
      promptText = "Comment"
      style = validStyle
      text = route.map(_.comment).getOrElse("")
    }

    val routeFieldsHBox = new HBox {
      spacing = 5
    }

    val removeButton = new Button("❌") {
      minWidth = 24
      prefHeight = 24
      style = "-fx-background-color: #FF5555; -fx-text-fill: white; -fx-font-size: 10px"
      onAction = () => {
        routesVBox.children.remove(routeFieldsHBox)
        routeInputs -= ((difficultyCombo, difficultyError, attemptsField, styleField, commentField))
      }
    }
    val difficultyVBox = new VBox {
      spacing = 2
      children = Seq(difficultyCombo, difficultyError)
    }

    routeFieldsHBox.children = Seq(difficultyVBox, attemptsField, styleField, commentField, removeButton)
    routeInputs += ((difficultyCombo, difficultyError, attemptsField, styleField, commentField))
    routesVBox.children.add(routeFieldsHBox)
  }

  // Add existing routes if editing
  editingSession.foreach { session =>
    session.routes.foreach { route =>
      addRouteInput(Some(route))
    }
  }

  val addRouteButton = new Button("Add Route") {
    style = "-fx-background-color: #55B7D0; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 10;"
    onAction = () => addRouteInput()
  }

  val saveButton = new Button("Save Session") {
    style = "-fx-background-color: #BE3DFF; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 10; -fx-border-radius: 10; -fx-font-weight: bold;"
  }
  val saveButtonPane = new HBox {
    alignment = Pos.Center
    children = saveButton
  }

  val addRoutesText = new Text("Add Routes") {
    style = "-fx-font-size: 18px; -fx-fill: white;"
  }

  // Layout for route input
  val routeInputPane = new VBox {
    spacing = 5
    children = Seq(
      addRoutesText,
      routesScrollPane,
      addRouteButton
    )
  }

  val titleText = new Text(if isEditing then "Edit Climbing Session" else "New Climbing Session") {
    style = "-fx-font-size: 24px; -fx-fill: white;"
  }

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

  private def isValidDate(date: String): Boolean =
    try
      val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
      val parsedDate = LocalDate.parse(date, formatter)
      val formattedBack = parsedDate.format(formatter)
      date == formattedBack
    catch
      case _: DateTimeParseException => false

  private def isValidDuration(duration: String): Boolean =
    duration.toIntOption.exists(d => d > 0 && d < 1440) // between 0 and 24 hours

  // Method to show the form and set up the save button with stage reference
  def showForm(): Unit =
    val formStage = new Stage {
      title = if isEditing then "Edit Climbing Session" else "New Climbing Session"
      val formScene = new Scene(400, 600) {
        fill = Color.web("#23405C")
        root = NewSessionForm.this
      }
      scene = formScene
    }

    saveButton.onAction = () => {
      // Reset all styles to valid
      dateField.style = validStyle
      durationField.style = validStyle
      locationField.style = validStyle
      dateError.text = ""
      durationError.text = ""
      locationError.text = ""

      // Reset route styles
      routeInputs.foreach { case (difficultyCombo, difficultyError, _, _, _) =>
        difficultyCombo.style = validStyle
        difficultyError.text = ""
      }

      // Validate session fields
      var isValid = true
      val dateText = dateField.text.value.trim
      val durationText = durationField.text.value.trim
      val locationText = locationField.text.value.trim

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

      // Validate routes
      routeInputs.foreach { case (difficultyCombo, difficultyError, attemptsField, styleField, commentField) =>
        if difficultyCombo.value.value == null then
          difficultyCombo.style = invalidStyle
          difficultyError.text = "Difficulty must be selected"
          isValid = false
      }

      // Save only if all validations pass
      if isValid then
        val routesList = routeInputs.map { case (difficultyCombo, _, attemptsField, styleField, commentField) =>
          val difficultyStr = difficultyCombo.value.value // Safe since validated
          val attemptsText = attemptsField.text.value.trim
          val style = styleField.text.value.trim
          val comment = commentField.text.value.trim
          val attempts = if attemptsText.isEmpty then 0 else attemptsText.toInt
          FontGrade.fromString(difficultyStr).map { fontGrade =>
            Route(fontGrade, attempts, style, comment)
          }.getOrElse(throw new IllegalStateException(s"Invalid difficulty: $difficultyStr"))
        }.toList
        val session = Session(
          id = editingSession.map(_.id).getOrElse(SessionManager.generateNextSessionId()),
          date = dateText,
          duration = durationText.toInt,
          location = locationText,
          others = othersCheckBox.selected.value,
          routes = routesList
        )
        onSave(session)
        formStage.close()
    }
    formStage.show()
}
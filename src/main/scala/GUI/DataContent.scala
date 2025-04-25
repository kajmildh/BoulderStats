package GUI

import app.dropShadow
import controller.{DataController, SessionManager}
import controller.SessionManager.{removeSession, updateSession}
import model.{FilterCriteria, FontGrade, Session}
import scalafx.scene.layout.{BorderPane, ColumnConstraints, GridPane, HBox, Priority, Region, VBox}
import scalafx.scene.control.{Button, ButtonType, ComboBox, Label, ScrollPane, SplitPane, TextField}
import scalafx.scene.text.Text
import scalafx.geometry.{HPos, Insets, Pos}
import scalafx.Includes.*
import scalafx.scene.control.Alert.AlertType
import java.time.LocalDate
import java.time.format.{DateTimeFormatter, DateTimeParseException}

class DataContent extends VBox {
  alignment = Pos.TopCenter
  spacing = 10
  style = "-fx-background-color: transparent; -fx-padding: 20px;"

  private val validStyle = "-fx-background-color: white; -fx-text-fill: black;"
  private val invalidStyle = "-fx-background-color: white; -fx-text-fill: black; -fx-border-color: red; -fx-border-width: 2;"
  private val errorTextStyle = "-fx-font-size: 12px; -fx-fill: #FF5555; -fx-effect: dropshadow(gaussian, #000000, 2, 0, 0, 1);"

  // Filter input fields
  val startDateField = new TextField {
    promptText = "Start Date (YYYY-MM-DD)"
    style = "-fx-background-color: white; -fx-text-fill: black;"
  }
  val endDateField = new TextField {
    promptText = "End Date (YYYY-MM-DD)"
    style = "-fx-background-color: white; -fx-text-fill: black;"
  }
  val minDurationField = new TextField {
    promptText = "Min Duration (min)"
    style = "-fx-background-color: white; -fx-text-fill: black;"
  }
  val maxDurationField = new TextField {
    promptText = "Max Duration (min)"
    style = "-fx-background-color: white; -fx-text-fill: black;"
  }
  val locationField = new TextField {
    promptText = "Location"
    style = "-fx-background-color: white; -fx-text-fill: black;"
  }
  val minDifficultyCombo =
    new ComboBox[String](FontGrade.gradeMapping.keys.toSeq.sorted :+ "Any") {
      promptText = "Min Difficulty"
      style = "-fx-background-color: white;"
      value = "Any"
    }
  val maxDifficultyCombo =
    new ComboBox[String](FontGrade.gradeMapping.keys.toSeq.sorted :+ "Any") {
      promptText = "Max Difficulty"
      style = "-fx-background-color: white;"
      value = "Any"
    }
  val othersCombo = new ComboBox[String](Seq("Any", "Yes", "No")) {
    promptText = "Climbed with Others"
    style = "-fx-background-color: white;"
    value = "Any" // Default to no filter
  }
  val searchButton = new Button("Search") {
    style =
      "-fx-background-color: #BE3DFF; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 10;"
    onAction = () => updateResults()
  }

  val resetButton = new Button("Reset All") {
    style =
      "-fx-background-color: #55B7D0; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 10;"
    onAction = () => resetFilters()
  }

  val buttonBox = new HBox(10, searchButton, resetButton) {
    alignment = Pos.Center
  }

  val startDateError = new Text("") { style = errorTextStyle }
  val endDateError = new Text("") { style = errorTextStyle }
  val minDurationError = new Text("") { style = errorTextStyle }
  val maxDurationError = new Text("") { style = errorTextStyle }

  val startDateVBox = new VBox {
    spacing = 2
    children = Seq(startDateField, startDateError)
  }
  val endDateVBox = new VBox {
    spacing = 2
    children = Seq(endDateField, endDateError)
  }
  val minDurationVBox = new VBox {
    spacing = 2
    children = Seq(minDurationField, minDurationError)
  }
  val maxDurationVBox = new VBox {
    spacing = 2
    children = Seq(maxDurationField, maxDurationError)
  }

  private val searchTypeCombo = new ComboBox[String](Seq("Sessions", "Routes", "Locations", "Durations")) {
    value = "Sessions"
    style = "-fx-background-color: white;"
  }

  private val dateRangeText = new Text("") {
    style = "-fx-font-size: 14px; -fx-fill: white;"
  }

  val gridPane = new GridPane {
    hgap = 10          // Horizontal gap between columns
    vgap = 10          // Vertical gap between rows
    style = "-fx-background-color: transparent;"
    columnConstraints = Seq(
      new ColumnConstraints { percentWidth = 15 }, // First label
      new ColumnConstraints { percentWidth = 35 }, // First input
      new ColumnConstraints { percentWidth = 15 }, // Second label
      new ColumnConstraints { percentWidth = 35 }  // Second input
    )
  }

  val startDateLabel = new Label("Start Date:") { style = "-fx-text-fill: white;" }
  gridPane.add(startDateLabel, 0, 0)
  GridPane.setHalignment(startDateLabel, HPos.Left)
  gridPane.add(startDateVBox, 1, 0)
  val endDateLabel = new Label("End Date:") { style = "-fx-text-fill: white;" }
  gridPane.add(endDateLabel, 2, 0)
  GridPane.setHalignment(endDateLabel, HPos.Left)
  gridPane.add(endDateVBox, 3, 0)

  // Duration filters (Row 1)
  val minDurationLabel = new Label("Min Duration:") { style = "-fx-text-fill: white;" }
  gridPane.add(minDurationLabel, 0, 1)
  GridPane.setHalignment(minDurationLabel, HPos.Left)
  gridPane.add(minDurationVBox, 1, 1)
  val maxDurationLabel = new Label("Max Duration:") { style = "-fx-text-fill: white;" }
  gridPane.add(maxDurationLabel, 2, 1)
  GridPane.setHalignment(maxDurationLabel, HPos.Left)
  gridPane.add(maxDurationVBox, 3, 1)

  // Difficulty filters (Row 2), assuming ComboBoxes
  val minDifficultyLabel = new Label("Min Difficulty:") { style = "-fx-text-fill: white;" }
  gridPane.add(minDifficultyLabel, 0, 2)
  GridPane.setHalignment(minDifficultyLabel, HPos.Left)
  gridPane.add(minDifficultyCombo, 1, 2)
  val maxDifficultyLabel = new Label("Max Difficulty:") { style = "-fx-text-fill: white;" }
  gridPane.add(maxDifficultyLabel, 2, 2)
  GridPane.setHalignment(maxDifficultyLabel, HPos.Left)
  gridPane.add(maxDifficultyCombo, 3, 2)

  // Location filter (Row 3)
  val locationLabel = new Label("Location:") { style = "-fx-text-fill: white;" }
  gridPane.add(locationLabel, 0, 3)
  GridPane.setHalignment(locationLabel, HPos.Left)
  gridPane.add(locationField, 1, 3)

  // Others filter (Row 4)
  val othersLabel = new Label("Climbed with Others:") { style = "-fx-text-fill: white;" }
  gridPane.add(othersLabel, 0, 4)
  GridPane.setHalignment(othersLabel, HPos.Left)
  gridPane.add(othersCombo, 1, 4)

  val buttonRow = 5
  gridPane.add(buttonBox, 0, buttonRow, 4, 1)
  GridPane.setHalignment(buttonBox, HPos.Center)
  GridPane.setMargin(buttonBox, Insets(10, 0, 0, 0))

  val filterScrollPane = new ScrollPane {
    content = gridPane
    fitToWidth = true
    style = "-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0; -fx-border-color: transparent;"
  }

  val filterPane = new BorderPane {
    style = "-fx-background-color: transparent;"
    top =
      new HBox {
        spacing = 15
        children = Seq(
          new Text("Filter") {
            alignment = Pos.CenterLeft
            style = "-fx-font-size: 24px; -fx-fill: white; -fx-font-weight: bold;"
          },
          searchTypeCombo
        )
      }
    center = filterScrollPane
  }

  // Results display
  val resultsPane = new ScrollPane {
    style = "-fx-background-color: white; -fx-background: transparent; -fx-padding: 0; -fx-border-color: transparent;"
    fitToWidth = true
    content = new VBox {
      spacing = 10
      padding = Insets(10)
      style = "-fx-background-color: transparent;"
    }
  }

  val splitPane = new SplitPane {
    style = "-fx-background-color: transparent; -fx-background: transparent;"
    orientation = scalafx.geometry.Orientation.Vertical
    items ++= Seq(filterPane, resultsPane)
    setDividerPosition(0, 0.7) // 70% for filters, 30% for results initially
  }

    children = Seq(
      splitPane,
      dateRangeText,
      resultsPane
  )
  VBox.setVgrow(splitPane, Priority.Always)

  private def resetFilters(): Unit =
    startDateField.text = ""
    endDateField.text = ""
    minDurationField.text = ""
    maxDurationField.text = ""
    locationField.text = ""
    minDifficultyCombo.value = "Any"
    maxDifficultyCombo.value = "Any"
    othersCombo.value = "Any"
    updateResults() // Refresh results with no filters

  private def isValidDate(date: String): Boolean =
    try
      val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
      val parsedDate = LocalDate.parse(date, formatter)
      val formattedBack = parsedDate.format(formatter)
      date == formattedBack
    catch
      case _: DateTimeParseException => false

  private def isValidDuration(duration: String): Boolean =
    duration.toIntOption.exists(d => d > 0 && d < 1440)

  //Add listener to automatically update data results after adding, editing or removing session
  SessionManager.addListener(() => updateResults())

  // Update results based on filter inputs
  private def updateResults(): Unit =
    startDateField.style = validStyle
    endDateField.style = validStyle
    minDurationField.style = validStyle
    maxDurationField.style = validStyle
    startDateError.text = ""
    endDateError.text = ""
    minDurationError.text = ""
    maxDurationError.text = ""

    var isValid = true

    // Validate start date
    val startDateText = startDateField.text.value.trim
    if (startDateText.nonEmpty && !isValidDate(startDateText)) then
      startDateField.style = invalidStyle
      startDateError.text = "Invalid date format"
      isValid = false

    // Validate end date
    val endDateText = endDateField.text.value.trim
    if (endDateText.nonEmpty && !isValidDate(endDateText)) then
      endDateField.style = invalidStyle
      endDateError.text = "Invalid date format"
      isValid = false

    // Validate min duration
    val minDurationText = minDurationField.text.value.trim
    if (minDurationText.nonEmpty && !isValidDuration(minDurationText)) then
      minDurationField.style = invalidStyle
      minDurationError.text = "Must be between 1 and 1439"
      isValid = false

    // Validate max duration
    val maxDurationText = maxDurationField.text.value.trim
    if (maxDurationText.nonEmpty && !isValidDuration(maxDurationText)) then
      maxDurationField.style = invalidStyle
      maxDurationError.text = "Must be between 1 and 1439"
      isValid = false

    if isValid then
      val criteria = FilterCriteria(
        startDate = Option(startDateField.text.value.trim).filter(_.nonEmpty),
        endDate = Option(endDateField.text.value.trim).filter(_.nonEmpty),
        location = Option(locationField.text.value.trim).filter(_.nonEmpty),
        minDifficulty = Option(minDifficultyCombo.value.value).filter(_ != "Any"),
        maxDifficulty = Option(maxDifficultyCombo.value.value).filter(_ != "Any"),
        others = othersCombo.value.value match
          case "Yes" => Some(true)
          case "No"  => Some(false)
          case "Any" => None
        ,
        minDuration = Option(minDurationField.text.value.trim)
          .filter(_.nonEmpty)
          .map(_.toInt),
        maxDuration =
          Option(maxDurationField.text.value.trim).filter(_.nonEmpty).map(_.toInt)
      )

      val filteredSessions = DataController.getFilteredSessions(criteria)

      // Compute date range
      val dateRangeStr = if filteredSessions.isEmpty then
        "No results found"
      else
        val dates = filteredSessions.map(s => LocalDate.parse(s.date))
        val earliest = criteria.startDate.map(LocalDate.parse).getOrElse(dates.min)
        val latest = criteria.endDate.map(LocalDate.parse).getOrElse(dates.max)
        if criteria.startDate.isEmpty && criteria.endDate.isEmpty then s"Showing results from $earliest to $latest (All results)"
        else s"Showing results from $earliest to $latest"

      dateRangeText.text = dateRangeStr

      val searchType = searchTypeCombo.value.value
      resultsPane.content = searchType match
        case "Sessions" =>
          new VBox {
            spacing = 10
            padding = Insets(10)
            children = filteredSessions.sortBy(_.date).map { session =>
              new VBox {
                spacing = 5
                padding = Insets(10)
                style =
                  "-fx-background-color: linear-gradient(to bottom, #9D00E5, #570080); -fx-background-radius: 10; -fx-border-radius: 10;"
                effect = dropShadow
                children = Seq(
                  new HBox {
                    alignment = Pos.TopCenter
                    spacing = 10
                    children = Seq(
                      new HBox {
                        alignment = Pos.TopLeft
                        children = new Text(
                          s"${session.date}\n${session.location}  ${session.duration} min  ${if session.others then "With others" else "Alone"}"
                        ) { style = "-fx-font-size: 16px; -fx-fill: white;" }
                      },
                      new Region{
                        HBox.setHgrow(this, Priority.Always)
                      },
                      new HBox {
                        alignment = Pos.TopRight
                        spacing = 10
                        children = Seq(
                          new Button("Edit") {
                            style = "-fx-background-color: transparent; -fx-text-fill: white;"
                            onAction = () => {
                              val form = new NewSessionForm((updatedSession: Session) => {
                                updateSession(updatedSession).foreach {
                                  case true =>
                                    SessionManager.notifyListeners()
                                    println(s"Session ${updatedSession.id} updated successfully!")
                                  case false => println("Failed to update session.")
                                }
                                updateResults()
                              }, Some(session))
                              form.showForm()
                            }
                          },
                          new Button("Delete") {
                            style = "-fx-background-color: transparent; -fx-text-fill: white;"
                            onAction = () => {
                              val alert = new scalafx.scene.control.Alert(AlertType.Confirmation) {
                                title = "Confirm Deletion"
                                headerText = s"Are you sure you want to delete session ${session.id}?"
                                buttonTypes = Seq(ButtonType.Yes, ButtonType.No)
                              }
                              val result = alert.showAndWait()
                              if result.contains(ButtonType.Yes) then
                                removeSession(session.id)
                                SessionManager.notifyListeners()
                                updateResults()
                            }
                          }
                        )
                      }
                    )
                  }
                )  ++ session.routes.sortBy(a => a.difficulty.levelNum).map { route =>
                  new Text(
                    s"${route.difficulty.levelStr} - " +
                      s"Attempts: ${
                          if route.attempts == 0 then "N/A" else route.attempts
                        }  |  " +
                      s"Style: ${if route.style.isEmpty then "N/A" else route.style}  |  " +
                      s"Comment: ${
                          if route.comment.isEmpty then "N/A" else route.comment
                        }"
                  ) { style = "-fx-font-size: 12px; -fx-fill: #EAEAEA;" }
                }
              }
            }
          }

        case "Routes" =>

          val routeCriteria = FilterCriteria(
            startDate = Option(startDateField.text.value.trim).filter(_.nonEmpty),
            endDate = Option(endDateField.text.value.trim).filter(_.nonEmpty),
            location = Option(locationField.text.value.trim).filter(_.nonEmpty),
            minDifficulty = None,
            maxDifficulty = None,
            others = othersCombo.value.value match
              case "Yes" => Some(true)
              case "No"  => Some(false)
              case "Any" => None
            ,
            minDuration = Option(minDurationField.text.value.trim)
              .filter(_.nonEmpty)
              .map(_.toInt),
            maxDuration =
              Option(maxDurationField.text.value.trim).filter(_.nonEmpty).map(_.toInt)
          )

          val routeFilteredSessions = DataController.getFilteredSessions(routeCriteria)

          val allRoutes =
            if minDifficultyCombo.value.value == "Any" && maxDifficultyCombo.value.value == "Any" then
              routeFilteredSessions.flatMap { session =>
              session.routes.map { route =>
                (route)
              }
            }.sortBy(_.difficulty.levelNum)
            else if minDifficultyCombo.value.value == "Any" && maxDifficultyCombo.value.value != "Any" then
              routeFilteredSessions.flatMap { session =>
              session.routes.map { route =>
                (route)
              }
              }.filter(_.difficulty.levelNum <= FontGrade.gradeMapping(maxDifficultyCombo.value.value))
              .sortBy(_.difficulty.levelNum)
            else if minDifficultyCombo.value.value != "Any" && maxDifficultyCombo.value.value == "Any" then
              routeFilteredSessions.flatMap { session =>
              session.routes.map { route =>
                (route)
              }
              }.filter(_.difficulty.levelNum >= FontGrade.gradeMapping(minDifficultyCombo.value.value))
              .sortBy(_.difficulty.levelNum)
            else
              routeFilteredSessions.flatMap { session =>
              session.routes.map { route =>
                (route)
              }
              }.filter(a => (a.difficulty.levelNum >= FontGrade.gradeMapping(minDifficultyCombo.value.value)) && (a.difficulty.levelNum <= FontGrade.gradeMapping(maxDifficultyCombo.value.value)))
              .sortBy(_.difficulty.levelNum)

          if allRoutes.isEmpty then
            new VBox()
          else
            new VBox {
              spacing = 5
              padding = Insets(10)
              style = "-fx-background-color: linear-gradient(to bottom, #9D00E5, #570080);"
              children = allRoutes.map { case (route) =>
                new Text(
                  s"${route.difficulty.levelStr} - " +
                    s"Attempts: ${if route.attempts == 0 then "N/A" else route.attempts} | " +
                    s"Style: ${if route.style.isEmpty then "N/A" else route.style} | " +
                    s"Comment: ${if route.comment.isEmpty then "N/A" else route.comment}"
                ) { style = "-fx-font-size: 14px; -fx-fill: white;" }
              }
            }

        case "Locations" =>
          val locations = filteredSessions.map(_.location).distinct.sorted
          if locations.isEmpty then
            new VBox()
          else
            new VBox {
              spacing = 5
              padding = Insets(10)
              style = "-fx-background-color: linear-gradient(to bottom, #9D00E5, #570080);"
              children = locations.map { location =>
                new Text(location) { style = "-fx-font-size: 14px; -fx-fill: white;" }
              }
            }

        case "Durations" =>
          val durations = filteredSessions.map(_.duration).distinct.sorted
          if durations.isEmpty then
            new VBox()
          else
            new VBox {
              spacing = 5
              padding = Insets(10)
              style = "-fx-background-color: linear-gradient(to bottom, #9D00E5, #570080);"
              children = durations.map { duration =>
                new Text(s"$duration min") { style = "-fx-font-size: 14px; -fx-fill: white;" }
              }
            }
    else
      resultsPane.content = new VBox()
      dateRangeText.text = "Invalid filters"
  end updateResults
}

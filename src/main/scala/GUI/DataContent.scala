package GUI

import app.dropShadow
import controller.DataController
import model.{FilterCriteria, FontGrade}
import scalafx.scene.layout.{VBox, HBox}
import scalafx.scene.control.{Button, ComboBox, Label, ScrollPane, TextField}
import scalafx.scene.text.Text
import scalafx.geometry.{Pos, Insets}
import scalafx.Includes.*

class DataContent extends VBox {
  alignment = Pos.TopCenter
  spacing = 10
  style = "-fx-background-color: #23405C; -fx-padding: 20px;"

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
  val minDifficultyCombo = new ComboBox[String](FontGrade.gradeMapping.keys.toSeq.sorted:+ "Any") {
    promptText = "Min Difficulty"
    style = "-fx-background-color: white;"
    value = "Any"
  }
  val maxDifficultyCombo = new ComboBox[String](FontGrade.gradeMapping.keys.toSeq.sorted:+ "Any") {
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
    style = "-fx-background-color: #39FF14; -fx-text-fill: white; -fx-font-size: 16px;"
    onAction = () => updateResults()
  }

  // Results display
  val resultsPane = new ScrollPane {
    fitToWidth = true
    content = new VBox {
      spacing = 10
      padding = Insets(10)
    }
  }

  // Filter input layout
  val filterPane = new VBox {
    spacing = 10
    children = Seq(
      new Text("🔍 Filter Sessions") { style = "-fx-font-size: 24px; -fx-fill: white;" },
      new HBox(10, new Label("Start Date:") { style = "-fx-text-fill: white;" }, startDateField),
      new HBox(10, new Label("End Date:") { style = "-fx-text-fill: white;" }, endDateField),
      new HBox(10, new Label("Min Duration:") { style = "-fx-text-fill: white;" }, minDurationField),
      new HBox(10, new Label("Max Duration:") { style = "-fx-text-fill: white;" }, maxDurationField),
      new HBox(10, new Label("Location:") { style = "-fx-text-fill: white;" }, locationField),
      new HBox(10, new Label("Min Difficulty:") { style = "-fx-text-fill: white;" }, minDifficultyCombo),
      new HBox(10, new Label("Max Difficulty:") { style = "-fx-text-fill: white;" }, maxDifficultyCombo),
      new HBox(10, new Label("Climbed with Others:") { style = "-fx-text-fill: white;" }, othersCombo),
      searchButton
    )
  }

  children = Seq(filterPane, resultsPane)

  // Update results based on filter inputs
  private def updateResults(): Unit = {
    val criteria = FilterCriteria(
      startDate = Option(startDateField.text.value.trim).filter(_.nonEmpty),
      endDate = Option(endDateField.text.value.trim).filter(_.nonEmpty),
      location = Option(locationField.text.value.trim).filter(_.nonEmpty),
      minDifficulty = Option(minDifficultyCombo.value.value).filter(_ != "Any"),
      maxDifficulty = Option(maxDifficultyCombo.value.value).filter(_ != "Any"),
      others = othersCombo.value.value match {
        case "Yes" => Some(true)
        case "No" => Some(false)
        case "Any" => None
      },
      minDuration = Option(minDurationField.text.value.trim).filter(_.nonEmpty).map(_.toInt),
      maxDuration = Option(maxDurationField.text.value.trim).filter(_.nonEmpty).map(_.toInt)
    )

    val filteredSessions = DataController.getFilteredSessions(criteria)
    resultsPane.content = new VBox {
      spacing = 10
      padding = Insets(10)
      children = filteredSessions.map { session =>
        new VBox {
          spacing = 5
          padding = Insets(10)
          style = "-fx-background-color: #B566FF; -fx-background-radius: 10;"
          effect = dropShadow
          children = Seq(
            new Text(s"Session ${session.id}  -  ${session.date}  -  ${session.location}  -  ${session.duration} min  -  ${if session.others then "With others" else "By yourself"}")
            { style = "-fx-font-size: 16px; -fx-fill: white;" }
          ) ++ session.routes.sortBy(a => a.difficulty.levelNum).map { route =>
            new Text(
              s"${route.difficulty.levelStr} - " +
              s"Attempts: ${if route.attempts == 0 then "N/A" else route.attempts}  |  " +
              s"Style: ${if route.style.isEmpty then "N/A" else route.style}  |  " +
              s"Comment: ${if route.comment.isEmpty then "N/A" else route.comment}"
            ) { style = "-fx-font-size: 12px; -fx-fill: #EAEAEA;" }
          }
        }
      }
    }
  }
}
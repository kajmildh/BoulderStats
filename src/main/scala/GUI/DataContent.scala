package GUI

import app.dropShadow
import controller.DataController
import model.{FilterCriteria, FontGrade}
import scalafx.scene.layout.{VBox, HBox}
import scalafx.scene.control.{Button, CheckBox, ComboBox, Label, ScrollPane, TextField}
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
  val locationField = new TextField {
    promptText = "Location"
    style = "-fx-background-color: white; -fx-text-fill: black;"
  }
  val minDifficultyCombo = new ComboBox[String](FontGrade.gradeMapping.keys.toSeq.sorted) {
    promptText = "Min Difficulty"
    style = "-fx-background-color: white;"
  }
  val maxDifficultyCombo = new ComboBox[String](FontGrade.gradeMapping.keys.toSeq.sorted) {
    promptText = "Max Difficulty"
    style = "-fx-background-color: white;"
  }
  val othersCheckBox = new CheckBox("Climbed with Others") {
    style = "-fx-text-fill: white;"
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
      new HBox(10, new Label("Location:") { style = "-fx-text-fill: white;" }, locationField),
      new HBox(10, new Label("Min Difficulty:") { style = "-fx-text-fill: white;" }, minDifficultyCombo),
      new HBox(10, new Label("Max Difficulty:") { style = "-fx-text-fill: white;" }, maxDifficultyCombo),
      othersCheckBox,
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
      minDifficulty = Option(minDifficultyCombo.value.value).filter(_ != null),
      maxDifficulty = Option(maxDifficultyCombo.value.value).filter(_ != null),
      others = if (othersCheckBox.selected.value) Some(true) else None
    )

    val filteredSessions = DataController.getFilteredSessions(criteria)
    resultsPane.content = new VBox {
      spacing = 10
      padding = Insets(10)
      children = filteredSessions.map { session =>
        new VBox {
          spacing = 5
          padding = Insets(10)
          style = "-fx-background-color: #3A5F7A; -fx-background-radius: 10;"
          effect = dropShadow
          children = Seq(
            new Text(s"Session ${session.id} - ${session.date}") { style = "-fx-font-size: 18px; -fx-fill: white;" },
            new Text(s"Location: ${session.location}") { style = "-fx-font-size: 14px; -fx-fill: #CCCCCC;" },
            new Text(s"Duration: ${session.duration} min") { style = "-fx-font-size: 14px; -fx-fill: #CCCCCC;" },
            new Text(s"With Others: ${if (session.others) "Yes" else "No"}") { style = "-fx-font-size: 14px; -fx-fill: #CCCCCC;" },
            new Text("Routes:") { style = "-fx-font-size: 14px; -fx-fill: white;" },
            new VBox {
              spacing = 2
              children = session.routes.map { route =>
                new Text(s"${route.difficulty.levelStr}") { style = "-fx-font-size: 12px; -fx-fill: #DDDDDD;" }
              }
            }
          )
        }
      }
    }
  }
}
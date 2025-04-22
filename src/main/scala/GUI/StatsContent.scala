package GUI

import app.dropShadow
import controller.{AverageDifficultyCalculator, DataController, HighestGradeCalculator, SessionDurationCalculator, StatCalculator, TotalSessionsCalculator}
import model.{FilterCriteria, Session}
import scalafx.scene.layout.{HBox, Priority, VBox}
import scalafx.scene.control.{Button, ComboBox, TextField}
import scalafx.scene.text.Text
import scalafx.geometry.{Insets, Pos}
import scalafx.Includes.*
import scalafx.scene.layout.Priority.Always

class StatsContent extends HBox {
  style = "-fx-background-color: transparent; -fx-padding: 10px;"
  spacing = 20

  val startDateField = new TextField {
    promptText = "Start Date (YYYY-MM-DD)"
    style = "-fx-background-color: white; -fx-text-fill: black;"
  }
  val endDateField = new TextField {
    promptText = "End Date (YYYY-MM-DD)"
    style = "-fx-background-color: white; -fx-text-fill: black;"
  }

  val statCombo = new ComboBox[String](Seq(
    "Total Sessions",
    "Session Duration",
    "Highest Grade Climbed",
    "Average Grade"
  )) {
    promptText = "Choose a statistic"
    style = "-fx-background-color: white;"
  }

  val resultText = new Text("") {
    style = "-fx-font-size: 20px; -fx-fill: #BE3DFF;"
  }

  val calculateButton = new Button("Calculate") {
    style = "-fx-background-color: #BE3DFF; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 10;"
    onAction = () => calculateStat()
  }

  // Left side: Filters, stat selection, and numerical result
  val leftPane = new VBox {
    spacing = 20
    alignment = Pos.TopLeft
    style = "-fx-background-color: linear-gradient(to bottom, #122230, #0E1A25); -fx-padding: 10px; -fx-background-radius: 10;"
    effect = dropShadow
    prefWidth = 250 // Fixed width to balance with right pane

    children = Seq(
      new Text("Statistics") {
        style = "-fx-font-size: 24px; -fx-fill: white; -fx-font-weight: bold;"
      },
      new VBox {
        spacing = 5
        children = Seq(
          new Text("Date Range") {
            style = "-fx-font-size: 16px; -fx-fill: white;"
          }, startDateField,
          endDateField
        )
      },
      new VBox {
        spacing = 5
        children = Seq(
          new Text("Select Statistic") {
            style = "-fx-font-size: 16px; -fx-fill: white;"
          },
          statCombo,
          calculateButton
        )
      },
      new VBox {
        spacing = 5
        children = Seq(
          new Text("Result") {
            style = "-fx-font-size: 16px; -fx-fill: white;"
          },
          resultText
        )
      }
    )
  }

  val chart = new CustomLineChart {
    prefWidth = 400
    prefHeight = 400
  }

  val chartTitle = new Text(Option(statCombo.value.value).getOrElse("")) {
        style = "-fx-font-size: 20px; -fx-fill: white;"
      }

  // Right side: Placeholder for custom line chart
  val rightPane = new VBox {
    alignment = Pos.Center
    style = "-fx-background-color: linear-gradient(to bottom, #122230, #0E1A25); -fx-padding: 10px; -fx-background-radius: 10;"
    effect = dropShadow
    minWidth = 450
    minHeight = 450
    children = Seq(chartTitle, chart)
    vgrow = Priority.Always
  }

  children = Seq(leftPane, rightPane)
  HBox.setHgrow(rightPane, Priority.Always) // Allow right pane to expand

  private val statCalculators = Map(
    "Total Sessions" -> TotalSessionsCalculator,
    "Session Duration" -> SessionDurationCalculator,
    "Highest Grade Climbed" -> HighestGradeCalculator,
    "Average Grade" -> AverageDifficultyCalculator
  )

  private def calculateStat(): Unit =
    val selectedStatOpt = Option(statCombo.value.value)
    selectedStatOpt match {
      case Some(selectedStat) =>
        val startDate = Option(startDateField.text.value.trim).filter(_.nonEmpty)
        val endDate = Option(endDateField.text.value.trim).filter(_.nonEmpty)
        val criteria = FilterCriteria(startDate = startDate, endDate = endDate)
        val filteredSessions = DataController.getFilteredSessions(criteria).sortBy(_.date)
        val calculator = statCalculators(selectedStat)
        val overall = selectedStat match {
          case "Total Sessions" => calculator.overallValue(filteredSessions)
          case "Session Duration" => calculator.overallValue(filteredSessions)
          case "Highest Grade Climbed" => calculator.overallValue(filteredSessions)
          case "Average Grade" => calculator.overallValue(filteredSessions)
        }
        val chartData = calculator.chartData(filteredSessions)
        resultText.text = overall
        chart.setData(chartData, "Date", selectedStat match
          case "Total Sessions" => "Total Sessions (cumulative)"
          case "Session Duration" => "Session Duration (min)"
          case "Highest Grade Climbed" => "Highest Grade Per Session (Font)"
          case "Average Grade" => "Average Grade Per Session (Font)")
        chartTitle.text = selectedStatOpt.getOrElse("")
      case None =>
        resultText.text = "Please select a statistic"
        chart.setData(Seq.empty, "", "")
    }

}